package com.studentmanagement.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.studentmanagement.config.StorageConfig;
import com.studentmanagement.model.Student;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * File-based JSON implementation of StudentRepository.
 * Manages in-memory caching and persistent atomic disk writes for students.json.
 */
public class JsonFileStudentRepository implements StudentRepository {

    private static final String DEFAULT_FILE_NAME = "students.json";

    private final Path dataFile;
    private final Map<String, Student> cache = new LinkedHashMap<>();

    public JsonFileStudentRepository() {
        this(StorageConfig.resolveDataFile(DEFAULT_FILE_NAME));
    }

    public JsonFileStudentRepository(Path dataFile) {
        this.dataFile = dataFile;
        reload();
    }

    public Path getDataFile() {
        return dataFile;
    }

    @Override
    public synchronized Optional<Student> findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(cache.get(id.trim()));
    }

    @Override
    public synchronized List<Student> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(cache.values()));
    }

    @Override
    public synchronized Student save(Student entity) {
        if (entity == null) {
            return null;
        }
        cache.put(entity.getStudentId(), entity);
        persist();
        return entity;
    }

    @Override
    public synchronized List<Student> saveAll(List<Student> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }
        for (Student s : entities) {
            cache.put(s.getStudentId(), s);
        }
        persist();
        return findAll();
    }

    @Override
    public synchronized boolean deleteById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        Student removed = cache.remove(id.trim());
        if (removed != null) {
            persist();
            return true;
        }
        return false;
    }

    @Override
    public synchronized boolean existsById(String id) {
        return id != null && cache.containsKey(id.trim());
    }

    @Override
    public synchronized long count() {
        return cache.size();
    }

    @Override
    public synchronized List<Student> search(String query) {
        if (query == null || query.trim().isEmpty()) {
            return findAll();
        }
        String q = query.trim().toLowerCase();
        List<Student> results = new ArrayList<>();
        for (Student s : cache.values()) {
            if (s.getStudentId().toLowerCase().contains(q)
                    || s.getFullName().toLowerCase().contains(q)
                    || s.getEmail().toLowerCase().contains(q)
                    || s.getDepartment().toLowerCase().contains(q)) {
                results.add(s);
            }
        }
        return Collections.unmodifiableList(results);
    }

    @Override
    public synchronized void reload() {
        cache.clear();
        List<Student> loaded = JsonFileHelper.readList(dataFile, new TypeReference<List<Student>>() {});
        for (Student s : loaded) {
            cache.put(s.getStudentId(), s);
        }
    }

    @Override
    public synchronized void clear() {
        cache.clear();
        persist();
    }

    private void persist() {
        JsonFileHelper.writeAtomically(dataFile, new ArrayList<>(cache.values()));
    }
}
