import com.cakwei.self.defence.academy.ms.utils.PasswordUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PasswordUtilsTest {

    @Test
    public void testHashIsBcryptFormatAndCsvSafe() {
        String hash = PasswordUtils.hashPassword("SecretPass#123");

        assertNotNull(hash);
        assertTrue(hash.startsWith("$2"), "Expected BCrypt prefix");
        assertEquals(60, hash.length());
        assertFalse(hash.contains(","));
    }

    @Test
    public void testSamePasswordProducesDifferentHashesDueToSalt() {
        String pass = "SecretPass#123";
        String hash1 = PasswordUtils.hashPassword(pass);
        String hash2 = PasswordUtils.hashPassword(pass);

        assertNotEquals(hash1, hash2);
        assertTrue(PasswordUtils.verifyPassword(pass, hash1));
        assertTrue(PasswordUtils.verifyPassword(pass, hash2));
    }

    @Test
    public void testVerifyPassword() {
        String plain = "MyP@ssw0rd!";
        String hash = PasswordUtils.hashPassword(plain);

        assertTrue(PasswordUtils.verifyPassword(plain, hash));
        assertFalse(PasswordUtils.verifyPassword("WrongPassword", hash));
        assertFalse(PasswordUtils.verifyPassword(plain.toLowerCase(), hash));
        assertFalse(PasswordUtils.verifyPassword(null, hash));
        assertFalse(PasswordUtils.verifyPassword(plain, null));
    }

    @Test
    public void testPasswordWithCommaAndSpecialCharacters() {
        String plain = "Pa,ss\"w0rd;'!\\";
        String hash = PasswordUtils.hashPassword(plain);

        assertFalse(hash.contains(","));
        assertTrue(PasswordUtils.verifyPassword(plain, hash));
    }

    @Test
    public void testVerifyMalformedOrLegacyHashReturnsFalse() {
        assertFalse(PasswordUtils.verifyPassword("MyP@ssw0rd!", "not-a-hash"));
        assertFalse(PasswordUtils.verifyPassword("MyP@ssw0rd!", ""));
        // Legacy unsalted SHA-256 hex is no longer supported
        assertFalse(PasswordUtils.verifyPassword("MyP@ssw0rd!",
                "22f23cc84b1f140b03bd79459c26250dcfdbf0f88a20823295cf152bbc6fa16a"));
    }

    @Test
    public void testHashPasswordNullThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> PasswordUtils.hashPassword(null));
    }
}
