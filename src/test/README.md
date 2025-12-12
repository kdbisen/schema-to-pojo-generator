# Test Suite

This directory contains JUnit 5 test cases for the Schema-to-POJO Generator plugin.

## Running Tests

### Run all tests
```bash
mvn test
```

### Run specific test class
```bash
mvn test -Dtest=XsdConverterTest
```

### Run tests with coverage
```bash
mvn test jacoco:report
```

## Test Structure

### Converter Tests
- **XsdConverterTest**: Tests XSD to POJO conversion
- **JsonSchemaConverterTest**: Tests JSON Schema to POJO conversion

### XPath Tests
- **XPathExtractorTest**: Tests XPath extraction from XSD files
- **XPathMappingWriterTest**: Tests XPath mapping file generation (JSON, YAML, XML)

### Model Tests
- **SchemaConfigTest**: Tests configuration model getters/setters

### Mojo Tests
- **SchemaToPojoMojoTest**: Tests Maven plugin Mojo execution

## Test Coverage

The test suite covers:
- ✅ Valid schema conversion
- ✅ Invalid schema handling
- ✅ Configuration options
- ✅ XPath mapping generation
- ✅ Error handling
- ✅ Package name configuration
- ✅ Multiple output formats

## Notes

- Tests use JUnit 5 and Mockito
- Temporary directories are used for file operations
- Sample schemas are generated dynamically in tests
