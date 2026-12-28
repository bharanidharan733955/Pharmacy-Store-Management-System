package com.assignment8.quality;

import com.assignment8.quality.service.GradeCalculator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class GradeCalculatorTest {

    private final GradeCalculator calculator = new GradeCalculator();

    @ParameterizedTest(name = "marks={0} -> grade={1}, passing={2}")
    @DisplayName("Boundary marks: 0, 49, 50, 74, 75, 100")
    @CsvSource({
            "0,   FAIL,        false",
            "49,  FAIL,        false",
            "50,  PASS,        true",
            "74,  PASS,        true",
            "75,  DISTINCTION, true",
            "100, DISTINCTION, true"
    })
    public void testBoundaryMarks(int marks, String expectedGrade, boolean expectedPassing) {
        assertEquals(expectedGrade, calculator.calculateGrade(marks));
        assertEquals(expectedPassing, calculator.isPassing(marks));
    }

    @ParameterizedTest(name = "invalid marks={0} throws IllegalArgumentException")
    @ValueSource(ints = {-1, -50, 101, 150})
    public void testInvalidMarksRejected(int invalidMarks) {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateGrade(invalidMarks));
    }
}
