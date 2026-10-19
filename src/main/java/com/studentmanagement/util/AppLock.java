package com.studentmanagement.util;

import com.studentmanagement.config.StorageConfig;

import java.io.File;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;

/**
 * Cross-platform process mutex utility using filesystem channel locks.
 * Enforces single-instance execution to prevent concurrent JSON file write contention.
 */
public final class AppLock {

    private static FileChannel activeChannel;
    private static FileLock activeLock;

    private AppLock() {
        // Utility
    }

    /**
     * Checks whether another instance of the application is currently running.
     *
     * @return true if another process holds the active instance lock, false otherwise
     */
    public static synchronized boolean isInstanceRunning() {
        if (activeLock != null && activeLock.isValid()) {
            // This process itself holds the lock
            return false;
        }

        File lockFile = StorageConfig.getDataDirectory().resolve(".app.lock").toFile();
        if (!lockFile.exists()) {
            return false;
        }

        try (RandomAccessFile raf = new RandomAccessFile(lockFile, "rw");
             FileChannel testChannel = raf.getChannel()) {
            try {
                FileLock testLock = testChannel.tryLock();
                if (testLock != null) {
                    testLock.release();
                    return false;
                } else {
                    return true;
                }
            } catch (OverlappingFileLockException ofle) {
                return true;
            }
        } catch (Exception e) {
            // Cannot lock, file is in use by another running process
            return true;
        }
    }

    /**
     * Acquires the exclusive application lock for this process.
     *
     * @return true if the lock was successfully acquired; false if another instance is running
     */
    public static synchronized boolean acquireLock() {
        if (activeLock != null && activeLock.isValid()) {
            return true;
        }

        try {
            File lockFile = StorageConfig.getDataDirectory().resolve(".app.lock").toFile();
            if (lockFile.getParentFile() != null) {
                lockFile.getParentFile().mkdirs();
            }

            activeChannel = new RandomAccessFile(lockFile, "rw").getChannel();
            activeLock = activeChannel.tryLock();

            if (activeLock != null) {
                Runtime.getRuntime().addShutdownHook(new Thread(AppLock::releaseLock));
                return true;
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    /**
     * Releases the active lock when the application shuts down.
     */
    public static synchronized void releaseLock() {
        try {
            if (activeLock != null && activeLock.isValid()) {
                activeLock.release();
                activeLock = null;
            }
            if (activeChannel != null && activeChannel.isOpen()) {
                activeChannel.close();
                activeChannel = null;
            }
        } catch (Exception ignored) {
            // Silent cleanup on exit
        }
    }
}
