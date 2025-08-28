package edu.t1.javapro1.hw1;

import edu.t1.javapro1.hw1.model.TestInfo;
import edu.t1.javapro1.hw1.model.TestResult;
import edu.t1.javapro1.hw1.runner.TestRunner;
import edu.t1.javapro1.hw1.test.TestCase;

import java.util.List;
import java.util.Map;

public class Application {
    public static void main(String[] args) {
        Map<TestResult, List<TestInfo>> testsSummary = TestRunner.runTests(TestCase.class);
        printTestSummary(testsSummary);
    }

    private static void printTestSummary(Map<TestResult, List<TestInfo>> testsSummary) {
        final String ANSI_GREEN = "\u001B[32m";
        final String ANSI_RED = "\u001B[31m";
        final String ANSI_YELLOW = "\u001B[33m";
        final String ANSI_RESET = "\u001B[0m";
        final String ANSI_BOLD = "\u001B[1m";

        System.out.println();
        System.out.println(ANSI_BOLD + "📋 TEST RESULTS" + ANSI_RESET);
        System.out.println("=".repeat(60));

        int total = testsSummary.values().stream().mapToInt(List::size).sum();

        TestResult[] order = {TestResult.SUCCESS, TestResult.FAILED, TestResult.ERROR, TestResult.SKIPPED};

        for (TestResult result : order) {
            List<TestInfo> tests = testsSummary.getOrDefault(result, List.of());
            if (tests.isEmpty()) continue;

            String color = switch (result) {
                case SUCCESS -> ANSI_GREEN;
                case FAILED, ERROR -> ANSI_RED;
                case SKIPPED -> ANSI_YELLOW;
            };

            System.out.printf("%n%s%s (%d): %s%n",
                    ANSI_BOLD + color,
                    result.name(),
                    tests.size(),
                    ANSI_RESET);

            System.out.println("  " + "-".repeat(66));

            for (TestInfo test : tests) {
                String testName = test.name();

                String truncatedName = testName.length() > 35
                        ? testName.substring(0, 32) + "..."
                        : String.format("%-35s", testName);

                if (test.exception() != null) {
                    System.out.println(truncatedName + ". Exception: " + test.exception());
                } else {
                    System.out.println(truncatedName);
                }
            }
        }

        int success = testsSummary.getOrDefault(TestResult.SUCCESS, List.of()).size();
        int failed = testsSummary.getOrDefault(TestResult.FAILED, List.of()).size();
        int error = testsSummary.getOrDefault(TestResult.ERROR, List.of()).size();
        int skipped = testsSummary.getOrDefault(TestResult.SKIPPED, List.of()).size();

        System.out.println("".repeat(70));
        System.out.printf(ANSI_BOLD + "✅ SUCCESS: %d | ❌ FAILED: %d | 💥 ERROR: %d | ⏭️  SKIPPED: %d | SUMMARY: %d" + ANSI_RESET + "%n",
                success, failed, error, skipped, total);
        System.out.println();
    }
}
