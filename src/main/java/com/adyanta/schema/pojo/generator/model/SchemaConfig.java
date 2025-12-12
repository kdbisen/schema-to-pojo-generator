package com.adyanta.schema.pojo.generator.model;

/**
 * Configuration model for schema-to-POJO conversion
 */
public class SchemaConfig {

    /**
     * Path to the schema file (relative to project root)
     */
    private String schemaFile;

    /**
     * Type of schema: "xsd" or "json"
     */
    private String type;

    /**
     * Target package name for generated POJOs
     */
    private String packageName;

    /**
     * Optional: Custom output directory (relative to outputDirectory)
     * If not specified, uses packageName structure
     */
    private String outputPath;

    /**
     * Optional: Additional options for XSD conversion
     */
    private XsdOptions xsdOptions;

    /**
     * Optional: Additional options for JSON Schema conversion
     */
    private JsonOptions jsonOptions;

    /**
     * Optional: Generate XPath mapping file for XSD schemas
     */
    private boolean generateXPathMapping = true;

    /**
     * Optional: XPath mapping file format (json, yaml, xml)
     */
    private String xPathMappingFormat = "json";

    /**
     * Optional: XPath mapping output file name (relative to outputDirectory)
     */
    private String xPathMappingFile = "xpath-mapping.json";

    /**
     * Optional: Include namespace information in XPath mapping
     */
    private boolean includeNamespaces = true;

    /**
     * Optional: Custom class name prefix
     */
    private String classNamePrefix = "";

    /**
     * Optional: Custom class name suffix
     */
    private String classNameSuffix = "";

    /**
     * Optional: Generate additional metadata files
     */
    private boolean generateMetadata = true;

    /**
     * Optional: Enable class reuse for this schema (default: true)
     */
    private boolean enableReuse = true;

    /**
     * Optional: Explicit version number for this schema (for versioning)
     */
    private Integer version;

    public String getSchemaFile() {
        return schemaFile;
    }

