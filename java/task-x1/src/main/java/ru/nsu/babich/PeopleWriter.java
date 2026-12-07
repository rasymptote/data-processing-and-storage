package ru.nsu.babich;

import java.util.Collection;
import java.util.Set;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

public class PeopleWriter implements AutoCloseable {

    private final XMLStreamWriter writer;
    private final PeopleDatabase database;

    public PeopleWriter(XMLStreamWriter writer, PeopleDatabase database) {
        this.writer = writer;
        this.database = database;
    }

    public void writeAll() throws XMLStreamException {
        Collection<Person> people = database.getPeople();

        writer.writeStartDocument("UTF-8", "1.0");
        writer.writeCharacters("\n");
        writer.writeStartElement("people");
        writer.writeAttribute("count", String.valueOf(people.size()));
        writer.writeCharacters("\n");

        for (Person person : people) {
            writePerson(person);
        }

        writer.writeEndElement();
        writer.writeCharacters("\n");
        writer.writeEndDocument();
    }

    @Override
    public void close() throws XMLStreamException {
        writer.close();
    }

    private void writePerson(Person person) throws XMLStreamException {
        writer.writeCharacters("  ");
        writer.writeStartElement("person");
        writer.writeAttribute("id", person.getId());
        writer.writeCharacters("\n");

        writeSimple("first-name", person.getFirstName());
        writeSimple("last-name", person.getLastName());
        if (person.getGender() != Gender.UNKNOWN) {
            writeSimple("gender", person.getGender().name().toLowerCase());
        }

        writeSpouse(person.getSpouse());
        writeGroup("parents", person.getParents(), "father", "mother", "parent");
        writeGroup("children", person.getChildren(), "son", "daughter", "child");
        writeGroup("siblings", person.getSiblings(), "brother", "sister", "sibling");

        writer.writeCharacters("  ");
        writer.writeEndElement();
        writer.writeCharacters("\n");
    }

    private void writeSpouse(Relative spouse) throws XMLStreamException {
        if (spouse == null) {
            return;
        }
        writeRelative(tagFor(spouse.gender(), "husband", "wife", "spouse"), spouse, "    ");
    }

    private void writeGroup(String wrapper,
                            Set<Relative> relatives,
                            String maleTag,
                            String femaleTag,
                            String unknownTag) throws XMLStreamException {
        if (relatives.isEmpty()) {
            return;
        }
        writer.writeCharacters("    ");
        writer.writeStartElement(wrapper);
        writer.writeCharacters("\n");
        for (Relative relative : relatives) {
            writeRelative(tagFor(relative.gender(), maleTag, femaleTag, unknownTag), relative, "      ");
        }
        writer.writeCharacters("    ");
        writer.writeEndElement();
        writer.writeCharacters("\n");
    }

    private static String tagFor(Gender gender, String maleTag, String femaleTag, String unknownTag) {
        return switch (gender) {
            case MALE -> maleTag;
            case FEMALE -> femaleTag;
            case UNKNOWN -> unknownTag;
        };
    }

    private void writeRelative(String tag, Relative relative, String indent) throws XMLStreamException {
        writer.writeCharacters(indent);
        if (relative.isId()) {
            writer.writeEmptyElement(tag);
            writer.writeAttribute("id", relative.value());
        } else {
            writer.writeStartElement(tag);
            writer.writeCharacters(relative.value());
            writer.writeEndElement();
        }
        writer.writeCharacters("\n");
    }

    private void writeSimple(String name, String value) throws XMLStreamException {
        if (value == null) {
            return;
        }
        writer.writeCharacters("    ");
        writer.writeStartElement(name);
        writer.writeCharacters(value);
        writer.writeEndElement();
        writer.writeCharacters("\n");
    }
}
