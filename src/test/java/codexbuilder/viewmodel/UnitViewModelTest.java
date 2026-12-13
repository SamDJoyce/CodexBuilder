
package codexbuilder.viewmodel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import codexbuilder.model.ModelDescription;
import codexbuilder.model.UnitDescription;
import codexbuilder.model.UnitRole;
import codexbuilder.model.UnitType;
import codexbuilder.model.options.OptionGroup;
import codexbuilder.repository.UnitRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

@ExtendWith(MockitoExtension.class)
class UnitViewModelTest {

    @Mock
    private UnitRepository unitRepo;

    @Mock
    private ModelDescription marine;
    
    @Mock 
    private ModelDescription terminator;

    @Mock
    private ModelDescription sergeant;

    @Mock
    private OptionGroup optionGroup;

    private UnitViewModel viewModel;

    private ObservableList<ModelDescription> availableModels;
    private ObservableList<OptionGroup> groups;

    private UnitDescription unit;

    @BeforeEach
    void setUp() {

        availableModels = FXCollections.observableArrayList(
                marine,
                sergeant
        );

        groups = FXCollections.observableArrayList(
                optionGroup
        );

        viewModel = new UnitViewModel(
                unitRepo,
                availableModels,
                groups
        );

        unit = new UnitDescription(
                "Tactical Squad",
                5,
                10,
                UnitRole.TROOPS
        );

        unit.setId(1L);
        unit.setTypes(java.util.Set.of(UnitType.INFANTRY));
        unit.setOptions(java.util.Set.of(optionGroup));
        unit.setModels(List.of(marine, marine, marine, marine, sergeant));
    }

    // --------------------------------------------------
    // Constructor and shared lists
    // --------------------------------------------------

    @Test
    void constructor_InitializesViewModel() {

        assertNotNull(viewModel);

        assertSame(unitRepo, getRepository());

        assertSame(availableModels, viewModel.getAvailableModels());
        assertSame(groups, viewModel.getGroups());

        assertTrue(viewModel.getUnits().isEmpty());
        assertNull(viewModel.getSelectedUnit().get());
    }

    @Test
    void getAvailableModels_ReturnsSharedModelList() {

        assertSame(availableModels, viewModel.getAvailableModels());
    }

    @Test
    void getGroups_ReturnsSharedOptionGroupList() {

        assertSame(groups, viewModel.getGroups());
    }

    // --------------------------------------------------
    // Load Units
    // --------------------------------------------------

    @Test
    void loadUnits_LoadsUnitsFromRepository() {

        // Arrange
        when(unitRepo.findAll())
                .thenReturn(List.of(unit));

        // Act
        viewModel.loadUnits();

        // Assert
        assertEquals(1, viewModel.getUnits().size());
        assertSame(unit, viewModel.getUnits().get(0));

        verify(unitRepo).findAll();
    }

    @Test
    void loadUnits_ReplacesExistingUnits() {

        // Arrange
        when(unitRepo.findAll())
                .thenReturn(List.of(unit));

        viewModel.getUnits().add(
                new UnitDescription(
                        "Old Unit",
                        1,
                        1,
                        UnitRole.HQ
                )
        );

        // Act
        viewModel.loadUnits();

        // Assert
        assertEquals(1, viewModel.getUnits().size());
        assertSame(unit, viewModel.getUnits().get(0));
    }

    @Test
    void loadUnits_ReturnsEmptyListWhenNoUnitsExist() {

        // Arrange
        when(unitRepo.findAll())
                .thenReturn(List.of());

        // Act
        viewModel.loadUnits();

        // Assert
        assertTrue(viewModel.getUnits().isEmpty());
    }

    // --------------------------------------------------
    // Select Unit
    // --------------------------------------------------

    @Test
    void selectUnit_LoadsUnitProperties() {

        // Act
        viewModel.selectUnit(unit);

        // Assert
        assertSame(unit, viewModel.getSelectedUnit().get());

        assertEquals("Tactical Squad", viewModel.getName().get());
        assertEquals(5, viewModel.getMinSize().get());
        assertEquals(10, viewModel.getMaxSize().get());
        assertEquals(UnitRole.TROOPS, viewModel.getRole().get());

        assertTrue(viewModel.getTypes().contains(UnitType.INFANTRY));
        assertTrue(viewModel.getOptions().contains(optionGroup));

        assertEquals(5, viewModel.getModels().size());
    }

