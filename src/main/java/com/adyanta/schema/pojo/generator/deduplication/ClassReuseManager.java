package com.adyanta.schema.pojo.generator.deduplication;

import com.adyanta.schema.pojo.generator.model.SchemaConfig;
import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.expr.Name;
import org.apache.maven.plugin.logging.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Manages class reuse, versioning, and reorganization
 */
public class ClassReuseManager {

    private final Log log;
    private final ClassAnalyzer analyzer;
    private final DuplicateDetectionService detectionService;
    private final String sharedPackageName;
    private final File outputDirectory;

    public ClassReuseManager(Log log, File outputDirectory, String sharedPackageName) {
        this.log = log;
        this.outputDirectory = outputDirectory;
        this.sharedPackageName = sharedPackageName;
        this.analyzer = new ClassAnalyzer(log);
        this.detectionService = new DuplicateDetectionService(log);
    }

    /**
     * Process all generated classes to detect duplicates and reorganize
     */
    public void processGeneratedClasses(List<SchemaConfig> schemas) throws IOException {
        log.info("Starting class reuse processing...");
        
        // Phase 1: Scan all generated classes
        List<ClassMetadata> allClasses = scanAllClasses(schemas);
        log.info("Scanned " + allClasses.size() + " classes");

        // Phase 2: Register classes and detect duplicates
        Map<ClassMetadata, ClassMetadata> duplicateMap = new HashMap<>();
        for (ClassMetadata metadata : allClasses) {
            ClassMetadata duplicate = detectionService.registerClass(metadata);
            if (duplicate != null && duplicate != metadata) {
                duplicateMap.put(metadata, duplicate);
            }
        }

        // Phase 3: Create shared package directory
        File sharedDir = new File(outputDirectory, sharedPackageName.replace('.', '/'));
        if (!duplicateMap.isEmpty() || hasVersionedClasses()) {
            sharedDir.mkdirs();
        }

        // Phase 4: Move duplicates to shared package
        Set<ClassMetadata> processedDuplicates = new HashSet<>();
        for (Map.Entry<ClassMetadata, ClassMetadata> entry : duplicateMap.entrySet()) {
            ClassMetadata duplicate = entry.getValue();
            if (!processedDuplicates.contains(duplicate)) {
                moveToSharedPackage(duplicate, sharedDir);
                duplicate.setShared(true);
                processedDuplicates.add(duplicate);
            }
            // Mark the duplicate as shared
            entry.getKey().setShared(true);
        }

        // Phase 5: Handle versioned classes
        processVersionedClasses(allClasses, sharedDir);

        // Phase 6: Update import statements in all files
        updateAllImports(allClasses, duplicateMap);

        log.info("Class reuse processing completed");
    }

    /**
     * Scan all generated classes from all schemas
     */
    private List<ClassMetadata> scanAllClasses(List<SchemaConfig> schemas) throws IOException {
        List<ClassMetadata> allClasses = new ArrayList<>();
        
        for (SchemaConfig config : schemas) {
            if (!config.isEnableReuse()) {
                continue;
            }
            
            File schemaOutputDir = new File(outputDirectory, config.getPackageName().replace('.', '/'));
            if (schemaOutputDir.exists()) {
                List<ClassMetadata> classes = analyzer.scanDirectory(schemaOutputDir, config.getSchemaFile());
                allClasses.addAll(classes);
            }
        }
        
        return allClasses;
    }

    /**
     * Move a class to the shared package
     */
    private void moveToSharedPackage(ClassMetadata metadata, File sharedDir) throws IOException {
        File sourceFile = metadata.getSourceFile();
        if (sourceFile == null || !sourceFile.exists()) {
            log.warn("Source file not found for: " + metadata.getFullQualifiedName());
            return;
        }

        // Create target directory structure
        File targetFile = new File(sharedDir, sourceFile.getName());
        
        // Read and modify the source file
        JavaParser parser = new JavaParser();
        try (FileInputStream fis = new FileInputStream(sourceFile)) {
            CompilationUnit cu = parser.parse(fis).getResult().orElseThrow(() -> 
                new IOException("Failed to parse Java file: " + sourceFile.getAbsolutePath()));
            
            // Update package declaration
            cu.setPackageDeclaration(sharedPackageName);
            
            // Write to target location
            targetFile.getParentFile().mkdirs();
            try (FileWriter writer = new FileWriter(targetFile)) {
                writer.write(cu.toString());
            }
            
            // Update metadata
            metadata.setPackageName(sharedPackageName);
            metadata.setSourceFile(targetFile);
            
            log.info("Moved class " + metadata.getClassName() + " to shared package: " + sharedPackageName);
            
            // Delete original file if it's different from target
            if (!sourceFile.equals(targetFile)) {
                sourceFile.delete();
            }
        }
    }

