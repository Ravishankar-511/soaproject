package soa.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;

import soa.entity.Student;
import soa.exception.StudentNotFoundException;
import soa.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private RestClient.Builder restClientBuilder;

    @InjectMocks
    private StudentService studentService;

    private Student student;

    @BeforeEach
    void setUp() {
        student = new Student(
                10L,
                "Ravi",
                "ravi@example.com",
                "CSE",
                "2024-2028"
        );
    }

    @Test
    void testAddStudent() {
        when(studentRepository.save(student)).thenReturn(student);

        Student result = studentService.addStudent(student);

        assertEquals("Ravi", result.getName());
        verify(studentRepository).save(student);
    }

    @Test
    void testGetAllStudents() {
        when(studentRepository.findAll())
                .thenReturn(Arrays.asList(student));

        List<Student> result = studentService.getAllStudents();

        assertEquals(1, result.size());
        assertEquals("Ravi", result.get(0).getName());
    }

    @Test
    void testGetStudentById() {
        when(studentRepository.findById(10L))
                .thenReturn(Optional.of(student));

        Student result = studentService.getStudentById(10L);

        assertEquals("Ravi", result.getName());
    }

    @Test
    void testStudentNotFound() {
        when(studentRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                StudentNotFoundException.class,
                () -> studentService.getStudentById(999L)
        );
    }

    @Test
    void testUpdateStudent() {
        Student updatedStudent = new Student(
                10L,
                "Ravi Updated",
                "updated@example.com",
                "IT",
                "2025-2029"
        );

        when(studentRepository.findById(10L))
                .thenReturn(Optional.of(student));

        when(studentRepository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Student result = studentService.updateStudent(10L, updatedStudent);

        assertEquals("Ravi Updated", result.getName());
        assertEquals("IT", result.getDepartment());
    }

    @Test
    void testDeleteStudent() {
        when(studentRepository.existsById(10L)).thenReturn(true);

        studentService.deleteStudent(10L);

        verify(studentRepository).deleteById(10L);
    }

    @Test
    void testDeleteStudentNotFound() {
        when(studentRepository.existsById(999L)).thenReturn(false);

        assertThrows(
                StudentNotFoundException.class,
                () -> studentService.deleteStudent(999L)
        );
    }
}