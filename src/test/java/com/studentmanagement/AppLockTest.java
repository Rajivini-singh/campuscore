package com.studentmanagement;

import com.studentmanagement.util.AppLock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Single-Instance Process Lock Tests")
class AppLockTest {

    @AfterEach
    void tearDown() {
        AppLock.releaseLock();
    }

    @Test
    @DisplayName("Should successfully acquire process lock when no other instance is running")
    void testAcquireLockSuccess() {
        boolean acquired = AppLock.acquireLock();
        assertTrue(acquired, "AppLock must acquire lock successfully for primary instance");
        assertFalse(AppLock.isInstanceRunning(), "Self-held lock should not report foreign instance running");
    }

    @Test
    @DisplayName("Should successfully release process lock")
    void testReleaseLock() {
        assertTrue(AppLock.acquireLock());
        AppLock.releaseLock();
        // After release, should be able to acquire again
        assertTrue(AppLock.acquireLock());
    }
}
