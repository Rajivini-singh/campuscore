package com.studentmanagement.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Manages configuration and dynamic paths for persistent storage.
 * Ensures the application data directory is located in a writable user directory
 * rather than relying on the application installation path.
 */
public final class StorageConfig {

    private static final String APP_DIR_NAME = "StudentManagementSystem";
    private static final String DATA_SUBDIR = "data";
    private static final String PROPERTY_DATA_DIR = "studentmanagement.data.dir";

    private StorageConfig() {
        // Prevent instantiation of utility configuration class
    }

    /**
     * Determines the appropriate writable base data directory for the current operating environment.
     *
     * @return Path pointing to the writable application data directory
     */
    public static Path getDataDirectory() {
        // 1. Explicit override via system property (ideal for tests or custom deployments)
        String overridePath = System.getProperty(PROPERTY_DATA_DIR);
        if (overridePath != null && !overridePath.isBlank()) {
            return Paths.get(overridePath).toAbsolutePath().normalize();
        }

        String os = System.getProperty("os.name", "").toLowerCase();
        String userHome = System.getProperty("user.home", ".");

        if (os.contains("win")) {
            // Windows: %LOCALAPPDATA%/StudentManagementSystem/ (fallback to %APPDATA%)
            String localAppData = System.getenv("LOCALAPPDATA");
            if (localAppData != null && !localAppData.isBlank()) {
                return Paths.get(localAppData, APP_DIR_NAME, DATA_SUBDIR).toAbsolutePath().normalize();
            }
            String appData = System.getenv("APPDATA");
            if (appData != null && !appData.isBlank()) {
                return Paths.get(appData, APP_DIR_NAME, DATA_SUBDIR).toAbsolutePath().normalize();
            }
        } else if (os.contains("mac")) {
            // macOS: ~/Library/Application Support/StudentManagementSystem/
            return Paths.get(userHome, "Library", "Application Support", APP_DIR_NAME, DATA_SUBDIR).toAbsolutePath().normalize();
        } else {
            // Linux/Unix: $XDG_DATA_HOME/studentmanagement/ or ~/.local/share/studentmanagement/
            String xdgDataHome = System.getenv("XDG_DATA_HOME");
            if (xdgDataHome != null && !xdgDataHome.isBlank()) {
                return Paths.get(xdgDataHome, "studentmanagement", DATA_SUBDIR).toAbsolutePath().normalize();
            }
            return Paths.get(userHome, ".local", "share", "studentmanagement", DATA_SUBDIR).toAbsolutePath().normalize();
        }

        // Fallback to user home directory
        return Paths.get(userHome, "." + APP_DIR_NAME.toLowerCase(), DATA_SUBDIR).toAbsolutePath().normalize();
    }

    /**
     * Verifies that the data directory exists and is writable, creating parent directories if necessary.
     *
     * @return Path to the verified writable directory
     * @throws IOException if the directory cannot be created or is not writable
     */
    public static Path ensureDataDirectoryExists() throws IOException {
        Path dataDir = getDataDirectory();
        if (!Files.exists(dataDir)) {
            Files.createDirectories(dataDir);
        }
        if (!Files.isWritable(dataDir)) {
            throw new IOException("Data directory is not writable: " + dataDir);
        }
        return dataDir;
    }

    /**
     * Resolves a named data file inside the managed writable data directory.
     *
     * @param fileName name of the data file
     * @return Path to the file
     */
    public static Path resolveDataFile(String fileName) {
        return getDataDirectory().resolve(fileName);
    }
}
