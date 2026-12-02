import java.util.List;

public class Question1StreamAnalytics {

    public static void main(String[] args) {
        List<Student> students = Student.sampleStudents();

        long passedCount = students.stream()
                .filter(student -> student.marks() >= 50)
                .count();

        int highestMark = students.stream()
                .mapToInt(Student::marks)
                .max()
                .orElse(0);

        double averageMark = students.stream()
                .mapToInt(Student::marks)
                .average()
                .orElse(0.0);

        System.out.println("=== ASSIGNMENT 2 - QUESTION 1: STREAM PIPELINE ANALYTICS ===");
        System.out.println("Total Students : " + students.size());
        System.out.println("Passed Count   : " + passedCount);
        System.out.println("Highest Mark   : " + highestMark);
        System.out.printf("Average Mark   : %.2f%n", averageMark);
    }
}
