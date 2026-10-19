package com.studentmanagement.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.studentmanagement.config.StorageConfig;
import com.studentmanagement.model.Attendance;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;

/**
 * File-based JSON implementation of AttendanceRepository.
 * Manages in-memory caching and persistent atomic disk writes for attendance.json.
 */
public class JsonFileAttendanceRepository implements AttendanceRepository {

    private static final String DEFAULT_FILE_NAME = "attendance.json";

    private final Path dataFile;
    private final List<Attendance> cache = new ArrayList<>();

    public JsonFileAttendanceRepository() {
        this(StorageConfig.resolveDataFile(DEFAULT_FILE_NAME));
    }

    public JsonFileAttendanceRepository(Path dataFile) {
        this.dataFile = dataFile;
        reload();
    }

    public Path getDataFile() {
        return dataFile;
    }

    private String generateKey(Attendance a) {
        return a.getStudentId() + "-" + a.getDate();
    }

    @Override
    public synchronized Optional<Attendance> findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return Optional.empty();
        }
        return cache.stream()
                .filter(a -> id.equalsIgnoreCase(a.getId()) || id.equalsIgnoreCase(generateKey(a)))
                .findFirst();
    }

    @Override
    public synchronized List<Attendance> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(cache));
    }

    @Override
    public synchronized List<Attendance> findByStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String id = studentId.trim();
        List<Attendance> results = new ArrayList<>();
        for (Attendance a : cache) {
            if (id.equalsIgnoreCase(a.getStudentId())) {
                results.add(a);
            }
        }
        return Collections.unmodifiableList(results);
    }

    @Override
    public synchronized List<Attendance> findByDate(LocalDate date) {
        if (date == null) {
            return Collections.emptyList();
        }
        List<Attendance> results = new ArrayList<>();
        for (Attendance a : cache) {
            if (date.equals(a.getDate())) {
                results.add(a);
            }
        }
        return Collections.unmodifiableList(results);
    }

    @Override
    public synchronized Attendance save(Attendance entity) {
        if (entity == null) {
            return null;
        }

        // Prevent duplicate attendance records for same student on same date
        boolean replaced = false;
        for (int i = 0; i < cache.size(); i++) {
            Attendance existing = cache.get(i);
            if (existing.getStudentId().equalsIgnoreCase(entity.getStudentId())
                    && existing.getDate().equals(entity.getDate())) {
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
    public synchronized List<Attendance> saveAll(List<Attendance> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }
        for (Attendance a : entities) {
            save(a);
        }
        return findAll();
    }

    @Override
    public synchronized boolean deleteById(String id) {
        if (id == null) return false;
        boolean removed = cache.removeIf(a -> id.equalsIgnoreCase(a.getId()) || id.equalsIgnoreCase(generateKey(a)));
        if (removed) {
            persist();
        }
        return removed;
    }

    @Override
    public synchronized void deleteByStudentId(String studentId) {
        if (studentId == null) return;
        boolean removed = cache.removeIf(a -> a.getStudentId().equalsIgnoreCase(studentId.trim()));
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
        List<Attendance> loaded = JsonFileHelper.readList(dataFile, new TypeReference<List<Attendance>>() {});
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
