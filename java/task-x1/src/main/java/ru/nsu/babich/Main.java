package ru.nsu.babich;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamWriter;

public class Main {

    private static final String USAGE = "Usage: Main <input.xml> <output.xml>";

    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            System.err.println(USAGE);
            System.exit(1);
        }

        Path input = Path.of(args[0]);
        Path output = Path.of(args[1]);

        PeopleDatabase database = new PeopleDatabase();
        read(input, database);
        database.normalize();
        System.err.println(database.validate());
        write(output, database);

        System.out.printf("Written %d people -> %s%n", database.size(), output.toAbsolutePath());
    }

    private static void read(Path input, PeopleDatabase database) throws Exception {
        XMLInputFactory inputFactory = XMLInputFactory.newInstance();
        inputFactory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        inputFactory.setProperty(XMLInputFactory.SUPPORT_DTD, false);

        try (InputStream in = Files.newInputStream(input)) {
            XMLStreamReader reader = inputFactory.createXMLStreamReader(in);
            try (PeopleReader peopleReader = new PeopleReader(reader, database)) {
                peopleReader.readAll();
            }
        }
    }

    private static void write(Path output, PeopleDatabase database) throws Exception {
        XMLOutputFactory outputFactory = XMLOutputFactory.newInstance();

        try (OutputStream out = Files.newOutputStream(output)) {
            XMLStreamWriter writer = outputFactory.createXMLStreamWriter(out, "UTF-8");
            try (PeopleWriter peopleWriter = new PeopleWriter(writer, database)) {
                peopleWriter.writeAll();
            }
        }
    }
}
