package com.assignment8.quality;

import com.assignment8.quality.dto.CreateStudentRequest;
import com.assignment8.quality.dto.StudentGradeResponse;
import com.assignment8.quality.exception.DuplicateEmailException;
import com.assignment8.quality.exception.StudentNotFoundException;
import com.assignment8.quality.model.Student;
import com.assignment8.quality.repository.StudentRepository;
import com.assignment8.quality.service.GradeCalculator;
import com.assignment8.quality.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StudentServiceMockitoTest {

    @Mock
    private StudentRepository studentRepository;

    private StudentService studentService;

    @BeforeEach
    void setUp() {
        studentService = new StudentService(studentRepository, new GradeCalculator());
    }

    @Test
    @DisplayName("Mockito: getStudentGrade returns DISTINCTION for marks=75")
    public void testGetStudentGradeFound() {
        when(studentRepository.findById(1L))
                .thenReturn(Optional.of(new Student(1L, "Aarav", "aarav@college.edu", 75)));

        StudentGradeResponse response = studentService.getStudentGrade(1L);

        assertEquals("DISTINCTION", response.grade());
        assertTrue(response.passing());
        verify(studentRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Mockito: getStudentGrade throws StudentNotFoundException when missing")
    public void testGetStudentGradeNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, () -> studentService.getStudentGrade(99L));
        verify(studentRepository).findById(99L);
    }

    @Test
    @DisplayName("Mockito: registerStudent rejects duplicate email and never calls save()")
    public void testRegisterStudentDuplicateEmail() {
        when(studentRepository.existsByEmailIgnoreCase("dup@college.edu")).thenReturn(true);

        CreateStudentRequest req = new CreateStudentRequest("Dup", "dup@college.edu", 60);
        assertThrows(DuplicateEmailException.class, () -> studentService.registerStudent(req));

        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    @DisplayName("Mockito: registerStudent saves valid student when email is unique")
    public void testRegisterStudentSuccess() {
        when(studentRepository.existsByEmailIgnoreCase("new@college.edu")).thenReturn(false);
        when(studentRepository.save(any(Student.class)))
                .thenAnswer(inv -> {
                    Student s = inv.getArgument(0);
                    return new Student(10L, s.name(), s.email(), s.marks());
                });

        Student saved = studentService.registerStudent(new CreateStudentRequest("Meera", "new@college.edu", 88));

        assertEquals(10L, saved.id());
        assertEquals("Meera", saved.name());
        verify(studentRepository).save(any(Student.class));
    }
}
