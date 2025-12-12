package com.adyanta.schema.pojo.generator.deduplication;

import java.io.File;
import java.util.List;
import java.util.Objects;

/**
 * Metadata for a generated Java class used for duplicate detection
 */
public class ClassMetadata {
    
    private String className;
    private String packageName;
    private String fullQualifiedName;
    private int fieldCount;
    private List<FieldInfo> fields;
    private String contentHash;
    private int version;
    private File sourceFile;
    private String schemaSource;
    private boolean isShared;
    private boolean isVersioned;

    public ClassMetadata() {
        this.version = 1;
        this.isShared = false;
        this.isVersioned = false;
    }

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
        if (fullQualifiedName == null && packageName != null && className != null) {
            fullQualifiedName = packageName + "." + className;
        }
        return fullQualifiedName;
    }

    public void setFullQualifiedName(String fullQualifiedName) {
        this.fullQualifiedName = fullQualifiedName;
    }

    public int getFieldCount() {
        return fieldCount;
    }

    public void setFieldCount(int fieldCount) {
        this.fieldCount = fieldCount;
    }

    public List<FieldInfo> getFields() {
        return fields;
    }

    public void setFields(List<FieldInfo> fields) {
        this.fields = fields;
        if (fields != null) {
            this.fieldCount = fields.size();
        }
    }

    public String getContentHash() {
        return contentHash;
    }

    public void setContentHash(String contentHash) {
        this.contentHash = contentHash;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public File getSourceFile() {
        return sourceFile;
    }

    public void setSourceFile(File sourceFile) {
        this.sourceFile = sourceFile;
    }

    public String getSchemaSource() {
        return schemaSource;
    }

    public void setSchemaSource(String schemaSource) {
        this.schemaSource = schemaSource;
    }

    public boolean isShared() {
        return isShared;
    }

    public void setShared(boolean shared) {
        isShared = shared;
    }

    public boolean isVersioned() {
        return isVersioned;
    }

    public void setVersioned(boolean versioned) {
        isVersioned = versioned;
    }

    /**
     * Get the versioned class name (e.g., PersonV2)
     */
    public String getVersionedClassName() {
        if (isVersioned && version > 1) {
            return className + "V" + version;
        }
        return className;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ClassMetadata that = (ClassMetadata) o;
        return Objects.equals(contentHash, that.contentHash);
    }

    @Override
    public int hashCode() {
        return Objects.hash(contentHash);
    }

    @Override
    public String toString() {
        return "ClassMetadata{" +
                "className='" + className + '\'' +
                ", packageName='" + packageName + '\'' +
                ", fieldCount=" + fieldCount +
                ", contentHash='" + contentHash + '\'' +
                ", version=" + version +
                ", isShared=" + isShared +
                ", isVersioned=" + isVersioned +
                '}';
    }

    /**
     * Information about a field in the class
     */
    public static class FieldInfo {
        private String name;
        private String type;
        private String modifiers;
        private boolean isRequired;

        public FieldInfo() {
        }

        public FieldInfo(String name, String type) {
            this.name = name;
            this.type = type;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getModifiers() {
            return modifiers;
        }

        public void setModifiers(String modifiers) {
            this.modifiers = modifiers;
        }

        public boolean isRequired() {
            return isRequired;
        }

        public void setRequired(boolean required) {
            isRequired = required;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            FieldInfo fieldInfo = (FieldInfo) o;
            return Objects.equals(name, fieldInfo.name) && Objects.equals(type, fieldInfo.type);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, type);
        }

        @Override
        public String toString() {
            return type + " " + name;
        }
    }
}
