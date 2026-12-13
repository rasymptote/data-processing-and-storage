package ru.nsu.babich;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class PeopleDatabase {

    private final Map<String, Person> byId = new LinkedHashMap<>();
    private final List<Person> withoutId = new ArrayList<>();

    public Collection<Person> getPeople() {
        return Collections.unmodifiableCollection(byId.values());
    }

    public int size() {
        return byId.size();
    }

    public void addInfo(Person entry) {
        if (entry.getId() != null) {
            byId.computeIfAbsent(entry.getId(), Person::new).mergeFrom(entry);
            return;
        }
        withoutId.add(entry);
    }

    public void normalize() {
        Map<String, List<Person>> names = new LinkedHashMap<>();
        for (Person person : byId.values()) {
            if (person.getFullName() != null) {
                names.computeIfAbsent(person.getFullName(), key -> new ArrayList<>()).add(person);
            }
        }

        mergeFragments(names);
        resolveRelations(names);
    }

    private void mergeFragments(Map<String, List<Person>> names) {
        int sequence = 0;
        List<Person> ambiguous = new ArrayList<>();
        for (Person fragment : withoutId) {
            String name = fragment.getFullName();
            List<Person> matches = names.get(name);
            if (matches == null) {
                String id;
                do {
                    id = "SYN_" + sequence++;
                } while (byId.containsKey(id));
                fragment.setId(id);
                byId.put(id, fragment);
                if (name != null) {
                    names.put(name, List.of(fragment));
                }
            } else if (matches.size() == 1) {
                matches.getFirst().mergeFrom(fragment);
            } else {
                ambiguous.add(fragment);
            }
        }
        withoutId.clear();
        withoutId.addAll(ambiguous);
    }

    private void resolveRelations(Map<String, List<Person>> names) {
        for (Person person : byId.values()) {
            person.resolveRelations((group, ref) -> canonical(person, group, ref, names));
        }
        restoreInverseLinks();
        for (var iterator = withoutId.iterator(); iterator.hasNext();) {
            Person fragment = iterator.next();
            fragment.resolveRelations((group, ref) -> canonical(fragment, group, ref, names));
            List<Person> candidates = names.get(fragment.getFullName()).stream()
                    .filter(candidate -> !references(fragment, candidate)).toList();
            if (candidates.size() > 1) {
                List<Person> linked = candidates.stream().filter(p -> sharesRelation(fragment, p)).toList();
                if (!linked.isEmpty()) {
                    candidates = linked;
                }
            }
            if (candidates.size() > 1) {
                candidates = candidates.stream().filter(p -> compatible(fragment, p)).toList();
            }
            if (candidates.size() == 1) {
                candidates.getFirst().mergeFrom(fragment);
                iterator.remove();
            }
        }
        restoreInverseLinks();
        for (Person person : byId.values()) {
            person.resolveRelations((group, ref) -> canonical(person, group, ref, names));
        }
        restoreInverseLinks();
        for (Person person : byId.values()) {
            person.resolveRelations((group, ref) -> {
                Person target = byId.get(ref.value());
                return target == null ? ref : ref.withGender(target.getGender());
            });
        }
    }

    private Relative canonical(Person owner, Set<Relative> group, Relative ref,
                               Map<String, List<Person>> names) {
        List<Person> matches = names.get(ref.value());
        if (matches == null || ref.isId()) {
            return ref;
        }
        if (matches.size() > 1) {
            matches = matches.stream().filter(p -> p != owner).toList();
            if (matches.size() > 1) {
                matches = matches.stream().filter(p -> group.contains(Relative.of(p.getId()))).toList();
            }
        }
        return matches.size() == 1 ? new Relative(matches.getFirst().getId(), ref.gender()) : ref;
    }

    private boolean references(Person fragment, Person candidate) {
        Relative id = Relative.of(candidate.getId());
        for (Relation relation : Relation.values()) {
            if (relation.get.apply(fragment).contains(id)) {
                return true;
            }
        }
        return false;
    }

    private boolean compatible(Person fragment, Person candidate) {
        return (fragment.getGender() == Gender.UNKNOWN || candidate.getGender() == Gender.UNKNOWN
                || fragment.getGender() == candidate.getGender())
                && countFits(fragment.getChildrenCountMarker(), candidate.getChildrenCountMarker(),
                        candidate.getChildren().size())
                && countFits(fragment.getSiblingsCountMarker(), candidate.getSiblingsCountMarker(),
                        candidate.getSiblings().size());
    }

    private boolean countFits(Integer expected, Integer marker, int known) {
        return expected == null || (expected >= known && (marker == null || expected.equals(marker)));
    }

    private boolean sharesRelation(Person fragment, Person candidate) {
        for (Relation relation : Relation.values()) {
            for (Relative ref : relation.get.apply(fragment)) {
                if (byId.containsKey(ref.value()) && relation.get.apply(candidate).contains(ref)) {
                    return true;
                }
            }
        }
        for (Relative spouse : fragment.getSpouses()) {
            Person partner = byId.get(spouse.value());
            if (partner != null && partner.getSpouses().contains(Relative.of(fragment.getFullName()))
                    && candidate.getChildren().stream().anyMatch(child ->
                            byId.containsKey(child.value()) && partner.getChildren().contains(child))) {
                return true;
            }
        }
        return false;
    }

    private enum Relation {
        PARENT(Person::getParents, Person::addChild),
        CHILD(Person::getChildren, Person::addParent),
        SIBLING(Person::getSiblings, Person::addSibling),
        SPOUSE(Person::getSpouses, Person::setSpouse);

        final Function<Person, Set<Relative>> get;
        final BiConsumer<Person, Relative> inverse;

        Relation(Function<Person, Set<Relative>> get, BiConsumer<Person, Relative> inverse) {
            this.get = get;
            this.inverse = inverse;
        }
    }

    private void restoreInverseLinks() {
        for (Person person : byId.values()) {
            Relative source = Relative.of(person.getId());
            for (Relation relation : Relation.values()) {
                for (Relative ref : relation.get.apply(person)) {
                    Person target = byId.get(ref.value());
                    if (target != null && target != person) {
                        target.setGender(ref.gender());
                        relation.inverse.accept(target, source);
                    }
                }
            }
        }
    }

    public ValidationResult validate() {
        List<String> issues = new ArrayList<>();
        for (Person fragment : withoutId) {
            issues.add("Ambiguous fragment: " + fragment.getFullName());
        }
        for (Person person : byId.values()) {
            String prefix = person.getId() + ": ";
            person.conflicts().forEach(issue -> issues.add(prefix + issue));
            if (person.getSpouses().size() > 1) {
                issues.add(prefix + "spouse conflict: " + person.getSpouses().stream()
                        .map(Relative::value).toList());
            }
            for (Relation relation : Relation.values()) {
                for (Relative ref : relation.get.apply(person)) {
                    if (!byId.containsKey(ref.value())) {
                        issues.add(prefix + "unresolved " + relation + " " + ref.value());
                    } else if (person.getId().equals(ref.value())) {
                        issues.add(prefix + "self reference " + relation);
                    }
                }
            }
            checkCount(person, person.getChildrenCountMarker(), person.getChildren().size(),
                    "children-number", issues);
            checkCount(person, person.getSiblingsCountMarker(), person.getSiblings().size(),
                    "siblings-number", issues);
        }
        return new ValidationResult(issues);
    }

    private static void checkCount(Person person,
                                   Integer expected,
                                   int actual,
                                   String marker,
                                   List<String> issues) {
        if (expected != null && actual != expected) {
            issues.add(person.getId() + ": " + marker + "=" + expected + ", collected=" + actual);
        }
    }
}
