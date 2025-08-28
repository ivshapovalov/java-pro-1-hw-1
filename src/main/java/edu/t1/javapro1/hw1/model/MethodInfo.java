package edu.t1.javapro1.hw1.model;

import java.lang.reflect.Method;

public record MethodInfo(String name, Method method) {
    public MethodInfo(Method method) {
        this(method.getName(), method);
    }
}
