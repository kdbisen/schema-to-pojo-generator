package com.adyanta.schema.pojo.generator.deduplication;

import org.apache.maven.plugin.logging.Log;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collection;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class DuplicateDetectionServiceTest {

    @Mock
    private Log log;

    private DuplicateDetectionService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new DuplicateDetectionService(log);
    }

    @Test
    void testRegisterExactDuplicate() {
        ClassMetadata metadata1 = createMetadata("Person", "hash123", 1);
        ClassMetadata metadata2 = createMetadata("Person", "hash123", 1);

        ClassMetadata result1 = service.registerClass(metadata1);
        ClassMetadata result2 = service.registerClass(metadata2);

        assertNull(result1); // First registration returns null
        assertNotNull(result2); // Second registration returns duplicate
        assertEquals(metadata1, result2);
    }

    @Test
    void testRegisterDifferentHash() {
        ClassMetadata metadata1 = createMetadata("Person", "hash123", 1);
        ClassMetadata metadata2 = createMetadata("Person", "hash456", 1);

        ClassMetadata result1 = service.registerClass(metadata1);
        ClassMetadata result2 = service.registerClass(metadata2);

        assertNull(result1);
        assertNull(result2); // Different hash, no duplicate
        assertTrue(metadata2.isVersioned());
        assertEquals(2, metadata2.getVersion());
    }

    @Test
    void testFindDuplicate() {
        ClassMetadata metadata = createMetadata("Person", "hash123", 1);
        service.registerClass(metadata);

        ClassMetadata found = service.findDuplicate("Person", "hash123");
        assertNotNull(found);
        assertEquals(metadata, found);
    }

    @Test
    void testGetVersionForClass() {
        ClassMetadata metadata1 = createMetadata("Person", "hash123", 1);
        service.registerClass(metadata1);

        int version1 = service.getVersionForClass("Person", "hash123");
        assertEquals(1, version1);

        int version2 = service.getVersionForClass("Person", "hash456");
        assertEquals(2, version2);
    }

    @Test
    void testGetStatistics() {
        ClassMetadata metadata1 = createMetadata("Person", "hash123", 1);
        ClassMetadata metadata2 = createMetadata("Person", "hash123", 1); // Duplicate
        ClassMetadata metadata3 = createMetadata("Address", "hash456", 1);

        service.registerClass(metadata1);
        service.registerClass(metadata2);
        service.registerClass(metadata3);

        DuplicateDetectionService.DuplicateStats stats = service.getStatistics();
        assertEquals(2, stats.getTotalClasses());
        assertEquals(1, stats.getReusedClasses());
    }

    @Test
    void testGetAllClasses() {
        ClassMetadata metadata1 = createMetadata("Person", "hash123", 1);
        ClassMetadata metadata2 = createMetadata("Address", "hash456", 1);

        service.registerClass(metadata1);
        service.registerClass(metadata2);

        Collection<ClassMetadata> allClasses = service.getAllClasses();
        assertEquals(2, allClasses.size());
    }

    @Test
    void testClear() {
        ClassMetadata metadata = createMetadata("Person", "hash123", 1);
        service.registerClass(metadata);

        service.clear();

        assertEquals(0, service.getAllClasses().size());
    }

    private ClassMetadata createMetadata(String className, String hash, int version) {
        ClassMetadata metadata = new ClassMetadata();
        metadata.setClassName(className);
        metadata.setPackageName("com.example");
        metadata.setContentHash(hash);
        metadata.setVersion(version);
        return metadata;
    }
}
