
package soa.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import soa.entity.Student;
import soa.service.StudentService;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    @Value("${server.port}")
    private String serverPort;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // Load Balancing Demonstration
    @GetMapping("/instance")
    public ResponseEntity<String> getInstance() {

        String hostname = System.getenv("HOSTNAME");

        return ResponseEntity.ok(
                "Student Service Instance: " + hostname
                + " | Port: " + serverPort);
    }

    // Add student with validation
    @PostMapping
    public ResponseEntity<Student> addStudent(
            @Valid @RequestBody Student student) {

        return ResponseEntity.ok(studentService.addStudent(student));
    }

    // Get all students
    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    // Get student by ID
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(studentService.getStudentById(id));
    }

    // Update student with validation
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody Student student) {

        return ResponseEntity.ok(
                studentService.updateStudent(id, student));
    }

    // Delete student
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(
            @PathVariable Long id) {

        studentService.deleteStudent(id);

        return ResponseEntity.noContent().build();
    }

    // Student Service → Result Service
    @GetMapping("/results/{studentId}")
    public ResponseEntity<?> getStudentResults(
            @PathVariable Long studentId,
            @RequestHeader(HttpHeaders.AUTHORIZATION)
            String authorizationHeader) {

        Object results = studentService.getResultsFromResultService(
                studentId, authorizationHeader);

        if (results == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(results);
    }
}
