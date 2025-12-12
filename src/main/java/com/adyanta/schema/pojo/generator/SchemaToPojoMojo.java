package com.adyanta.schema.pojo.generator;

import com.adyanta.schema.pojo.generator.converter.JsonSchemaConverter;
import com.adyanta.schema.pojo.generator.converter.XsdConverter;
import com.adyanta.schema.pojo.generator.deduplication.PostProcessor;
import com.adyanta.schema.pojo.generator.deduplication.ReuseReportGenerator;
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
    File basedir;

    /**
     * Output directory for generated Java files
     */
    @Parameter(defaultValue = "${project.build.directory}/generated-sources/schema-pojo", required = true)
    File outputDirectory;

    /**
     * List of schema configurations
     */
    @Parameter(required = true)
    List<SchemaConfig> schemas;

    /**
     * Skip execution if set to true
     */
    @Parameter(defaultValue = "false", property = "schema.pojo.skip")
    boolean skip;

    /**
     * Enable class reuse and deduplication (default: true)
     */
    @Parameter(defaultValue = "true", property = "schema.pojo.enableClassReuse")
    boolean enableClassReuse;

    /**
     * Shared package name for reused classes (default: "shared.generated")
     */
    @Parameter(defaultValue = "shared.generated", property = "schema.pojo.sharedPackageName")
    String sharedPackageName;

    /**
     * Generate reuse report file (default: true)
     */
    @Parameter(defaultValue = "true", property = "schema.pojo.generateReuseReport")
    boolean generateReuseReport;

    /**
     * Reuse report file name (default: "class-reuse-report.json")
     */
    @Parameter(defaultValue = "class-reuse-report.json", property = "schema.pojo.reuseReportFile")
    String reuseReportFile;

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

        // Phase 2: Post-process for class reuse and versioning
        if (enableClassReuse) {
            try {
                getLog().info("Starting post-processing for class reuse and versioning...");
                
                PostProcessor postProcessor = new PostProcessor(
                    getLog(),
                    outputDirectory,
                    sharedPackageName,
                    enableClassReuse
                );
                
                postProcessor.process(schemas);
                
                // Generate reuse report if enabled
                if (generateReuseReport && postProcessor.getReuseManager() != null) {
                    try {
                        ReuseReportGenerator reportGenerator = new ReuseReportGenerator(getLog());
                        File reportFile = new File(outputDirectory, reuseReportFile);
                        
                        // Use the same reuse manager from post processor
                        com.adyanta.schema.pojo.generator.deduplication.ClassReuseManager reuseManager = 
                            postProcessor.getReuseManager();
                        
                        // Generate report
                        reportGenerator.generateReport(reuseManager.getDetectionService(), reportFile);
                        getLog().info("Reuse report generated: " + reportFile.getAbsolutePath());
                    } catch (Exception e) {
                        getLog().warn("Failed to generate reuse report: " + e.getMessage(), e);
                    }
                }
                
                getLog().info("Post-processing completed successfully!");
            } catch (Exception e) {
                getLog().warn("Post-processing failed: " + e.getMessage(), e);
                // Don't fail the build if post-processing fails
            }
        }
    }
}
