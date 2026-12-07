package ru.nsu.babich;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
        mergeByUniqueName();
        assignSyntheticIds();
        resolveRelations();
    }

    public ValidationResult validate() {
        List<String> issues = new ArrayList<>();
        for (Person person : byId.values()) {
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

    private void mergeByUniqueName() {
        Map<String, List<Person>> byName = new LinkedHashMap<>();
        for (Person person : byId.values()) {
            String name = person.getFullName();
            if (name != null) {
                byName.computeIfAbsent(name, key -> new ArrayList<>()).add(person);
            }
        }

        List<Person> remaining = new ArrayList<>();
        for (Person person : withoutId) {
            String name = person.getFullName();
            List<Person> matches = name == null ? null : byName.get(name);
            if (matches != null && matches.size() == 1) {
                matches.getFirst().mergeFrom(person);
            } else {
                remaining.add(person);
            }
        }
        withoutId.clear();
        withoutId.addAll(remaining);
    }

    private void assignSyntheticIds() {
        int sequence = 0;
        for (Person person : withoutId) {
            String synId = "SYN_" + sequence++;
            person.setId(synId);
            byId.put(synId, person);
        }
        withoutId.clear();
    }

    private void resolveRelations() {
        for (Person person : byId.values()) {
            person.resolveRelations(relativeId -> {
                Person relative = byId.get(relativeId);
                return relative == null ? Gender.UNKNOWN : relative.getGender();
            });
        }
    }
}
