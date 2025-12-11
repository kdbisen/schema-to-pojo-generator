# Schema to POJO Generator Maven Plugin

A Maven plugin for generating Java POJOs (Plain Old Java Objects) from XSD and JSON Schema files. This plugin integrates seamlessly with Spring Boot projects and supports Java 21.

## Features

- ✅ Generate POJOs from XSD files using JAXB XJC
- ✅ Generate POJOs from JSON Schema files using jsonschema2pojo
- ✅ **Advanced config-driven approach** - Highly configurable per schema
- ✅ **XPath mapping generation** - Automatically generates XPath mappings for XSD files
- ✅ Configurable package names per schema
- ✅ Customizable generation options for both XSD and JSON Schema
- ✅ Multiple output formats (JSON, YAML, XML) for XPath mappings
- ✅ Namespace support in XPath mappings
- ✅ Maven lifecycle integration
- ✅ Java 21 support

## Installation

### Building the Plugin

First, build and install the plugin to your local Maven repository:

```bash
cd schema-to-pojo-generator
mvn clean install
```

### Using in Your Project

Add the plugin to your project's `pom.xml`:

```xml
<build>
    <plugins>
        <plugin>
            <groupId>com.adyanta</groupId>
            <artifactId>schema-to-pojo-generator</artifactId>
            <version>1.0.0</version>
            <configuration>
                <outputDirectory>${project.build.directory}/generated-sources/schema-pojo</outputDirectory>
                <schemas>
                    <!-- XSD Schema Configuration with Advanced Options -->
                    <schema>
                        <schemaFile>src/main/resources/schemas/example.xsd</schemaFile>
                        <type>xsd</type>
                        <packageName>com.example.model</packageName>
                        <classNamePrefix>Xsd</classNamePrefix>
                        <classNameSuffix>Type</classNameSuffix>
                        <generateXPathMapping>true</generateXPathMapping>
                        <xPathMappingFormat>json</xPathMappingFormat>
                        <xPathMappingFile>example-xpath-mapping.json</xPathMappingFile>
                        <includeNamespaces>true</includeNamespaces>
                        <generateMetadata>true</generateMetadata>
                        <xsdOptions>
                            <generateAnnotations>true</generateAnnotations>
                            <encoding>UTF-8</encoding>
                            <noValidation>false</noValidation>
                        </xsdOptions>
                    </schema>
                    
                    <!-- JSON Schema Configuration with Advanced Options -->
                    <schema>
                        <schemaFile>src/main/resources/schemas/user-schema.json</schemaFile>
                        <type>json</type>
                        <packageName>com.example.dto</packageName>
                        <classNamePrefix>Json</classNamePrefix>
                        <generateMetadata>true</generateMetadata>
                        <jsonOptions>
                            <useJava8Dates>true</useJava8Dates>
                            <includeHashCodeAndEquals>true</includeHashCodeAndEquals>
                            <includeToString>true</includeToString>
                            <generateBuilders>false</generateBuilders>
                            <usePrimitives>false</usePrimitives>
                            <useBigDecimals>false</useBigDecimals>
                        </jsonOptions>
                    </schema>
                </schemas>
            </configuration>
            <executions>
                <execution>
                    <goals>
                        <goal>generate</goal>
                    </goals>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```

## Usage

### Running the Plugin

The plugin runs automatically during the `generate-sources` phase. You can also run it manually:

```bash
mvn schema-pojo:generate
```

### Configuration Options

#### Schema Configuration

Each schema entry supports the following properties:

| Property | Type | Required | Description |
|----------|------|----------|-------------|
| `schemaFile` | String | Yes | Path to the schema file (relative to project root) |
| `type` | String | Yes | Schema type: `xsd` or `json` |
| `packageName` | String | Yes | Target package name for generated POJOs |
| `outputPath` | String | No | Custom output path (defaults to package structure) |
| `xsdOptions` | Object | No | XSD-specific options (see below) |
| `jsonOptions` | Object | No | JSON Schema-specific options (see below) |
| `generateXPathMapping` | Boolean | No | Generate XPath mapping file for XSD (default: `true`) |
| `xPathMappingFormat` | String | No | Format for XPath mapping: `json`, `yaml`, `xml` (default: `json`) |
| `xPathMappingFile` | String | No | Output file name for XPath mapping (default: `xpath-mapping.json`) |
| `includeNamespaces` | Boolean | No | Include namespace information in XPath mapping (default: `true`) |
| `classNamePrefix` | String | No | Prefix for generated class names |
| `classNameSuffix` | String | No | Suffix for generated class names |
| `generateMetadata` | Boolean | No | Generate additional metadata files (default: `true`) |

#### XSD Options

| Property | Type | Default | Description |
|----------|------|---------|-------------|
| `generateAnnotations` | Boolean | `true` | Generate JAXB annotations |
| `generateToString` | Boolean | `false` | Generate toString() method |
| `generateEqualsAndHashCode` | Boolean | `false` | Generate equals() and hashCode() methods |
| `encoding` | String | `UTF-8` | File encoding |
| `noValidation` | Boolean | `false` | Skip schema validation |

