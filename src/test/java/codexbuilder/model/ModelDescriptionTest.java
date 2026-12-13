
package codexbuilder.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import codexbuilder.model.options.OptionGroup;

class ModelDescriptionTest {

    private ModelDescription model;
    private StatLine stats;
    private Set<UnitType> types;
    private Set<OptionGroup> options;
    private Set<WargearDescription> gear;

    @BeforeEach
    void setUp() {
        stats = StatLineFactory.forInfantry(
                "Marine",
                4, 4, 4, 4, 1, 4, 1, 8, 3
        );

        types = new HashSet<>();
        types.add(UnitType.INFANTRY);
        types.add(UnitType.CHARACTER);

        options = new HashSet<>();
        options.add(new OptionGroup("Weapon Options", 0, 1));

        gear = new HashSet<>();
        gear.add(new WargearDescription("Bolter", WargearType.TWO_HANDED));

        model = new ModelDescription(
                "Space Marine",
                18,
                stats,
                types,
                options,
                gear
        );
    }

    // --------------------------------------------------
    // Constructors
    // --------------------------------------------------

    @Test
    void defaultConstructor_CreatesModel() {
        ModelDescription newModel = new ModelDescription();

        assertNotNull(newModel);
        assertNull(newModel.getId());
        assertNull(newModel.getName());
        assertEquals(0, newModel.getBasePoints());
        assertNull(newModel.getStats());
        assertTrue(newModel.getTypes().isEmpty());
        assertTrue(newModel.getOptions().isEmpty());
        assertTrue(newModel.getGear().isEmpty());
    }

    @Test
    void constructor_WithAllParameters_InitializesFields() {
        assertEquals("Space Marine", model.getName());
        assertEquals(18, model.getBasePoints());

        assertNotNull(model.getStats());
        assertEquals("Marine", model.getStats().getName());

        assertEquals(types, model.getTypes());
        assertEquals(options, model.getOptions());
        assertEquals(gear, model.getGear());
    }

    @Test
    void constructor_WithAllParameters_CopiesStatLine() {
        assertNotSame(stats, model.getStats());

        assertEquals(stats.getName(), model.getStats().getName());
        assertEquals(stats.getWs(), model.getStats().getWs());
        assertEquals(stats.getBs(), model.getStats().getBs());
        assertEquals(stats.getS(), model.getStats().getS());
    }

    @Test
    void constructor_WithAllParameters_CopiesCollections() {
        types.clear();
        options.clear();
        gear.clear();

        assertFalse(model.getTypes().isEmpty());
        assertFalse(model.getOptions().isEmpty());
        assertFalse(model.getGear().isEmpty());
    }

    @Test
    void constructor_WithNamePointsAndTypes_InitializesFields() {
        ModelDescription newModel = new ModelDescription(
                "Scout",
                12,
                Set.of(UnitType.INFANTRY)
        );

        assertEquals("Scout", newModel.getName());
        assertEquals(12, newModel.getBasePoints());
        assertEquals(Set.of(UnitType.INFANTRY), newModel.getTypes());
        assertTrue(newModel.getOptions().isEmpty());
        assertTrue(newModel.getGear().isEmpty());
    }

    // --------------------------------------------------
    // ID
    // --------------------------------------------------

    @Test
    void setId_UpdatesId() {
        model.setId(10L);

        assertEquals(10L, model.getId());
    }

    @Test
    void setId_WithNull_ClearsId() {
        model.setId(10L);

        model.setId(null);

        assertNull(model.getId());
    }

    // --------------------------------------------------
    // Name
    // --------------------------------------------------

    @Test
    void setName_UpdatesName() {
        model.setName("Veteran Marine");

        assertEquals("Veteran Marine", model.getName());
    }

    // --------------------------------------------------
    // Base Points
    // --------------------------------------------------

    @Test
    void setBasePoints_UpdatesBasePoints() {
        model.setBasePoints(25);

        assertEquals(25, model.getBasePoints());
    }

    // --------------------------------------------------
    // Stats
    // --------------------------------------------------

    @Test
    void setStats_UpdatesStats() {
        StatLine newStats = StatLineFactory.forInfantry(
                "Veteran",
                5, 5, 4, 4, 1, 4, 2, 9, 3
        );

        model.setStats(newStats);

        assertSame(newStats, model.getStats());
    }

    @Test
    void setStats_WithNull_SetsStatsToNull() {
        model.setStats(null);

        assertNull(model.getStats());
    }

    // --------------------------------------------------
    // Types
    // --------------------------------------------------

    @Test
    void setTypes_UpdatesTypes() {
        Set<UnitType> newTypes = Set.of(
                UnitType.INFANTRY,
                UnitType.JUMP
        );

        model.setTypes(newTypes);

        assertEquals(newTypes, model.getTypes());
    }

    @Test
    void setTypes_CopiesSuppliedCollection() {
        Set<UnitType> newTypes = new HashSet<>();
        newTypes.add(UnitType.INFANTRY);

        model.setTypes(newTypes);
        newTypes.clear();

        assertEquals(Set.of(UnitType.INFANTRY), model.getTypes());
    }

