package com.adyanta.schema.pojo.generator.deduplication;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.maven.plugin.logging.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Analyzes Java source files to extract class metadata and calculate content hash
 */
public class ClassAnalyzer {

    private final Log log;

    public ClassAnalyzer(Log log) {
        this.log = log;
    }

    /**
     * Analyze a Java source file and extract class metadata
     */
    public ClassMetadata analyze(File javaFile, String schemaSource) throws IOException {
        if (!javaFile.exists() || !javaFile.getName().endsWith(".java")) {
            return null;
        }

        JavaParser parser = new JavaParser();
        try (FileInputStream fis = new FileInputStream(javaFile)) {
            CompilationUnit cu = parser.parse(fis).getResult().orElseThrow(() -> 
                new IOException("Failed to parse Java file: " + javaFile.getAbsolutePath()));
            
            ClassMetadata metadata = new ClassMetadata();
            metadata.setSourceFile(javaFile);
            metadata.setSchemaSource(schemaSource);

            cu.accept(new ClassVisitor(), metadata);

            if (metadata.getClassName() == null) {
                log.warn("No class found in file: " + javaFile.getAbsolutePath());
                return null;
            }

            // Calculate content hash
            String hash = calculateContentHash(metadata);
            metadata.setContentHash(hash);

            return metadata;
        } catch (Exception e) {
            log.error("Error analyzing file: " + javaFile.getAbsolutePath(), e);
            throw new IOException("Failed to analyze Java file: " + javaFile.getAbsolutePath(), e);
        }
    }

    /**
     * Calculate SHA-256 hash of normalized class structure
     */
    private String calculateContentHash(ClassMetadata metadata) {
        StringBuilder sb = new StringBuilder();
        
        // Include class name
        sb.append(metadata.getClassName()).append("|");
        
        // Include sorted fields (name:type)
        if (metadata.getFields() != null) {
            List<ClassMetadata.FieldInfo> sortedFields = new ArrayList<>(metadata.getFields());
            sortedFields.sort(Comparator
                .comparing(ClassMetadata.FieldInfo::getName)
                .thenComparing(ClassMetadata.FieldInfo::getType));
            
            for (ClassMetadata.FieldInfo field : sortedFields) {
                sb.append(field.getName()).append(":").append(normalizeType(field.getType())).append("|");
            }
        }
        
        String normalizedContent = sb.toString();
        return DigestUtils.sha256Hex(normalizedContent);
    }

    /**
     * Normalize type name (remove generics, arrays, etc. for comparison)
     */
    private String normalizeType(String type) {
        if (type == null) {
            return "";
        }
        // Remove generics
        String normalized = type.replaceAll("<.*>", "");
        // Remove array brackets
        normalized = normalized.replaceAll("\\[\\]", "");
        // Remove package if it's a common type
        if (normalized.startsWith("java.lang.")) {
            normalized = normalized.substring(10);
        }
        return normalized.trim();
    }

    /**
     * Scan directory recursively for Java files and analyze them
     */
    public List<ClassMetadata> scanDirectory(File directory, String schemaSource) throws IOException {
        List<ClassMetadata> results = new ArrayList<>();
        
        if (!directory.exists() || !directory.isDirectory()) {
            return results;
        }

        Files.walk(directory.toPath())
            .filter(Files::isRegularFile)
            .filter(path -> path.toString().endsWith(".java"))
            .forEach(path -> {
                try {
                    ClassMetadata metadata = analyze(path.toFile(), schemaSource);
                    if (metadata != null) {
                        results.add(metadata);
                    }
                } catch (IOException e) {
                    log.warn("Failed to analyze file: " + path, e);
                }
            });

        return results;
    }

    /**
     * Visitor to extract class information from AST
     */
    private static class ClassVisitor extends VoidVisitorAdapter<ClassMetadata> {
        @Override
        public void visit(ClassOrInterfaceDeclaration n, ClassMetadata metadata) {
            // Only process top-level classes (not nested)
            if (n.getParentNode().isPresent() && 
                n.getParentNode().get() instanceof CompilationUnit) {
                
                metadata.setClassName(n.getNameAsString());
                
                // Extract package name
                n.findCompilationUnit().ifPresent(cu -> {
                    cu.getPackageDeclaration().ifPresent(pkg -> {
                        metadata.setPackageName(pkg.getNameAsString());
                    });
                });

                // Extract fields
                List<ClassMetadata.FieldInfo> fields = n.getFields().stream()
                    .flatMap(field -> field.getVariables().stream()
                        .map(var -> {
                            ClassMetadata.FieldInfo fieldInfo = new ClassMetadata.FieldInfo();
                            fieldInfo.setName(var.getNameAsString());
                            fieldInfo.setType(field.getElementType().asString());
                            
                            // Extract modifiers
                            String modifiers = field.getModifiers().stream()
                                .map(m -> m.getKeyword().asString())
                                .collect(Collectors.joining(" "));
                            fieldInfo.setModifiers(modifiers);
                            
                            return fieldInfo;
                        }))
                    .collect(Collectors.toList());
                
                metadata.setFields(fields);
            }
            
            super.visit(n, metadata);
        }
    }
}
