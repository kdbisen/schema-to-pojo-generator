package com.adyanta.schema.pojo.generator.converter;

import com.adyanta.schema.pojo.generator.model.SchemaConfig;
import com.adyanta.schema.pojo.generator.xpath.XPathExtractor;
import com.adyanta.schema.pojo.generator.xpath.XPathMapping;
import com.adyanta.schema.pojo.generator.xpath.XPathMappingWriter;
import com.sun.codemodel.JCodeModel;
import com.sun.tools.xjc.Driver;
import com.sun.tools.xjc.Language;
import com.sun.tools.xjc.Options;
import org.apache.maven.plugin.logging.Log;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.io.ByteArrayOutputStream;

/**
 * Converter for XSD files to Java POJOs using JAXB XJC
 */
public class XsdConverter {

    public void convert(File schemaFile, File outputDirectory, SchemaConfig config, Log log) 
            throws Exception {
        log.info("Converting XSD file: " + schemaFile.getName());
        log.info("Output directory: " + outputDirectory.getAbsolutePath());
        log.info("Target package: " + config.getPackageName());

        Options options = new Options();
        options.setSchemaLanguage(Language.XMLSCHEMA);
        
        // Set schema file
        try {
            options.addGrammar(schemaFile);
        } catch (Exception e) {
            throw new Exception("Failed to add schema file: " + e.getMessage(), e);
        }
        
        // Set output directory
        options.targetDir = outputDirectory;
        
        // Set package name
        if (config.getPackageName() != null && !config.getPackageName().isEmpty()) {
            options.defaultPackage = config.getPackageName();
        }

        // Apply XSD-specific options
        if (config.getXsdOptions() != null) {
            SchemaConfig.XsdOptions xsdOpts = config.getXsdOptions();
            
            if (xsdOpts.isNoValidation()) {
                options.compatibilityMode = Options.EXTENSION;
            }
        }

        try {
            // Capture error output
            ByteArrayOutputStream errorStream = new ByteArrayOutputStream();
            PrintStream errorPrintStream = new PrintStream(errorStream);
            
            // Run XJC using Driver
            int result = Driver.run(
                new String[]{
                    schemaFile.getAbsolutePath(),
                    "-d", outputDirectory.getAbsolutePath(),
                    "-p", config.getPackageName() != null ? config.getPackageName() : "generated"
                },
                System.out,
                errorPrintStream
            );

            if (result != 0) {
                String errorMessage = errorStream.toString();
                throw new Exception("XJC execution failed with code " + result + ": " + errorMessage);
            }
            
            log.info("Successfully generated POJOs from XSD");
            
            // Generate XPath mapping if enabled
            if (config.isGenerateXPathMapping()) {
                generateXPathMapping(schemaFile, outputDirectory, config, log);
            }
            
        } catch (IOException e) {
            throw new Exception("IO error during XJC execution: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new Exception("Error during XSD conversion: " + e.getMessage(), e);
        }
    }

    private void generateXPathMapping(File schemaFile, File outputDirectory, SchemaConfig config, Log log) 
            throws Exception {
        try {
            log.info("Generating XPath mapping for XSD schema...");
            
            XPathExtractor extractor = new XPathExtractor();
            XPathMapping mapping = extractor.extractXPathMapping(schemaFile, config.isIncludeNamespaces());
            
            // Determine output file
            String mappingFileName = config.getXPathMappingFile();
            if (mappingFileName == null || mappingFileName.isEmpty()) {
                String baseName = schemaFile.getName();
                if (baseName.endsWith(".xsd")) {
                    baseName = baseName.substring(0, baseName.length() - 4);
                }
                mappingFileName = baseName + "-xpath-mapping.json";
            }
            
            // Ensure format extension matches
            String format = config.getXPathMappingFormat() != null ? 
                           config.getXPathMappingFormat().toLowerCase() : "json";
            if (!mappingFileName.endsWith("." + format) && !mappingFileName.endsWith(".yml") && !mappingFileName.endsWith(".yaml")) {
                if ("yaml".equals(format) || "yml".equals(format)) {
                    mappingFileName = mappingFileName.replaceAll("\\.(json|xml)$", ".yaml");
                } else if ("xml".equals(format)) {
                    mappingFileName = mappingFileName.replaceAll("\\.(json|yaml|yml)$", ".xml");
                } else {
                    mappingFileName = mappingFileName.replaceAll("\\.(yaml|yml|xml)$", ".json");
                }
            }
            
            File mappingFile = new File(outputDirectory.getParentFile(), mappingFileName);
            
            XPathMappingWriter writer = new XPathMappingWriter();
            writer.writeMapping(mapping, mappingFile, format, log);
            
            log.info("XPath mapping generated: " + mappingFile.getAbsolutePath());
        } catch (ParserConfigurationException | SAXException | IOException e) {
            log.warn("Failed to generate XPath mapping: " + e.getMessage(), e);
            // Don't fail the build if XPath mapping fails
        }
    }
}
