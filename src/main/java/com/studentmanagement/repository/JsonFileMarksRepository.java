package com.studentmanagement.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.studentmanagement.config.StorageConfig;
import com.studentmanagement.model.Marks;

import java.nio.file.Path;
import java.util.*;

/**
 * File-based JSON implementation of MarksRepository.
 * Manages in-memory caching and persistent atomic disk writes for marks.json.
 */
public class JsonFileMarksRepository implements MarksRepository {

    private static final String DEFAULT_FILE_NAME = "marks.json";

    private final Path dataFile;
    private final List<Marks> cache = new ArrayList<>();

    public JsonFileMarksRepository() {
        this(StorageConfig.resolveDataFile(DEFAULT_FILE_NAME));
    }

    public JsonFileMarksRepository(Path dataFile) {
        this.dataFile = dataFile;
        reload();
    }

    public Path getDataFile() {
        return dataFile;
    }

    private String generateKey(Marks m) {
        return m.getStudentId() + "-" + m.getSubjectCode() + "-" + m.getExamType();
    }

    @Override
    public synchronized Optional<Marks> findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return Optional.empty();
        }
        return cache.stream()
                .filter(m -> id.equalsIgnoreCase(m.getId()) || id.equalsIgnoreCase(generateKey(m)))
                .findFirst();
    }

    @Override
    public synchronized List<Marks> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(cache));
    }

    @Override
    public synchronized List<Marks> findByStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String id = studentId.trim();
        List<Marks> results = new ArrayList<>();
        for (Marks m : cache) {
            if (id.equalsIgnoreCase(m.getStudentId())) {
                results.add(m);
            }
        }
        return Collections.unmodifiableList(results);
    }

    @Override
    public synchronized Marks save(Marks entity) {
        if (entity == null) {
            return null;
        }

        if (entity.getId() == null || entity.getId().trim().isEmpty()) {
            entity.setId(generateKey(entity));
        }

        // Replace if exists (same student, subject, and exam type)
        boolean replaced = false;
        for (int i = 0; i < cache.size(); i++) {
            Marks existing = cache.get(i);
            if (existing.getStudentId().equalsIgnoreCase(entity.getStudentId())
                    && existing.getSubjectCode().equalsIgnoreCase(entity.getSubjectCode())
                    && existing.getExamType().equalsIgnoreCase(entity.getExamType())) {
                cache.set(i, entity);
                replaced = true;
                break;
            }
        }

        if (!replaced) {
            cache.add(entity);
        }

        persist();
        return entity;
    }

    @Override
    public synchronized List<Marks> saveAll(List<Marks> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }
        for (Marks m : entities) {
            save(m);
        }
        return findAll();
    }

    @Override
    public synchronized boolean deleteById(String id) {
        if (id == null) return false;
        boolean removed = cache.removeIf(m -> id.equalsIgnoreCase(m.getId()) || id.equalsIgnoreCase(generateKey(m)));
        if (removed) {
            persist();
        }
        return removed;
    }

    @Override
    public synchronized boolean deleteByStudentIdAndSubjectCode(String studentId, String subjectCode) {
        if (studentId == null || subjectCode == null) return false;
        boolean removed = cache.removeIf(m -> m.getStudentId().equalsIgnoreCase(studentId.trim())
                && m.getSubjectCode().equalsIgnoreCase(subjectCode.trim()));
        if (removed) {
            persist();
        }
        return removed;
    }

    @Override
    public synchronized void deleteByStudentId(String studentId) {
        if (studentId == null) return;
        boolean removed = cache.removeIf(m -> m.getStudentId().equalsIgnoreCase(studentId.trim()));
        if (removed) {
            persist();
        }
    }

    @Override
    public synchronized boolean existsById(String id) {
        return findById(id).isPresent();
    }

    @Override
    public synchronized long count() {
        return cache.size();
    }

    @Override
    public synchronized void reload() {
        cache.clear();
        List<Marks> loaded = JsonFileHelper.readList(dataFile, new TypeReference<List<Marks>>() {});
        cache.addAll(loaded);
    }

    @Override
    public synchronized void clear() {
        cache.clear();
        persist();
    }

    private void persist() {
        JsonFileHelper.writeAtomically(dataFile, new ArrayList<>(cache));
    }
}
