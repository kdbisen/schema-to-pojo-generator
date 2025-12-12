package com.adyanta.schema.pojo.generator.deduplication;

import com.adyanta.schema.pojo.generator.model.SchemaConfig;
import org.apache.maven.plugin.logging.Log;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Post-processes generated classes to detect duplicates and reorganize
 */
public class PostProcessor {

    private final Log log;
    private final File outputDirectory;
    private final String sharedPackageName;
    private final boolean enableReuse;
    private ClassReuseManager reuseManager;

    public PostProcessor(Log log, File outputDirectory, String sharedPackageName, boolean enableReuse) {
        this.log = log;
        this.outputDirectory = outputDirectory;
        this.sharedPackageName = sharedPackageName;
        this.enableReuse = enableReuse;
    }

    /**
     * Process all generated classes after schema generation
     */
    public void process(List<SchemaConfig> schemas) throws IOException {
        if (!enableReuse) {
            log.info("Class reuse is disabled, skipping post-processing");
            return;
        }

        log.info("Starting post-processing for class reuse and versioning...");

        reuseManager = new ClassReuseManager(log, outputDirectory, sharedPackageName);
        
        try {
            // Process all classes
            reuseManager.processGeneratedClasses(schemas);
            
            // Generate report
            DuplicateDetectionService detectionService = reuseManager.getDetectionService();
            DuplicateDetectionService.DuplicateStats stats = detectionService.getStatistics();
            
            log.info("Post-processing completed:");
            log.info("  Total classes: " + stats.getTotalClasses());
            log.info("  Unique classes: " + stats.getUniqueClasses());
            log.info("  Reused classes: " + stats.getReusedClasses());
            log.info("  Versioned classes: " + stats.getVersionedClasses());
            log.info("  Classes with multiple versions: " + stats.getClassesWithVersions());
            
        } catch (Exception e) {
            log.error("Error during post-processing", e);
            throw new IOException("Post-processing failed", e);
        }
    }

    /**
     * Get the reuse manager (for report generation)
     */
    public ClassReuseManager getReuseManager() {
        return reuseManager;
    }
}
