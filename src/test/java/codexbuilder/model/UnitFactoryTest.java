
package codexbuilder.model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import codexbuilder.model.options.OptionGroup;

class UnitFactoryTest {

    private Set<OptionGroup> options;
    private List<ModelDescription> models;
    private ModelDescription modelToAdd;

    @BeforeEach
    void setUp() {
        UnitFactory.clearRegistry();

        options = new HashSet<>();
        models = new ArrayList<>();
        modelToAdd = mock(ModelDescription.class);
    }

    @AfterEach
    void tearDown() {
        UnitFactory.clearRegistry();
    }

    @Test
    void createDescription_WithAllArguments_CreatesAndRegistersUnit() {
        // Arrange
        OptionGroup optionGroup = mock(OptionGroup.class);
        ModelDescription existingModel = mock(ModelDescription.class);

        options.add(optionGroup);
        models.add(existingModel);

        // Act
        UnitDescription unit = UnitFactory.createDescription(
                "Space Marine Squad",
                5,
                10,
                UnitRole.TROOPS,
                options,
                models,
                modelToAdd);

        // Assert
        assertNotNull(unit);
        assertEquals("Space Marine Squad", unit.getName());
        assertEquals(5, unit.getMinSize());
        assertEquals(10, unit.getMaxSize());
        assertEquals(UnitRole.TROOPS, unit.getRole());

        assertEquals(options, unit.getOptions());
        assertEquals(models, unit.getModels());
        assertSame(modelToAdd, unit.getModelToAdd());

        // This constructor initializes types as an empty set.
        assertTrue(unit.getTypes().isEmpty());

        assertSame(unit, UnitFactory.get("Space Marine Squad"));
    }

    @Test
    void createDescription_WithBasicArguments_CreatesUnit() {
        // Act
        UnitDescription unit = UnitFactory.createDescription(
                "Space Marine Squad",
                5,
                10,
                UnitRole.TROOPS);

        // Assert
        assertNotNull(unit);
        assertEquals("Space Marine Squad", unit.getName());
        assertEquals(5, unit.getMinSize());
        assertEquals(10, unit.getMaxSize());
        assertEquals(UnitRole.TROOPS, unit.getRole());

        assertTrue(unit.getTypes().isEmpty());
        assertTrue(unit.getOptions().isEmpty());
        assertTrue(unit.getModels().isEmpty());
        assertNull(unit.getModelToAdd());

        assertSame(unit, UnitFactory.get("Space Marine Squad"));
    }

    @Test
    void createDescription_WithOptionsAndModelToAdd_CreatesUnit() {
        // Arrange
        OptionGroup optionGroup = mock(OptionGroup.class);
        options.add(optionGroup);

        // Act
        UnitDescription unit = UnitFactory.createDescription(
                "Space Marine Squad",
                5,
                10,
                UnitRole.TROOPS,
                options,
                modelToAdd);

        // Assert
        assertNotNull(unit);
        assertEquals("Space Marine Squad", unit.getName());
        assertEquals(5, unit.getMinSize());
        assertEquals(10, unit.getMaxSize());
        assertEquals(UnitRole.TROOPS, unit.getRole());

        assertEquals(options, unit.getOptions());
        assertTrue(unit.getTypes().isEmpty());
        assertTrue(unit.getModels().isEmpty());
        assertSame(modelToAdd, unit.getModelToAdd());

        assertSame(unit, UnitFactory.get("Space Marine Squad"));
    }

    @Test
    void createDescription_WithExistingName_ReturnsExistingUnit() {
        // Arrange
        UnitDescription original = UnitFactory.createDescription(
                "Space Marine Squad",
                5,
                10,
                UnitRole.TROOPS);

        // Act
        UnitDescription duplicate = UnitFactory.createDescription(
                "Space Marine Squad",
                3,
                8,
                UnitRole.ELITES);

        // Assert
        assertSame(original, duplicate);

        // The original values are retained.
        assertEquals(5, duplicate.getMinSize());
        assertEquals(10, duplicate.getMaxSize());
        assertEquals(UnitRole.TROOPS, duplicate.getRole());
    }

