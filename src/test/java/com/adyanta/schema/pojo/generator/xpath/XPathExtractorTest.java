package com.adyanta.schema.pojo.generator.xpath;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class XPathExtractorTest {

    private XPathExtractor extractor;
    
    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        extractor = new XPathExtractor();
    }

    @Test
    void testExtractXPathMappingWithNamespaces() throws Exception {
        File xsdFile = createComplexXsdFile();

        // Execute
        XPathMapping mapping = extractor.extractXPathMapping(xsdFile, true);

        // Verify
        assertNotNull(mapping);
        assertNotNull(mapping.getSchemaFile());
        assertNotNull(mapping.getTimestamp());
        assertNotNull(mapping.getFields());
        assertFalse(mapping.getFields().isEmpty());
        assertNotNull(mapping.getNamespaces());
    }

    @Test
    void testExtractXPathMappingWithoutNamespaces() throws Exception {
        File xsdFile = createComplexXsdFile();

        // Execute
        XPathMapping mapping = extractor.extractXPathMapping(xsdFile, false);

        // Verify
        assertNotNull(mapping);
        assertNotNull(mapping.getFields());
        // Namespaces might still be extracted but not included in output
    }

    @Test
    void testExtractXPathMappingWithComplexTypes() throws Exception {
        File xsdFile = createComplexXsdFile();

        // Execute
        XPathMapping mapping = extractor.extractXPathMapping(xsdFile, true);

        // Verify
        assertNotNull(mapping);
        assertTrue(mapping.getFields().size() > 0);
        
        // Check for complex type
        boolean hasComplexType = mapping.getFields().stream()
            .anyMatch(XPathField::isComplex);
        assertTrue(hasComplexType, "Should have at least one complex type");
    }

    @Test
    void testExtractXPathMappingWithAttributes() throws Exception {
        File xsdFile = createXsdWithAttributes();

        // Execute
        XPathMapping mapping = extractor.extractXPathMapping(xsdFile, true);

        // Verify
        assertNotNull(mapping);
        boolean hasAttribute = mapping.getFields().stream()
            .anyMatch(XPathField::isAttribute);
        assertTrue(hasAttribute, "Should have at least one attribute");
    }

    @Test
    void testExtractXPathMappingInvalidFile() {
        File invalidFile = new File(tempDir.toFile(), "nonexistent.xsd");

        // Execute & Verify
        assertThrows(Exception.class, () -> {
            extractor.extractXPathMapping(invalidFile, true);
        });
    }

    private File createComplexXsdFile() throws IOException {
        File xsdFile = tempDir.resolve("complex.xsd").toFile();
        try (FileWriter writer = new FileWriter(xsdFile)) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\"\n");
            writer.write("           targetNamespace=\"http://www.example.com/test\"\n");
            writer.write("           xmlns:tns=\"http://www.example.com/test\"\n");
            writer.write("           elementFormDefault=\"qualified\">\n");
            writer.write("    <xs:element name=\"root\">\n");
            writer.write("        <xs:complexType>\n");
            writer.write("            <xs:sequence>\n");
            writer.write("                <xs:element name=\"child1\" type=\"xs:string\"/>\n");
            writer.write("                <xs:element name=\"child2\" type=\"xs:int\"/>\n");
            writer.write("                <xs:element name=\"nested\">\n");
            writer.write("                    <xs:complexType>\n");
            writer.write("                        <xs:sequence>\n");
            writer.write("                            <xs:element name=\"nestedValue\" type=\"xs:string\"/>\n");
            writer.write("                        </xs:sequence>\n");
            writer.write("                    </xs:complexType>\n");
            writer.write("                </xs:element>\n");
            writer.write("            </xs:sequence>\n");
            writer.write("        </xs:complexType>\n");
            writer.write("    </xs:element>\n");
            writer.write("</xs:schema>\n");
        }
        return xsdFile;
    }

    private File createXsdWithAttributes() throws IOException {
        File xsdFile = tempDir.resolve("withAttributes.xsd").toFile();
        try (FileWriter writer = new FileWriter(xsdFile)) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">\n");
            writer.write("    <xs:element name=\"element\">\n");
            writer.write("        <xs:complexType>\n");
            writer.write("            <xs:sequence>\n");
            writer.write("                <xs:element name=\"value\" type=\"xs:string\"/>\n");
            writer.write("            </xs:sequence>\n");
            writer.write("            <xs:attribute name=\"id\" type=\"xs:string\" use=\"optional\"/>\n");
            writer.write("        </xs:complexType>\n");
            writer.write("    </xs:element>\n");
            writer.write("</xs:schema>\n");
        }
        return xsdFile;
    }
}
