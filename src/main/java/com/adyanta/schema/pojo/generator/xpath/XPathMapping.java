package com.adyanta.schema.pojo.generator.xpath;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Represents XPath mapping information extracted from XSD schema
 */
public class XPathMapping {
    
    private String schemaFile;
    private Date timestamp;
    private String targetNamespace;
    private Map<String, String> namespaces;
    private List<XPathField> fields;

    public String getSchemaFile() {
        return schemaFile;
    }

    public void setSchemaFile(String schemaFile) {
        this.schemaFile = schemaFile;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }

    public String getTargetNamespace() {
        return targetNamespace;
    }

    public void setTargetNamespace(String targetNamespace) {
        this.targetNamespace = targetNamespace;
    }

    public Map<String, String> getNamespaces() {
        return namespaces;
    }

    public void setNamespaces(Map<String, String> namespaces) {
        this.namespaces = namespaces;
    }

    public List<XPathField> getFields() {
        return fields;
    }

    public void setFields(List<XPathField> fields) {
        this.fields = fields;
    }
}
