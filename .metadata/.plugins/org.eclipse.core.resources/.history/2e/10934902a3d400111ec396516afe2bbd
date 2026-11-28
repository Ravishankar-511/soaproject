
package soa.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import com.fasterxml.jackson.databind.ObjectMapper;

import soa.entity.Student;
import soa.service.StudentService;

@ExtendWith(MockitoExtension.class)
class StudentControllerTest {

    @Mock
    private StudentService studentService;

    @InjectMocks
    private StudentController studentController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private Student student;

    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(studentController)
                .setValidator(validator)
                .build();

        objectMapper = new ObjectMapper();

        student = new Student(
                10L,
                "Ravi",
                "ravi@example.com",
                "CSE",
                "2024-2028"
        );
    }

    // 1. Get all students
    @Test
    void testGetAllStudents() throws Exception {

        when(studentService.getAllStudents())
                .thenReturn(List.of(student));

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Ravi"));
    }

    // 2. Get student by ID
    @Test
    void testGetStudentById() throws Exception {

        when(studentService.getStudentById(10L))
                .thenReturn(student);

        mockMvc.perform(get("/students/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ravi"));
    }

    // 3. Add student
    @Test
    void testAddStudent() throws Exception {

        when(studentService.addStudent(any(Student.class)))
                .thenReturn(student);

        mockMvc.perform(post("/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ravi"));
    }

    // 4. Update student
    @Test
    void testUpdateStudent() throws Exception {

        when(studentService.updateStudent(
                eq(10L), any(Student.class)))
                .thenReturn(student);

        mockMvc.perform(put("/students/10")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ravi"));
    }

    // 5. Delete student
    @Test
    void testDeleteStudent() throws Exception {

        doNothing().when(studentService).deleteStudent(10L);

        mockMvc.perform(delete("/students/10"))
                .andExpect(status().isNoContent());

        verify(studentService).deleteStudent(10L);
    }

    // 6. Get student results
    @Test
    void testGetStudentResults() throws Exception {

        List<Map<String, Object>> results = List.of(
                Map.of("subject", "Cloud Computing", "marks", 90)
        );

        when(studentService.getResultsFromResultService(
                eq(10L), eq("Bearer test-token")))
                .thenReturn(results);

        mockMvc.perform(get("/students/results/10")
                .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].subject")
                        .value("Cloud Computing"));
    }

    // 7. Reject empty student name
    @Test
    void testAddStudentWithEmptyName() throws Exception {

        Student invalidStudent = new Student(
                null,
                "",
                "ravi@example.com",
                "CSE",
                "2024-2028"
        );

        mockMvc.perform(post("/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidStudent)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(studentService);
    }

    // 8. Reject invalid email
    @Test
    void testAddStudentWithInvalidEmail() throws Exception {

        Student invalidStudent = new Student(
                null,
                "Ravi",
                "invalid-email",
                "CSE",
                "2024-2028"
        );

        mockMvc.perform(post("/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidStudent)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(studentService);
    }

    // 9. Reject missing department
    @Test
    void testAddStudentWithEmptyDepartment() throws Exception {

        Student invalidStudent = new Student(
                null,
                "Ravi",
                "ravi@example.com",
                "",
                "2024-2028"
        );

        mockMvc.perform(post("/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidStudent)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(studentService);
    }
}
