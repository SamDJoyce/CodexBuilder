
package codexbuilder.model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

class StatLineFactoryTest {

    // --------------------------------------------------
    // createStatLine()
    // --------------------------------------------------

    @Test
    void createStatLine_WithInfantryType_ReturnsEmptyInfantryStatLine() {
        // Act
        StatLine result = StatLineFactory.createStatLine("infantry");

        // Assert
        assertInstanceOf(StatLineInfantry.class, result);
        assertEquals("infantry", result.getType());
        assertNull(result.getName());
    }

    @Test
    void createStatLine_WithVehicleType_ReturnsEmptyVehicleStatLine() {
        // Act
        StatLine result = StatLineFactory.createStatLine("vehicle");

        // Assert
        assertInstanceOf(StatLineVehicle.class, result);
        assertEquals("vehicle", result.getType());
        assertNull(result.getName());
    }

    @Test
    void createStatLine_WithWalkerType_ReturnsEmptyWalkerStatLine() {
        // Act
        StatLine result = StatLineFactory.createStatLine("walker");

        // Assert
        assertInstanceOf(StatLineWalker.class, result);
        assertEquals("walker", result.getType());
        assertNull(result.getName());
    }

    @Test
    void createStatLine_WithUnknownType_ThrowsIllegalArgumentException() {
        // Act and Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> StatLineFactory.createStatLine("unknown"));

        assertEquals(
                "Unknown StatLine type: unknown",
                exception.getMessage());
    }

