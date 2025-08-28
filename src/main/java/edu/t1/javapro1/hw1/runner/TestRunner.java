package edu.t1.javapro1.hw1.runner;

import edu.t1.javapro1.hw1.annotation.*;
import edu.t1.javapro1.hw1.exception.BadTestClassError;
import edu.t1.javapro1.hw1.exception.TestAssertionError;
import edu.t1.javapro1.hw1.model.MethodInfo;
import edu.t1.javapro1.hw1.model.TestInfo;
import edu.t1.javapro1.hw1.model.TestResult;

import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;

public class TestRunner {

    private static final int MIN_ORDER = 1;
    private static final int MAX_ORDER = 10;
    private static final int MIN_PRIORITY = 0;
    private static final int MAX_PRIORITY = 10;
    private static final int MAX_EFFECTIVE_PRIORITY = 10;
    private static final int MIN_EFFECTIVE_PRIORITY = 1;
    private static final int DEFAULT_EFFECTIVE_PRIORITY = 5;

    public static Map<TestResult, List<TestInfo>> runTests(Class<?> testClass) {

        System.out.println("Prepare tests for class: " + testClass.getName());
        Object currentTestInstance = createTestInstance(testClass);
        Map<Class<? extends Annotation>, List<MethodInfo>> methodsByType = createMethodByTypeMap(testClass);

        System.out.println("Execute before all tests methods");
        List<MethodInfo> beforeSuiteMethods = methodsByType.getOrDefault(BeforeSuite.class, Collections.emptyList());
        executeNonTestMethods(currentTestInstance, beforeSuiteMethods);

        System.out.println("Execute test methods");
        Map<TestResult, List<TestInfo>> testsSummary = executeTestMethods(currentTestInstance, methodsByType);

        System.out.println("Execute after all tests methods");
        List<MethodInfo> afterSuiteMethods = methodsByType.getOrDefault(AfterSuite.class, Collections.emptyList());
        executeNonTestMethods(currentTestInstance, afterSuiteMethods);

        return testsSummary;
    }

    private static Object createTestInstance(Class<?> testClass) {
        Object currentTestInstance;
        try {
            Class<?> clazz = Class.forName(testClass.getName());
            Constructor<?> constructor = clazz.getDeclaredConstructor();
            currentTestInstance = constructor.newInstance();
            System.out.println("Test instance created");
        } catch (Exception e) {
            throw new BadTestClassError("Test class '%s' could not be instantiated".formatted(testClass.getName()));
        }

        return currentTestInstance;
    }

