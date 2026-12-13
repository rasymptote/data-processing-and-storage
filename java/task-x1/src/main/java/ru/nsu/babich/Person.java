package ru.nsu.babich;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.BiFunction;

public class Person {

    private String id;
    private String firstName;
    private String lastName;
    private Gender gender = Gender.UNKNOWN;

    private final LinkedHashSet<Relative> spouses = new LinkedHashSet<>();
    private final Set<String> conflicts = new LinkedHashSet<>();

    Set<String> conflicts() {
        return Collections.unmodifiableSet(conflicts);
    }

    private void checkConflict(String field, Object previous, Object next) {
        if (previous != null && next != null && !previous.equals(next)) {
            conflicts.add(field + " conflict: " + previous + " vs " + next);
        }
    }
    private final Set<Relative> parents = new LinkedHashSet<>();
    private final Set<Relative> children = new LinkedHashSet<>();
    private final Set<Relative> siblings = new LinkedHashSet<>();

    private Integer childrenCountMarker;
    private Integer siblingsCountMarker;

    public Person() {
    }

    public Person(String id) {
        this.id = normalize(id);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (this.id == null) {
            this.id = normalize(id);
        }
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        if (this.firstName == null) {
            this.firstName = normalize(firstName);
        }
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        if (this.lastName == null) {
            this.lastName = normalize(lastName);
        }
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return;
        }
        String[] parts = fullName.trim().split("\\s+", 2);
        if (parts.length == 2) {
            setFirstName(parts[0]);
            setLastName(parts[1]);
        }
    }

    public String getFullName() {
        return firstName != null && lastName != null ? firstName + " " + lastName : null;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        if (gender == null || gender == Gender.UNKNOWN) {
            return;
        }
        if (this.gender != Gender.UNKNOWN) {
            checkConflict("gender", this.gender, gender);
        } else {
            this.gender = gender;
        }
    }

    public Relative getSpouse() {
        return spouses.isEmpty() ? null : spouses.getFirst();
    }

    Set<Relative> getSpouses() {
        return Collections.unmodifiableSet(spouses);
    }

    public void setWife(String value) {
        if (value != null && !value.isBlank()) {
            setSpouse(Relative.of(value, Gender.FEMALE));
            setGender(Gender.MALE);
        }
    }

    public void setHusband(String value) {
        if (value != null && !value.isBlank()) {
            setSpouse(Relative.of(value, Gender.MALE));
            setGender(Gender.FEMALE);
        }
    }

    public void setSpouse(Relative spouse) {
        addRelative(spouses, spouse);
    }

    public Set<Relative> getParents() {
        return Collections.unmodifiableSet(parents);
    }

    public void addParent(Relative parent) {
        addRelative(parents, parent);
    }

    public Set<Relative> getChildren() {
        return Collections.unmodifiableSet(children);
    }

    public void addChild(Relative child) {
        addRelative(children, child);
    }

    public Set<Relative> getSiblings() {
        return Collections.unmodifiableSet(siblings);
    }

    public void addSibling(Relative sibling) {
        addRelative(siblings, sibling);
    }

    public Integer getChildrenCountMarker() {
        return childrenCountMarker;
    }

    public void setChildrenCountMarker(Integer childrenCountMarker) {
        checkConflict("children-number", this.childrenCountMarker, childrenCountMarker);
        if (this.childrenCountMarker == null && childrenCountMarker != null) {
            this.childrenCountMarker = childrenCountMarker;
        }
    }

    public Integer getSiblingsCountMarker() {
        return siblingsCountMarker;
    }

    public void setSiblingsCountMarker(Integer siblingsCountMarker) {
        checkConflict("siblings-number", this.siblingsCountMarker, siblingsCountMarker);
        if (this.siblingsCountMarker == null && siblingsCountMarker != null) {
            this.siblingsCountMarker = siblingsCountMarker;
        }
    }

    void resolveRelations(BiFunction<Set<Relative>, Relative, Relative> resolve) {
        resolveAll(spouses, resolve);
        resolveAll(parents, resolve);
        resolveAll(children, resolve);
        resolveAll(siblings, resolve);
    }

    public void mergeFrom(Person other) {
        setId(other.id);
        setFirstName(other.firstName);
        setLastName(other.lastName);
        setGender(other.gender);
        conflicts.addAll(other.conflicts);
        other.spouses.forEach(this::setSpouse);
        other.parents.forEach(this::addParent);
        other.children.forEach(this::addChild);
        other.siblings.forEach(this::addSibling);
        setChildrenCountMarker(other.childrenCountMarker);
        setSiblingsCountMarker(other.siblingsCountMarker);
    }

    private void resolveAll(Set<Relative> relatives, BiFunction<Set<Relative>, Relative, Relative> resolve) {
        if (relatives.isEmpty()) {
            return;
        }
        Set<Relative> original = new LinkedHashSet<>(relatives);
        relatives.clear();
        for (Relative relative : original) {
            addRelative(relatives, resolve.apply(original, relative));
        }
    }

    private void addRelative(Set<Relative> target, Relative relative) {
        if (relative == null) {
            return;
        }
        Relative existing = null;
        for (Relative candidate : target) {
            if (candidate.equals(relative)) {
                existing = candidate;
                break;
            }
        }
        if (existing == null) {
            target.add(relative);
            return;
        }
        if (existing.gender() != Gender.UNKNOWN && relative.gender() != Gender.UNKNOWN) {
            checkConflict("gender of " + relative.value(), existing.gender(), relative.gender());
        }
        if (existing.gender() == Gender.UNKNOWN && relative.gender() != Gender.UNKNOWN) {
            target.remove(existing);
            target.add(relative);
        }
    }

    private static String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
