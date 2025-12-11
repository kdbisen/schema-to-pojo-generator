package com.adyanta.schema.pojo.generator.converter;

import com.adyanta.schema.pojo.generator.model.SchemaConfig;
import com.sun.codemodel.JCodeModel;
import org.apache.maven.plugin.logging.Log;
import org.jsonschema2pojo.*;
import org.jsonschema2pojo.rules.RuleFactory;

import java.io.File;
import java.io.IOException;
import java.net.URL;

/**
 * Converter for JSON Schema files to Java POJOs using jsonschema2pojo
 */
public class JsonSchemaConverter {

    public void convert(File schemaFile, File outputDirectory, SchemaConfig config, Log log) 
            throws Exception {
        log.info("Converting JSON Schema file: " + schemaFile.getName());
        log.info("Output directory: " + outputDirectory.getAbsolutePath());
        log.info("Target package: " + config.getPackageName());

        // Create code model
        JCodeModel codeModel = new JCodeModel();

        // Create generation config
        GenerationConfig generationConfig = createGenerationConfig(config, log);

        // Create schema mapper
        SchemaMapper mapper = new SchemaMapper(
            new RuleFactory(generationConfig, new Jackson2Annotator(generationConfig), new SchemaStore()),
            new SchemaGenerator()
        );

        try {
            // Convert schema to POJOs
            mapper.generate(
                codeModel,
                config.getPackageName() != null ? config.getPackageName() : "generated",
                schemaFile.toURI().toURL()
            );

            // Build the code model to generate Java files
            codeModel.build(outputDirectory);

            log.info("Successfully generated POJOs from JSON Schema");
        } catch (IOException e) {
            throw new Exception("IO error during JSON Schema conversion: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new Exception("Error during JSON Schema conversion: " + e.getMessage(), e);
        }
    }

    private GenerationConfig createGenerationConfig(SchemaConfig config, Log log) {
        return new GenerationConfig() {
            @Override
            public boolean isGenerateBuilders() {
                return config.getJsonOptions() != null && 
                       config.getJsonOptions().isGenerateBuilders();
            }

            @Override
            public boolean isUsePrimitives() {
                return config.getJsonOptions() != null && 
                       config.getJsonOptions().isUsePrimitives();
            }

            @Override
            public boolean isUseLongIntegers() {
                return config.getJsonOptions() != null && 
                       config.getJsonOptions().isUseLongIntegers();
            }

            @Override
            public boolean isUseDoubleNumbers() {
                return config.getJsonOptions() != null && 
                       config.getJsonOptions().isUseDoubleNumbers();
            }

            @Override
            public boolean isIncludeHashCodeAndEquals() {
                return config.getJsonOptions() != null && 
                       config.getJsonOptions().isIncludeHashCodeAndEquals();
            }

            @Override
            public boolean isIncludeToString() {
                return config.getJsonOptions() != null && 
                       config.getJsonOptions().isIncludeToString();
            }

            @Override
            public boolean isUseBigDecimals() {
                return config.getJsonOptions() != null && 
                       config.getJsonOptions().isUseBigDecimals();
            }

            @Override
            public boolean isUseJodaDates() {
                return config.getJsonOptions() != null && 
                       config.getJsonOptions().isUseJodaDates();
            }

            @Override
            public boolean isUseJava8Dates() {
                return config.getJsonOptions() != null && 
                       (config.getJsonOptions() == null || config.getJsonOptions().isUseJava8Dates());
            }

            @Override
            public boolean isUseOptionalForGetters() {
                return config.getJsonOptions() != null && 
                       config.getJsonOptions().isUseOptionalForGetters();
            }

            @Override
            public String getDateFormat() {
                return config.getJsonOptions() != null ? 
                       config.getJsonOptions().getDateFormat() : "yyyy-MM-dd";
            }

            @Override
            public String getDateTimeFormat() {
                return config.getJsonOptions() != null ? 
                       config.getJsonOptions().getDateTimeFormat() : "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
            }

            @Override
            public AnnotationStyle getAnnotationStyle() {
                return AnnotationStyle.JACKSON2;
            }

            @Override
            public boolean isIncludeAdditionalProperties() {
                return true;
            }

            @Override
            public boolean isIncludeGetters() {
                return true;
            }

            @Override
            public boolean isIncludeSetters() {
                return true;
            }

            @Override
            public boolean isIncludeConstructors() {
                return true;
            }

            @Override
            public boolean isIncludeRequiredPropertiesConstructor() {
                return false;
            }

            @Override
            public boolean isIncludeAllPropertiesConstructor() {
                return false;
            }

            @Override
            public boolean isIncludeCopyConstructor() {
                return false;
            }

            @Override
            public boolean isSerializable() {
                return false;
            }

            @Override
            public File getOutputDirectory() {
                return null; // Not used in this context
            }

            @Override
            public SourceType getSourceType() {
                return SourceType.JSONSCHEMA;
            }

            @Override
            public char[] getPropertyWordDelimiters() {
                return new char[]{'-', '_'};
            }

            @Override
            public boolean isUseBigIntegers() {
                return false;
            }

            @Override
            public boolean isUseInnerClassBuilders() {
                return false;
            }

            @Override
            public boolean isIncludeJsr303Annotations() {
                return false;
            }

            @Override
            public boolean isIncludeJsr305Annotations() {
                return false;
            }

            @Override
            public boolean isUseTitleAsClassname() {
                return false;
            }

            @Override
            public String getTargetVersion() {
                return "21";
            }

            @Override
            public String getPropertyNameMethod() {
                return null;
            }

            @Override
            public boolean isRemoveOldOutput() {
                return false;
            }

            @Override
            public String getOutputEncoding() {
                return "UTF-8";
            }

            @Override
            public boolean isUseJodaLocalTimes() {
                return false;
            }

            @Override
            public boolean isUseJodaLocalDates() {
                return false;
            }

            @Override
            public boolean isParcelable() {
                return false;
            }

            @Override
            public boolean isUseAndroidParcelable() {
                return false;
            }

            @Override
            public boolean isInitializeCollections() {
                return true;
            }

            @Override
            public String getClassNamePrefix() {
                return "";
            }

            @Override
            public String getClassNameSuffix() {
                return "";
            }

            @Override
            public String[] getFileExtensions() {
                return new String[]{"json"};
            }

            @Override
            public boolean isIncludeTypeInfo() {
                return false;
            }

            @Override
            public boolean isIncludeTypeInfoDefault() {
                return false;
            }

            @Override
            public String getCustomDatePattern() {
                return null;
            }

            @Override
            public String getCustomDateTimePattern() {
                return null;
            }

            @Override
            public String getRefFragmentPathDelimiters() {
                return "#/.";
            }

            @Override
            public boolean isFormatDateTimes() {
                return true;
            }

            @Override
            public boolean isFormatDates() {
                return true;
            }

            @Override
            public boolean isUseBigDecimalsForDecimals() {
                return config.getJsonOptions() != null && 
                       config.getJsonOptions().isUseBigDecimals();
            }
        };
    }
}
