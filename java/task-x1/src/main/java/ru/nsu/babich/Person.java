package ru.nsu.babich;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Function;

public class Person {

    private String id;
    private String firstName;
    private String lastName;
    private Gender gender = Gender.UNKNOWN;

    private Relative spouse;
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
        if (this.gender == Gender.UNKNOWN && gender != null && gender != Gender.UNKNOWN) {
            this.gender = gender;
        }
    }

    public Relative getSpouse() {
        return spouse;
    }

    public void setWife(String spouseId) {
        if (acceptSpouse(Relative.of(spouseId, Gender.FEMALE))) {
            setGender(Gender.MALE);
        }
    }

    public void setHusband(String spouseId) {
        if (acceptSpouse(Relative.of(spouseId, Gender.MALE))) {
            setGender(Gender.FEMALE);
        }
    }

    public void setSpouse(Relative spouse) {
        acceptSpouse(spouse);
    }

    private boolean acceptSpouse(Relative spouse) {
        if (spouse == null) {
            return false;
        }
        if (this.spouse == null) {
            this.spouse = spouse;
            return true;
        }
        if (!this.spouse.equals(spouse)) {
            return false;
        }
        if (this.spouse.gender() == Gender.UNKNOWN) {
            this.spouse = this.spouse.withGender(spouse.gender());
        }
        return true;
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
        if (this.childrenCountMarker == null && childrenCountMarker != null) {
            this.childrenCountMarker = childrenCountMarker;
        }
    }

    public Integer getSiblingsCountMarker() {
        return siblingsCountMarker;
    }

    public void setSiblingsCountMarker(Integer siblingsCountMarker) {
        if (this.siblingsCountMarker == null && siblingsCountMarker != null) {
            this.siblingsCountMarker = siblingsCountMarker;
        }
    }

    public void resolveRelations(Function<String, Gender> genderOf) {
        spouse = enrich(spouse, genderOf);
        enrichAll(parents, genderOf);
        enrichAll(children, genderOf);
        enrichAll(siblings, genderOf);
    }

    public void mergeFrom(Person other) {
        setId(other.id);
        setFirstName(other.firstName);
        setLastName(other.lastName);
        setGender(other.gender);
        setSpouse(other.spouse);
        other.parents.forEach(this::addParent);
        other.children.forEach(this::addChild);
        other.siblings.forEach(this::addSibling);
        setChildrenCountMarker(other.childrenCountMarker);
        setSiblingsCountMarker(other.siblingsCountMarker);
    }

    private static void enrichAll(Set<Relative> relatives, Function<String, Gender> genderOf) {
        Set<Relative> enriched = new LinkedHashSet<>();
        for (Relative relative : relatives) {
            enriched.add(enrich(relative, genderOf));
        }
        relatives.clear();
        relatives.addAll(enriched);
    }

    private static Relative enrich(Relative relative, Function<String, Gender> genderOf) {
        if (relative == null || !relative.isId()) {
            return relative;
        }
        return relative.withGender(genderOf.apply(relative.value()));
    }

    private static void addRelative(Set<Relative> target, Relative relative) {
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
