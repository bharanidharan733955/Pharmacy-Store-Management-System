import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class Question2FunctionalInterfaces {

    public static void main(String[] args) {
        List<Student> students = Student.sampleStudents();

        Predicate<Student> scoredFiftyOrAbove = student -> student.marks() >= 50;
        Function<Student, String> toDisplayString = student -> String.format(
                "ID: %d | Name: %-17s | Marks: %3d",
                student.studentId(),
                student.name(),
                student.marks()
        );
        Consumer<String> printResult = System.out::println;

        System.out.println("=== QUESTION 2: PREDICATE, FUNCTION & CONSUMER (Marks >= 50) ===");
        students.stream()
                .filter(scoredFiftyOrAbove)
                .map(toDisplayString)
                .forEach(printResult);
    }
}
