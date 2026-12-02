import java.util.List;
import java.util.Optional;

public class Question4OptionalSearch {

    public static Optional<Student> findStudentById(List<Student> students, int studentId) {
        return students.stream()
                .filter(student -> student.studentId() == studentId)
                .findFirst();
    }

    public static void main(String[] args) {
        List<Student> students = Student.sampleStudents();

        System.out.println("=== QUESTION 4: OPTIONAL STUDENT SEARCH ===");
        printSearchResult(students, 106);
        printSearchResult(students, 999);
    }

    private static void printSearchResult(List<Student> students, int targetId) {
        Optional<Student> match = findStudentById(students, targetId);
        match.ifPresentOrElse(
                student -> System.out.printf("Search ID %d -> Found: %s (Marks: %d)%n",
                        targetId, student.name(), student.marks()),
                () -> System.out.printf("Search ID %d -> No student record found.%n", targetId)
        );
    }
}
