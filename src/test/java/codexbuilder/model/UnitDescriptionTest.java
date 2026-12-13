
package codexbuilder.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import codexbuilder.model.options.OptionGroup;

class UnitDescriptionTest {

    private UnitDescription unit;
    private Set<UnitType> types;
    private Set<OptionGroup> options;
    private List<ModelDescription> models;
    private ModelDescription modelToAdd;

    @BeforeEach
    void setUp() {
        types = new HashSet<>();
        types.add(UnitType.INFANTRY);
        types.add(UnitType.CHARACTER);

        options = new HashSet<>();
        options.add(new OptionGroup("Weapon Options", 0, 1));

        models = new ArrayList<>();
        models.add(new ModelDescription(
                "Space Marine",
                18,
                Set.of(UnitType.INFANTRY)
        ));

        modelToAdd = new ModelDescription(
                "Sergeant",
                25,
                Set.of(UnitType.INFANTRY, UnitType.CHARACTER)
        );

        unit = new UnitDescription(
                "Tactical Squad",
                5,
                10,
                UnitRole.TROOPS,
                types,
                options,
                models,
                modelToAdd
        );
    }

    // --------------------------------------------------
    // Constructors
    // --------------------------------------------------

    @Test
    void defaultConstructor_CreatesUnit() {
        UnitDescription newUnit = new UnitDescription();

        assertNotNull(newUnit);
        assertNull(newUnit.getId());
        assertNull(newUnit.getName());
        assertEquals(0, newUnit.getMinSize());
        assertEquals(0, newUnit.getMaxSize());
        assertNull(newUnit.getRole());
        assertTrue(newUnit.getTypes().isEmpty());
        assertTrue(newUnit.getOptions().isEmpty());
        assertTrue(newUnit.getModels().isEmpty());
        assertNull(newUnit.getModelToAdd());
    }

    @Test
    void constructor_WithBasicParameters_InitializesFields() {
        UnitDescription newUnit = new UnitDescription(
                "Scout Squad",
                5,
                10,
                UnitRole.TROOPS
        );

        assertEquals("Scout Squad", newUnit.getName());
        assertEquals(5, newUnit.getMinSize());
        assertEquals(10, newUnit.getMaxSize());
        assertEquals(UnitRole.TROOPS, newUnit.getRole());

        assertTrue(newUnit.getTypes().isEmpty());
        assertTrue(newUnit.getOptions().isEmpty());
        assertTrue(newUnit.getModels().isEmpty());
        assertNull(newUnit.getModelToAdd());
    }

    @Test
    void constructor_WithAllParameters_InitializesFields() {
        assertEquals("Tactical Squad", unit.getName());
        assertEquals(5, unit.getMinSize());
        assertEquals(10, unit.getMaxSize());
        assertEquals(UnitRole.TROOPS, unit.getRole());
        assertEquals(types, unit.getTypes());
        assertEquals(options, unit.getOptions());
        assertEquals(models, unit.getModels());
        assertSame(modelToAdd, unit.getModelToAdd());
    }

    @Test
    void constructor_WithAllParameters_CopiesCollections() {
        types.clear();
        options.clear();
        models.clear();

        assertFalse(unit.getTypes().isEmpty());
        assertFalse(unit.getOptions().isEmpty());
        assertFalse(unit.getModels().isEmpty());
    }

    @Test
    void constructor_WithNullCollections_InitializesEmptyCollections() {
        UnitDescription newUnit = new UnitDescription(
                "Scout Squad",
                5,
                10,
                UnitRole.TROOPS,
                null,
                null,
                null,
                null
        );

        assertNotNull(newUnit.getTypes());
        assertNotNull(newUnit.getOptions());
        assertNotNull(newUnit.getModels());

        assertTrue(newUnit.getTypes().isEmpty());
        assertTrue(newUnit.getOptions().isEmpty());
        assertTrue(newUnit.getModels().isEmpty());
        assertNull(newUnit.getModelToAdd());
    }

