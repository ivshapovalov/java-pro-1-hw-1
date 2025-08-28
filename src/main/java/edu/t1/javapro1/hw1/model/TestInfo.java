package edu.t1.javapro1.hw1.model;

public record TestInfo(TestResult result, String name, Throwable exception) {
    public TestInfo(TestResult result, String name) {
        this(result, name, null);
    }
}
