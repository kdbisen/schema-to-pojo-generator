package com.adyanta.schema.pojo.generator.xpath;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.dataformat.yaml.YAMLGenerator;
import org.apache.maven.plugin.logging.Log;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

/**
 * Writes XPath mapping to various formats (JSON, YAML, XML)
 */
public class XPathMappingWriter {

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");

    public void writeMapping(XPathMapping mapping, File outputFile, String format, Log log) 
            throws IOException {
        
        log.info("Writing XPath mapping to: " + outputFile.getAbsolutePath());
        log.info("Format: " + format);

        // Ensure parent directory exists
        outputFile.getParentFile().mkdirs();

        switch (format.toLowerCase()) {
            case "json":
                writeJson(mapping, outputFile, log);
                break;
            case "yaml":
            case "yml":
                writeYaml(mapping, outputFile, log);
                break;
            case "xml":
                writeXml(mapping, outputFile, log);
                break;
            default:
                log.warn("Unknown format: " + format + ". Defaulting to JSON.");
                writeJson(mapping, outputFile, log);
        }

        log.info("XPath mapping file generated successfully");
    }

    private void writeJson(XPathMapping mapping, File outputFile, Log log) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        mapper.setDateFormat(DATE_FORMAT);
        
        Map<String, Object> jsonMap = convertToMap(mapping);
        mapper.writeValue(outputFile, jsonMap);
    }

    private void writeYaml(XPathMapping mapping, File outputFile, Log log) throws IOException {
        YAMLFactory yamlFactory = new YAMLFactory();
        yamlFactory.configure(YAMLGenerator.Feature.WRITE_DOC_START_MARKER, false);
        yamlFactory.configure(YAMLGenerator.Feature.INDENT_ARRAYS_WITH_INDICATOR, true);
        
        ObjectMapper mapper = new ObjectMapper(yamlFactory);
        mapper.setDateFormat(DATE_FORMAT);
        
        Map<String, Object> yamlMap = convertToMap(mapping);
        mapper.writeValue(outputFile, yamlMap);
    }

    private void writeXml(XPathMapping mapping, File outputFile, Log log) throws IOException {
        try (FileWriter writer = new FileWriter(outputFile)) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<xpathMapping>\n");
            writer.write("  <schemaFile>" + escapeXml(mapping.getSchemaFile()) + "</schemaFile>\n");
            writer.write("  <timestamp>" + DATE_FORMAT.format(mapping.getTimestamp()) + "</timestamp>\n");
            
            if (mapping.getTargetNamespace() != null) {
                writer.write("  <targetNamespace>" + escapeXml(mapping.getTargetNamespace()) + "</targetNamespace>\n");
            }
            
            if (mapping.getNamespaces() != null && !mapping.getNamespaces().isEmpty()) {
                writer.write("  <namespaces>\n");
                for (Map.Entry<String, String> entry : mapping.getNamespaces().entrySet()) {
                    writer.write("    <namespace");
                    if (!entry.getKey().isEmpty()) {
                        writer.write(" prefix=\"" + escapeXml(entry.getKey()) + "\"");
                    }
                    writer.write(" uri=\"" + escapeXml(entry.getValue()) + "\"/>\n");
                }
                writer.write("  </namespaces>\n");
            }
            
            writer.write("  <fields>\n");
            if (mapping.getFields() != null) {
                for (XPathField field : mapping.getFields()) {
                    writer.write("    <field>\n");
                    writer.write("      <xpath>" + escapeXml(field.getXpath()) + "</xpath>\n");
                    writer.write("      <name>" + escapeXml(field.getName()) + "</name>\n");
                    writer.write("      <type>" + escapeXml(field.getType()) + "</type>\n");
                    writer.write("      <required>" + field.isRequired() + "</required>\n");
                    writer.write("      <complex>" + field.isComplex() + "</complex>\n");
                    writer.write("      <attribute>" + field.isAttribute() + "</attribute>\n");
                    if (field.getMinOccurs() != null) {
                        writer.write("      <minOccurs>" + escapeXml(field.getMinOccurs()) + "</minOccurs>\n");
                    }
                    if (field.getMaxOccurs() != null) {
                        writer.write("      <maxOccurs>" + escapeXml(field.getMaxOccurs()) + "</maxOccurs>\n");
                    }
                    if (field.getDescription() != null) {
                        writer.write("      <description>" + escapeXml(field.getDescription()) + "</description>\n");
                    }
                    writer.write("    </field>\n");
                }
            }
            writer.write("  </fields>\n");
            writer.write("</xpathMapping>\n");
        }
    }

    private Map<String, Object> convertToMap(XPathMapping mapping) {
        Map<String, Object> map = new HashMap<>();
        map.put("schemaFile", mapping.getSchemaFile());
        map.put("timestamp", DATE_FORMAT.format(mapping.getTimestamp()));
        
        if (mapping.getTargetNamespace() != null) {
            map.put("targetNamespace", mapping.getTargetNamespace());
        }
        
        if (mapping.getNamespaces() != null && !mapping.getNamespaces().isEmpty()) {
            map.put("namespaces", mapping.getNamespaces());
        }
        
        if (mapping.getFields() != null) {
            map.put("fields", mapping.getFields());
        }
        
        return map;
    }

    private String escapeXml(String str) {
        if (str == null) {
            return "";
        }
        return str.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&apos;");
    }
}
