package soa.exception;

public class ResultNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ResultNotFoundException(Long id) {
        super("Result not found with ID: " + id);
    }
}