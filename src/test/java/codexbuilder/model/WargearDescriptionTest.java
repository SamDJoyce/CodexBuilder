
package codexbuilder.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WargearDescriptionTest {

    private WargearDescription wargear;

    @BeforeEach
    void setUp() {
        wargear = new WargearDescription(
                "Power Sword",
                WargearType.ONE_HANDED
        );
    }

    @Test
    void defaultConstructor_CreatesWargear() {
        WargearDescription result = new WargearDescription();

        assertNull(result.getId());
        assertNull(result.getName());
        assertNull(result.getType());
    }

    @Test
    void constructor_WithNameAndType_InitializesFields() {
        assertEquals("Power Sword", wargear.getName());
        assertEquals(WargearType.ONE_HANDED, wargear.getType());
    }

    @Test
    void setId_UpdatesId() {
        wargear.setId(10L);

        assertEquals(10L, wargear.getId());
    }

    @Test
    void setId_WithNull_ClearsId() {
        wargear.setId(10L);
        wargear.setId(null);

        assertNull(wargear.getId());
    }

    @Test
    void setName_UpdatesName() {
        wargear.setName("Bolt Pistol");

        assertEquals("Bolt Pistol", wargear.getName());
    }

    @Test
    void setType_UpdatesType() {
        wargear.setType(WargearType.TWO_HANDED);

        assertEquals(WargearType.TWO_HANDED, wargear.getType());
    }

    @Test
    void toString_ReturnsNameAndType() {
        assertEquals("Power Sword - One Handed", wargear.toString());
    }

    @Test
    void equals_SameObject_ReturnsTrue() {
        assertEquals(wargear, wargear);
    }

    @Test
    void equals_DifferentObjectsWithSameNameAndType_ReturnsTrue() {
        WargearDescription other = new WargearDescription(
                "Power Sword",
                WargearType.ONE_HANDED
        );

        assertEquals(wargear, other);
    }

    @Test
    void equals_DifferentNames_ReturnsFalse() {
        WargearDescription other = new WargearDescription(
                "Bolt Pistol",
                WargearType.ONE_HANDED
        );

        assertNotEquals(wargear, other);
    }

    @Test
    void equals_DifferentTypes_ReturnsFalse() {
        WargearDescription other = new WargearDescription(
                "Power Sword",
                WargearType.TWO_HANDED
        );

        assertNotEquals(wargear, other);
    }

    @Test
    void equals_NullObject_ReturnsFalse() {
        assertNotEquals(wargear, null);
    }

    @Test
    void equals_DifferentClass_ReturnsFalse() {
        assertNotEquals(wargear, "Power Sword");
    }

    @Test
    void hashCode_EqualObjects_ReturnSameHashCode() {
        WargearDescription other = new WargearDescription(
                "Power Sword",
                WargearType.ONE_HANDED
        );

        assertEquals(wargear.hashCode(), other.hashCode());
    }
}
