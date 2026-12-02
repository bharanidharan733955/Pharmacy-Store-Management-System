package com.pharmacy.practical;

import com.pharmacy.practical.service.PharmacyPracticalTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Standalone JUnit 5 reflection runner requiring only junit-jupiter-api on the classpath.
 */
public class TestRunner {

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("   RUNNING DAY 12 UNIT TESTS: A1 CORE JAVA PRACTICAL (PHARMACY STORE)          ");
        System.out.println("================================================================================\n");

        int passed = 0;
        int failed = 0;
        Class<?> outerClass = PharmacyPracticalTest.class;

        Class<?>[] nestedClasses = outerClass.getDeclaredClasses();
        List<Class<?>> orderedGroups = new ArrayList<>();
        for (Class<?> c : nestedClasses) {
            if (c.isAnnotationPresent(Nested.class)) {
                orderedGroups.add(c);
            }
        }
        orderedGroups.sort(Comparator.comparing(Class::getSimpleName));

        for (Class<?> nestedClass : orderedGroups) {
            String groupName = nestedClass.isAnnotationPresent(DisplayName.class)
                    ? nestedClass.getAnnotation(DisplayName.class).value()
                    : nestedClass.getSimpleName();
            System.out.println("-- " + groupName + " --");

            List<Method> testMethods = new ArrayList<>();
            Method nestedBeforeEach = null;
            for (Method method : nestedClass.getDeclaredMethods()) {
                if (method.isAnnotationPresent(BeforeEach.class)) {
                    nestedBeforeEach = method;
                }
                if (method.isAnnotationPresent(Test.class)) {
                    testMethods.add(method);
                }
            }
            testMethods.sort(Comparator.comparing(Method::getName));

            for (Method testMethod : testMethods) {
                String testName = testMethod.isAnnotationPresent(DisplayName.class)
                        ? testMethod.getAnnotation(DisplayName.class).value()
                        : testMethod.getName();
                try {
                    Object outerInstance = outerClass.getDeclaredConstructor().newInstance();
                    var nestedCtor = nestedClass.getDeclaredConstructor(outerClass);
                    nestedCtor.setAccessible(true);
                    Object nestedInstance = nestedCtor.newInstance(outerInstance);

                    for (Method m : outerClass.getDeclaredMethods()) {
                        if (m.isAnnotationPresent(BeforeEach.class)) {
                            m.setAccessible(true);
                            m.invoke(outerInstance);
                        }
                    }
                    if (nestedBeforeEach != null) {
                        nestedBeforeEach.setAccessible(true);
                        nestedBeforeEach.invoke(nestedInstance);
                    }

                    testMethod.setAccessible(true);
                    testMethod.invoke(nestedInstance);
                    System.out.printf("   [PASSED] %s%n", testName);
                    passed++;
                } catch (Throwable t) {
                    Throwable cause = t.getCause() != null ? t.getCause() : t;
                    System.err.printf("   [FAILED] %s%n", testName);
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