    public void setSchemaFile(String schemaFile) {
        this.schemaFile = schemaFile;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public String getOutputPath() {
        return outputPath;
    }

    public void setOutputPath(String outputPath) {
        this.outputPath = outputPath;
    }

    public XsdOptions getXsdOptions() {
        return xsdOptions;
    }

    public void setXsdOptions(XsdOptions xsdOptions) {
        this.xsdOptions = xsdOptions;
    }

    public JsonOptions getJsonOptions() {
        return jsonOptions;
    }

    public void setJsonOptions(JsonOptions jsonOptions) {
        this.jsonOptions = jsonOptions;
    }

    public static class XsdOptions {
        private boolean generateAnnotations = true;
        private boolean generateToString = false;
        private boolean generateEqualsAndHashCode = false;
        private String encoding = "UTF-8";
        private boolean noValidation = false;

        public boolean isGenerateAnnotations() {
            return generateAnnotations;
        }

        public void setGenerateAnnotations(boolean generateAnnotations) {
            this.generateAnnotations = generateAnnotations;
        }

        public boolean isGenerateToString() {
            return generateToString;
        }

        public void setGenerateToString(boolean generateToString) {
            this.generateToString = generateToString;
        }

        public boolean isGenerateEqualsAndHashCode() {
            return generateEqualsAndHashCode;
        }

        public void setGenerateEqualsAndHashCode(boolean generateEqualsAndHashCode) {
            this.generateEqualsAndHashCode = generateEqualsAndHashCode;
        }

        public String getEncoding() {
            return encoding;
        }

        public void setEncoding(String encoding) {
            this.encoding = encoding;
        }

        public boolean isNoValidation() {
            return noValidation;
        }

        public void setNoValidation(boolean noValidation) {
            this.noValidation = noValidation;
        }
    }

    public static class JsonOptions {
        private boolean usePrimitives = false;
        private boolean useLongIntegers = false;
        private boolean useDoubleNumbers = false;
        private boolean includeHashCodeAndEquals = false;
        private boolean includeToString = false;
        private boolean useBigDecimals = false;
        private boolean useJodaDates = false;
        private boolean useJava8Dates = true;
        private boolean useOptionalForGetters = false;
        private boolean generateBuilders = false;
        private String dateFormat = "yyyy-MM-dd";
        private String dateTimeFormat = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";

        public boolean isUsePrimitives() {
            return usePrimitives;
        }

        public void setUsePrimitives(boolean usePrimitives) {
            this.usePrimitives = usePrimitives;
        }

        public boolean isUseLongIntegers() {
            return useLongIntegers;
        }

        public void setUseLongIntegers(boolean useLongIntegers) {
            this.useLongIntegers = useLongIntegers;
        }

        public boolean isUseDoubleNumbers() {
            return useDoubleNumbers;
        }

        public void setUseDoubleNumbers(boolean useDoubleNumbers) {
            this.useDoubleNumbers = useDoubleNumbers;
        }

        public boolean isIncludeHashCodeAndEquals() {
            return includeHashCodeAndEquals;
        }

        public void setIncludeHashCodeAndEquals(boolean includeHashCodeAndEquals) {
            this.includeHashCodeAndEquals = includeHashCodeAndEquals;
        }

        public boolean isIncludeToString() {
            return includeToString;
        }

        public void setIncludeToString(boolean includeToString) {
            this.includeToString = includeToString;
        }

        public boolean isUseBigDecimals() {
            return useBigDecimals;
        }

        public void setUseBigDecimals(boolean useBigDecimals) {
            this.useBigDecimals = useBigDecimals;
        }

        public boolean isUseJodaDates() {
            return useJodaDates;
        }

        public void setUseJodaDates(boolean useJodaDates) {
            this.useJodaDates = useJodaDates;
        }

        public boolean isUseJava8Dates() {
            return useJava8Dates;
        }

        public void setUseJava8Dates(boolean useJava8Dates) {
            this.useJava8Dates = useJava8Dates;
        }

        public boolean isUseOptionalForGetters() {
            return useOptionalForGetters;
        }

        public void setUseOptionalForGetters(boolean useOptionalForGetters) {
            this.useOptionalForGetters = useOptionalForGetters;
        }

        public boolean isGenerateBuilders() {
            return generateBuilders;
        }

        public void setGenerateBuilders(boolean generateBuilders) {
            this.generateBuilders = generateBuilders;
        }

        public String getDateFormat() {
            return dateFormat;
        }

        public void setDateFormat(String dateFormat) {
            this.dateFormat = dateFormat;
        }

        public String getDateTimeFormat() {
            return dateTimeFormat;
        }

        public void setDateTimeFormat(String dateTimeFormat) {
            this.dateTimeFormat = dateTimeFormat;
        }
    }

    public boolean isGenerateXPathMapping() {
        return generateXPathMapping;
    }

    public void setGenerateXPathMapping(boolean generateXPathMapping) {
        this.generateXPathMapping = generateXPathMapping;
    }

    public String getXPathMappingFormat() {
        return xPathMappingFormat;
    }

    public void setXPathMappingFormat(String xPathMappingFormat) {
        this.xPathMappingFormat = xPathMappingFormat;
    }

    public String getXPathMappingFile() {
        return xPathMappingFile;
    }

    public void setXPathMappingFile(String xPathMappingFile) {
        this.xPathMappingFile = xPathMappingFile;
    }

    public boolean isIncludeNamespaces() {
        return includeNamespaces;
    }

    public void setIncludeNamespaces(boolean includeNamespaces) {
        this.includeNamespaces = includeNamespaces;
    }

    public String getClassNamePrefix() {
        return classNamePrefix;
    }

    public void setClassNamePrefix(String classNamePrefix) {
        this.classNamePrefix = classNamePrefix;
    }

    public String getClassNameSuffix() {
        return classNameSuffix;
    }

    public void setClassNameSuffix(String classNameSuffix) {
        this.classNameSuffix = classNameSuffix;
    }

    public boolean isGenerateMetadata() {
        return generateMetadata;
    }

    public void setGenerateMetadata(boolean generateMetadata) {
        this.generateMetadata = generateMetadata;
    }

    public boolean isEnableReuse() {
        return enableReuse;
    }

    public void setEnableReuse(boolean enableReuse) {
        this.enableReuse = enableReuse;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}
