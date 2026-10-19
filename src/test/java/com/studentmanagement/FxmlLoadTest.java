package com.studentmanagement;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.InputStream;
import java.net.URL;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("FXML Views & Resource Integrity Tests")
class FxmlLoadTest {

    @BeforeAll
    static void initJavaFx() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException e) {
            // Toolkit already started
            latch.countDown();
        }
        assertTrue(latch.await(5, TimeUnit.SECONDS), "JavaFX Toolkit startup timed out");
    }

    @ParameterizedTest(name = "Verify FXML layout loads cleanly: {0}")
    @ValueSource(strings = {
            "/fxml/main-layout.fxml",
            "/fxml/dashboard-view.fxml",
            "/fxml/students-view.fxml",
            "/fxml/student-dialog.fxml",
            "/fxml/marks-view.fxml",
            "/fxml/marks-dialog.fxml",
            "/fxml/attendance-view.fxml",
            "/fxml/settings-view.fxml",
            "/fxml/project-launcher.fxml"
    })
    void testFxmlLoadsSuccessfully(String fxmlPath) throws Exception {
        URL resource = getClass().getResource(fxmlPath);
        assertNotNull(resource, "FXML resource path not found: " + fxmlPath);

        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> loadError = new AtomicReference<>();
        AtomicReference<Parent> loadedRoot = new AtomicReference<>();

        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(resource);
                Parent root = loader.load();
                loadedRoot.set(root);
            } catch (Throwable t) {
                loadError.set(t);
            } finally {
                latch.countDown();
            }
        });

        boolean finished = latch.await(5, TimeUnit.SECONDS);
        assertTrue(finished, "FXML loading timed out on JavaFX application thread for " + fxmlPath);

        if (loadError.get() != null) {
            loadError.get().printStackTrace();
            fail("Failed to load FXML " + fxmlPath + ": " + loadError.get().getMessage(), loadError.get());
        }

        assertNotNull(loadedRoot.get(), "Loaded root node must not be null for " + fxmlPath);
    }

    @ParameterizedTest(name = "Verify resource exists: {0}")
    @ValueSource(strings = {
            "/css/styles.css"
    })
    void testStaticResourcesExist(String resourcePath) {
        URL resource = getClass().getResource(resourcePath);
        assertNotNull(resource, "Static resource must exist: " + resourcePath);
        try (InputStream is = getClass().getResourceAsStream(resourcePath)) {
            assertNotNull(is, "Resource stream must be readable: " + resourcePath);
        } catch (Exception e) {
            fail("Failed to read resource " + resourcePath + ": " + e.getMessage());
        }
    }
}
