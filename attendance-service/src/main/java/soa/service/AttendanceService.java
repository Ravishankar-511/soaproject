package soa.service;

import java.util.List;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import soa.entity.Attendance;
import soa.repository.AttendanceRepository;
import soa.exception.AttendanceNotFoundException;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final RestClient.Builder restClientBuilder;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            @LoadBalanced RestClient.Builder restClientBuilder) {

        this.attendanceRepository = attendanceRepository;
        this.restClientBuilder = restClientBuilder;
    }

    public Attendance addAttendance(Attendance attendance) {
        return attendanceRepository.save(attendance);
    }

    public List<Attendance> getAllAttendance() {
        return attendanceRepository.findAll();
    }

    public Attendance getAttendanceById(Long id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() -> new AttendanceNotFoundException(id));
    }

    // Get attendance records by student ID
    public List<Attendance> getAttendanceByStudentId(Long studentId) {
        return attendanceRepository.findByStudentId(studentId);
    }

    public Attendance updateAttendance(Long id, Attendance attendance) {

        Attendance existingAttendance =
                attendanceRepository.findById(id)
                .orElseThrow(() -> new AttendanceNotFoundException(id));

        existingAttendance.setStudentId(attendance.getStudentId());
        existingAttendance.setDate(attendance.getDate());
        existingAttendance.setStatus(attendance.getStatus());

        return attendanceRepository.save(existingAttendance);
    }

    public void deleteAttendance(Long id) {

        if (!attendanceRepository.existsById(id)) {
            throw new AttendanceNotFoundException(id);
        }

        attendanceRepository.deleteById(id);
    }

    // Attendance Service → Student Service
    // Forward the original JWT token
    public Object getStudentFromStudentService(
            Long studentId, String authorizationHeader) {

        return restClientBuilder.build()
                .get()
                .uri("http://student-service/students/" + studentId)
                .header("Authorization", authorizationHeader)
                .retrieve()
                .body(Object.class);
    }
}