    private static void executeNonTestMethods(Object currentTestInstance, List<MethodInfo> methods) {
        methods.forEach(
                methodInfo -> {
                    try {
                        methodInfo.method().invoke(currentTestInstance);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
        );
    }

    private static Map<TestResult, List<TestInfo>> executeTestMethods(
            Object currentTestInstance,
            Map<Class<? extends Annotation>, List<MethodInfo>> methodsByType) {

        List<MethodInfo> beforeEachMethods = methodsByType.getOrDefault(BeforeEach.class, Collections.emptyList());
        List<MethodInfo> testMethods = methodsByType.getOrDefault(Test.class, Collections.emptyList());
        List<MethodInfo> afterEachMethods = methodsByType.getOrDefault(AfterEach.class, Collections.emptyList());

        System.out.println("Sort tests methods by order and priority");

        testMethods.sort((m1, m2) -> {
            int order1 = calculateEffectivePriority(m1);
            int order2 = calculateEffectivePriority(m2);
            if (order1 == order2) {
                return m1.name().compareTo(m2.name());
            }
            return order2 - order1;
        });

        Map<TestResult, List<TestInfo>> testsSummary = LinkedHashMap.newLinkedHashMap(testMethods.size());
        for (MethodInfo methodInfo : testMethods) {
            try {
                Method method = methodInfo.method();
                if (method.isAnnotationPresent(Disabled.class)) {
                    handleDisabled(method);
                    testsSummary.computeIfAbsent(TestResult.SKIPPED,
                            k -> new ArrayList<>()).add(new TestInfo(TestResult.SKIPPED, methodInfo.name()));
                    printTestResult(methodInfo.name(),TestResult.SKIPPED);
                    continue;
                }
                executeNonTestMethods(currentTestInstance, beforeEachMethods);

                method.invoke(currentTestInstance);
                testsSummary.computeIfAbsent(TestResult.SUCCESS,
                        k -> new ArrayList<>()).add(new TestInfo(TestResult.SUCCESS, methodInfo.name()));
                printTestResult(methodInfo.name(),TestResult.SUCCESS);

                executeNonTestMethods(currentTestInstance, afterEachMethods);

            } catch (InvocationTargetException e) {
                if (e.getTargetException() instanceof TestAssertionError) {
                    testsSummary.computeIfAbsent(TestResult.FAILED,
                            k -> new ArrayList<>()).add(new TestInfo(TestResult.FAILED, methodInfo.name(), e.getCause()));
                    printTestResult(methodInfo.name(),TestResult.FAILED);
                } else {
                    testsSummary.computeIfAbsent(TestResult.ERROR,
                            k -> new ArrayList<>()).add(new TestInfo(TestResult.ERROR, methodInfo.name(), e.getCause()));
                    printTestResult(methodInfo.name(),TestResult.ERROR);
                }
            } catch (Exception e) {
                testsSummary.computeIfAbsent(TestResult.ERROR,
                        k -> new ArrayList<>()).add(new TestInfo(TestResult.ERROR, methodInfo.name(), e));
                printTestResult(methodInfo.name(),TestResult.ERROR);
            }
        }

        return testsSummary;
    }

    private static void printTestResult(String methodName, TestResult result) {
        final String ANSI_GREEN = "\u001B[32m";
        final String ANSI_RED = "\u001B[31m";
        final String ANSI_YELLOW = "\u001B[33m";
        final String ANSI_RESET = "\u001B[0m";
        final String ANSI_BOLD = "\u001B[1m";

        String color = switch (result) {
            case SUCCESS -> ANSI_GREEN;
            case FAILED, ERROR -> ANSI_RED;
            case SKIPPED -> ANSI_YELLOW;
        };

        System.out.printf("%s Test '%s': %s %s%n",
                ANSI_BOLD + color,
                methodName,
                result.name(),
                ANSI_RESET);
    }

    private static Map<Class<? extends Annotation>, List<MethodInfo>> createMethodByTypeMap(Class<?> testClass) {
        Method[] methods = testClass.getDeclaredMethods();

        Map<Class<? extends Annotation>, List<MethodInfo>> methodsByType = new HashMap<>();
        for (Method method : methods) {
            if (isBeforeSuite(method)) {
                methodsByType.computeIfAbsent(BeforeSuite.class,
                        k -> new ArrayList<>()).add(new MethodInfo(method));
            } else if (isAfterSuite(method)) {
                methodsByType.computeIfAbsent(AfterSuite.class,
                        k -> new ArrayList<>()).add(new MethodInfo(method));
            } else if (isBeforeEach(method)) {
                methodsByType.computeIfAbsent(BeforeEach.class,
                        k -> new ArrayList<>()).add(new MethodInfo(method));
            } else if (ifAfterEach(method)) {
                methodsByType.computeIfAbsent(AfterEach.class,
                        k -> new ArrayList<>()).add(new MethodInfo(method));
            } else if (isTest(method)) {
                methodsByType.computeIfAbsent(Test.class,
                        k -> new ArrayList<>()).add(new MethodInfo(getTestName(method), method));
            }
        }

        return methodsByType;
    }

    private static boolean isBeforeSuite(Method method) {
        if (method.isAnnotationPresent(BeforeSuite.class)) {
            if (Modifier.isStatic(method.getModifiers())) {
                return true;
            } else {
                throw new BadTestClassError("@BeforeSuite allowed only on static methods. Method '%s' is instance method."
                        .formatted(method.getName()));
            }
        }

        return false;
    }

    private static boolean isAfterSuite(Method method) {
        if (method.isAnnotationPresent(AfterSuite.class)) {
            if (Modifier.isStatic(method.getModifiers())) {
                return true;
            } else {
                throw new BadTestClassError("@AfterSuite allowed only on static methods. Method '%s' is instance method."
                        .formatted(method.getName()));
            }
        }

        return false;
    }

    private static boolean isBeforeEach(Method method) {
        if (method.isAnnotationPresent(BeforeEach.class)) {
            if (!Modifier.isStatic(method.getModifiers())) {
                return true;
            } else {
                throw new BadTestClassError("@BeforeEach allowed only on instance methods. Method '%s' is class method."
                        .formatted(method.getName()));
            }
        }

        return false;
    }

    private static boolean ifAfterEach(Method method) {
        if (method.isAnnotationPresent(AfterEach.class)) {
            if (!Modifier.isStatic(method.getModifiers())) {
                return true;
            } else {
                throw new BadTestClassError("@AfterEach allowed only on instance methods. Method '%s' is class method."
                        .formatted(method.getName()));
            }
        }

        return false;
    }

    private static boolean isTest(Method method) {
        if (method.isAnnotationPresent(Test.class)) {
            if (!Modifier.isStatic(method.getModifiers())) {
                return true;
            } else {
                throw new BadTestClassError("@Test allowed only on instance methods. Method '%s' is class method."
                        .formatted(method.getName()));
            }
        }

        return false;
    }

    private static String getTestName(Method method) {
        Test test = method.getAnnotation(Test.class);
        String methodName = method.getName();
        if (Objects.nonNull(test.value()) && !test.value().isBlank()) {
            methodName = test.value();
        }

        return methodName;
    }

    public static int calculateEffectivePriority(MethodInfo methodInfo) {
        Method method = methodInfo.method();

        if (method.isAnnotationPresent(Order.class)) {
            int orderValue = method.getAnnotation(Order.class).value();

            if (orderValue < MIN_ORDER || orderValue > MAX_ORDER) {
                throw new BadTestClassError("@Order value allowed in interval [1;10]. Defined: '%s'".formatted(orderValue));
            }
            int value = Math.max(MIN_EFFECTIVE_PRIORITY, Math.min(MAX_EFFECTIVE_PRIORITY, orderValue));

            return MAX_EFFECTIVE_PRIORITY + (MIN_ORDER - MIN_PRIORITY) - value;
        }

        if (method.isAnnotationPresent(Test.class)) {
            Test test = method.getAnnotation(Test.class);

            if (test.priority() < MIN_PRIORITY || test.priority() > MAX_PRIORITY) {
                throw new BadTestClassError("@Test priority allowed in interval [0;10]. Defined: '%s'".formatted(test.priority()));
            }
            int value = Math.max(MIN_PRIORITY, Math.min(MAX_EFFECTIVE_PRIORITY, test.priority()));

            return Math.max(MIN_EFFECTIVE_PRIORITY, value);
        }

        return DEFAULT_EFFECTIVE_PRIORITY;
    }

    private static void handleDisabled(Method method) {
        Disabled annotation = method.getAnnotation(Disabled.class);
        String message = annotation.value();
        System.out.printf("Test '%s' skipped. Cause: %s%n", method.getName(), message);
    }

}