    /**
     * Process versioned classes (same name, different structure)
     */
    private void processVersionedClasses(List<ClassMetadata> allClasses, File sharedDir) throws IOException {
        Map<String, List<ClassMetadata>> classesByName = allClasses.stream()
            .collect(Collectors.groupingBy(ClassMetadata::getClassName));

        for (Map.Entry<String, List<ClassMetadata>> entry : classesByName.entrySet()) {
            List<ClassMetadata> versions = entry.getValue();
            if (versions.size() > 1) {
                // Check if they have different hashes (different structures)
                Set<String> hashes = versions.stream()
                    .map(ClassMetadata::getContentHash)
                    .collect(Collectors.toSet());
                
                if (hashes.size() > 1) {
                    // Different structures - need versioning
                    log.info("Found " + versions.size() + " versions of class " + entry.getKey());
                    
                    for (ClassMetadata version : versions) {
                        if (version.getVersion() > 1) {
                            createVersionedClass(version, sharedDir);
                        }
                    }
                }
            }
        }
    }

    /**
     * Create a versioned class (e.g., PersonV2)
     */
    private void createVersionedClass(ClassMetadata metadata, File sharedDir) throws IOException {
        File sourceFile = metadata.getSourceFile();
        if (sourceFile == null || !sourceFile.exists()) {
            return;
        }

        String versionedClassName = metadata.getVersionedClassName();
        File targetFile = new File(sharedDir, versionedClassName + ".java");

        JavaParser parser = new JavaParser();
        try (FileInputStream fis = new FileInputStream(sourceFile)) {
            CompilationUnit cu = parser.parse(fis).getResult().orElseThrow(() -> 
                new IOException("Failed to parse Java file: " + sourceFile.getAbsolutePath()));
            
            // Update class name
            cu.findAll(com.github.javaparser.ast.body.ClassOrInterfaceDeclaration.class).forEach(cls -> {
                if (cls.getNameAsString().equals(metadata.getClassName())) {
                    cls.setName(versionedClassName);
                }
            });
            
            // Update package
            cu.setPackageDeclaration(sharedPackageName);
            
            // Write versioned class
            targetFile.getParentFile().mkdirs();
            try (FileWriter writer = new FileWriter(targetFile)) {
                writer.write(cu.toString());
            }
            
            metadata.setClassName(versionedClassName);
            metadata.setPackageName(sharedPackageName);
            metadata.setSourceFile(targetFile);
            metadata.setVersioned(true);
            
            log.info("Created versioned class: " + versionedClassName);
            
            // Delete original if different
            if (!sourceFile.equals(targetFile)) {
                sourceFile.delete();
            }
        }
    }

    /**
     * Update import statements in all Java files
     */
    private void updateAllImports(List<ClassMetadata> allClasses, Map<ClassMetadata, ClassMetadata> duplicateMap) {
        // Build mapping of old package.class -> new package.class
        Map<String, String> importMapping = new HashMap<>();
        
        for (Map.Entry<ClassMetadata, ClassMetadata> entry : duplicateMap.entrySet()) {
            ClassMetadata original = entry.getKey();
            ClassMetadata duplicate = entry.getValue();
            
            String oldImport = original.getPackageName() + "." + original.getClassName();
            String newImport = duplicate.getPackageName() + "." + duplicate.getClassName();
            importMapping.put(oldImport, newImport);
        }
        
        // Also add versioned class mappings
        for (ClassMetadata metadata : allClasses) {
            if (metadata.isVersioned() && metadata.getVersion() > 1) {
                String oldImport = metadata.getPackageName() + "." + metadata.getClassName();
                String newImport = sharedPackageName + "." + metadata.getVersionedClassName();
                importMapping.put(oldImport, newImport);
            }
        }

        // Update all Java files
        try {
            Files.walk(outputDirectory.toPath())
                .filter(Files::isRegularFile)
                .filter(path -> path.toString().endsWith(".java"))
                .forEach(path -> {
                    try {
                        updateImportsInFile(path.toFile(), importMapping);
                    } catch (IOException e) {
                        log.warn("Failed to update imports in: " + path, e);
                    }
                });
        } catch (IOException e) {
            log.error("Error updating imports", e);
        }
    }

    /**
     * Update import statements in a single file
     */
    private void updateImportsInFile(File javaFile, Map<String, String> importMapping) throws IOException {
        if (importMapping.isEmpty()) {
            return;
        }

        JavaParser parser = new JavaParser();
        try (FileInputStream fis = new FileInputStream(javaFile)) {
            CompilationUnit cu = parser.parse(fis).getResult().orElseThrow(() -> 
                new IOException("Failed to parse Java file: " + javaFile.getAbsolutePath()));
            
            boolean modified = false;
            NodeList<ImportDeclaration> imports = cu.getImports();
            
            for (ImportDeclaration imp : imports) {
                String importName = imp.getNameAsString();
                String newImport = importMapping.get(importName);
                
                if (newImport != null && !newImport.equals(importName)) {
                    imp.setName(new Name(newImport));
                    modified = true;
                }
            }
            
            if (modified) {
                try (FileWriter writer = new FileWriter(javaFile)) {
                    writer.write(cu.toString());
                }
                log.debug("Updated imports in: " + javaFile.getName());
            }
        }
    }

    /**
     * Check if there are any versioned classes
     */
    private boolean hasVersionedClasses() {
        return detectionService.getVersionedClasses().size() > 0;
    }

    /**
     * Get duplicate detection service (for reporting)
     */
    public DuplicateDetectionService getDetectionService() {
        return detectionService;
    }
}
