import com.cakwei.self.defence.academy.ms.Role;
import com.cakwei.self.defence.academy.ms.User;
import com.cakwei.self.defence.academy.ms.utils.PasswordUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    @Test
    public void testCsvRoundTripIncludingBcryptHash() {
        String hash = PasswordUtils.hashPassword("Pa,ss@word1");
        User original = User.create("id-1", "john_doe", "john@example.com", hash, Role.INSTRUCTOR, "2026-10-01 10:00:00");

        User parsed = User.fromCsvLine(original.toCsvLine());

        assertNotNull(parsed);
        assertEquals("id-1", parsed.getUserId());
        assertEquals("john_doe", parsed.getUsername());
        assertEquals("john@example.com", parsed.getEmail());
        assertEquals(hash, parsed.getPassword());
        assertEquals(Role.INSTRUCTOR, parsed.getRole());
        assertEquals("2026-10-01 10:00:00", parsed.getCreatedAt());
    }

    @Test
    public void testFromCsvLineNullBlankOrShortReturnsNull() {
        assertNull(User.fromCsvLine(null));
        assertNull(User.fromCsvLine("   "));
        assertNull(User.fromCsvLine("a,b,c"));
    }

    @Test
    public void testUnknownRoleFallsBackToStudent() {
        User u = User.fromCsvLine("id,name,e@x.com,hash,NOT_A_ROLE,2026-10-01 10:00:00");
        assertNotNull(u);
        assertEquals(Role.STUDENT, u.getRole());
    }

    @Test
    public void testCreateReturnsCorrectSubclassForEachRole() {
        for (Role role : Role.values()) {
            User u = User.create("id", "name", "e@x.com", "hash", role, "now");
            assertEquals(role, u.getRole());
        }
        assertEquals(Role.STUDENT, User.create("id", "name", "e@x.com", "hash", null, "now").getRole());
    }
}

