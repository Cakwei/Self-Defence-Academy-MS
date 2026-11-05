import com.cakwei.self.defence.academy.ms.InstructorRating;
import com.cakwei.self.defence.academy.ms.managers.RatingManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RatingManagerTest {

    @TempDir
    Path tempDir;

    private RatingManager ratingManager;

    @BeforeEach
    public void setUp() {
        Path tempDb = tempDir.resolve("RatingsTest.txt");
        ratingManager = new RatingManager(tempDb);
    }

    @Test
    public void testAutoSeedsInitialRatings() throws IOException {
        List<InstructorRating> ratings = ratingManager.getAllRatings();
        assertFalse(ratings.isEmpty());
        assertTrue(ratings.size() >= 2);
    }

    @Test
    public void testAddRatingSuccess() throws IOException {
        InstructorRating rating = ratingManager.addRating("EthanW", "ProfJane", "Boxing Basics", 5, "Incredible coach!");
        assertNotNull(rating);
        assertTrue(rating.getRatingId().startsWith("RAT-"));
        assertEquals("EthanW", rating.getStudentUsername());
        assertEquals("ProfJane", rating.getInstructorName());
        assertEquals(5, rating.getScore());
        assertEquals("Incredible coach!", rating.getFeedback());

        List<InstructorRating> janeRatings = ratingManager.getRatingsForInstructor("ProfJane");
        assertTrue(janeRatings.stream().anyMatch(r -> "EthanW".equals(r.getStudentUsername())));
    }

    @Test
    public void testAddRatingInvalidScoreThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            ratingManager.addRating("EthanW", "ProfJane", "Boxing", 0, "Too low");
        });

        assertThrows(IllegalArgumentException.class, () -> {
            ratingManager.addRating("EthanW", "ProfJane", "Boxing", 6, "Too high");
        });
    }

    @Test
    public void testAddRatingMissingFieldsThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            ratingManager.addRating("", "ProfJane", "Boxing", 5, "Good");
        });

        assertThrows(IllegalArgumentException.class, () -> {
            ratingManager.addRating("EthanW", "", "Boxing", 5, "Good");
        });

        assertThrows(IllegalArgumentException.class, () -> {
            ratingManager.addRating("EthanW", "ProfJane", "", 5, "Good");
        });
    }

    @Test
    public void testGetAverageScoreForInstructor() throws IOException {
        // Initial seed has ProfJane with score 5
        double initialAvg = ratingManager.getAverageScoreForInstructor("ProfJane");
        assertEquals(5.0, initialAvg, 0.01);

        // Add a 3-star rating
        ratingManager.addRating("SophiaV", "ProfJane", "Taekwondo", 3, "Decent class");
        double newAvg = ratingManager.getAverageScoreForInstructor("ProfJane");
        assertEquals(4.0, newAvg, 0.01); // (5 + 3) / 2 = 4.0

        // Non-existent instructor returns 0.0
        assertEquals(0.0, ratingManager.getAverageScoreForInstructor("NonExistent"), 0.01);
    }

    @Test
    public void testSearchRatings() throws IOException {
        List<InstructorRating> results = ratingManager.searchRatings("ProfJane");
        assertFalse(results.isEmpty());
        assertEquals("ProfJane", results.get(0).getInstructorName());

        List<InstructorRating> byClass = ratingManager.searchRatings("Judo");
        assertFalse(byClass.isEmpty());
    }
}

