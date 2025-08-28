package edu.t1.javapro1.hw1.exception;

public class BadTestClassError extends RuntimeException {
    
    private final String message;

    public BadTestClassError(String message) {
        super(message);
        this.message = message;
    }
}
