package com.adyanta.schema.pojo.generator.xpath;

import org.apache.maven.plugin.logging.Log;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class XPathMappingWriterTest {

    @Mock
    private Log log;

    private XPathMappingWriter writer;
    
    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        writer = new XPathMappingWriter();
    }

    @Test
    void testWriteJsonMapping() throws Exception {
        XPathMapping mapping = createSampleMapping();
        File outputFile = tempDir.resolve("mapping.json").toFile();

        // Execute
        writer.writeMapping(mapping, outputFile, "json", log);

        // Verify
        assertTrue(outputFile.exists());
        assertTrue(outputFile.length() > 0);
        String content = Files.readString(outputFile.toPath());
        assertTrue(content.contains("schemaFile"));
        assertTrue(content.contains("fields"));
        verify(log, atLeastOnce()).info(anyString());
    }

    @Test
    void testWriteYamlMapping() throws Exception {
        XPathMapping mapping = createSampleMapping();
        File outputFile = tempDir.resolve("mapping.yaml").toFile();

        // Execute
        writer.writeMapping(mapping, outputFile, "yaml", log);

        // Verify
        assertTrue(outputFile.exists());
        assertTrue(outputFile.length() > 0);
        String content = Files.readString(outputFile.toPath());
        assertTrue(content.contains("schemaFile") || content.contains("schema_file"));
        verify(log, atLeastOnce()).info(anyString());
    }

    @Test
    void testWriteXmlMapping() throws Exception {
        XPathMapping mapping = createSampleMapping();
        File outputFile = tempDir.resolve("mapping.xml").toFile();

        // Execute
        writer.writeMapping(mapping, outputFile, "xml", log);

        // Verify
        assertTrue(outputFile.exists());
        assertTrue(outputFile.length() > 0);
        String content = Files.readString(outputFile.toPath());
        assertTrue(content.contains("<?xml"));
        assertTrue(content.contains("xpathMapping"));
        verify(log, atLeastOnce()).info(anyString());
    }

    @Test
    void testWriteMappingWithInvalidFormat() throws Exception {
        XPathMapping mapping = createSampleMapping();
        File outputFile = tempDir.resolve("mapping.unknown").toFile();

        // Execute - should default to JSON
        writer.writeMapping(mapping, outputFile, "unknown", log);

        // Verify
        assertTrue(outputFile.exists());
        verify(log, atLeastOnce()).warn(anyString());
    }

    @Test
    void testWriteMappingCreatesParentDirectory() throws Exception {
        XPathMapping mapping = createSampleMapping();
        File outputFile = tempDir.resolve("subdir/mapping.json").toFile();

        // Execute
        writer.writeMapping(mapping, outputFile, "json", log);

        // Verify
        assertTrue(outputFile.exists());
        assertTrue(outputFile.getParentFile().exists());
    }

    private XPathMapping createSampleMapping() {
        XPathMapping mapping = new XPathMapping();
        mapping.setSchemaFile("test.xsd");
        mapping.setTimestamp(new Date());
        mapping.setTargetNamespace("http://www.example.com/test");

        Map<String, String> namespaces = new LinkedHashMap<>();
        namespaces.put("", "http://www.example.com/test");
        namespaces.put("xs", "http://www.w3.org/2001/XMLSchema");
        mapping.setNamespaces(namespaces);

        List<XPathField> fields = new ArrayList<>();
        
        XPathField field1 = new XPathField();
        field1.setXpath("/root");
        field1.setName("root");
        field1.setType("Root");
        field1.setRequired(true);
        field1.setComplex(true);
        field1.setMinOccurs("1");
        field1.setMaxOccurs("1");
        fields.add(field1);

        XPathField field2 = new XPathField();
        field2.setXpath("/root/value");
        field2.setName("value");
        field2.setType("string");
        field2.setRequired(true);
        field2.setComplex(false);
        field2.setMinOccurs("1");
        field2.setMaxOccurs("1");
        fields.add(field2);

        mapping.setFields(fields);
        return mapping;
    }
}
