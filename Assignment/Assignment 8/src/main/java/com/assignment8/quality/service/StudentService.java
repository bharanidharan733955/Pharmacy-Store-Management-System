package com.assignment8.quality.service;

import com.assignment8.quality.dto.CreateStudentRequest;
import com.assignment8.quality.dto.StudentGradeResponse;
import com.assignment8.quality.exception.DuplicateEmailException;
import com.assignment8.quality.exception.StudentNotFoundException;
import com.assignment8.quality.model.Student;
import com.assignment8.quality.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final GradeCalculator gradeCalculator;

    public StudentService(StudentRepository studentRepository, GradeCalculator gradeCalculator) {
        this.studentRepository = studentRepository;
        this.gradeCalculator = gradeCalculator;
    }

    public StudentGradeResponse getStudentGrade(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
        String grade = gradeCalculator.calculateGrade(student.marks());
        boolean passing = gradeCalculator.isPassing(student.marks());
        return new StudentGradeResponse(student.id(), student.name(), student.marks(), grade, passing);
    }

    public Student registerStudent(CreateStudentRequest request) {
        String email = request.email().trim();
        if (studentRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmailException(email);
        }
        gradeCalculator.calculateGrade(request.marks());
        Student student = new Student(null, request.name().trim(), email, request.marks());
        return studentRepository.save(student);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }
}
