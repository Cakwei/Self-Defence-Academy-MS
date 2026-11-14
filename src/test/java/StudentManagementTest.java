import com.cakwei.self.defence.academy.ms.Role;
import com.cakwei.self.defence.academy.ms.StudentReport;
import com.cakwei.self.defence.academy.ms.User;
import com.cakwei.self.defence.academy.ms.managers.UserManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class StudentManagementTest {

    @TempDir
    Path tempDir;

    private UserManager userManager;
    private StudentReport studentReport;

    @BeforeEach
    void setUp() throws IOException {
        Path dbPath = tempDir.resolve("Users.txt");
        userManager = new UserManager(dbPath);
        studentReport = new StudentReport(userManager);

        // Seed mixed roles
        userManager.registerUser("admin1", "admin1@academy.com", "!AdminPass1", Role.ADMIN);
        userManager.registerUser("inst1", "inst1@academy.com", "!InstPass1", Role.INSTRUCTOR);
        userManager.registerUser("studentA", "studentA@academy.com", "!StudPass1", Role.STUDENT);
        userManager.registerUser("studentB", "studentB@academy.com", "!StudPass1", Role.STUDENT);
    }

    @Test
    void testLoadAllStudentsExcludesStaff() {
        List<User> students = studentReport.loadAllStudents();
        assertEquals(2, students.size());
        assertTrue(students.stream().allMatch(u -> u.getRole() == Role.STUDENT));
    }

    @Test
    void testAddStudentSuccess() throws IOException {
        User created = studentReport.addStudent("studentC", "studentC@academy.com", "!ValidPass1");
        assertNotNull(created);
        assertEquals("studentC", created.getUsername());
        assertEquals(Role.STUDENT, created.getRole());
        assertTrue(created.getPassword().startsWith("$2a$"));

        assertEquals(3, studentReport.loadAllStudents().size());
    }

    @Test
    void testAddStudentDuplicateUsernameThrows() {
        assertThrows(IllegalArgumentException.class, () ->
            studentReport.addStudent("studentA", "unique@academy.com", "!ValidPass1")
        );
    }

    @Test
    void testAddStudentInvalidEmailThrows() {
        assertThrows(IllegalArgumentException.class, () ->
            studentReport.addStudent("studentD", "not-an-email", "!ValidPass1")
        );
    }

    @Test
    void testUpdateStudentSuccess() throws IOException {
        User target = studentReport.loadAllStudents().stream()
                .filter(u -> u.getUsername().equals("studentA"))
                .findFirst()
                .orElseThrow();

        User updated = studentReport.updateStudent(target.getUserId(), "studentA_new", "studentA_new@academy.com");
        assertEquals("studentA_new", updated.getUsername());
        assertEquals("studenta_new@academy.com", updated.getEmail());
        assertEquals(Role.STUDENT, updated.getRole());
    }

    @Test
    void testUpdateStaffViaStudentServiceThrows() throws IOException {
        User admin = userManager.getAllUsers().stream()
                .filter(u -> u.getRole() == Role.ADMIN)
                .findFirst()
                .orElseThrow();

        assertThrows(IllegalArgumentException.class, () ->
            studentReport.updateStudent(admin.getUserId(), "hackedAdmin", "hacked@academy.com")
        );
    }

    @Test
    void testDeleteStudentSuccess() throws IOException {
        User target = studentReport.loadAllStudents().get(0);
        boolean deleted = studentReport.deleteStudent(target.getUserId());
        assertTrue(deleted);
        assertEquals(1, studentReport.loadAllStudents().size());
    }

    @Test
    void testDeleteStaffViaStudentServiceThrows() throws IOException {
        User instructor = userManager.getAllUsers().stream()
                .filter(u -> u.getRole() == Role.INSTRUCTOR)
                .findFirst()
                .orElseThrow();

        assertThrows(IllegalArgumentException.class, () ->
            studentReport.deleteStudent(instructor.getUserId())
        );
    }

    @Test
    void testGenerateReportWithSearchFilter() {
        studentReport.setSearchFilter("studentb");
        studentReport.generate();

        assertEquals(2, studentReport.getTotalStudents());
        assertEquals(1, studentReport.getFilteredStudents().size());
        assertEquals("studentB", studentReport.getFilteredStudents().get(0).getUsername());
        assertEquals("Total Registered Students: 2 (Showing: 1)", studentReport.getSummaryText());
    }
}
