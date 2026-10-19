package com.studentmanagement;

/**
 * Standalone launcher entry point for executable distribution and jpackage bundling.
 * Delegates directly to {@link Main#main(String[])} to avoid JavaFX runtime launcher restrictions.
 */
public final class Launcher {

    private Launcher() {
        // Entrypoint
    }

    public static void main(String[] args) {
        Main.main(args);
    }
}