    @Test
    void constructor_WithoutTypes_InitializesEmptyTypes() {
        UnitDescription newUnit = new UnitDescription(
                "Scout Squad",
                5,
                10,
                UnitRole.TROOPS,
                options,
                models,
                modelToAdd
        );

        assertTrue(newUnit.getTypes().isEmpty());
        assertEquals(options, newUnit.getOptions());
        assertEquals(models, newUnit.getModels());
        assertSame(modelToAdd, newUnit.getModelToAdd());
    }

    @Test
    void constructor_WithoutTypes_CopiesCollections() {
        UnitDescription newUnit = new UnitDescription(
                "Scout Squad",
                5,
                10,
                UnitRole.TROOPS,
                options,
                models,
                modelToAdd
        );

        options.clear();
        models.clear();

        assertFalse(newUnit.getOptions().isEmpty());
        assertFalse(newUnit.getModels().isEmpty());
    }

    @Test
    void constructor_WithoutTypes_WithNullCollections_InitializesEmptyCollections() {
        UnitDescription newUnit = new UnitDescription(
                "Scout Squad",
                5,
                10,
                UnitRole.TROOPS,
                null,
                null,
                null
        );

        assertTrue(newUnit.getTypes().isEmpty());
        assertTrue(newUnit.getOptions().isEmpty());
        assertTrue(newUnit.getModels().isEmpty());
        assertNull(newUnit.getModelToAdd());
    }

    // --------------------------------------------------
    // ID
    // --------------------------------------------------

    @Test
    void setId_UpdatesId() {
        unit.setId(10L);

        assertEquals(10L, unit.getId());
    }

    @Test
    void setId_WithNull_ClearsId() {
        unit.setId(10L);

        unit.setId(null);

        assertNull(unit.getId());
    }

    // --------------------------------------------------
    // Name
    // --------------------------------------------------

    @Test
    void setName_UpdatesName() {
        unit.setName("Veteran Squad");

        assertEquals("Veteran Squad", unit.getName());
    }

    // --------------------------------------------------
    // Minimum Size
    // --------------------------------------------------

    @Test
    void setMinSize_UpdatesMinimumSize() {
        unit.setMinSize(3);

        assertEquals(3, unit.getMinSize());
    }

    // --------------------------------------------------
    // Maximum Size
    // --------------------------------------------------

    @Test
    void setMaxSize_UpdatesMaximumSize() {
        unit.setMaxSize(15);

        assertEquals(15, unit.getMaxSize());
    }

    // --------------------------------------------------
    // Role
    // --------------------------------------------------

    @Test
    void setRole_UpdatesRole() {
        unit.setRole(UnitRole.ELITES);

        assertEquals(UnitRole.ELITES, unit.getRole());
    }

    @Test
    void setRole_WithNull_SetsRoleToNull() {
        unit.setRole(null);

        assertNull(unit.getRole());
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

        unit.setTypes(newTypes);

        assertEquals(newTypes, unit.getTypes());
    }

    @Test
    void setTypes_CopiesSuppliedCollection() {
        Set<UnitType> newTypes = new HashSet<>();
        newTypes.add(UnitType.INFANTRY);

        unit.setTypes(newTypes);
        newTypes.clear();

        assertEquals(Set.of(UnitType.INFANTRY), unit.getTypes());
    }

    @Test
    void setTypes_WithNull_CreatesEmptyCollection() {
        unit.setTypes(null);

        assertNotNull(unit.getTypes());
        assertTrue(unit.getTypes().isEmpty());
    }

    @Test
    void getTypes_ReturnsUnmodifiableCollection() {
        assertThrows(
                UnsupportedOperationException.class,
                () -> unit.getTypes().add(UnitType.JUMP)
        );
    }

    @Test
    void isType_WhenTypeExists_ReturnsTrue() {
        assertTrue(unit.isType(UnitType.INFANTRY));
    }

    @Test
    void isType_WhenTypeDoesNotExist_ReturnsFalse() {
        assertFalse(unit.isType(UnitType.VEHICLE));
    }

    @Test
    void isType_WhenTypesAreEmpty_ReturnsFalse() {
        unit.setTypes(null);

        assertFalse(unit.isType(UnitType.INFANTRY));
    }

