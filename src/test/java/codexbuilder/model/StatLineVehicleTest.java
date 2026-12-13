
package codexbuilder.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StatLineVehicleTest {

    private StatLineVehicle stats;

    @BeforeEach
    void setUp() {
        stats = new StatLineVehicle(
                "Predator",
                4, 13, 11, 10
        );
    }

    @Test
    void constructor_InitializesAllStats() {
        assertEquals("Predator", stats.getName());
        assertEquals(4, stats.getBs());
        assertEquals(13, stats.getFront());
        assertEquals(11, stats.getSide());
        assertEquals(10, stats.getRear());
    }

    @Test
    void modify_WithValidStats_UpdatesValues() {
        stats.modify("bs", 1);
        stats.modify("front", 1);
        stats.modify("side", -1);
        stats.modify("rear", 2);

        assertEquals(5, stats.getBs());
        assertEquals(14, stats.getFront());
        assertEquals(10, stats.getSide());
        assertEquals(12, stats.getRear());
    }

    @Test
    void modify_WithUppercaseStat_UpdatesValue() {
        stats.modify("FRONT", 1);

        assertEquals(14, stats.getFront());
    }

    @Test
    void modify_WithUnknownStat_DoesNothing() {
        stats.modify("unknown", 5);

        assertEquals(4, stats.getBs());
        assertEquals(13, stats.getFront());
    }

    @Test
    void unusedInfantryStats_ReturnZero() {
        assertEquals(0, stats.getWs());
        assertEquals(0, stats.getS());
        assertEquals(0, stats.getT());
        assertEquals(0, stats.getW());
        assertEquals(0, stats.getI());
        assertEquals(0, stats.getA());
        assertEquals(0, stats.getLd());
        assertEquals(0, stats.getSv());
    }

    @Test
    void setUnusedInfantryStats_DoesNotChangeValues() {
        stats.setWs(10);
        stats.setS(10);
        stats.setT(10);
        stats.setW(10);
        stats.setI(10);
        stats.setA(10);
        stats.setLd(10);
        stats.setSv(10);

        assertEquals(0, stats.getWs());
        assertEquals(0, stats.getS());
        assertEquals(0, stats.getT());
        assertEquals(0, stats.getW());
        assertEquals(0, stats.getI());
        assertEquals(0, stats.getA());
        assertEquals(0, stats.getLd());
        assertEquals(0, stats.getSv());
    }

    @Test
    void equals_IdenticalStats_ReturnsTrue() {
        StatLineVehicle other = new StatLineVehicle(
                "Predator",
                4, 13, 11, 10
        );

        assertEquals(stats, other);
        assertEquals(stats.hashCode(), other.hashCode());
    }

    @Test
    void equals_DifferentStats_ReturnsFalse() {
        StatLineVehicle other = new StatLineVehicle(
                "Predator",
                4, 14, 11, 10
        );

        assertNotEquals(stats, other);
    }
}
