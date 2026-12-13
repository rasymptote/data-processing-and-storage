package ru.nsu.babich;

import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

public class PeopleReader implements AutoCloseable {

    private final XMLStreamReader reader;
    private final PeopleDatabase database;

    public PeopleReader(XMLStreamReader reader, PeopleDatabase database) {
        this.reader = reader;
        this.database = database;
    }

    public void readAll() throws XMLStreamException {
        while (reader.hasNext()) {
            if (reader.next() == XMLStreamConstants.START_ELEMENT
                    && "person".equals(reader.getLocalName())) {
                readPerson();
            }
        }
    }

    @Override
    public void close() throws XMLStreamException {
        reader.close();
    }

    private void readPerson() throws XMLStreamException {
        Person person = new Person();
        person.setId(reader.getAttributeValue(null, "id"));
        person.setFullName(reader.getAttributeValue(null, "name"));

        forEachChild("person", tag -> {
            switch (tag) {
                case "id" -> person.setId(readTagWithValue());
                case "firstname" -> person.setFirstName(readTagWithValue());
                case "surname", "family-name" -> person.setLastName(readTagWithValue());
                case "fullname" -> readFullName(person);
                case "gender" -> person.setGender(Gender.from(readTagWithValue()));
                case "wife" -> person.setWife(readTagWithValue());
                case "husband" -> person.setHusband(readTagWithValue());
                case "spouce", "spouse" -> person.setSpouse(Relative.of(readTagWithValue()));
                case "parent" -> person.addParent(Relative.of(readTagWithValue()));
                case "father" -> person.addParent(Relative.of(readTagWithValue(), Gender.MALE));
                case "mother" -> person.addParent(Relative.of(readTagWithValue(), Gender.FEMALE));
                case "children" -> readChildren(person);
                case "siblings" -> readSiblings(person);
                case "children-number" -> person.setChildrenCountMarker(readInt());
                case "siblings-number" -> person.setSiblingsCountMarker(readInt());
                default -> skipElement();
            }
        });

        database.addInfo(person);
    }

    private void readFullName(Person person) throws XMLStreamException {
        forEachChild("fullname", tag -> {
            switch (tag) {
                case "first" -> person.setFirstName(readTagWithValue());
                case "family" -> person.setLastName(readTagWithValue());
                default -> skipElement();
            }
        });
    }

    private void readChildren(Person person) throws XMLStreamException {
        forEachChild("children", tag -> {
            switch (tag) {
                case "son" -> person.addChild(Relative.of(readTagWithValue(), Gender.MALE));
                case "daughter" -> person.addChild(Relative.of(readTagWithValue(), Gender.FEMALE));
                case "child" -> person.addChild(Relative.of(readTagWithValue()));
                default -> skipElement();
            }
        });
    }

    private void readSiblings(Person person) throws XMLStreamException {
        String value = attribute("val", "value");
        if (value != null) {
            for (String siblingId : value.trim().split("\\s+")) {
                person.addSibling(Relative.of(siblingId));
            }
        }

        forEachChild("siblings", tag -> {
            switch (tag) {
                case "brother" -> person.addSibling(Relative.of(readTagWithValue(), Gender.MALE));
                case "sister" -> person.addSibling(Relative.of(readTagWithValue(), Gender.FEMALE));
                default -> skipElement();
            }
        });
    }

    private void forEachChild(String endTag, TagHandler handler) throws XMLStreamException {
        while (reader.hasNext()) {
            int event = reader.next();
            if (event == XMLStreamConstants.END_ELEMENT && endTag.equals(reader.getLocalName())) {
                return;
            }
            if (event == XMLStreamConstants.START_ELEMENT) {
                handler.onTag(reader.getLocalName());
            }
        }
    }

    private Integer readInt() throws XMLStreamException {
        String value = readTagWithValue();
        return value == null ? null : Integer.parseInt(value);
    }

    private String attribute(String... names) {
        for (String name : names) {
            String value = reader.getAttributeValue(null, name);
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }

    private String readTagWithValue() throws XMLStreamException {
        String value = attribute("value", "val", "id");
        String elementText = reader.getElementText();
        if (value == null) {
            value = elementText;
        }
        if (value != null) {
            value = value.strip();
        }
        if (value == null || value.isEmpty() || "UNKNOWN".equals(value) || "NONE".equals(value)) {
            return null;
        }
        return value;
    }

    private void skipElement() throws XMLStreamException {
        int depth = 1;
        while (depth > 0 && reader.hasNext()) {
            int event = reader.next();
            if (event == XMLStreamConstants.START_ELEMENT) {
                depth++;
            } else if (event == XMLStreamConstants.END_ELEMENT) {
                depth--;
            }
        }
    }

    @FunctionalInterface
    private interface TagHandler {
        void onTag(String localName) throws XMLStreamException;
    }
}
