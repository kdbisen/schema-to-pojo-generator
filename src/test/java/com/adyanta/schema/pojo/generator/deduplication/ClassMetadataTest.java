package com.adyanta.schema.pojo.generator.deduplication;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClassMetadataTest {

    @Test
    void testClassMetadataCreation() {
        ClassMetadata metadata = new ClassMetadata();
        metadata.setClassName("Person");
        metadata.setPackageName("com.example");
        metadata.setFieldCount(3);
        metadata.setVersion(1);
        metadata.setContentHash("abc123");

        assertEquals("Person", metadata.getClassName());
        assertEquals("com.example", metadata.getPackageName());
        assertEquals("com.example.Person", metadata.getFullQualifiedName());
        assertEquals(3, metadata.getFieldCount());
        assertEquals(1, metadata.getVersion());
        assertEquals("abc123", metadata.getContentHash());
    }

    @Test
    void testVersionedClassName() {
        ClassMetadata metadata = new ClassMetadata();
        metadata.setClassName("Person");
        metadata.setVersion(2);
        metadata.setVersioned(true);

        assertEquals("PersonV2", metadata.getVersionedClassName());
    }

    @Test
    void testVersionedClassNameFirstVersion() {
        ClassMetadata metadata = new ClassMetadata();
        metadata.setClassName("Person");
        metadata.setVersion(1);
        metadata.setVersioned(false);

        assertEquals("Person", metadata.getVersionedClassName());
    }

    @Test
    void testFieldInfo() {
        ClassMetadata.FieldInfo field = new ClassMetadata.FieldInfo("name", "String");
        field.setRequired(true);
        field.setModifiers("private");

        assertEquals("name", field.getName());
        assertEquals("String", field.getType());
        assertTrue(field.isRequired());
        assertEquals("private", field.getModifiers());
    }

    @Test
    void testFieldsList() {
        ClassMetadata metadata = new ClassMetadata();
        List<ClassMetadata.FieldInfo> fields = new ArrayList<>();
        fields.add(new ClassMetadata.FieldInfo("name", "String"));
        fields.add(new ClassMetadata.FieldInfo("age", "int"));

        metadata.setFields(fields);

        assertEquals(2, metadata.getFieldCount());
        assertEquals(2, metadata.getFields().size());
    }

    @Test
    void testEqualsAndHashCode() {
        ClassMetadata metadata1 = new ClassMetadata();
        metadata1.setContentHash("hash123");

        ClassMetadata metadata2 = new ClassMetadata();
        metadata2.setContentHash("hash123");

        ClassMetadata metadata3 = new ClassMetadata();
        metadata3.setContentHash("hash456");

        assertEquals(metadata1, metadata2);
        assertNotEquals(metadata1, metadata3);
        assertEquals(metadata1.hashCode(), metadata2.hashCode());
    }
}