    @Test
    void selectUnit_PreservesDuplicateModels() {

        // Act
        viewModel.selectUnit(unit);

        // Assert
        assertEquals(4,
                viewModel.getModels().stream()
                        .filter(model -> model == marine)
                        .count());

        assertEquals(1,
                viewModel.getModels().stream()
                        .filter(model -> model == sergeant)
                        .count());
    }

    @Test
    void selectUnit_ClearsFieldsWhenNull() {

        // Arrange
        viewModel.selectUnit(unit);

        // Act
        viewModel.selectUnit(null);

        // Assert
        assertNull(viewModel.getSelectedUnit().get());

        assertEquals("", viewModel.getName().get());
        assertEquals(1, viewModel.getMinSize().get());
        assertEquals(1, viewModel.getMaxSize().get());
        assertNull(viewModel.getRole().get());

        assertTrue(viewModel.getTypes().isEmpty());
        assertTrue(viewModel.getOptions().isEmpty());
        assertTrue(viewModel.getModels().isEmpty());
    }

    // --------------------------------------------------
    // New Unit and Clear Fields
    // --------------------------------------------------

    @Test
    void newUnit_ClearsSelectedUnitAndFields() {

        // Arrange
        viewModel.selectUnit(unit);

        // Act
        viewModel.newUnit();

        // Assert
        assertNull(viewModel.getSelectedUnit().get());

        assertEquals("", viewModel.getName().get());
        assertEquals(1, viewModel.getMinSize().get());
        assertEquals(1, viewModel.getMaxSize().get());
        assertNull(viewModel.getRole().get());

        assertTrue(viewModel.getTypes().isEmpty());
        assertTrue(viewModel.getOptions().isEmpty());
        assertTrue(viewModel.getModels().isEmpty());
    }

    @Test
    void clearFields_ResetsAllProperties() {

        // Arrange
        viewModel.selectUnit(unit);
        viewModel.getModelToAdd().set(marine);

        // Act
        viewModel.clearFields();

        // Assert
        assertEquals("", viewModel.getName().get());
        assertEquals(1, viewModel.getMinSize().get());
        assertEquals(1, viewModel.getMaxSize().get());
        assertNull(viewModel.getRole().get());

        assertTrue(viewModel.getTypes().isEmpty());
        assertTrue(viewModel.getOptions().isEmpty());
        assertTrue(viewModel.getModels().isEmpty());

        assertNull(viewModel.getModelToAdd().get());
    }

    // --------------------------------------------------
    // Add and Remove Models
    // --------------------------------------------------

    @Test
    void addModel_AddsSelectedModel() {

        // Arrange
        viewModel.getModelSelection().set(marine);

        // Act
        viewModel.addModel();

        // Assert
        assertEquals(1, viewModel.getModels().size());
        assertSame(marine, viewModel.getModels().get(0));

        assertNull(viewModel.getModelSelection().get());
    }

    @Test
    void addModel_AllowsMultipleInstancesOfSameModel() {

        // Arrange
        viewModel.getModelSelection().set(marine);

        // Act
        viewModel.addModel();

        viewModel.getModelSelection().set(marine);
        viewModel.addModel();

        viewModel.getModelSelection().set(marine);
        viewModel.addModel();

        viewModel.getModelSelection().set(marine);
        viewModel.addModel();

        // Assert
        assertEquals(4, viewModel.getModels().size());

        assertTrue(viewModel.getModels().stream()
                .allMatch(model -> model == marine));
    }

    @Test
    void addModel_DoesNothingWhenNoModelIsSelected() {

        // Act
        viewModel.addModel();

        // Assert
        assertTrue(viewModel.getModels().isEmpty());
    }

    @Test
    void addModel_ClearsModelSelectionAfterAdding() {

        // Arrange
        viewModel.getModelToAdd().set(marine);

        // Act
        viewModel.addModel();

        // Assert
        assertNull(viewModel.getModelSelection().get());
    }

    @Test
    void removeModel_RemovesOneInstanceOfModel() {

        // Arrange
        viewModel.getModels().addAll(
                marine,
                marine,
                marine
        );

        // Act
        viewModel.removeModel(marine);

        // Assert
        assertEquals(2, viewModel.getModels().size());

        assertTrue(viewModel.getModels().stream()
                .allMatch(model -> model == marine));
    }

