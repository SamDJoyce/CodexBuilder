
package codexbuilder.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StatLineInfantryTest {

    private StatLineInfantry stats;

    @BeforeEach
    void setUp() {
        stats = new StatLineInfantry(
                "Space Marine",
                4, 4, 4, 4, 1, 4, 1, 8, 3
        );
    }

    @Test
    void constructor_InitializesAllStats() {
        assertEquals("Space Marine", stats.getName());
        assertEquals(4, stats.getWs());
        assertEquals(4, stats.getBs());
        assertEquals(4, stats.getS());
        assertEquals(4, stats.getT());
        assertEquals(1, stats.getW());
        assertEquals(4, stats.getI());
        assertEquals(1, stats.getA());
        assertEquals(8, stats.getLd());
        assertEquals(3, stats.getSv());
    }

    @Test
    void modify_WithValidStat_IncreasesStat() {
        stats.modify("ws", 1);

        assertEquals(5, stats.getWs());
    }

    @Test
    void modify_WithNegativeModifier_DecreasesStat() {
        stats.modify("bs", -1);

        assertEquals(3, stats.getBs());
    }

    @Test
    void modify_WithUppercaseStat_UpdatesStat() {
        stats.modify("WS", 2);

        assertEquals(6, stats.getWs());
    }

    @Test
    void modify_WithAllInfantryStats_UpdatesCorrectValues() {
        stats.modify("ws", 1);
        stats.modify("bs", 1);
        stats.modify("s", 1);
        stats.modify("t", 1);
        stats.modify("w", 1);
        stats.modify("i", 1);
        stats.modify("a", 1);
        stats.modify("ld", 1);
        stats.modify("sv", 1);

        assertEquals(5, stats.getWs());
        assertEquals(5, stats.getBs());
        assertEquals(5, stats.getS());
        assertEquals(5, stats.getT());
        assertEquals(2, stats.getW());
        assertEquals(5, stats.getI());
        assertEquals(2, stats.getA());
        assertEquals(9, stats.getLd());
        assertEquals(4, stats.getSv());
    }

    @Test
    void modify_WithUnknownStat_DoesNothing() {
        stats.modify("unknown", 5);

        assertEquals(4, stats.getWs());
        assertEquals(4, stats.getBs());
    }

    @Test
    void unusedVehicleStats_ReturnZero() {
        assertEquals(0, stats.getFront());
        assertEquals(0, stats.getSide());
        assertEquals(0, stats.getRear());
    }

    @Test
    void setUnusedVehicleStats_DoesNotChangeValues() {
        stats.setFront(10);
        stats.setSide(10);
        stats.setRear(10);

        assertEquals(0, stats.getFront());
        assertEquals(0, stats.getSide());
        assertEquals(0, stats.getRear());
    }

    @Test
    void equals_IdenticalStats_ReturnsTrue() {
        StatLineInfantry other = new StatLineInfantry(
                "Space Marine",
                4, 4, 4, 4, 1, 4, 1, 8, 3
        );

        assertEquals(stats, other);
        assertEquals(stats.hashCode(), other.hashCode());
    }

    @Test
    void equals_DifferentStats_ReturnsFalse() {
        StatLineInfantry other = new StatLineInfantry(
                "Space Marine",
                5, 4, 4, 4, 1, 4, 1, 8, 3
        );

        assertNotEquals(stats, other);
    }
}
