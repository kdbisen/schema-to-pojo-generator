package com.adyanta.schema.pojo.generator;

import com.adyanta.schema.pojo.generator.converter.JsonSchemaConverter;
import com.adyanta.schema.pojo.generator.converter.XsdConverter;
import com.adyanta.schema.pojo.generator.model.SchemaConfig;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.List;

/**
 * Maven Mojo for generating POJOs from XSD and JSON Schema files.
 * 
 * Usage:
 * mvn schema-pojo:generate
 */
@Mojo(name = "generate", defaultPhase = org.apache.maven.plugins.annotations.LifecyclePhase.GENERATE_SOURCES)
public class SchemaToPojoMojo extends AbstractMojo {

    private static final Logger logger = LoggerFactory.getLogger(SchemaToPojoMojo.class);

    /**
     * Base directory of the project
     */
    @Parameter(defaultValue = "${project.basedir}", readonly = true)
    private File basedir;

    /**
     * Output directory for generated Java files
     */
    @Parameter(defaultValue = "${project.build.directory}/generated-sources/schema-pojo", required = true)
    private File outputDirectory;

    /**
     * List of schema configurations
     */
    @Parameter(required = true)
    private List<SchemaConfig> schemas;

    /**
     * Skip execution if set to true
     */
    @Parameter(defaultValue = "false", property = "schema.pojo.skip")
    private boolean skip;

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        if (skip) {
            getLog().info("Skipping schema-to-pojo generation");
            return;
        }

        if (schemas == null || schemas.isEmpty()) {
            getLog().warn("No schema configurations found. Skipping generation.");
            return;
        }

        getLog().info("Starting schema-to-pojo generation...");
        getLog().info("Output directory: " + outputDirectory.getAbsolutePath());

        // Create output directory if it doesn't exist
        if (!outputDirectory.exists()) {
            outputDirectory.mkdirs();
        }

        XsdConverter xsdConverter = new XsdConverter();
        JsonSchemaConverter jsonSchemaConverter = new JsonSchemaConverter();

        for (SchemaConfig config : schemas) {
            try {
                getLog().info("Processing schema: " + config.getSchemaFile());
                
                File schemaFile = new File(basedir, config.getSchemaFile());
                if (!schemaFile.exists()) {
                    throw new MojoExecutionException(
                        "Schema file not found: " + schemaFile.getAbsolutePath()
                    );
                }

                File targetOutputDir = new File(outputDirectory, config.getPackageName().replace('.', '/'));
                targetOutputDir.mkdirs();

                String schemaType = config.getType().toLowerCase();
                
                if ("xsd".equals(schemaType) || "xml".equals(schemaType)) {
                    xsdConverter.convert(schemaFile, targetOutputDir, config, getLog());
                } else if ("json".equals(schemaType) || "jsonschema".equals(schemaType)) {
                    jsonSchemaConverter.convert(schemaFile, targetOutputDir, config, getLog());
                } else {
                    throw new MojoExecutionException(
                        "Unsupported schema type: " + config.getType() + ". Supported types: xsd, json"
                    );
                }
                
                // Generate metadata if enabled
                if (config.isGenerateMetadata()) {
                    getLog().info("Metadata generation enabled for: " + config.getSchemaFile());
                    // Additional metadata can be generated here
                }

                getLog().info("Successfully generated POJOs for: " + config.getSchemaFile());
            } catch (Exception e) {
                throw new MojoExecutionException(
                    "Error processing schema: " + config.getSchemaFile(), e
                );
            }
        }

        getLog().info("Schema-to-pojo generation completed successfully!");
    }
}
