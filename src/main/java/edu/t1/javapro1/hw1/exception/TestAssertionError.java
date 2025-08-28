package edu.t1.javapro1.hw1.exception;

public class TestAssertionError extends RuntimeException {
    private final String message;

    public TestAssertionError(String message) {
        super(message);
        this.message = message;
    }
}
