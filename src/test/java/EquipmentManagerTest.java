import com.cakwei.self.defence.academy.ms.Equipment;
import com.cakwei.self.defence.academy.ms.managers.EquipmentManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EquipmentManagerTest {

    @TempDir
    Path tempDir;

    private EquipmentManager manager;

    @BeforeEach
    void setUp() {
        Path dbFile = tempDir.resolve("Equipment.txt");
        manager = new EquipmentManager(dbFile.toString());
    }

    @Test
    void testAddFindAndGenerateNextId() {
        Equipment first = manager.add("Foam Mats", "Mats", 12, "Good");
        Equipment second = manager.add("Heavy Bag", "Bags", 4, "Fair");

        assertEquals("EQ001", first.getId());
        assertEquals("EQ002", second.getId());
        assertEquals("EQ003", manager.nextId());

        Equipment loaded = manager.findById("EQ001");
        assertNotNull(loaded);
        assertEquals("Foam Mats", loaded.getName());
        assertEquals(12, loaded.getQuantity());
    }

    @Test
    void testDuplicateNameThrows() {
        manager.add("Boxing Gloves", "Gloves", 8, "Good");
        assertThrows(IllegalArgumentException.class,
                () -> manager.add("  boxing gloves  ", "Gloves", 5, "Fair"));
    }

    @Test
    void testSearchUpdateAndDelete() {
        Equipment item = manager.add("Kick Pad", "Protective Gear", 10, "Good");
        assertEquals(1, manager.search("protective").size());
        assertEquals(1, manager.search("").size());

        manager.update(item.getId(), "Heavy Kick Pad", "Bags", 6, "Fair");
        Equipment updated = manager.findById(item.getId());
        assertNotNull(updated);
        assertEquals("Heavy Kick Pad", updated.getName());
        assertEquals("Bags", updated.getCategory());
        assertEquals(6, updated.getQuantity());
        assertEquals("Fair", updated.getCondition());

        manager.delete(item.getId());
        assertNull(manager.findById(item.getId()));
        assertTrue(manager.getAll().isEmpty());
    }

    @Test
    void testValidateChecksInputs() {
        assertNotNull(EquipmentManager.validate("", "Mats", "5", "Good"));
        assertNotNull(EquipmentManager.validate("Mat", "", "5", "Good"));
        assertNotNull(EquipmentManager.validate("Mat", "Mats", "-1", "Good"));
        assertNotNull(EquipmentManager.validate("Mat", "Mats", "abc", "Good"));
        assertNotNull(EquipmentManager.validate("Mat|1", "Mats", "2", "Good"));
        assertNull(EquipmentManager.validate("Tatami Mat", "Mats", "0", "Good"));
    }
}
