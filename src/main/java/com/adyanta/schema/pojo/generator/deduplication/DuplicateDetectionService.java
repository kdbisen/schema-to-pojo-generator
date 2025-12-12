package com.adyanta.schema.pojo.generator.deduplication;

import org.apache.maven.plugin.logging.Log;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Service for detecting duplicate classes across schemas using content hash
 */
public class DuplicateDetectionService {

    private final Log log;
    
    // Map of content hash -> ClassMetadata (first occurrence)
    private final Map<String, ClassMetadata> hashRegistry = new ConcurrentHashMap<>();
    
    // Map of className -> List of versions (for versioning)
    private final Map<String, List<ClassMetadata>> classVersions = new ConcurrentHashMap<>();
    
    // Map of className -> latest version number
    private final Map<String, Integer> latestVersions = new ConcurrentHashMap<>();

    public DuplicateDetectionService(Log log) {
        this.log = log;
    }

    /**
     * Register a class and check for duplicates
     * 
     * @param metadata Class metadata to register
     * @return Existing metadata if duplicate found, null otherwise
     */
    public ClassMetadata registerClass(ClassMetadata metadata) {
        if (metadata == null || metadata.getContentHash() == null) {
            return null;
        }

        String hash = metadata.getContentHash();
        String className = metadata.getClassName();

        // Check for exact duplicate (same hash)
        ClassMetadata existing = hashRegistry.get(hash);
        if (existing != null) {
            log.info("Found exact duplicate: " + metadata.getFullQualifiedName() + 
                    " matches " + existing.getFullQualifiedName() + " (hash: " + hash.substring(0, 8) + "...)");
            return existing;
        }

        // Check for same class name but different structure (needs versioning)
        List<ClassMetadata> versions = classVersions.computeIfAbsent(className, k -> new ArrayList<>());
        
        // Check if any existing version has the same hash
        Optional<ClassMetadata> sameHashVersion = versions.stream()
            .filter(v -> hash.equals(v.getContentHash()))
            .findFirst();
        
        if (sameHashVersion.isPresent()) {
            log.info("Found duplicate with same name and hash: " + className);
            return sameHashVersion.get();
        }

        // New class or new version
        if (!versions.isEmpty()) {
            // Same name but different structure - needs versioning
            int nextVersion = getNextVersion(className);
            metadata.setVersion(nextVersion);
            metadata.setVersioned(true);
            log.info("Class " + className + " has different structure, creating version " + nextVersion);
        } else {
            // First occurrence
            metadata.setVersion(1);
        }

        // Register the class
        hashRegistry.put(hash, metadata);
        versions.add(metadata);
        latestVersions.put(className, metadata.getVersion());

        return null; // No duplicate found
    }

    /**
     * Find duplicate by class name and content hash
     */
    public ClassMetadata findDuplicate(String className, String contentHash) {
        if (contentHash == null) {
            return null;
        }

        // First check by hash (exact match)
        ClassMetadata byHash = hashRegistry.get(contentHash);
        if (byHash != null) {
            return byHash;
        }

        // Check versions of the same class name
        List<ClassMetadata> versions = classVersions.get(className);
        if (versions != null) {
            return versions.stream()
                .filter(v -> contentHash.equals(v.getContentHash()))
                .findFirst()
                .orElse(null);
        }

        return null;
    }

    /**
     * Get or determine version for a class
     */
    public int getVersionForClass(String className, String contentHash) {
        ClassMetadata existing = findDuplicate(className, contentHash);
        if (existing != null) {
            return existing.getVersion();
        }

        // Check if we have other versions of this class
        List<ClassMetadata> versions = classVersions.get(className);
        if (versions != null && !versions.isEmpty()) {
            // Check if any version has the same hash
            Optional<ClassMetadata> sameHash = versions.stream()
                .filter(v -> contentHash.equals(v.getContentHash()))
                .findFirst();
            
            if (sameHash.isPresent()) {
                return sameHash.get().getVersion();
            }
            
            // New version needed
            return getNextVersion(className);
        }

        return 1; // First version
    }

    /**
     * Get all registered classes
     */
    public Collection<ClassMetadata> getAllClasses() {
        return hashRegistry.values();
    }

    /**
     * Get all classes that are exact duplicates (reused)
     */
    public List<ClassMetadata> getReusedClasses() {
        return hashRegistry.values().stream()
            .filter(ClassMetadata::isShared)
            .collect(Collectors.toList());
    }

    /**
     * Get all versioned classes
     */
    public List<ClassMetadata> getVersionedClasses() {
        return hashRegistry.values().stream()
            .filter(ClassMetadata::isVersioned)
            .collect(Collectors.toList());
    }

    /**
     * Get statistics about duplicates
     */
    public DuplicateStats getStatistics() {
        DuplicateStats stats = new DuplicateStats();
        stats.setTotalClasses(hashRegistry.size());
        stats.setReusedClasses((int) hashRegistry.values().stream().filter(ClassMetadata::isShared).count());
        stats.setVersionedClasses((int) hashRegistry.values().stream().filter(ClassMetadata::isVersioned).count());
        stats.setUniqueClasses(hashRegistry.size() - stats.getReusedClasses());
        
        // Count classes with multiple versions
        long multiVersionCount = classVersions.values().stream()
            .filter(versions -> versions.size() > 1)
            .count();
        stats.setClassesWithVersions((int) multiVersionCount);
        
        return stats;
    }

    /**
     * Clear all registrations (for testing)
     */
    public void clear() {
        hashRegistry.clear();
        classVersions.clear();
        latestVersions.clear();
    }

    private int getNextVersion(String className) {
        int currentVersion = latestVersions.getOrDefault(className, 0);
        return currentVersion + 1;
    }

    /**
     * Statistics about duplicate detection
     */
    public static class DuplicateStats {
        private int totalClasses;
        private int uniqueClasses;
        private int reusedClasses;
        private int versionedClasses;
        private int classesWithVersions;

        public int getTotalClasses() {
            return totalClasses;
        }

        public void setTotalClasses(int totalClasses) {
            this.totalClasses = totalClasses;
        }

        public int getUniqueClasses() {
            return uniqueClasses;
        }

        public void setUniqueClasses(int uniqueClasses) {
            this.uniqueClasses = uniqueClasses;
        }

        public int getReusedClasses() {
            return reusedClasses;
        }

        public void setReusedClasses(int reusedClasses) {
            this.reusedClasses = reusedClasses;
        }

        public int getVersionedClasses() {
            return versionedClasses;
        }

        public void setVersionedClasses(int versionedClasses) {
            this.versionedClasses = versionedClasses;
        }

        public int getClassesWithVersions() {
            return classesWithVersions;
        }

        public void setClassesWithVersions(int classesWithVersions) {
            this.classesWithVersions = classesWithVersions;
        }
    }
}
