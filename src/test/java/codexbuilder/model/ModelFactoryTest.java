
package codexbuilder.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import codexbuilder.model.options.OptionGroup;

class ModelFactoryTest {

    private Set<UnitType> types;
    private Set<OptionGroup> options;
    private Set<WargearDescription> defaultGear;

    @BeforeEach
    void setUp() {
        ModelFactory.clearRegistry();

        types = new HashSet<>();
        types.add(UnitType.INFANTRY);
        types.add(UnitType.CHARACTER);

        options = new HashSet<>();
        defaultGear = new HashSet<>();
    }

    @AfterEach
    void tearDown() {
        ModelFactory.clearRegistry();
    }

    @Test
    void createDescription_WithAllArguments_CreatesAndRegistersModel() {
        // Arrange
        StatLine stats = StatLineFactory.forInfantry(
                "Space Marine", 4, 4, 4, 4, 1, 4, 1, 8, 3);

        // Act
        ModelDescription model = ModelFactory.createDescription(
                "Space Marine",
                18,
                stats,
                types,
                options,
                defaultGear);

        // Assert
        assertNotNull(model);
        assertEquals("Space Marine", model.getName());
        assertEquals(18, model.getBasePoints());
        assertEquals(types, model.getTypes());
        assertEquals(options, model.getOptions());
        assertEquals(defaultGear, model.getGear());

        assertNotNull(model.getStats());
        assertNotSame(stats, model.getStats());
        assertEquals(stats.getName(), model.getStats().getName());

        assertSame(model, ModelFactory.get("Space Marine"));
    }

    @Test
    void createDescription_WithStatsAndTypes_CreatesModelWithEmptyOptionsAndGear() {
        // Arrange
        StatLine stats = StatLineFactory.forInfantry(
                "Space Marine", 4, 4, 4, 4, 1, 4, 1, 8, 3);

        // Act
        ModelDescription model = ModelFactory.createDescription(
                "Space Marine",
                18,
                stats,
                types);

        // Assert
        assertNotNull(model);
        assertEquals("Space Marine", model.getName());
        assertEquals(18, model.getBasePoints());
        assertEquals(types, model.getTypes());

        assertNotNull(model.getStats());
        assertNotSame(stats, model.getStats());

        assertTrue(model.getOptions().isEmpty());
        assertTrue(model.getGear().isEmpty());

        assertSame(model, ModelFactory.get("Space Marine"));
    }

    @Test
    void createDescription_WithNamePointsAndTypes_CreatesModel() {
        // Act
        ModelDescription model = ModelFactory.createDescription(
                "Space Marine",
                18,
                types);

        // Assert
        assertNotNull(model);
        assertEquals("Space Marine", model.getName());
        assertEquals(18, model.getBasePoints());
        assertEquals(types, model.getTypes());

        assertTrue(model.getOptions().isEmpty());
        assertTrue(model.getGear().isEmpty());
        assertNull(model.getStats());

        assertSame(model, ModelFactory.get("Space Marine"));
    }

    @Test
    void createDescription_WithExistingName_ReturnsExistingModel() {
        // Arrange
        ModelDescription original = ModelFactory.createDescription(
                "Space Marine",
                18,
                types);

        Set<UnitType> differentTypes = new HashSet<>();
        differentTypes.add(UnitType.VEHICLE);

        // Act
        ModelDescription duplicate = ModelFactory.createDescription(
                "Space Marine",
                25,
                differentTypes);

        // Assert
        assertSame(original, duplicate);
        assertEquals(18, duplicate.getBasePoints());
        assertEquals(types, duplicate.getTypes());
    }

    @Test
    void get_WithExistingName_ReturnsRegisteredModel() {
        // Arrange
        ModelDescription model = ModelFactory.createDescription(
                "Space Marine",
                18,
                types);

        // Act
        ModelDescription result = ModelFactory.get("Space Marine");

        // Assert
        assertSame(model, result);
    }

    @Test
    void get_WithUnknownName_ReturnsNull() {
        // Act
        ModelDescription result = ModelFactory.get("Unknown Model");

        // Assert
        assertNull(result);
    }

    @Test
    void getAll_WithRegisteredNames_ReturnsModelsInRequestedOrder() {
        // Arrange
        ModelDescription first = ModelFactory.createDescription(
                "Space Marine",
                18,
                types);

        ModelDescription second = ModelFactory.createDescription(
                "Scout",
                14,
                types);

        ModelDescription third = ModelFactory.createDescription(
                "Terminator",
                30,
                types);

        // Act
        List<ModelDescription> result = ModelFactory.getAll(
                List.of("Terminator", "Space Marine", "Scout"));

        // Assert
        assertEquals(3, result.size());
        assertSame(third, result.get(0));
        assertSame(first, result.get(1));
        assertSame(second, result.get(2));
    }

    @Test
    void getAll_WithUnknownName_IncludesNullForUnknownModel() {
        // Arrange
        ModelDescription model = ModelFactory.createDescription(
                "Space Marine",
                18,
                types);

        // Act
        List<ModelDescription> result = ModelFactory.getAll(
                List.of("Space Marine", "Unknown Model"));

        // Assert
        assertEquals(2, result.size());
        assertSame(model, result.get(0));
        assertNull(result.get(1));
    }

    @Test
    void getAll_WithEmptyList_ReturnsEmptyList() {
        // Act
        List<ModelDescription> result = ModelFactory.getAll(List.of());

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getRegistry_ReturnsRegistryContainingCreatedModels() {
        // Arrange
        ModelDescription model = ModelFactory.createDescription(
                "Space Marine",
                18,
                types);

        // Act
        Map<String, ModelDescription> registry = ModelFactory.getRegistry();

        // Assert
        assertNotNull(registry);
        assertEquals(1, registry.size());
        assertSame(model, registry.get("Space Marine"));
    }

    @Test
    void clearRegistry_RemovesAllRegisteredModels() {
        // Arrange
        ModelFactory.createDescription("Space Marine", 18, types);
        ModelFactory.createDescription("Scout", 14, types);

        assertEquals(2, ModelFactory.getRegistry().size());

        // Act
        ModelFactory.clearRegistry();

        // Assert
        assertTrue(ModelFactory.getRegistry().isEmpty());
        assertNull(ModelFactory.get("Space Marine"));
        assertNull(ModelFactory.get("Scout"));
    }
}