    @Test
    void removeModel_DoesNothingWhenModelIsNull() {

        // Arrange
        viewModel.getModels().add(marine);

        // Act
        viewModel.removeModel(null);

        // Assert
        assertEquals(1, viewModel.getModels().size());
    }
    
    @Test
    void addModel_DoesNotClearDefaultGrowthModel() {

        // Arrange
        viewModel.getModelToAdd().set(terminator);
        viewModel.getModelSelection().set(marine);

        // Act
        viewModel.addModel();

        // Assert
        assertEquals(1, viewModel.getModels().size());
        assertSame(marine, viewModel.getModels().get(0));

        assertSame(terminator, viewModel.getModelToAdd().get());
    }

    // --------------------------------------------------
    // Save Unit
    // --------------------------------------------------

    @Test
    void saveUnit_SavesNewUnit() {

        // Arrange
        prepareValidUnit();

        when(unitRepo.save(any(UnitDescription.class)))
                .thenAnswer(invocation -> {
                    UnitDescription saved =
                            invocation.getArgument(0);

                    saved.setId(2L);
                    return saved;
                });

        // Act
        viewModel.saveUnit();

        // Assert
        verify(unitRepo).save(any(UnitDescription.class));

        assertEquals(1, viewModel.getUnits().size());

        UnitDescription savedUnit = viewModel.getUnits().get(0);

        assertEquals("New Tactical Squad", savedUnit.getName());
        assertEquals(5, savedUnit.getMinSize());
        assertEquals(10, savedUnit.getMaxSize());
        assertEquals(UnitRole.TROOPS, savedUnit.getRole());

        assertEquals(2, savedUnit.getModels().size());
    }

    @Test
    void saveUnit_UpdatesExistingUnit() {

        // Arrange
        viewModel.selectUnit(unit);

        viewModel.getName().set("Updated Tactical Squad");
        viewModel.getMinSize().set(6);
        viewModel.getMaxSize().set(12);

        when(unitRepo.save(any(UnitDescription.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        viewModel.getUnits().add(unit);

        // Act
        viewModel.saveUnit();

        // Assert
        verify(unitRepo).save(unit);

        assertEquals(1, viewModel.getUnits().size());
        assertEquals("Updated Tactical Squad",
                viewModel.getUnits().get(0).getName());

        assertEquals(6, viewModel.getUnits().get(0).getMinSize());
        assertEquals(12, viewModel.getUnits().get(0).getMaxSize());
    }

    @Test
    void saveUnit_PreservesDuplicateModels() {

        // Arrange
        prepareValidUnit();

        viewModel.getModels().clear();

        viewModel.getModels().addAll(
                marine,
                marine,
                marine,
                marine,
                sergeant
        );

        when(unitRepo.save(any(UnitDescription.class)))
                .thenAnswer(invocation -> {
                    UnitDescription saved =
                            invocation.getArgument(0);

                    saved.setId(2L);
                    return saved;
                });

        // Act
        viewModel.saveUnit();

        // Assert
        UnitDescription savedUnit = viewModel.getUnits().get(0);

        assertEquals(5, savedUnit.getModels().size());

        assertEquals(4,
                savedUnit.getModels().stream()
                        .filter(model -> model == marine)
                        .count());

        assertEquals(1,
                savedUnit.getModels().stream()
                        .filter(model -> model == sergeant)
                        .count());
    }

    // --------------------------------------------------
    // Save Unit Validation
    // --------------------------------------------------

    @Test
    void saveUnit_RejectsEmptyName() {

        // Arrange
        prepareValidUnit();
        viewModel.getName().set(" ");

        // Act
        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> viewModel.saveUnit()
                );

        // Assert
        assertEquals(
                "Unit name cannot be empty.",
                exception.getMessage()
        );

        verify(unitRepo, never()).save(any());
    }

    @Test
    void saveUnit_RejectsMinimumSizeLessThanOne() {

        // Arrange
        prepareValidUnit();
        viewModel.getMinSize().set(0);

        // Act
        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> viewModel.saveUnit()
                );

        // Assert
        assertEquals(
                "Minimum unit size must be at least 1.",
                exception.getMessage()
        );

        verify(unitRepo, never()).save(any());
    }

    @Test
    void saveUnit_RejectsMaximumSizeLessThanMinimum() {

        // Arrange
        prepareValidUnit();

        viewModel.getMinSize().set(10);
        viewModel.getMaxSize().set(5);

        // Act
        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> viewModel.saveUnit()
                );

        // Assert
        assertEquals(
                "Maximum unit size cannot be less than minimum unit size.",
                exception.getMessage()
        );

        verify(unitRepo, never()).save(any());
    }

