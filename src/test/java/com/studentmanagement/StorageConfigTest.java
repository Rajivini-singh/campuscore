package com.studentmanagement;

import com.studentmanagement.config.StorageConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("StorageConfig Baseline Tests")
class StorageConfigTest {

    @Test
    @DisplayName("Should return a valid non-null default data directory")
    void testDefaultDataDirectoryNotNull() {
        Path dataDir = StorageConfig.getDataDirectory();
        assertNotNull(dataDir, "Data directory path must not be null");
        assertTrue(dataDir.isAbsolute(), "Data directory path must be absolute");
    }

    @Test
    @DisplayName("Should correctly resolve child data file path")
    void testResolveDataFile() {
        String testFileName = "students.json";
        Path resolvedFile = StorageConfig.resolveDataFile(testFileName);
        assertNotNull(resolvedFile, "Resolved file path must not be null");
        assertEquals(testFileName, resolvedFile.getFileName().toString(), "File name must match requested file");
        assertEquals(StorageConfig.getDataDirectory(), resolvedFile.getParent(), "Parent directory must match base data dir");
    }

    @Test
    @DisplayName("Should respect system property override for data directory")
    void testSystemPropertyOverride(@TempDir Path tempDir) {
        String originalProperty = System.getProperty("studentmanagement.data.dir");
        try {
            System.setProperty("studentmanagement.data.dir", tempDir.toString());
            Path customDir = StorageConfig.getDataDirectory();
            assertEquals(tempDir.toAbsolutePath().normalize(), customDir, "Data directory should use custom property path");
        } finally {
            if (originalProperty != null) {
                System.setProperty("studentmanagement.data.dir", originalProperty);
            } else {
                System.clearProperty("studentmanagement.data.dir");
            }
        }
    }
}
