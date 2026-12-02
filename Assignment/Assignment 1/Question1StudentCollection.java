import java.util.ArrayList;
import java.util.List;

public class Question1StudentCollection {

    public static void main(String[] args) {
        List<Student> students = new ArrayList<>(Student.sampleStudents());

        System.out.println("=== QUESTION 1: STUDENT RECORD COLLECTION ===");
        System.out.println("Total Students Stored: " + students.size());
        for (Student student : students) {
            System.out.printf("ID: %d | Name: %-17s | Marks: %3d%n",
                    student.studentId(), student.name(), student.marks());
        }
    }
}
