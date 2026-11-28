package soa.exception;

public class AttendanceNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AttendanceNotFoundException(Long id) {
        super("Attendance not found with ID: " + id);
    }
}