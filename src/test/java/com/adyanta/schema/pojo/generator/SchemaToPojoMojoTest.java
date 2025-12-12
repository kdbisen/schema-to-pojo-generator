package com.adyanta.schema.pojo.generator;

import com.adyanta.schema.pojo.generator.model.SchemaConfig;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SchemaToPojoMojoTest {

    private SchemaToPojoMojo mojo;
    
    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        mojo = new SchemaToPojoMojo();
        mojo.basedir = tempDir.toFile();
        mojo.outputDirectory = tempDir.resolve("generated").toFile();
        mojo.skip = false;
    }

    @Test
    void testExecuteWithSkipTrue() throws Exception {
        mojo.skip = true;
        mojo.schemas = new ArrayList<>();

        // Execute - should not throw exception
        assertDoesNotThrow(() -> mojo.execute());
    }

    @Test
    void testExecuteWithEmptySchemas() throws Exception {
        mojo.schemas = new ArrayList<>();

        // Execute - should not throw exception, just warn
        assertDoesNotThrow(() -> mojo.execute());
    }

    @Test
    void testExecuteWithInvalidSchemaFile() {
        List<SchemaConfig> schemas = new ArrayList<>();
        SchemaConfig config = new SchemaConfig();
        config.setSchemaFile("nonexistent.xsd");
        config.setType("xsd");
        config.setPackageName("com.test");
        schemas.add(config);
        mojo.schemas = schemas;

        // Execute & Verify
        assertThrows(MojoExecutionException.class, () -> {
            mojo.execute();
        });
    }

    @Test
    void testExecuteWithUnsupportedSchemaType() throws IOException {
        File schemaFile = createSampleXsdFile();
        
        List<SchemaConfig> schemas = new ArrayList<>();
        SchemaConfig config = new SchemaConfig();
        config.setSchemaFile(schemaFile.getName());
        config.setType("unsupported");
        config.setPackageName("com.test");
        schemas.add(config);
        mojo.schemas = schemas;

        // Execute & Verify
        assertThrows(MojoExecutionException.class, () -> {
            mojo.execute();
        });
    }

    @Test
    void testExecuteWithValidXsdSchema() throws Exception {
        File schemaFile = createSampleXsdFile();
        
        List<SchemaConfig> schemas = new ArrayList<>();
        SchemaConfig config = new SchemaConfig();
        config.setSchemaFile(schemaFile.getName());
        config.setType("xsd");
        config.setPackageName("com.test");
        config.setGenerateXPathMapping(false);
        schemas.add(config);
        mojo.schemas = schemas;

        // Execute
        assertDoesNotThrow(() -> mojo.execute());
        
        // Verify output directory was created
        assertTrue(mojo.outputDirectory.exists());
    }

    @Test
    void testExecuteWithValidJsonSchema() throws Exception {
        File schemaFile = createSampleJsonFile();
        
        List<SchemaConfig> schemas = new ArrayList<>();
        SchemaConfig config = new SchemaConfig();
        config.setSchemaFile(schemaFile.getName());
        config.setType("json");
        config.setPackageName("com.test");
        schemas.add(config);
        mojo.schemas = schemas;

        // Execute
        assertDoesNotThrow(() -> mojo.execute());
        
        // Verify output directory was created
        assertTrue(mojo.outputDirectory.exists());
    }

    private File createSampleXsdFile() throws IOException {
        File xsdFile = tempDir.resolve("sample.xsd").toFile();
        try (FileWriter writer = new FileWriter(xsdFile)) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">\n");
            writer.write("    <xs:element name=\"test\" type=\"xs:string\"/>\n");
            writer.write("</xs:schema>\n");
        }
        return xsdFile;
    }

    private File createSampleJsonFile() throws IOException {
        File jsonFile = tempDir.resolve("sample.json").toFile();
        try (FileWriter writer = new FileWriter(jsonFile)) {
            writer.write("{\n");
            writer.write("  \"$schema\": \"http://json-schema.org/draft-07/schema#\",\n");
            writer.write("  \"type\": \"object\",\n");
            writer.write("  \"properties\": {\n");
            writer.write("    \"test\": {\n");
            writer.write("      \"type\": \"string\"\n");
            writer.write("    }\n");
            writer.write("  }\n");
            writer.write("}\n");
        }
        return jsonFile;
    }
}
