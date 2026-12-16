package com.assignment6.student.service;

import com.assignment6.student.dto.CreateStudentRequest;
import com.assignment6.student.dto.PatchStudentRequest;
import com.assignment6.student.dto.StudentResponse;
import com.assignment6.student.dto.UpdateStudentRequest;
import com.assignment6.student.entity.StudentEntity;
import com.assignment6.student.exception.DuplicateResourceException;
import com.assignment6.student.exception.ResourceNotFoundException;
import com.assignment6.student.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents(String department) {
        List<StudentEntity> entities = (department != null && !department.isBlank())
                ? studentRepository.findByDepartmentIgnoreCase(department.trim())
                : studentRepository.findAll();
        return entities.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        StudentEntity entity = findOrThrow(id);
        return toResponse(entity);
    }

    @Transactional
    public StudentResponse createStudent(CreateStudentRequest request) {
        String email = request.getEmail().trim();
        if (studentRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("A student with email '" + email + "' already exists.");
        }
        StudentEntity entity = new StudentEntity(
                request.getName().trim(),
                email,
                request.getDepartment().trim(),
                request.getSemester(),
                request.getGpa()
        );
        return toResponse(studentRepository.save(entity));
    }

    @Transactional
    public StudentResponse updateStudent(Long id, UpdateStudentRequest request) {
        StudentEntity entity = findOrThrow(id);
        String email = request.getEmail().trim();
        if (studentRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateResourceException("A student with email '" + email + "' already exists.");
        }
        entity.setName(request.getName().trim());
        entity.setEmail(email);
        entity.setDepartment(request.getDepartment().trim());
        entity.setSemester(request.getSemester());
        entity.setGpa(request.getGpa());
        entity.setActive(request.getActive());
        return toResponse(studentRepository.save(entity));
    }

    @Transactional
    public StudentResponse patchStudent(Long id, PatchStudentRequest request) {
        StudentEntity entity = findOrThrow(id);
        if (request.getName() != null && !request.getName().isBlank()) {
            entity.setName(request.getName().trim());
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            String email = request.getEmail().trim();
            if (studentRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
                throw new DuplicateResourceException("A student with email '" + email + "' already exists.");
            }
            entity.setEmail(email);
        }
        if (request.getDepartment() != null && !request.getDepartment().isBlank()) {
            entity.setDepartment(request.getDepartment().trim());
        }
        if (request.getSemester() != null) {
            entity.setSemester(request.getSemester());
        }
        if (request.getGpa() != null) {
            entity.setGpa(request.getGpa());
        }
        if (request.getActive() != null) {
            entity.setActive(request.getActive());
        }
        return toResponse(studentRepository.save(entity));
    }

    @Transactional
    public void deleteStudent(Long id) {
        StudentEntity entity = findOrThrow(id);
        studentRepository.delete(entity);
    }

    private StudentEntity findOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
    }

    private StudentResponse toResponse(StudentEntity entity) {
        return new StudentResponse(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getDepartment(),
                entity.getSemester(),
                entity.getGpa(),
                entity.getActive()
        );
    }
}
