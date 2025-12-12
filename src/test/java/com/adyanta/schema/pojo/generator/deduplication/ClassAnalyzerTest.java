package com.adyanta.schema.pojo.generator.deduplication;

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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class ClassAnalyzerTest {

    @Mock
    private Log log;

    private ClassAnalyzer analyzer;
    
    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        analyzer = new ClassAnalyzer(log);
    }

    @Test
    void testAnalyzeSimpleClass() throws Exception {
        File javaFile = createSimpleJavaFile();

        ClassMetadata metadata = analyzer.analyze(javaFile, "test.xsd");

        assertNotNull(metadata);
        assertEquals("Person", metadata.getClassName());
        assertEquals("com.example", metadata.getPackageName());
        assertNotNull(metadata.getContentHash());
        assertTrue(metadata.getFieldCount() > 0);
    }

    @Test
    void testAnalyzeWithFields() throws Exception {
        File javaFile = createJavaFileWithFields();

        ClassMetadata metadata = analyzer.analyze(javaFile, "test.xsd");

        assertNotNull(metadata);
        assertEquals("User", metadata.getClassName());
        assertNotNull(metadata.getFields());
        assertTrue(metadata.getFields().size() >= 2);
    }

    @Test
    void testScanDirectory() throws Exception {
        createSimpleJavaFile();
        createJavaFileWithFields();

        List<ClassMetadata> results = analyzer.scanDirectory(tempDir.toFile(), "test.xsd");

        assertTrue(results.size() >= 2);
    }

    @Test
    void testAnalyzeNonJavaFile() throws Exception {
        File txtFile = tempDir.resolve("test.txt").toFile();
        try (FileWriter writer = new FileWriter(txtFile)) {
            writer.write("Not a Java file");
        }

        ClassMetadata metadata = analyzer.analyze(txtFile, "test.xsd");

        assertNull(metadata);
    }

    private File createSimpleJavaFile() throws IOException {
        File javaFile = tempDir.resolve("Person.java").toFile();
        try (FileWriter writer = new FileWriter(javaFile)) {
            writer.write("package com.example;\n");
            writer.write("public class Person {\n");
            writer.write("    private String name;\n");
            writer.write("}\n");
        }
        return javaFile;
    }

    private File createJavaFileWithFields() throws IOException {
        File javaFile = tempDir.resolve("User.java").toFile();
        try (FileWriter writer = new FileWriter(javaFile)) {
            writer.write("package com.example;\n");
            writer.write("public class User {\n");
            writer.write("    private String username;\n");
            writer.write("    private int age;\n");
            writer.write("}\n");
        }
        return javaFile;
    }
}