    // --------------------------------------------------
    // Options
    // --------------------------------------------------

    @Test
    void setOptions_UpdatesOptions() {
        OptionGroup newOption = new OptionGroup(
                "Equipment Options",
                0,
                2
        );

        unit.setOptions(Set.of(newOption));

        assertEquals(Set.of(newOption), unit.getOptions());
    }

    @Test
    void setOptions_CopiesSuppliedCollection() {
        OptionGroup newOption = new OptionGroup(
                "Equipment Options",
                0,
                2
        );

        Set<OptionGroup> newOptions = new HashSet<>();
        newOptions.add(newOption);

        unit.setOptions(newOptions);
        newOptions.clear();

        assertEquals(1, unit.getOptions().size());
    }

    @Test
    void setOptions_WithNull_CreatesEmptyCollection() {
        unit.setOptions(null);

        assertNotNull(unit.getOptions());
        assertTrue(unit.getOptions().isEmpty());
    }

    @Test
    void getOptions_ReturnsUnmodifiableCollection() {
        assertThrows(
                UnsupportedOperationException.class,
                () -> unit.getOptions().clear()
        );
    }

    // --------------------------------------------------
    // Models
    // --------------------------------------------------

    @Test
    void setModels_UpdatesModels() {
        ModelDescription newModel = new ModelDescription(
                "Terminator",
                40,
                Set.of(UnitType.INFANTRY)
        );

        unit.setModels(List.of(newModel));

        assertEquals(1, unit.getModels().size());
        assertSame(newModel, unit.getModels().get(0));
    }

    @Test
    void setModels_CopiesSuppliedCollection() {
        List<ModelDescription> newModels = new ArrayList<>();
        newModels.add(modelToAdd);

        unit.setModels(newModels);
        newModels.clear();

        assertEquals(1, unit.getModels().size());
        assertSame(modelToAdd, unit.getModels().get(0));
    }

    @Test
    void setModels_WithNull_CreatesEmptyCollection() {
        unit.setModels(null);

        assertNotNull(unit.getModels());
        assertTrue(unit.getModels().isEmpty());
    }

    @Test
    void getModels_ReturnsUnmodifiableCollection() {
        assertThrows(
                UnsupportedOperationException.class,
                () -> unit.getModels().clear()
        );
    }

    @Test
    void containsModel_WhenModelExists_ReturnsTrue() {
        assertTrue(unit.containsModel(models.get(0)));
    }

    @Test
    void containsModel_WhenModelDoesNotExist_ReturnsFalse() {
        ModelDescription otherModel = new ModelDescription(
                "Terminator",
                40,
                Set.of(UnitType.INFANTRY)
        );

        assertFalse(unit.containsModel(otherModel));
    }

    @Test
    void containsModel_WhenModelsAreEmpty_ReturnsFalse() {
        unit.setModels(null);

        assertFalse(unit.containsModel(modelToAdd));
    }

    @Test
    void getModels_PreservesInsertionOrder() {
        ModelDescription firstModel = new ModelDescription(
                "Space Marine",
                18,
                Set.of(UnitType.INFANTRY)
        );

        ModelDescription secondModel = new ModelDescription(
                "Sergeant",
                25,
                Set.of(UnitType.INFANTRY)
        );

        unit.setModels(List.of(firstModel, secondModel));

        assertSame(firstModel, unit.getModels().get(0));
        assertSame(secondModel, unit.getModels().get(1));
    }

    // --------------------------------------------------
    // Model To Add
    // --------------------------------------------------

    @Test
    void setModelToAdd_UpdatesModelToAdd() {
        ModelDescription newModel = new ModelDescription(
                "Veteran",
                25,
                Set.of(UnitType.INFANTRY)
        );

        unit.setModelToAdd(newModel);

        assertSame(newModel, unit.getModelToAdd());
    }

    @Test
    void setModelToAdd_WithNull_ClearsModelToAdd() {
        unit.setModelToAdd(null);

        assertNull(unit.getModelToAdd());
    }

}
