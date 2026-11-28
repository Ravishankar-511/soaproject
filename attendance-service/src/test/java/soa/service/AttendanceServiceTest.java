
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

import soa.entity.Attendance;
import soa.exception.AttendanceNotFoundException;
import soa.repository.AttendanceRepository;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private RestClient.Builder restClientBuilder;

    @InjectMocks
    private AttendanceService attendanceService;

    private Attendance attendance;

    @BeforeEach
    void setUp() {
        attendance = new Attendance(
                1L,
                10L,
                "2026-10-31",
                "Present"
        );
    }

    // 1. Add attendance
    @Test
    void testAddAttendance() {

        when(attendanceRepository.save(attendance))
                .thenReturn(attendance);

        Attendance result =
                attendanceService.addAttendance(attendance);

        assertEquals("Present", result.getStatus());
        assertEquals(10L, result.getStudentId());

        verify(attendanceRepository).save(attendance);
    }

    // 2. Get all attendance records
    @Test
    void testGetAllAttendance() {

        when(attendanceRepository.findAll())
                .thenReturn(Arrays.asList(attendance));

        List<Attendance> result =
                attendanceService.getAllAttendance();

        assertEquals(1, result.size());
        assertEquals("Present", result.get(0).getStatus());
    }

    // 3. Get attendance by ID
    @Test
    void testGetAttendanceById() {

        when(attendanceRepository.findById(1L))
                .thenReturn(Optional.of(attendance));

        Attendance result =
                attendanceService.getAttendanceById(1L);

        assertEquals(10L, result.getStudentId());
    }

    // 4. Attendance not found
    @Test
    void testAttendanceNotFound() {

        when(attendanceRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                AttendanceNotFoundException.class,
                () -> attendanceService.getAttendanceById(999L)
        );
    }

    // 5. Get attendance by student ID
    @Test
    void testGetAttendanceByStudentId() {

        when(attendanceRepository.findByStudentId(10L))
                .thenReturn(Arrays.asList(attendance));

        List<Attendance> result =
                attendanceService.getAttendanceByStudentId(10L);

        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).getStudentId());
    }

    // 6. Update attendance
    @Test
    void testUpdateAttendance() {

        Attendance updatedAttendance = new Attendance(
                1L,
                10L,
                "2026-10-31",
                "Absent"
        );

        when(attendanceRepository.findById(1L))
                .thenReturn(Optional.of(attendance));

        when(attendanceRepository.save(any(Attendance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Attendance result =
                attendanceService.updateAttendance(1L, updatedAttendance);

        assertEquals("Absent", result.getStatus());

        verify(attendanceRepository).save(any(Attendance.class));
    }

    // 7. Delete attendance
    @Test
    void testDeleteAttendance() {

        when(attendanceRepository.existsById(1L))
                .thenReturn(true);

        attendanceService.deleteAttendance(1L);

        verify(attendanceRepository).deleteById(1L);
    }

    // 8. Delete attendance not found
    @Test
    void testDeleteAttendanceNotFound() {

        when(attendanceRepository.existsById(999L))
                .thenReturn(false);

        assertThrows(
                AttendanceNotFoundException.class,
                () -> attendanceService.deleteAttendance(999L)
        );
    }
}
