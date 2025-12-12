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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class JsonSchemaConverterTest {

    @Mock
    private Log log;

    private JsonSchemaConverter converter;
    
    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        converter = new JsonSchemaConverter();
    }

    @Test
    void testConvertWithValidJsonSchema() throws Exception {
        File jsonFile = createSampleJsonSchemaFile();
        File outputDir = tempDir.resolve("output").toFile();
        outputDir.mkdirs();

        SchemaConfig config = createBasicJsonConfig();

        // Execute
        converter.convert(jsonFile, outputDir, config, log);

        // Verify
        verify(log, atLeastOnce()).info(anyString());
        assertTrue(outputDir.exists(), "Output directory should exist");
    }

    @Test
    void testConvertWithJsonOptions() throws Exception {
        File jsonFile = createSampleJsonSchemaFile();
        File outputDir = tempDir.resolve("output").toFile();
        outputDir.mkdirs();

        SchemaConfig config = createBasicJsonConfig();
        SchemaConfig.JsonOptions jsonOptions = new SchemaConfig.JsonOptions();
        jsonOptions.setUseJava8Dates(true);
        jsonOptions.setIncludeHashCodeAndEquals(true);
        jsonOptions.setIncludeToString(true);
        config.setJsonOptions(jsonOptions);

        // Execute
        converter.convert(jsonFile, outputDir, config, log);

        // Verify
        verify(log, atLeastOnce()).info(anyString());
        assertTrue(outputDir.exists());
    }

    @Test
    void testConvertWithInvalidJsonFile() {
        File invalidFile = new File(tempDir.toFile(), "nonexistent.json");
        File outputDir = tempDir.resolve("output").toFile();
        outputDir.mkdirs();

        SchemaConfig config = createBasicJsonConfig();

        // Execute & Verify
        assertThrows(Exception.class, () -> {
            converter.convert(invalidFile, outputDir, config, log);
        });
    }

    @Test
    void testConvertWithPackageName() throws Exception {
        File jsonFile = createSampleJsonSchemaFile();
        File outputDir = tempDir.resolve("output").toFile();
        outputDir.mkdirs();

        SchemaConfig config = createBasicJsonConfig();
        config.setPackageName("com.test.dto");

        // Execute
        converter.convert(jsonFile, outputDir, config, log);

        // Verify
        verify(log).info(contains("com.test.dto"));
        assertTrue(outputDir.exists());
    }

    private File createSampleJsonSchemaFile() throws IOException {
        File jsonFile = tempDir.resolve("sample.json").toFile();
        try (FileWriter writer = new FileWriter(jsonFile)) {
            writer.write("{\n");
            writer.write("  \"$schema\": \"http://json-schema.org/draft-07/schema#\",\n");
            writer.write("  \"type\": \"object\",\n");
            writer.write("  \"properties\": {\n");
            writer.write("    \"id\": {\n");
            writer.write("      \"type\": \"integer\"\n");
            writer.write("    },\n");
            writer.write("    \"name\": {\n");
            writer.write("      \"type\": \"string\"\n");
            writer.write("    },\n");
            writer.write("    \"email\": {\n");
            writer.write("      \"type\": \"string\",\n");
            writer.write("      \"format\": \"email\"\n");
            writer.write("    }\n");
            writer.write("  },\n");
            writer.write("  \"required\": [\"id\", \"name\", \"email\"]\n");
            writer.write("}\n");
        }
        return jsonFile;
    }

    private SchemaConfig createBasicJsonConfig() {
        SchemaConfig config = new SchemaConfig();
        config.setType("json");
        config.setPackageName("com.example.dto");
        return config;
    }
}
