package com.adyanta.schema.pojo.generator.deduplication;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.apache.maven.plugin.logging.Log;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Generates reports about class reuse and versioning
 */
public class ReuseReportGenerator {

    private final Log log;
    private final ObjectMapper objectMapper;

    public ReuseReportGenerator(Log log) {
        this.log = log;
        this.objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    /**
     * Generate reuse report
     */
    public void generateReport(DuplicateDetectionService detectionService, File outputFile) throws IOException {
        DuplicateDetectionService.DuplicateStats stats = detectionService.getStatistics();
        
        ReportData report = new ReportData();
        report.setTimestamp(new Date());
        report.setStatistics(stats);
        
        // Collect reused classes
        List<ClassMetadata> reused = detectionService.getReusedClasses();
        report.setReusedClasses(convertToReportClasses(reused));
        
        // Collect versioned classes
        List<ClassMetadata> versioned = detectionService.getVersionedClasses();
        report.setVersionedClasses(convertToReportClasses(versioned));
        
        // Group classes by name for version mapping
        Map<String, List<ClassInfo>> versionMap = new HashMap<>();
        for (ClassMetadata metadata : versioned) {
            String baseName = metadata.getClassName().replaceAll("V\\d+$", "");
            versionMap.computeIfAbsent(baseName, k -> new ArrayList<>())
                .add(convertToReportClass(metadata));
        }
        report.setVersionMapping(versionMap);
        
        // Write report
        outputFile.getParentFile().mkdirs();
        objectMapper.writeValue(outputFile, report);
        
        log.info("Reuse report generated: " + outputFile.getAbsolutePath());
    }

    private List<ClassInfo> convertToReportClasses(List<ClassMetadata> metadataList) {
        return metadataList.stream()
            .map(this::convertToReportClass)
            .collect(Collectors.toList());
    }

    private ClassInfo convertToReportClass(ClassMetadata metadata) {
        ClassInfo info = new ClassInfo();
        info.setClassName(metadata.getClassName());
        info.setPackageName(metadata.getPackageName());
        info.setFullQualifiedName(metadata.getFullQualifiedName());
        info.setVersion(metadata.getVersion());
        info.setFieldCount(metadata.getFieldCount());
        info.setContentHash(metadata.getContentHash());
        info.setSchemaSource(metadata.getSchemaSource());
        info.setShared(metadata.isShared());
        info.setVersioned(metadata.isVersioned());
        return info;
    }

    /**
     * Report data structure
     */
    public static class ReportData {
        private Date timestamp;
        private DuplicateDetectionService.DuplicateStats statistics;
        private List<ClassInfo> reusedClasses;
        private List<ClassInfo> versionedClasses;
        private Map<String, List<ClassInfo>> versionMapping;

        public Date getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(Date timestamp) {
            this.timestamp = timestamp;
        }

        public DuplicateDetectionService.DuplicateStats getStatistics() {
            return statistics;
        }

        public void setStatistics(DuplicateDetectionService.DuplicateStats statistics) {
            this.statistics = statistics;
        }

        public List<ClassInfo> getReusedClasses() {
            return reusedClasses;
        }

        public void setReusedClasses(List<ClassInfo> reusedClasses) {
            this.reusedClasses = reusedClasses;
        }

        public List<ClassInfo> getVersionedClasses() {
            return versionedClasses;
        }

        public void setVersionedClasses(List<ClassInfo> versionedClasses) {
            this.versionedClasses = versionedClasses;
        }

        public Map<String, List<ClassInfo>> getVersionMapping() {
            return versionMapping;
        }

        public void setVersionMapping(Map<String, List<ClassInfo>> versionMapping) {
            this.versionMapping = versionMapping;
        }
    }

    /**
     * Class information for report
     */
    public static class ClassInfo {
        private String className;
        private String packageName;
        private String fullQualifiedName;
        private int version;
        private int fieldCount;
        private String contentHash;
        private String schemaSource;
        private boolean shared;
        private boolean versioned;

        public String getClassName() {
            return className;
        }

        public void setClassName(String className) {
            this.className = className;
        }

        public String getPackageName() {
            return packageName;
        }

        public void setPackageName(String packageName) {
            this.packageName = packageName;
        }

        public String getFullQualifiedName() {
            return fullQualifiedName;
        }

        public void setFullQualifiedName(String fullQualifiedName) {
            this.fullQualifiedName = fullQualifiedName;
        }

        public int getVersion() {
            return version;
        }

        public void setVersion(int version) {
            this.version = version;
        }

        public int getFieldCount() {
            return fieldCount;
        }

        public void setFieldCount(int fieldCount) {
            this.fieldCount = fieldCount;
        }

        public String getContentHash() {
            return contentHash;
        }

        public void setContentHash(String contentHash) {
            this.contentHash = contentHash;
        }

        public String getSchemaSource() {
            return schemaSource;
        }

        public void setSchemaSource(String schemaSource) {
            this.schemaSource = schemaSource;
        }

        public boolean isShared() {
            return shared;
        }

        public void setShared(boolean shared) {
            this.shared = shared;
        }

        public boolean isVersioned() {
            return versioned;
        }

        public void setVersioned(boolean versioned) {
            this.versioned = versioned;
        }
    }
}
