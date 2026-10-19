package com.studentmanagement.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.studentmanagement.exception.DataPersistenceException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Utility helper providing shared JSON serialization, deserialization,
 * and fail-safe atomic file writing with UTF-8 encoding.
 */
public final class JsonFileHelper {

    private static final ObjectMapper MAPPER = createObjectMapper();

    private JsonFileHelper() {
        // Prevent instantiation
    }

    public static ObjectMapper getObjectMapper() {
        return MAPPER;
    }

    private static ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        return mapper;
    }

    /**
     * Reads a list of entities from a JSON file.
     * If the file does not exist, returns an empty list without error.
     * If the file exists but contains invalid JSON, throws DataPersistenceException.
     *
     * @param file          target JSON file path
     * @param typeReference Jackson TypeReference for the list
     * @param <T>           Entity type
     * @return loaded list of entities
     */
    public static <T> List<T> readList(Path file, TypeReference<List<T>> typeReference) {
        if (file == null || !Files.exists(file)) {
            return new ArrayList<>();
        }

        try {
            if (Files.size(file) == 0) {
                return new ArrayList<>();
            }
            byte[] bytes = Files.readAllBytes(file);
            List<T> list = MAPPER.readValue(bytes, typeReference);
            return list != null ? new ArrayList<>(list) : new ArrayList<>();
        } catch (IOException e) {
            throw new DataPersistenceException("Failed to read and parse data file: " + file.getFileName() + ". Cause: " + e.getMessage(), e);
        }
    }

    /**
     * Atomically writes data to a JSON file using UTF-8 encoding.
     * Writes to a temporary file first, then atomically renames to target path,
     * ensuring existing records are never corrupted if an unexpected failure occurs.
     *
     * @param targetFile the final destination file path
     * @param data       the list or object to serialize
     */
    public static void writeAtomically(Path targetFile, Object data) {
        if (targetFile == null) {
            throw new DataPersistenceException("Target file path cannot be null.");
        }

        Path parent = targetFile.getParent();
        try {
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }

            // Create temporary file in the same directory to allow atomic move
            String prefix = targetFile.getFileName().toString() + "-";
            Path tempFile = Files.createTempFile(parent, prefix, ".tmp");

            try {
                byte[] jsonBytes = MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(data).getBytes(StandardCharsets.UTF_8);
                Files.write(tempFile, jsonBytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

                // Atomic move to target
                try {
                    Files.move(tempFile, targetFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(tempFile, targetFile, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                // Cleanup temp file if still present
                if (Files.exists(tempFile)) {
                    try {
                        Files.deleteIfExists(tempFile);
                    } catch (IOException ignored) {
                    }
                }
            }
        } catch (IOException e) {
            throw new DataPersistenceException("Failed to write persistent data file: " + targetFile.getFileName() + ". Cause: " + e.getMessage(), e);
        }
    }
}
