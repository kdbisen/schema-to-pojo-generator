package com.adyanta.schema.pojo.generator.xpath;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * Extracts XPath mappings from XSD schema files
 */
public class XPathExtractor {

    private static final String XSD_NAMESPACE = "http://www.w3.org/2001/XMLSchema";
    private static final String XML_NAMESPACE = "http://www.w3.org/2000/xmlns/";

    /**
     * Extract XPath mappings from an XSD file
     */
    public XPathMapping extractXPathMapping(File xsdFile, boolean includeNamespaces) 
            throws IOException, SAXException, ParserConfigurationException {
        
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setValidating(false);
        
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(xsdFile);
        
        Element root = document.getDocumentElement();
        XPathMapping mapping = new XPathMapping();
        mapping.setSchemaFile(xsdFile.getName());
        mapping.setTimestamp(new Date());
        
        // Extract namespace information
        if (includeNamespaces) {
            Map<String, String> namespaces = extractNamespaces(root);
            mapping.setNamespaces(namespaces);
        }
        
        // Extract root element
        String targetNamespace = root.getAttribute("targetNamespace");
        if (targetNamespace != null && !targetNamespace.isEmpty()) {
            mapping.setTargetNamespace(targetNamespace);
        }
        
        // Extract all elements and their XPaths
        List<XPathField> fields = new ArrayList<>();
        extractElements(root, "", fields, includeNamespaces, targetNamespace);
        
        mapping.setFields(fields);
        
        return mapping;
    }

    private void extractElements(Element element, String currentPath, List<XPathField> fields, 
                                 boolean includeNamespaces, String targetNamespace) {
        
        NodeList children = element.getChildNodes();
        
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element childElement = (Element) node;
                String localName = childElement.getLocalName();
                
                if (localName == null) {
                    localName = childElement.getNodeName();
                }
                
                // Process XSD elements
                if (XSD_NAMESPACE.equals(childElement.getNamespaceURI())) {
                    processXsdElement(childElement, currentPath, fields, includeNamespaces, targetNamespace);
                }
            }
        }
    }

    private void processXsdElement(Element element, String currentPath, List<XPathField> fields,
                                  boolean includeNamespaces, String targetNamespace) {
        
        String localName = element.getLocalName();
        
        if ("element".equals(localName)) {
            String elementName = element.getAttribute("name");
            String elementType = element.getAttribute("type");
            String minOccurs = element.getAttribute("minOccurs");
            String maxOccurs = element.getAttribute("maxOccurs");
            String ref = element.getAttribute("ref");
            
            if (elementName != null && !elementName.isEmpty()) {
                String xpath = currentPath.isEmpty() ? "/" + elementName : currentPath + "/" + elementName;
                
                XPathField field = new XPathField();
                field.setXpath(xpath);
                field.setName(elementName);
                field.setType(determineType(element, elementType));
                field.setMinOccurs(minOccurs.isEmpty() ? "1" : minOccurs);
                field.setMaxOccurs(maxOccurs.isEmpty() ? "1" : maxOccurs);
                field.setRequired("0".equals(minOccurs) ? false : true);
                
                // Check for nested complex types
                Element complexType = getChildElement(element, "complexType");
                if (complexType != null) {
                    field.setComplex(true);
                    extractElements(complexType, xpath, fields, includeNamespaces, targetNamespace);
                } else {
                    field.setComplex(false);
                }
                
                fields.add(field);
            } else if (ref != null && !ref.isEmpty()) {
                // Handle element references
                String refName = ref.contains(":") ? ref.substring(ref.indexOf(":") + 1) : ref;
                String xpath = currentPath.isEmpty() ? "/" + refName : currentPath + "/" + refName;
                
                XPathField field = new XPathField();
                field.setXpath(xpath);
                field.setName(refName);
                field.setType("ref:" + ref);
                field.setMinOccurs(minOccurs.isEmpty() ? "1" : minOccurs);
                field.setMaxOccurs(maxOccurs.isEmpty() ? "1" : maxOccurs);
                field.setRequired("0".equals(minOccurs) ? false : true);
                field.setComplex(false);
                
                fields.add(field);
            }
        } else if ("complexType".equals(localName)) {
            // Process complex type children
            extractElements(element, currentPath, fields, includeNamespaces, targetNamespace);
        } else if ("sequence".equals(localName) || "choice".equals(localName) || "all".equals(localName)) {
            // Process sequence/choice/all children
            extractElements(element, currentPath, fields, includeNamespaces, targetNamespace);
        } else if ("attribute".equals(localName)) {
            String attrName = element.getAttribute("name");
            String attrType = element.getAttribute("type");
            String use = element.getAttribute("use");
            
            if (attrName != null && !attrName.isEmpty()) {
                String xpath = currentPath + "/@" + attrName;
                
                XPathField field = new XPathField();
                field.setXpath(xpath);
                field.setName(attrName);
                field.setType(determineType(element, attrType));
                field.setAttribute(true);
                field.setRequired("required".equals(use));
                field.setComplex(false);
                
                fields.add(field);
            }
        }
    }

    private String determineType(Element element, String typeAttribute) {
        if (typeAttribute != null && !typeAttribute.isEmpty()) {
            // Remove namespace prefix if present
            if (typeAttribute.contains(":")) {
                return typeAttribute.substring(typeAttribute.indexOf(":") + 1);
            }
            return typeAttribute;
        }
        
        // Check for simpleType or complexType children
        Element simpleType = getChildElement(element, "simpleType");
        if (simpleType != null) {
            Element restriction = getChildElement(simpleType, "restriction");
            if (restriction != null) {
                String base = restriction.getAttribute("base");
                if (base != null && !base.isEmpty()) {
                    return base.contains(":") ? base.substring(base.indexOf(":") + 1) : base;
                }
            }
        }
        
        // Default to string if type cannot be determined
        return "string";
    }

    private Element getChildElement(Element parent, String localName) {
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element child = (Element) node;
                if (localName.equals(child.getLocalName()) || localName.equals(child.getNodeName())) {
                    return child;
                }
            }
        }
        return null;
    }

    private Map<String, String> extractNamespaces(Element root) {
        Map<String, String> namespaces = new LinkedHashMap<>();
        
        // Get all attributes
        for (int i = 0; i < root.getAttributes().getLength(); i++) {
            Node attr = root.getAttributes().item(i);
            String attrName = attr.getNodeName();
            
            if (attrName.startsWith("xmlns")) {
                String prefix;
                if (attrName.equals("xmlns")) {
                    prefix = "";
                } else if (attrName.startsWith("xmlns:")) {
                    prefix = attrName.substring(6);
                } else {
                    continue;
                }
                
                namespaces.put(prefix, attr.getNodeValue());
            }
        }
        
        return namespaces;
    }
}