    @Test
    void createStatLine_WithUppercaseType_ThrowsIllegalArgumentException() {
        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> StatLineFactory.createStatLine("INFANTRY"));
    }

    @Test
    void createStatLine_WithNullType_ThrowsNullPointerException() {
        // Act and Assert
        assertThrows(
                NullPointerException.class,
                () -> StatLineFactory.createStatLine(null));
    }

    // --------------------------------------------------
    // forInfantry()
    // --------------------------------------------------

    @Test
    void forInfantry_CreatesInfantryStatLineWithCorrectValues() {
        // Act
        StatLine result = StatLineFactory.forInfantry(
                "Space Marine",
                4, 4, 4, 4, 1, 4, 1, 8, 3);

        // Assert
        assertInstanceOf(StatLineInfantry.class, result);

        assertEquals("Space Marine", result.getName());
        assertEquals("infantry", result.getType());

        assertEquals(4, result.getWs());
        assertEquals(4, result.getBs());
        assertEquals(4, result.getS());
        assertEquals(4, result.getT());
        assertEquals(1, result.getW());
        assertEquals(4, result.getI());
        assertEquals(1, result.getA());
        assertEquals(8, result.getLd());
        assertEquals(3, result.getSv());
    }

    @Test
    void forInfantry_UnusedVehicleStatsReturnZero() {
        // Act
        StatLine result = StatLineFactory.forInfantry(
                "Space Marine",
                4, 4, 4, 4, 1, 4, 1, 8, 3);

        // Assert
        assertEquals(0, result.getFront());
        assertEquals(0, result.getSide());
        assertEquals(0, result.getRear());
    }

    // --------------------------------------------------
    // forVehicle()
    // --------------------------------------------------

    @Test
    void forVehicle_CreatesVehicleStatLineWithCorrectValues() {
        // Act
        StatLine result = StatLineFactory.forVehicle(
                "Rhino",
                4, 11, 11, 10);

        // Assert
        assertInstanceOf(StatLineVehicle.class, result);

        assertEquals("Rhino", result.getName());
        assertEquals("vehicle", result.getType());

        assertEquals(4, result.getBs());
        assertEquals(11, result.getFront());
        assertEquals(11, result.getSide());
        assertEquals(10, result.getRear());
    }

    @Test
    void forVehicle_UnusedInfantryStatsReturnZero() {
        // Act
        StatLine result = StatLineFactory.forVehicle(
                "Rhino",
                4, 11, 11, 10);

        // Assert
        assertEquals(0, result.getWs());
        assertEquals(0, result.getS());
        assertEquals(0, result.getT());
        assertEquals(0, result.getW());
        assertEquals(0, result.getI());
        assertEquals(0, result.getA());
        assertEquals(0, result.getLd());
        assertEquals(0, result.getSv());
    }

    // --------------------------------------------------
    // forWalker()
    // --------------------------------------------------

    @Test
    void forWalker_CreatesWalkerStatLineWithCorrectValues() {
        // Act
        StatLine result = StatLineFactory.forWalker(
                "Dreadnought",
                4, 4, 6, 4, 2, 12, 12, 10);

        // Assert
        assertInstanceOf(StatLineWalker.class, result);

        assertEquals("Dreadnought", result.getName());
        assertEquals("walker", result.getType());

        assertEquals(4, result.getWs());
        assertEquals(4, result.getBs());
        assertEquals(6, result.getS());
        assertEquals(4, result.getI());
        assertEquals(2, result.getA());

        assertEquals(12, result.getFront());
        assertEquals(12, result.getSide());
        assertEquals(10, result.getRear());
    }

    @Test
    void forWalker_UnusedStatsReturnZero() {
        // Act
        StatLine result = StatLineFactory.forWalker(
                "Dreadnought",
                4, 4, 6, 4, 2, 12, 12, 10);

        // Assert
        assertEquals(0, result.getT());
        assertEquals(0, result.getW());
        assertEquals(0, result.getLd());
        assertEquals(0, result.getSv());
    }

    // --------------------------------------------------
    // copy()
    // --------------------------------------------------

    @Test
    void copy_WithInfantryStatLine_CreatesIndependentCopy() {
        // Arrange
        StatLine original = StatLineFactory.forInfantry(
                "Space Marine",
                4, 4, 4, 4, 1, 4, 1, 8, 3);

        // Act
        StatLine result = StatLineFactory.copy(original);

        // Assert
        assertNotNull(result);
        assertInstanceOf(StatLineInfantry.class, result);
        assertNotSame(original, result);

        assertEquals(original.getName(), result.getName());
        assertEquals(original.getType(), result.getType());

        assertEquals(original.getWs(), result.getWs());
        assertEquals(original.getBs(), result.getBs());
        assertEquals(original.getS(), result.getS());
        assertEquals(original.getT(), result.getT());
        assertEquals(original.getW(), result.getW());
        assertEquals(original.getI(), result.getI());
        assertEquals(original.getA(), result.getA());
        assertEquals(original.getLd(), result.getLd());
        assertEquals(original.getSv(), result.getSv());
    }

    @Test
    void copy_WithVehicleStatLine_CreatesIndependentCopy() {
        // Arrange
        StatLine original = StatLineFactory.forVehicle(
                "Rhino",
                4, 11, 11, 10);

        // Act
        StatLine result = StatLineFactory.copy(original);

        // Assert
        assertNotNull(result);
        assertInstanceOf(StatLineVehicle.class, result);
        assertNotSame(original, result);

        assertEquals(original.getName(), result.getName());
        assertEquals(original.getType(), result.getType());

        assertEquals(original.getBs(), result.getBs());
        assertEquals(original.getFront(), result.getFront());
        assertEquals(original.getSide(), result.getSide());
        assertEquals(original.getRear(), result.getRear());
    }

    @Test
    void copy_WithWalkerStatLine_CreatesIndependentCopy() {
        // Arrange
        StatLine original = StatLineFactory.forWalker(
                "Dreadnought",
                4, 4, 6, 4, 2, 12, 12, 10);

        // Act
        StatLine result = StatLineFactory.copy(original);

        // Assert
        assertNotNull(result);
        assertInstanceOf(StatLineWalker.class, result);
        assertNotSame(original, result);

        assertEquals(original.getName(), result.getName());
        assertEquals(original.getType(), result.getType());

        assertEquals(original.getWs(), result.getWs());
        assertEquals(original.getBs(), result.getBs());
        assertEquals(original.getS(), result.getS());
        assertEquals(original.getI(), result.getI());
        assertEquals(original.getA(), result.getA());

        assertEquals(original.getFront(), result.getFront());
        assertEquals(original.getSide(), result.getSide());
        assertEquals(original.getRear(), result.getRear());
    }

    @Test
    void copy_WithUppercaseType_RecognizesInfantryType() {
        // Arrange
        StatLine original = mock(StatLine.class);

        when(original.getType()).thenReturn("INFANTRY");
        when(original.getName()).thenReturn("Space Marine");

        when(original.getWs()).thenReturn(4);
        when(original.getBs()).thenReturn(4);
        when(original.getS()).thenReturn(4);
        when(original.getT()).thenReturn(4);
        when(original.getW()).thenReturn(1);
        when(original.getI()).thenReturn(4);
        when(original.getA()).thenReturn(1);
        when(original.getLd()).thenReturn(8);
        when(original.getSv()).thenReturn(3);

        // Act
        StatLine result = StatLineFactory.copy(original);

        // Assert
        assertInstanceOf(StatLineInfantry.class, result);
        assertEquals("Space Marine", result.getName());
        assertEquals(4, result.getWs());
        assertEquals(4, result.getBs());
        assertEquals(3, result.getSv());
    }

    @Test
    void copy_WithUnknownType_ReturnsBlankInfantryStatLine() {
        // Arrange
        StatLine original = mock(StatLine.class);
        when(original.getType()).thenReturn("unknown");

        // Act
        StatLine result = StatLineFactory.copy(original);

        // Assert
        assertNotNull(result);
        assertInstanceOf(StatLineInfantry.class, result);

        assertEquals("infantry", result.getType());
        assertEquals("", result.getName());

        assertEquals(0, result.getWs());
        assertEquals(0, result.getBs());
        assertEquals(0, result.getS());
        assertEquals(0, result.getT());
        assertEquals(0, result.getW());
        assertEquals(0, result.getI());
        assertEquals(0, result.getA());
        assertEquals(0, result.getLd());
        assertEquals(0, result.getSv());
    }

    @Test
    void copy_WithNullStatLine_ThrowsNullPointerException() {
        // Act and Assert
        assertThrows(
                NullPointerException.class,
                () -> StatLineFactory.copy(null));
    }
}
