package com.adyanta.schema.pojo.generator.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SchemaConfigTest {

    @Test
    void testSchemaConfigGettersAndSetters() {
        SchemaConfig config = new SchemaConfig();

        // Test basic properties
        config.setSchemaFile("test.xsd");
        config.setType("xsd");
        config.setPackageName("com.test");
        config.setOutputPath("output");
        config.setGenerateXPathMapping(true);
        config.setXPathMappingFormat("json");
        config.setXPathMappingFile("mapping.json");
        config.setIncludeNamespaces(true);
        config.setClassNamePrefix("Xsd");
        config.setClassNameSuffix("Type");
        config.setGenerateMetadata(true);

        assertEquals("test.xsd", config.getSchemaFile());
        assertEquals("xsd", config.getType());
        assertEquals("com.test", config.getPackageName());
        assertEquals("output", config.getOutputPath());
        assertTrue(config.isGenerateXPathMapping());
        assertEquals("json", config.getXPathMappingFormat());
        assertEquals("mapping.json", config.getXPathMappingFile());
        assertTrue(config.isIncludeNamespaces());
        assertEquals("Xsd", config.getClassNamePrefix());
        assertEquals("Type", config.getClassNameSuffix());
        assertTrue(config.isGenerateMetadata());
    }

    @Test
    void testXsdOptions() {
        SchemaConfig config = new SchemaConfig();
        SchemaConfig.XsdOptions xsdOptions = new SchemaConfig.XsdOptions();

        xsdOptions.setGenerateAnnotations(true);
        xsdOptions.setGenerateToString(true);
        xsdOptions.setGenerateEqualsAndHashCode(true);
        xsdOptions.setEncoding("UTF-8");
        xsdOptions.setNoValidation(false);

        config.setXsdOptions(xsdOptions);

        assertNotNull(config.getXsdOptions());
        assertTrue(config.getXsdOptions().isGenerateAnnotations());
        assertTrue(config.getXsdOptions().isGenerateToString());
        assertTrue(config.getXsdOptions().isGenerateEqualsAndHashCode());
        assertEquals("UTF-8", config.getXsdOptions().getEncoding());
        assertFalse(config.getXsdOptions().isNoValidation());
    }

    @Test
    void testJsonOptions() {
        SchemaConfig config = new SchemaConfig();
        SchemaConfig.JsonOptions jsonOptions = new SchemaConfig.JsonOptions();

        jsonOptions.setUsePrimitives(true);
        jsonOptions.setUseLongIntegers(true);
        jsonOptions.setUseDoubleNumbers(true);
        jsonOptions.setIncludeHashCodeAndEquals(true);
        jsonOptions.setIncludeToString(true);
        jsonOptions.setUseBigDecimals(true);
        jsonOptions.setUseJodaDates(false);
        jsonOptions.setUseJava8Dates(true);
        jsonOptions.setUseOptionalForGetters(true);
        jsonOptions.setGenerateBuilders(true);
        jsonOptions.setDateFormat("yyyy-MM-dd");
        jsonOptions.setDateTimeFormat("yyyy-MM-dd'T'HH:mm:ss");

        config.setJsonOptions(jsonOptions);

        assertNotNull(config.getJsonOptions());
        assertTrue(config.getJsonOptions().isUsePrimitives());
        assertTrue(config.getJsonOptions().isUseLongIntegers());
        assertTrue(config.getJsonOptions().isUseDoubleNumbers());
        assertTrue(config.getJsonOptions().isIncludeHashCodeAndEquals());
        assertTrue(config.getJsonOptions().isIncludeToString());
        assertTrue(config.getJsonOptions().isUseBigDecimals());
        assertFalse(config.getJsonOptions().isUseJodaDates());
        assertTrue(config.getJsonOptions().isUseJava8Dates());
        assertTrue(config.getJsonOptions().isUseOptionalForGetters());
        assertTrue(config.getJsonOptions().isGenerateBuilders());
        assertEquals("yyyy-MM-dd", config.getJsonOptions().getDateFormat());
        assertEquals("yyyy-MM-dd'T'HH:mm:ss", config.getJsonOptions().getDateTimeFormat());
    }

    @Test
    void testDefaultValues() {
        SchemaConfig config = new SchemaConfig();

        // Test default values
        assertTrue(config.isGenerateXPathMapping());
        assertEquals("json", config.getXPathMappingFormat());
        assertEquals("xpath-mapping.json", config.getXPathMappingFile());
        assertTrue(config.isIncludeNamespaces());
        assertTrue(config.isGenerateMetadata());
    }
}
