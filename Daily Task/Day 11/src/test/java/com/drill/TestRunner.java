package com.drill;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Standalone JUnit 5 reflection runner for Day 11 Prompt & Review Drill tests.
 */
public class TestRunner {

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("   RUNNING DAY 11 UNIT TESTS: PROMPT & REVIEW DRILL                             ");
        System.out.println("================================================================================\n");

        int passed = 0;
        int failed = 0;
        Class<?> outerClass = StudentDrillTest.class;

        List<Class<?>> groups = new ArrayList<>();
        for (Class<?> c : outerClass.getDeclaredClasses()) {
            if (c.isAnnotationPresent(Nested.class)) {
                groups.add(c);
            }
        }
        groups.sort(Comparator.comparing(Class::getSimpleName));

        for (Class<?> group : groups) {
            String groupTitle = group.isAnnotationPresent(DisplayName.class)
                    ? group.getAnnotation(DisplayName.class).value()
                    : group.getSimpleName();
            System.out.println("-- " + groupTitle + " --");

            List<Method> testMethods = new ArrayList<>();
            Method beforeEach = null;
            for (Method m : group.getDeclaredMethods()) {
                if (m.isAnnotationPresent(BeforeEach.class)) {
                    beforeEach = m;
                }
                if (m.isAnnotationPresent(Test.class)) {
                    testMethods.add(m);
                }
            }
            testMethods.sort(Comparator.comparing(Method::getName));

            for (Method testMethod : testMethods) {
                String testTitle = testMethod.isAnnotationPresent(DisplayName.class)
                        ? testMethod.getAnnotation(DisplayName.class).value()
                        : testMethod.getName();
                try {
                    Object outerInstance = outerClass.getDeclaredConstructor().newInstance();
                    var nestedCtor = group.getDeclaredConstructor(outerClass);
                    nestedCtor.setAccessible(true);
                    Object nestedInstance = nestedCtor.newInstance(outerInstance);

                    if (beforeEach != null) {
                        beforeEach.setAccessible(true);
                        beforeEach.invoke(nestedInstance);
                    }
                    testMethod.setAccessible(true);
                    testMethod.invoke(nestedInstance);
                    System.out.printf("   [PASSED] %s%n", testTitle);
                    passed++;
                } catch (Throwable t) {
                    Throwable cause = t.getCause() != null ? t.getCause() : t;
                    System.err.printf("   [FAILED] %s%n", testTitle);
                    cause.printStackTrace(System.err);
                    failed++;
                }
            }
            System.out.println();
        }

        System.out.println("--------------------------------------------------------------------------------");
        System.out.printf("Test Execution Summary: %d Passed, %d Failed (Total: %d)%n",
                passed, failed, passed + failed);
        System.out.println("--------------------------------------------------------------------------------");

        if (failed > 0) {
            System.exit(1);
        }
    }
}
