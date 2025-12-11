# Advanced Configuration Guide

This guide covers advanced configuration options for the Schema-to-POJO Generator plugin.

## Table of Contents

1. [Configuration Overview](#configuration-overview)
2. [XSD Configuration](#xsd-configuration)
3. [JSON Schema Configuration](#json-schema-configuration)
4. [XPath Mapping](#xpath-mapping)
5. [Class Naming](#class-naming)
6. [Best Practices](#best-practices)

## Configuration Overview

The plugin supports highly configurable, schema-specific settings. Each schema can have its own:
- Package name
- Class naming conventions
- Generation options
- XPath mapping settings (XSD only)

## XSD Configuration

### Basic XSD Configuration

```xml
<schema>
    <schemaFile>src/main/resources/schemas/person.xsd</schemaFile>
    <type>xsd</type>
    <packageName>com.example.model</packageName>
</schema>
```

### Advanced XSD Configuration

```xml
<schema>
    <schemaFile>src/main/resources/schemas/person.xsd</schemaFile>
    <type>xsd</type>
    <packageName>com.example.model</packageName>
    
    <!-- Class Naming -->
    <classNamePrefix>Xsd</classNamePrefix>
    <classNameSuffix>Type</classNameSuffix>
    
    <!-- XPath Mapping -->
    <generateXPathMapping>true</generateXPathMapping>
    <xPathMappingFormat>json</xPathMappingFormat>
    <xPathMappingFile>person-xpath-mapping.json</xPathMappingFile>
    <includeNamespaces>true</includeNamespaces>
    
    <!-- Metadata -->
    <generateMetadata>true</generateMetadata>
    
    <!-- XSD Options -->
    <xsdOptions>
        <generateAnnotations>true</generateAnnotations>
        <generateToString>false</generateToString>
        <generateEqualsAndHashCode>false</generateEqualsAndHashCode>
        <encoding>UTF-8</encoding>
        <noValidation>false</noValidation>
    </xsdOptions>
</schema>
```

### XSD Options Explained

| Option | Type | Default | Description |
|--------|------|---------|-------------|
| `generateAnnotations` | Boolean | `true` | Generate JAXB annotations |
| `generateToString` | Boolean | `false` | Generate toString() method |
| `generateEqualsAndHashCode` | Boolean | `false` | Generate equals() and hashCode() |
| `encoding` | String | `UTF-8` | File encoding |
| `noValidation` | Boolean | `false` | Skip schema validation (use with caution) |

## JSON Schema Configuration

### Basic JSON Schema Configuration

```xml
<schema>
    <schemaFile>src/main/resources/schemas/user.json</schemaFile>
    <type>json</type>
    <packageName>com.example.dto</packageName>
</schema>
```

### Advanced JSON Schema Configuration

```xml
<schema>
    <schemaFile>src/main/resources/schemas/user.json</schemaFile>
    <type>json</type>
    <packageName>com.example.dto</packageName>
    
    <!-- Class Naming -->
    <classNamePrefix>Json</classNamePrefix>
    
    <!-- Metadata -->
    <generateMetadata>true</generateMetadata>
    
    <!-- JSON Options -->
    <jsonOptions>
        <usePrimitives>false</usePrimitives>
        <useLongIntegers>false</useLongIntegers>
        <useDoubleNumbers>false</useDoubleNumbers>
        <includeHashCodeAndEquals>true</includeHashCodeAndEquals>
        <includeToString>true</includeToString>
        <useBigDecimals>false</useBigDecimals>
        <useJodaDates>false</useJodaDates>
        <useJava8Dates>true</useJava8Dates>
        <useOptionalForGetters>false</useOptionalForGetters>
        <generateBuilders>false</generateBuilders>
        <dateFormat>yyyy-MM-dd</dateFormat>
        <dateTimeFormat>yyyy-MM-dd'T'HH:mm:ss.SSSZ</dateTimeFormat>
    </jsonOptions>
</schema>
```

### JSON Options Explained

| Option | Type | Default | Description |
|--------|------|---------|-------------|
| `usePrimitives` | Boolean | `false` | Use primitive types (int) instead of wrappers (Integer) |
| `useLongIntegers` | Boolean | `false` | Use Long instead of Integer |
| `useDoubleNumbers` | Boolean | `false` | Use Double instead of Float |
| `includeHashCodeAndEquals` | Boolean | `false` | Generate equals() and hashCode() |
| `includeToString` | Boolean | `false` | Generate toString() method |
| `useBigDecimals` | Boolean | `false` | Use BigDecimal for numbers |
| `useJodaDates` | Boolean | `false` | Use Joda Time for dates |
| `useJava8Dates` | Boolean | `true` | Use Java 8 time API (LocalDate, etc.) |
| `useOptionalForGetters` | Boolean | `false` | Use Optional for getters |
| `generateBuilders` | Boolean | `false` | Generate builder classes |
| `dateFormat` | String | `yyyy-MM-dd` | Date format pattern |
| `dateTimeFormat` | String | `yyyy-MM-dd'T'HH:mm:ss.SSSZ` | DateTime format pattern |

## XPath Mapping

XPath mapping is automatically generated for XSD schemas. It provides a complete mapping of all fields with their XPath expressions and type information.

### Configuration

```xml
<schema>
    <schemaFile>src/main/resources/schemas/person.xsd</schemaFile>
    <type>xsd</type>
    <packageName>com.example.model</packageName>
    
    <!-- Enable XPath mapping generation -->
    <generateXPathMapping>true</generateXPathMapping>
    
    <!-- Choose output format: json, yaml, xml -->
    <xPathMappingFormat>json</xPathMappingFormat>
    
    <!-- Custom output file name -->
    <xPathMappingFile>person-xpath-mapping.json</xPathMappingFile>
    
    <!-- Include namespace information -->
    <includeNamespaces>true</includeNamespaces>
</schema>
```

### XPath Mapping Output

The generated mapping file contains:

1. **Schema Information**
   - Schema file name
   - Generation timestamp
   - Target namespace

2. **Namespace Information** (if enabled)
   - All declared namespaces with their prefixes

3. **Field Information**
   - XPath expression
   - Field name
   - Data type
   - Required/Optional status
   - Min/Max occurrences
   - Complex type indicator
   - Attribute indicator

### Example XPath Mapping

```json
{
  "schemaFile": "person.xsd",
  "timestamp": "2024-01-15T10:30:00.000+0000",
  "targetNamespace": "http://www.example.com/person",
  "namespaces": {
    "": "http://www.example.com/person",
    "xs": "http://www.w3.org/2001/XMLSchema"
  },
  "fields": [
    {
      "xpath": "/person",
      "name": "person",
      "type": "Person",
      "required": true,
      "complex": true,
      "attribute": false,
      "minOccurs": "1",
      "maxOccurs": "1"
    },
    {
      "xpath": "/person/firstName",
      "name": "firstName",
      "type": "string",
      "required": true,
      "complex": false,
      "attribute": false,
      "minOccurs": "1",
      "maxOccurs": "1"
    },
    {
      "xpath": "/person/@id",
      "name": "id",
      "type": "string",
      "required": false,
      "complex": false,
      "attribute": true,
      "minOccurs": "0",
      "maxOccurs": "1"
    }
  ]
}
```

## Class Naming

You can customize generated class names using prefixes and suffixes:

```xml
<schema>
    <schemaFile>src/main/resources/schemas/person.xsd</schemaFile>
    <type>xsd</type>
    <packageName>com.example.model</packageName>
    
    <!-- Add prefix to all generated class names -->
    <classNamePrefix>Xsd</classNamePrefix>
    
    <!-- Add suffix to all generated class names -->
    <classNameSuffix>Type</classNameSuffix>
</schema>
```

**Example:**
- Original class name: `Person`
- With prefix `Xsd`: `XsdPerson`
- With suffix `Type`: `PersonType`
- With both: `XsdPersonType`

## Best Practices

### 1. Organize Schemas by Domain

```xml
<schemas>
    <!-- User domain -->
    <schema>
        <schemaFile>src/main/resources/schemas/user/user.xsd</schemaFile>
        <type>xsd</type>
        <packageName>com.example.user.model</packageName>
    </schema>
    
    <!-- Order domain -->
    <schema>
        <schemaFile>src/main/resources/schemas/order/order.xsd</schemaFile>
        <type>xsd</type>
        <packageName>com.example.order.model</packageName>
    </schema>
</schemas>
```

### 2. Use Consistent Naming Conventions

```xml
<!-- For XSD schemas -->
<classNamePrefix>Xsd</classNamePrefix>

<!-- For JSON schemas -->
<classNamePrefix>Json</classNamePrefix>
```

### 3. Enable XPath Mapping for XSD

XPath mappings are useful for:
- XML validation
- XPath-based data extraction
- Documentation
- Testing

```xml
<generateXPathMapping>true</generateXPathMapping>
<xPathMappingFormat>json</xPathMappingFormat>
```

### 4. Use Java 8+ Date Types

For JSON schemas, prefer Java 8 date types:

```xml
<jsonOptions>
    <useJava8Dates>true</useJava8Dates>
    <useJodaDates>false</useJodaDates>
</jsonOptions>
```

### 5. Generate Helper Methods

For better usability, enable helper methods:

```xml
<jsonOptions>
    <includeHashCodeAndEquals>true</includeHashCodeAndEquals>
    <includeToString>true</includeToString>
</jsonOptions>
```

## Troubleshooting

### XPath Mapping Not Generated

- Ensure `generateXPathMapping` is set to `true`
- Check that the schema type is `xsd`
- Verify the XSD file is valid

### Class Name Conflicts

- Use `classNamePrefix` or `classNameSuffix` to avoid conflicts
- Organize schemas into different packages

### Namespace Issues

- Enable `includeNamespaces` for detailed namespace information
- Check the target namespace in your XSD file
