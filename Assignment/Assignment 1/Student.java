import java.util.List;

public record Student(int studentId, String name, int marks) {

    public Student {
        if (studentId <= 0) {
            throw new IllegalArgumentException("Student ID must be positive.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name must not be blank.");
        }
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        }
        name = name.trim();
    }

    public static List<Student> sampleStudents() {
        return List.of(
                new Student(101, "Aarav Sharma", 94),
                new Student(102, "Diya Nair", 82),
                new Student(103, "Rohan Verma", 47),
                new Student(104, "Sneha Iyer", 76),
                new Student(105, "Kabir Mehta", 55),
                new Student(106, "Ananya Gupta", 91),
                new Student(107, "Vikram Rao", 38),
                new Student(108, "Priya Menon", 68),
                new Student(109, "Arjun Patel", 50),
                new Student(110, "Meera Krishnan", 87),
                new Student(111, "Siddharth Joshi", 42),
                new Student(112, "Neha Kulkarni", 73)
        );
    }
}
