package com.adyanta.schema.pojo.generator.converter;

import com.adyanta.schema.pojo.generator.model.SchemaConfig;
import org.apache.maven.plugin.logging.Log;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class XsdConverterTest {

    @Mock
    private Log log;

    private XsdConverter converter;
    
    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        converter = new XsdConverter();
    }

    @Test
    void testConvertWithValidXsd() throws Exception {
        // Create a simple XSD file
        File xsdFile = createSampleXsdFile();
        File outputDir = tempDir.resolve("output").toFile();
        outputDir.mkdirs();

        SchemaConfig config = createBasicXsdConfig();

        // Execute
        converter.convert(xsdFile, outputDir, config, log);

        // Verify
        verify(log, atLeastOnce()).info(anyString());
        assertTrue(outputDir.exists(), "Output directory should exist");
    }

    @Test
    void testConvertWithXPathMappingEnabled() throws Exception {
        File xsdFile = createSampleXsdFile();
        File outputDir = tempDir.resolve("output").toFile();
        outputDir.mkdirs();

        SchemaConfig config = createBasicXsdConfig();
        config.setGenerateXPathMapping(true);
        config.setXPathMappingFormat("json");

        // Execute
        converter.convert(xsdFile, outputDir, config, log);

        // Verify
        verify(log, atLeastOnce()).info(contains("XPath mapping"));
        assertTrue(outputDir.exists());
    }

    @Test
    void testConvertWithInvalidXsdFile() {
        File invalidFile = new File(tempDir.toFile(), "nonexistent.xsd");
        File outputDir = tempDir.resolve("output").toFile();
        outputDir.mkdirs();

        SchemaConfig config = createBasicXsdConfig();

        // Execute & Verify
        assertThrows(Exception.class, () -> {
            converter.convert(invalidFile, outputDir, config, log);
        });
    }

    @Test
    void testConvertWithPackageName() throws Exception {
        File xsdFile = createSampleXsdFile();
        File outputDir = tempDir.resolve("output").toFile();
        outputDir.mkdirs();

        SchemaConfig config = createBasicXsdConfig();
        config.setPackageName("com.test.example");

        // Execute
        converter.convert(xsdFile, outputDir, config, log);

        // Verify
        verify(log).info(contains("com.test.example"));
        assertTrue(outputDir.exists());
    }

    private File createSampleXsdFile() throws IOException {
        File xsdFile = tempDir.resolve("sample.xsd").toFile();
        try (FileWriter writer = new FileWriter(xsdFile)) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\"\n");
            writer.write("           targetNamespace=\"http://www.example.com/test\"\n");
            writer.write("           xmlns:tns=\"http://www.example.com/test\"\n");
            writer.write("           elementFormDefault=\"qualified\">\n");
            writer.write("    <xs:element name=\"testElement\">\n");
            writer.write("        <xs:complexType>\n");
            writer.write("            <xs:sequence>\n");
            writer.write("                <xs:element name=\"name\" type=\"xs:string\"/>\n");
            writer.write("                <xs:element name=\"value\" type=\"xs:int\"/>\n");
            writer.write("            </xs:sequence>\n");
            writer.write("        </xs:complexType>\n");
            writer.write("    </xs:element>\n");
            writer.write("</xs:schema>\n");
        }
        return xsdFile;
    }

    private SchemaConfig createBasicXsdConfig() {
        SchemaConfig config = new SchemaConfig();
        config.setType("xsd");
        config.setPackageName("com.example.test");
        config.setGenerateXPathMapping(false);
        return config;
    }
}
