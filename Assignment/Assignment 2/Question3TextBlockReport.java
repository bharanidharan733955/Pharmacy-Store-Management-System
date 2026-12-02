import java.util.List;

public class Question3TextBlockReport {

    public static String mapMarksToGrade(int marks) {
        return switch (marks / 10) {
            case 10, 9 -> "A+";
            case 8 -> "A";
            case 7 -> "B";
            case 6 -> "C";
            case 5 -> "D";
            default -> "F";
        };
    }

    public static void main(String[] args) {
        List<Student> students = Student.sampleStudents();

        long passedCount = students.stream()
                .filter(s -> s.marks() >= 50)
                .count();

        int highestMark = students.stream()
                .mapToInt(Student::marks)
                .max()
                .orElse(0);

        double averageMark = students.stream()
                .mapToInt(Student::marks)
                .average()
                .orElse(0.0);

        StringBuilder rows = new StringBuilder();
        for (Student student : students) {
            rows.append(String.format("  ID: %d | Name: %-17s | Marks: %3d | Grade: %-2s%n",
                    student.studentId(),
                    student.name(),
                    student.marks(),
                    mapMarksToGrade(student.marks())));
        }

        String report = """
                ======================================================================
                     ASSIGNMENT 2 - QUESTION 3: TEXT-BLOCK GRADE REPORT
                ======================================================================
                  Total Students : %d
                  Passed         : %d
                  Highest Mark   : %d
                  Average Mark   : %.2f
                ----------------------------------------------------------------------
                %s======================================================================
                """.formatted(
                students.size(),
                passedCount,
                highestMark,
                averageMark,
                rows.toString()
        );

        System.out.print(report);
    }
}
