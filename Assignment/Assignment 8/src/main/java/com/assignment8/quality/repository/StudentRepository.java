package com.assignment8.quality.repository;

import com.assignment8.quality.model.Student;

import java.util.List;
import java.util.Optional;

public interface StudentRepository {
    Optional<Student> findById(Long id);
    boolean existsByEmailIgnoreCase(String email);
    Student save(Student student);
    List<Student> findAll();
}
