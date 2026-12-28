package com.assignment8.quality.repository;

import com.assignment8.quality.model.Student;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryStudentRepository implements StudentRepository {

    private final Map<Long, Student> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(0);

    public InMemoryStudentRepository() {
        save(new Student(null, "Aarav Sharma", "aarav@college.edu", 82));
        save(new Student(null, "Diya Patel", "diya@college.edu", 64));
        save(new Student(null, "Rohan Verma", "rohan@college.edu", 42));
    }

    @Override
    public Optional<Student> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public boolean existsByEmailIgnoreCase(String email) {
        return store.values().stream().anyMatch(s -> s.email().equalsIgnoreCase(email));
    }

    @Override
    public Student save(Student student) {
        Long id = (student.id() == null) ? seq.incrementAndGet() : student.id();
        Student saved = new Student(id, student.name(), student.email(), student.marks());
        store.put(id, saved);
        return saved;
    }

    @Override
    public List<Student> findAll() {
        return new ArrayList<>(store.values());
    }
}
