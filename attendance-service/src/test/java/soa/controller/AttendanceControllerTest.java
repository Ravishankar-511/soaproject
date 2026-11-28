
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

import com.fasterxml.jackson.databind.ObjectMapper;

import soa.entity.Attendance;
import soa.service.AttendanceService;

@ExtendWith(MockitoExtension.class)
class AttendanceControllerTest {

    @Mock
    private AttendanceService attendanceService;

    @InjectMocks
    private AttendanceController attendanceController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private Attendance attendance;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .standaloneSetup(attendanceController)
                .build();

        objectMapper = new ObjectMapper();

        attendance = new Attendance(
                1L,
                10L,
                "2026-10-31",
                "Present"
        );
    }

    // 1. Get all attendance
    @Test
    void testGetAllAttendance() throws Exception {

        when(attendanceService.getAllAttendance())
                .thenReturn(List.of(attendance));

        mockMvc.perform(get("/attendance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("Present"));
    }

    // 2. Get attendance by ID
    @Test
    void testGetAttendanceById() throws Exception {

        when(attendanceService.getAttendanceById(1L))
                .thenReturn(attendance);

        mockMvc.perform(get("/attendance/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(10));
    }

    // 3. Add attendance
    @Test
    void testAddAttendance() throws Exception {

        when(attendanceService.addAttendance(any(Attendance.class)))
                .thenReturn(attendance);

        mockMvc.perform(post("/attendance")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(attendance)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Present"));
    }

    // 4. Get attendance by student ID
    @Test
    void testGetAttendanceByStudentId() throws Exception {

        when(attendanceService.getAttendanceByStudentId(10L))
                .thenReturn(List.of(attendance));

        mockMvc.perform(get("/attendance/student/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value(10));
    }

    // 5. Update attendance
    @Test
    void testUpdateAttendance() throws Exception {

        when(attendanceService.updateAttendance(
                eq(1L), any(Attendance.class)))
                .thenReturn(attendance);

        mockMvc.perform(put("/attendance/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(attendance)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Present"));
    }

    // 6. Delete attendance
    @Test
    void testDeleteAttendance() throws Exception {

        doNothing().when(attendanceService).deleteAttendance(1L);

        mockMvc.perform(delete("/attendance/1"))
                .andExpect(status().isNoContent());

        verify(attendanceService).deleteAttendance(1L);
    }

    // 7. Attendance to Student Service communication
    @Test
    void testGetStudentDetails() throws Exception {

        Map<String, Object> student = Map.of(
                "id", 10,
                "name", "Ravi",
                "department", "CSE"
        );

        when(attendanceService.getStudentFromStudentService(
                eq(10L), eq("Bearer test-token")))
                .thenReturn(student);

        mockMvc.perform(get("/attendance/student-details/10")
                .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ravi"));
    }

    // 8. Student details not found
    @Test
    void testStudentDetailsNotFound() throws Exception {

        when(attendanceService.getStudentFromStudentService(
                eq(999L), eq("Bearer test-token")))
                .thenReturn(null);

        mockMvc.perform(get("/attendance/student-details/999")
                .header("Authorization", "Bearer test-token"))
                .andExpect(status().isNotFound());
    }
}
