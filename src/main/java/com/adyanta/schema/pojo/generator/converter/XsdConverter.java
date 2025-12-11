package com.adyanta.schema.pojo.generator.converter;

import com.adyanta.schema.pojo.generator.model.SchemaConfig;
import com.adyanta.schema.pojo.generator.xpath.XPathExtractor;
import com.adyanta.schema.pojo.generator.xpath.XPathMapping;
import com.adyanta.schema.pojo.generator.xpath.XPathMappingWriter;
import com.sun.codemodel.JCodeModel;
import com.sun.tools.xjc.BadCommandLineException;
import com.sun.tools.xjc.ErrorListener;
import com.sun.tools.xjc.Language;
import com.sun.tools.xjc.Options;
import com.sun.tools.xjc.XJC;
import com.sun.tools.xjc.outline.Outline;
import org.apache.maven.plugin.logging.Log;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;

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
            options.addGrammar(schemaFile.toURI().toURL());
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

        // Error listener
        ErrorListener errorListener = new ErrorListener() {
            @Override
            public void error(SAXParseException exception) {
                log.error("XJC Error: " + exception.getMessage(), exception);
            }

            @Override
            public void fatalError(SAXParseException exception) {
                log.error("XJC Fatal Error: " + exception.getMessage(), exception);
            }

            @Override
            public void warning(SAXParseException exception) {
                log.warn("XJC Warning: " + exception.getMessage());
            }

            @Override
            public void info(SAXParseException exception) {
                log.info("XJC Info: " + exception.getMessage());
            }
        };

        try {
            // Run XJC
            JCodeModel codeModel = new JCodeModel();
            XJC xjc = new XJC();
            Outline outline = xjc.bind(
                options.getGrammars(),
                options.getBindFiles(),
                codeModel,
                errorListener
            );

            if (outline == null) {
                throw new Exception("XJC binding failed. Check the XSD file for errors.");
            }

            // Generate code
            codeModel.build(outputDirectory);
            
            log.info("Successfully generated POJOs from XSD");
            
            // Generate XPath mapping if enabled
            if (config.isGenerateXPathMapping()) {
                generateXPathMapping(schemaFile, outputDirectory, config, log);
            }
            
        } catch (BadCommandLineException e) {
            throw new Exception("Invalid XJC command line: " + e.getMessage(), e);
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
