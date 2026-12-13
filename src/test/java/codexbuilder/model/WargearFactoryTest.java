
package codexbuilder.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WargearFactoryTest {

    @BeforeEach
    void setUp() {
        WargearFactory.clearRegistry();
    }

    @AfterEach
    void tearDown() {
        WargearFactory.clearRegistry();
    }

    @Test
    void createDescription_WithWargearType_CreatesAndRegistersWargear() {
        // Act
        WargearDescription wargear = WargearFactory.createDescription(
                "Bolt Pistol",
                WargearType.ONE_HANDED);

        // Assert
        assertNotNull(wargear);
        assertEquals("Bolt Pistol", wargear.getName());
        assertEquals(WargearType.ONE_HANDED, wargear.getType());
        assertSame(wargear, WargearFactory.get("Bolt Pistol"));
    }

    @Test
    void createDescription_WithStringType_CreatesAndRegistersWargear() {
        // Act
        WargearDescription wargear = WargearFactory.createDescription(
                "Power Fist",
                "Two Handed");

        // Assert
        assertNotNull(wargear);
        assertEquals("Power Fist", wargear.getName());
        assertEquals(WargearType.TWO_HANDED, wargear.getType());
        assertSame(wargear, WargearFactory.get("Power Fist"));
    }

    @Test
    void createDescription_WithStringType_IsCaseInsensitive() {
        // Act
        WargearDescription wargear = WargearFactory.createDescription(
                "Bolt Pistol",
                "ONE HANDED");

        // Assert
        assertNotNull(wargear);
        assertEquals(WargearType.ONE_HANDED, wargear.getType());
    }

    @Test
    void createDescription_WithUnknownStringType_CreatesWargearWithNullType() {
        // Act
        WargearDescription wargear = WargearFactory.createDescription(
                "Unknown Gear",
                "Unknown Type");

        // Assert
        assertNotNull(wargear);
        assertEquals("Unknown Gear", wargear.getName());
        assertNull(wargear.getType());
        assertSame(wargear, WargearFactory.get("Unknown Gear"));
    }

    @Test
    void createDescription_WithNullStringType_CreatesWargearWithNullType() {
        // Act
        WargearDescription wargear = WargearFactory.createDescription(
                "Unknown Gear",
                (String) null);

        // Assert
        assertNotNull(wargear);
        assertEquals("Unknown Gear", wargear.getName());
        assertNull(wargear.getType());
    }

    @Test
    void createDescription_WithExistingName_ReturnsExistingWargear() {
        // Arrange
        WargearDescription original = WargearFactory.createDescription(
                "Bolt Pistol",
                WargearType.ONE_HANDED);

        // Act
        WargearDescription duplicate = WargearFactory.createDescription(
                "Bolt Pistol",
                WargearType.TWO_HANDED);

        // Assert
        assertSame(original, duplicate);
        assertEquals(WargearType.ONE_HANDED, duplicate.getType());
    }

    @Test
    void get_WithExistingName_ReturnsRegisteredWargear() {
        // Arrange
        WargearDescription wargear = WargearFactory.createDescription(
                "Chainsword",
                WargearType.ONE_HANDED);

        // Act
        WargearDescription result = WargearFactory.get("Chainsword");

        // Assert
        assertSame(wargear, result);
    }

    @Test
    void get_WithUnknownName_ReturnsNull() {
        // Act
        WargearDescription result = WargearFactory.get("Unknown Gear");

        // Assert
        assertNull(result);
    }

    @Test
    void getAll_WithRegisteredNames_ReturnsMatchingWargear() {
        // Arrange
        WargearDescription boltPistol = WargearFactory.createDescription(
                "Bolt Pistol",
                WargearType.ONE_HANDED);

        WargearDescription powerFist = WargearFactory.createDescription(
                "Power Fist",
                WargearType.TWO_HANDED);

        WargearDescription jumpPack = WargearFactory.createDescription(
                "Jump Pack",
                WargearType.GEAR);

        Set<String> names = Set.of(
                "Bolt Pistol",
                "Power Fist",
                "Jump Pack");

        // Act
        Set<WargearDescription> result = WargearFactory.getAll(names);

        // Assert
        assertEquals(3, result.size());
        assertTrue(result.contains(boltPistol));
        assertTrue(result.contains(powerFist));
        assertTrue(result.contains(jumpPack));
    }

    @Test
    void getAll_WithUnknownName_IncludesNullInResult() {
        // Arrange
        WargearDescription boltPistol = WargearFactory.createDescription(
                "Bolt Pistol",
                WargearType.ONE_HANDED);

        Set<String> names = Set.of("Bolt Pistol", "Unknown Gear");

        // Act
        Set<WargearDescription> result = WargearFactory.getAll(names);

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.contains(boltPistol));
        assertTrue(result.contains(null));
    }

    @Test
    void getAll_WithEmptySet_ReturnsEmptySet() {
        // Act
        Set<WargearDescription> result = WargearFactory.getAll(Set.of());

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getRegistry_ReturnsRegistryContainingCreatedWargear() {
        // Arrange
        WargearDescription wargear = WargearFactory.createDescription(
                "Bolt Pistol",
                WargearType.ONE_HANDED);

        // Act
        Map<String, WargearDescription> registry =
                WargearFactory.getRegistry();

        // Assert
        assertNotNull(registry);
        assertEquals(1, registry.size());
        assertSame(wargear, registry.get("Bolt Pistol"));
    }

    @Test
    void getRegistry_ReturnsLiveRegistry() {
        // Arrange
        Map<String, WargearDescription> registry =
                WargearFactory.getRegistry();

        // Act
        WargearDescription wargear = WargearFactory.createDescription(
                "Bolt Pistol",
                WargearType.ONE_HANDED);

        // Assert
        assertSame(registry, WargearFactory.getRegistry());
        assertSame(wargear, registry.get("Bolt Pistol"));
    }

    @Test
    void clearRegistry_RemovesAllRegisteredWargear() {
        // Arrange
        WargearFactory.createDescription(
                "Bolt Pistol",
                WargearType.ONE_HANDED);

        WargearFactory.createDescription(
                "Power Fist",
                WargearType.TWO_HANDED);

        assertEquals(2, WargearFactory.getRegistry().size());

        // Act
        WargearFactory.clearRegistry();

        // Assert
        assertTrue(WargearFactory.getRegistry().isEmpty());
        assertNull(WargearFactory.get("Bolt Pistol"));
        assertNull(WargearFactory.get("Power Fist"));
    }
}
