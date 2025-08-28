package edu.t1.javapro1.hw1.test;

import edu.t1.javapro1.hw1.annotation.*;
import edu.t1.javapro1.hw1.exception.TestAssertionError;

public class TestCase {

    @BeforeSuite
    public static void beforeSuite1() {
        System.out.println("invoked beforeSuite1");
    }

    @BeforeSuite
    public static void beforeSuite2() {
        System.out.println("invoked beforeSuite2");
    }

    @AfterSuite
    public static void afterSuite1() {
        System.out.println("invoked afterSuite1");
    }

    @AfterSuite
    public static void afterSuite2() {
        System.out.println("invoked afterSuite2");
    }

    @BeforeEach
    public void beforeEach1() {
        System.out.println("invoked beforeEach1");
    }

    @BeforeEach
    public void beforeEach2() {
        System.out.println("invoked beforeEach2");
    }

    @AfterEach
    public void afterEach1() {
        System.out.println("invoked afterEach1");
    }

    @AfterEach
    public void afterEach2() {
        System.out.println("invoked afterEach2");
    }

    @Test
    public void test1() {
        System.out.println("Test1 default priority. Effective 5");
    }

    @Test
    @Disabled("Тест 2 пропущен")
    public void test2() {
        System.out.println("Test2 disabled. Effective 5");
    }

    @Test(priority = 10)
    public void test3() {
        System.out.println("Test3 priority 10. Effective 10");
    }

    @Test(value = "Test #5")
    public void test5() {
        System.out.println("Test #5 default priority. Effective 5");
        throw new TestAssertionError("test 5 failed");
    }

    @Test
    @Order
    public void test6() {
        System.out.println("Test6 default order. Effective 6");
    }

    @Test
    @Order(8)
    public void test7() {
        System.out.println("Test7 order is 8. Effective 3");
    }

    @Test
    @Order(2)
    public void test8() {
        System.out.println("Test8 order is 2. Effective 9");
    }

    @Test("Test #9")
    @Order(10)
    public void test9() {
        System.out.println("Test #9 order is 10. Effective 1");
        throw new TestAssertionError("test 5 failed");
    }

    @Test
    @Order(1)
    public void test11() {
        System.out.println("Test11 order is 1. Effective 10");
    }

    @Test
    @Order
    public void test12() {
        System.out.println("Test12 default order. Effective 6");
    }

    @Test
    @Disabled("Тест 4 пропущен")
    public void test4() {
        System.out.println("Test4 disabled. Effective 5");
    }

    @Test(priority = 0)
    public void test13() {
        System.out.println("Test13 priority 0. Effective 1");
    }

    @Test(priority = 1)
    public void test14() {
        System.out.println("Test14 priority 1. Effective 1");
    }

}