    @Test
    void saveUnit_RejectsNullRole() {

        // Arrange
        prepareValidUnit();
        viewModel.getRole().set(null);

        // Act
        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> viewModel.saveUnit()
                );

        // Assert
        assertEquals(
                "A Unit Role must be selected.",
                exception.getMessage()
        );

        verify(unitRepo, never()).save(any());
    }

    @Test
    void saveUnit_RejectsEmptyTypes() {

        // Arrange
        prepareValidUnit();
        viewModel.getTypes().clear();

        // Act
        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> viewModel.saveUnit()
                );

        // Assert
        assertEquals(
                "At least one Unit Type must be selected.",
                exception.getMessage()
        );

        verify(unitRepo, never()).save(any());
    }

    @Test
    void saveUnit_RejectsEmptyModels() {

        // Arrange
        prepareValidUnit();
        viewModel.getModels().clear();

        // Act
        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> viewModel.saveUnit()
                );

        // Assert
        assertEquals(
                "At least one Model must be added to the Unit.",
                exception.getMessage()
        );

        verify(unitRepo, never()).save(any());
    }

    @Test
    void saveUnit_TrimsUnitName() {

        // Arrange
        prepareValidUnit();

        viewModel.getName().set("  Tactical Squad  ");

        when(unitRepo.save(any(UnitDescription.class)))
                .thenAnswer(invocation -> {
                    UnitDescription saved =
                            invocation.getArgument(0);

                    saved.setId(2L);
                    return saved;
                });

        // Act
        viewModel.saveUnit();

        // Assert
        assertEquals(
                "Tactical Squad",
                viewModel.getUnits().get(0).getName()
        );
    }

    // --------------------------------------------------
    // Delete Unit
    // --------------------------------------------------

    @Test
    void deleteUnit_DeletesSelectedUnit() {

        // Arrange
        viewModel.getUnits().add(unit);
        viewModel.selectUnit(unit);

        // Act
        boolean result = viewModel.deleteUnit();

        // Assert
        assertTrue(result);

        verify(unitRepo).delete(unit);

        assertTrue(viewModel.getUnits().isEmpty());
        assertNull(viewModel.getSelectedUnit().get());
    }

    @Test
    void deleteUnit_ReturnsFalseWhenNoUnitIsSelected() {

        // Act
        boolean result = viewModel.deleteUnit();

        // Assert
        assertFalse(result);

        verify(unitRepo, never()).delete(any());
    }

    @Test
    void deleteUnit_ClearsValidationMessage() {

        // Arrange
        viewModel.getUnits().add(unit);
        viewModel.selectUnit(unit);

        viewModel.getValidationMessage().set("Test validation error");

        // Act
        viewModel.deleteUnit();

        // Assert
        assertEquals("", viewModel.getValidationMessage().get());
    }

    // --------------------------------------------------
    // Validation Message
    // --------------------------------------------------

    @Test
    void saveUnit_ClearsPreviousValidationMessage() {

        // Arrange
        prepareValidUnit();

        viewModel.getValidationMessage().set("Previous error");

        when(unitRepo.save(any(UnitDescription.class)))
                .thenAnswer(invocation -> {
                    UnitDescription saved =
                            invocation.getArgument(0);

                    saved.setId(2L);
                    return saved;
                });

        // Act
        viewModel.saveUnit();

        // Assert
        assertEquals("", viewModel.getValidationMessage().get());
    }

    // --------------------------------------------------
    // Helper Methods
    // --------------------------------------------------

    private void prepareValidUnit() {

        viewModel.newUnit();

        viewModel.getName().set("New Tactical Squad");
        viewModel.getMinSize().set(5);
        viewModel.getMaxSize().set(10);
        viewModel.getRole().set(UnitRole.TROOPS);

        viewModel.getTypes().add(UnitType.INFANTRY);

        viewModel.getModels().add(marine);
        viewModel.getModels().add(sergeant);
    }

    private UnitRepository getRepository() {
        return unitRepo;
    }
}