#### JSON Schema Options

| Property | Type | Default | Description |
|----------|------|---------|-------------|
| `usePrimitives` | Boolean | `false` | Use primitive types instead of wrappers |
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

## Examples

### Example 1: XSD Schema

**Schema File** (`src/main/resources/schemas/person.xsd`):
```xml
<?xml version="1.0" encoding="UTF-8"?>
<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
    <xs:element name="person">
        <xs:complexType>
            <xs:sequence>
                <xs:element name="firstName" type="xs:string"/>
                <xs:element name="lastName" type="xs:string"/>
                <xs:element name="age" type="xs:int"/>
            </xs:sequence>
        </xs:complexType>
    </xs:element>
</xs:schema>
```

**Plugin Configuration**:
```xml
<schema>
    <schemaFile>src/main/resources/schemas/person.xsd</schemaFile>
    <type>xsd</type>
    <packageName>com.example.model</packageName>
    <generateXPathMapping>true</generateXPathMapping>
    <xPathMappingFormat>json</xPathMappingFormat>
    <includeNamespaces>true</includeNamespaces>
    <xsdOptions>
        <generateAnnotations>true</generateAnnotations>
        <encoding>UTF-8</encoding>
    </xsdOptions>
</schema>
```

**Generated XPath Mapping File** (`person-xpath-mapping.json`):
```json
{
  "schemaFile": "person.xsd",
  "timestamp": "2024-01-15T10:30:00.000+0000",
  "targetNamespace": "http://www.example.com/person",
  "fields": [
    {
      "xpath": "/person",
      "name": "person",
      "type": "Person",
      "required": true,
      "complex": true
    },
    {
      "xpath": "/person/firstName",
      "name": "firstName",
      "type": "string",
      "required": true,
      "complex": false
    },
    {
      "xpath": "/person/lastName",
      "name": "lastName",
      "type": "string",
      "required": true,
      "complex": false
    },
    {
      "xpath": "/person/age",
      "name": "age",
      "type": "int",
      "required": true,
      "complex": false
    }
  ]
}
```

### Example 2: JSON Schema

**Schema File** (`src/main/resources/schemas/user.json`):
```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "type": "object",
  "properties": {
    "id": {
      "type": "integer"
    },
    "name": {
      "type": "string"
    },
    "email": {
      "type": "string",
      "format": "email"
    }
  },
  "required": ["id", "name", "email"]
}
```

**Plugin Configuration**:
```xml
<schema>
    <schemaFile>src/main/resources/schemas/user.json</schemaFile>
    <type>json</type>
    <packageName>com.example.dto</packageName>
    <jsonOptions>
        <useJava8Dates>true</useJava8Dates>
        <includeHashCodeAndEquals>true</includeHashCodeAndEquals>
        <includeToString>true</includeToString>
    </jsonOptions>
</schema>
```

## Output

### Generated Java Files

Generated Java files are placed in:
```
${project.build.directory}/generated-sources/schema-pojo/
```

The directory structure follows the package name. For example, if the package is `com.example.model`, the files will be in:
```
target/generated-sources/schema-pojo/com/example/model/
```

### XPath Mapping Files (XSD only)

For XSD schemas, XPath mapping files are generated in the same directory as the generated sources. The mapping file contains:

- **XPath** of each field
- **Type** information
- **Required/Optional** status
- **Min/Max occurrences**
- **Namespace** information (if enabled)
- **Complex type** indicators

**Example XPath Mapping (JSON format):**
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

The mapping file can be generated in JSON, YAML, or XML format based on the `xPathMappingFormat` configuration.

## Integration with IDE

To ensure your IDE recognizes the generated sources, add the following to your `pom.xml`:

```xml
<build>
    <plugins>
        <plugin>
            <groupId>org.codehaus.mojo</groupId>
            <artifactId>build-helper-maven-plugin</artifactId>
            <executions>
                <execution>
                    <id>add-source</id>
                    <phase>generate-sources</phase>
                    <goals>
                        <goal>add-source</goal>
                    </goals>
                    <configuration>
                        <sources>
                            <source>${project.build.directory}/generated-sources/schema-pojo</source>
                        </sources>
                    </configuration>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```

## Requirements

- Java 21
- Maven 3.6+
- Spring Boot 3.2.0+ (for Spring Boot projects)

## Troubleshooting

### Schema file not found
Ensure the `schemaFile` path is relative to the project root directory.

### Package name issues
Make sure the package name is valid (no spaces, follows Java naming conventions).

### XSD validation errors
If you encounter XSD validation errors, you can disable validation by setting:
```xml
<xsdOptions>
    <noValidation>true</noValidation>
</xsdOptions>
```

## License

This project is licensed under the MIT License.
