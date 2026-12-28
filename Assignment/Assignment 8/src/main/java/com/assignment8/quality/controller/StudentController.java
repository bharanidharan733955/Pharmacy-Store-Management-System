package com.assignment8.quality.controller;

import com.assignment8.quality.dto.CreateStudentRequest;
import com.assignment8.quality.dto.StudentGradeResponse;
import com.assignment8.quality.model.Student;
import com.assignment8.quality.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    @GetMapping("/{id}/grade")
    public ResponseEntity<StudentGradeResponse> getStudentGrade(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.getStudentGrade(id));
    }

    @PostMapping
    public ResponseEntity<Student> registerStudent(@Valid @RequestBody CreateStudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.registerStudent(request));
    }
}