    @Test
    void get_WithExistingName_ReturnsRegisteredUnit() {
        // Arrange
        UnitDescription unit = UnitFactory.createDescription(
                "Space Marine Squad",
                5,
                10,
                UnitRole.TROOPS);

        // Act
        UnitDescription result = UnitFactory.get("Space Marine Squad");

        // Assert
        assertSame(unit, result);
    }

    @Test
    void get_WithUnknownName_ReturnsNull() {
        // Act
        UnitDescription result = UnitFactory.get("Unknown Unit");

        // Assert
        assertNull(result);
    }

    @Test
    void getAll_WithRegisteredNames_ReturnsUnitsInRequestedOrder() {
        // Arrange
        UnitDescription first = UnitFactory.createDescription(
                "Space Marine Squad",
                5,
                10,
                UnitRole.TROOPS);

        UnitDescription second = UnitFactory.createDescription(
                "Terminator Squad",
                5,
                5,
                UnitRole.ELITES);

        UnitDescription third = UnitFactory.createDescription(
                "Assault Squad",
                5,
                10,
                UnitRole.FAST_ATTACK);

        // Act
        List<UnitDescription> result = UnitFactory.getAll(
                List.of(
                        "Terminator Squad",
                        "Space Marine Squad",
                        "Assault Squad"));

        // Assert
        assertEquals(3, result.size());
        assertSame(second, result.get(0));
        assertSame(first, result.get(1));
        assertSame(third, result.get(2));
    }

    @Test
    void getAll_WithUnknownName_IncludesNullForUnknownUnit() {
        // Arrange
        UnitDescription unit = UnitFactory.createDescription(
                "Space Marine Squad",
                5,
                10,
                UnitRole.TROOPS);

        // Act
        List<UnitDescription> result = UnitFactory.getAll(
                List.of("Space Marine Squad", "Unknown Unit"));

        // Assert
        assertEquals(2, result.size());
        assertSame(unit, result.get(0));
        assertNull(result.get(1));
    }

    @Test
    void getAll_WithEmptyList_ReturnsEmptyList() {
        // Act
        List<UnitDescription> result = UnitFactory.getAll(List.of());

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getRegistry_ReturnsRegistryContainingCreatedUnits() {
        // Arrange
        UnitDescription unit = UnitFactory.createDescription(
                "Space Marine Squad",
                5,
                10,
                UnitRole.TROOPS);

        // Act
        Map<String, UnitDescription> registry = UnitFactory.getRegistry();

        // Assert
        assertNotNull(registry);
        assertEquals(1, registry.size());
        assertSame(unit, registry.get("Space Marine Squad"));
    }

    @Test
    void getAllUnits_ReturnsAllRegisteredUnits() {
        // Arrange
        UnitDescription first = UnitFactory.createDescription(
                "Space Marine Squad",
                5,
                10,
                UnitRole.TROOPS);

        UnitDescription second = UnitFactory.createDescription(
                "Terminator Squad",
                5,
                5,
                UnitRole.ELITES);

        UnitDescription third = UnitFactory.createDescription(
                "Assault Squad",
                5,
                10,
                UnitRole.FAST_ATTACK);

        // Act
        Set<UnitDescription> result = UnitFactory.getAllUnits();

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());

        assertTrue(result.contains(first));
        assertTrue(result.contains(second));
        assertTrue(result.contains(third));
    }

    @Test
    void getAllUnits_WithEmptyRegistry_ReturnsEmptySet() {
        // Act
        Set<UnitDescription> result = UnitFactory.getAllUnits();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void clearRegistry_RemovesAllRegisteredUnits() {
        // Arrange
        UnitFactory.createDescription(
                "Space Marine Squad",
                5,
                10,
                UnitRole.TROOPS);

        UnitFactory.createDescription(
                "Terminator Squad",
                5,
                5,
                UnitRole.ELITES);

        assertEquals(2, UnitFactory.getRegistry().size());

        // Act
        UnitFactory.clearRegistry();

        // Assert
        assertTrue(UnitFactory.getRegistry().isEmpty());
        assertNull(UnitFactory.get("Space Marine Squad"));
        assertNull(UnitFactory.get("Terminator Squad"));
        assertTrue(UnitFactory.getAllUnits().isEmpty());
    }
}