    @Test
    void setTypes_WithNull_CreatesEmptyCollection() {
        model.setTypes(null);

        assertNotNull(model.getTypes());
        assertTrue(model.getTypes().isEmpty());
    }

    @Test
    void getTypes_ReturnsUnmodifiableCollection() {
        assertThrows(
                UnsupportedOperationException.class,
                () -> model.getTypes().add(UnitType.JUMP)
        );
    }

    // --------------------------------------------------
    // Gear
    // --------------------------------------------------

    @Test
    void setGear_UpdatesGear() {
        WargearDescription newGear =
                new WargearDescription("Power Sword", WargearType.ONE_HANDED);

        model.setGear(Set.of(newGear));

        assertEquals(Set.of(newGear), model.getGear());
    }

    @Test
    void setGear_CopiesSuppliedCollection() {
        WargearDescription newGear =
                new WargearDescription("Power Sword", WargearType.ONE_HANDED);

        Set<WargearDescription> newGearSet = new HashSet<>();
        newGearSet.add(newGear);

        model.setGear(newGearSet);
        newGearSet.clear();

        assertEquals(1, model.getGear().size());
    }

    @Test
    void setGear_WithNull_CreatesEmptyCollection() {
        model.setGear(null);

        assertNotNull(model.getGear());
        assertTrue(model.getGear().isEmpty());
    }

    @Test
    void getGear_ReturnsUnmodifiableCollection() {
        assertThrows(
                UnsupportedOperationException.class,
                () -> model.getGear().clear()
        );
    }

    @Test
    void startsWithGear_WhenGearExists_ReturnsTrue() {
        WargearDescription bolter =
                new WargearDescription("Bolter", WargearType.TWO_HANDED);

        assertTrue(model.startsWithGear(bolter));
    }

    @Test
    void startsWithGear_WhenGearDoesNotExist_ReturnsFalse() {
        WargearDescription sword =
                new WargearDescription("Power Sword", WargearType.ONE_HANDED);

        assertFalse(model.startsWithGear(sword));
    }

    // --------------------------------------------------
    // Options
    // --------------------------------------------------

    @Test
    void setOptions_UpdatesOptions() {
        OptionGroup newOption =
                new OptionGroup("Equipment Options", 0, 2);

        model.setOptions(Set.of(newOption));

        assertEquals(Set.of(newOption), model.getOptions());
    }

    @Test
    void setOptions_CopiesSuppliedCollection() {
        OptionGroup newOption =
                new OptionGroup("Equipment Options", 0, 2);

        Set<OptionGroup> newOptions = new HashSet<>();
        newOptions.add(newOption);

        model.setOptions(newOptions);
        newOptions.clear();

        assertEquals(1, model.getOptions().size());
    }

    @Test
    void setOptions_WithNull_CreatesEmptyCollection() {
        model.setOptions(null);

        assertNotNull(model.getOptions());
        assertTrue(model.getOptions().isEmpty());
    }

    @Test
    void getOptions_ReturnsUnmodifiableCollection() {
        assertThrows(
                UnsupportedOperationException.class,
                () -> model.getOptions().clear()
        );
    }

    // --------------------------------------------------
    // toString()
    // --------------------------------------------------

    @Test
    void toString_ContainsModelInformation() {
        String result = model.toString();

        assertTrue(result.contains("Space Marine"));
        assertTrue(result.contains("18"));
        assertTrue(result.contains("Infantry"));
        assertTrue(result.contains("Marine"));
        assertTrue(result.contains("Bolter"));
        assertTrue(result.contains("Weapon Options"));
    }

    // --------------------------------------------------
    // equals()
    // --------------------------------------------------

    @Test
    void equals_SameObject_ReturnsTrue() {
        assertEquals(model, model);
    }

    @Test
    void equals_DifferentObjectsWithSameId_ReturnsTrue() {
        ModelDescription other = new ModelDescription();
        model.setId(1L);
        other.setId(1L);

        assertEquals(model, other);
    }

    @Test
    void equals_DifferentIds_ReturnsFalse() {
        ModelDescription other = new ModelDescription();
        model.setId(1L);
        other.setId(2L);

        assertNotEquals(model, other);
    }

    @Test
    void equals_NullIds_ReturnsFalse() {
        ModelDescription other = new ModelDescription();

        assertNotEquals(model, other);
    }

    @Test
    void equals_NullObject_ReturnsFalse() {
        assertNotEquals(model, null);
    }

    @Test
    void equals_DifferentClass_ReturnsFalse() {
        assertNotEquals(model, "Space Marine");
    }

    // --------------------------------------------------
    // hashCode()
    // --------------------------------------------------

    @Test
    void hashCode_SameClass_ReturnsSameHashCode() {
        ModelDescription other = new ModelDescription();

        assertEquals(model.hashCode(), other.hashCode());
    }

    @Test
    void hashCode_RemainsConsistentWhenIdChanges() {
        int originalHashCode = model.hashCode();

        model.setId(100L);

        assertEquals(originalHashCode, model.hashCode());
    }
}
