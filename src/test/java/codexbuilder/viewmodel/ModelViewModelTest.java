
package codexbuilder.viewmodel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import codexbuilder.model.ModelDescription;
import codexbuilder.model.StatLineInfantry;
import codexbuilder.model.UnitType;
import codexbuilder.model.WargearDescription;
import codexbuilder.model.WargearType;
import codexbuilder.model.options.OptionGroup;
import codexbuilder.repository.ModelRepository;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

class ModelViewModelTest {

    private ModelRepository repository;
    private ModelViewModel viewModel;

    private ObservableList<codexbuilder.model.AbstractStatLine> statLines;
    private ObservableList<WargearDescription> wargearItems;
    private ObservableList<OptionGroup> groups;

    private StatLineInfantry infantryStats;
    private WargearDescription boltgun;
    private OptionGroup weaponOptions;

    @BeforeEach
    void setUp() {

        repository = mock(ModelRepository.class);

        statLines = FXCollections.observableArrayList();
        wargearItems = FXCollections.observableArrayList();
        groups = FXCollections.observableArrayList();

        viewModel = new ModelViewModel(
                repository,
                statLines,
                wargearItems,
                groups
        );

        infantryStats = new StatLineInfantry(
                "Space Marine",
                4, 4, 4, 4, 1, 4, 1, 8, 3
        );

        boltgun = new WargearDescription(
                "Boltgun",
                WargearType.ONE_HANDED
        );

        weaponOptions = new OptionGroup(
                "Weapon Options",
                0,
                1
        );

        statLines.add(infantryStats);
        wargearItems.add(boltgun);
        groups.add(weaponOptions);
    }

    // Loading tests

    @Test
    void shouldLoadModels() {

        ModelDescription marine = createModel("Space Marine");
        ModelDescription captain = createModel("Captain");

        when(repository.findAll())
                .thenReturn(List.of(marine, captain));

        viewModel.loadModels();

        assertEquals(2, viewModel.getModels().size());
        assertTrue(viewModel.getModels().contains(marine));
        assertTrue(viewModel.getModels().contains(captain));

        verify(repository).findAll();
    }

    @Test
    void shouldLoadEmptyModelList() {

        when(repository.findAll())
                .thenReturn(List.of());

        viewModel.loadModels();

        assertTrue(viewModel.getModels().isEmpty());

        verify(repository).findAll();
    }

    // Reference list tests

    @Test
    void shouldUseSharedReferenceLists() {

        assertTrue(viewModel.getStatLines() == statLines);
        assertTrue(viewModel.getWargearItems() == wargearItems);
        assertTrue(viewModel.getGroups() == groups);
    }

    // Selection tests

    @Test
    void shouldSelectModel() {

        ModelDescription marine = createModel("Space Marine");

        viewModel.selectModel(marine);

        assertEquals(marine, viewModel.getSelectedModel().get());
        assertEquals("Space Marine", viewModel.getName().get());
        assertEquals(10, viewModel.getBasePoints().get());
        assertEquals(infantryStats, viewModel.getStats().get());

        assertTrue(viewModel.getTypes().contains(UnitType.INFANTRY));
    }

    @Test
    void shouldSelectModelWithAssociatedGearAndOptions() {

        ModelDescription marine = createModel("Space Marine");

        marine.setGear(Set.of(boltgun));
        marine.setOptions(Set.of(weaponOptions));

        viewModel.selectModel(marine);

        assertTrue(viewModel.getDefaultGear().contains(boltgun));
        assertTrue(viewModel.getOptions().contains(weaponOptions));
    }

    @Test
    void shouldClearFieldsWhenSelectionIsNull() {

        ModelDescription marine = createModel("Space Marine");

        viewModel.selectModel(marine);
        viewModel.selectModel(null);

        assertNull(viewModel.getSelectedModel().get());

        assertEquals("", viewModel.getName().get());
        assertEquals(0, viewModel.getBasePoints().get());
        assertNull(viewModel.getStats().get());

        assertTrue(viewModel.getTypes().isEmpty());
        assertTrue(viewModel.getDefaultGear().isEmpty());
        assertTrue(viewModel.getOptions().isEmpty());
    }

    @Test
    void shouldPrepareNewModel() {

        ModelDescription marine = createModel("Space Marine");

        viewModel.selectModel(marine);
        viewModel.newModel();

        assertNull(viewModel.getSelectedModel().get());
        assertEquals("", viewModel.getName().get());
        assertEquals(0, viewModel.getBasePoints().get());
        assertNull(viewModel.getStats().get());

        assertTrue(viewModel.getTypes().isEmpty());
        assertTrue(viewModel.getDefaultGear().isEmpty());
        assertTrue(viewModel.getOptions().isEmpty());
    }

    // Saving tests

    @Test
    void shouldSaveNewModel() {

        when(repository.save(any(ModelDescription.class)))
                .thenAnswer(invocation -> {
                    ModelDescription model =
                            invocation.getArgument(0);

                    model.setId(1L);

                    return model;
                });

        viewModel.getName().set("Space Marine");
        viewModel.getBasePoints().set(10);
        viewModel.getStats().set(infantryStats);
        viewModel.getTypes().add(UnitType.INFANTRY);

        viewModel.getDefaultGear().add(boltgun);
        viewModel.getOptions().add(weaponOptions);

        viewModel.saveModel();

        assertEquals(1, viewModel.getModels().size());

        ModelDescription savedModel =
                viewModel.getModels().get(0);

        assertEquals(1L, savedModel.getId());
        assertEquals("Space Marine", savedModel.getName());
        assertEquals(10, savedModel.getBasePoints());
        assertEquals(infantryStats, savedModel.getStats());

        assertTrue(savedModel.getTypes().contains(UnitType.INFANTRY));
        assertTrue(savedModel.getGear().contains(boltgun));
        assertTrue(savedModel.getOptions().contains(weaponOptions));

        assertEquals(savedModel,
                viewModel.getSelectedModel().get());

        verify(repository).save(any(ModelDescription.class));
    }

    @Test
    void shouldTrimModelNameWhenSaving() {

        when(repository.save(any(ModelDescription.class)))
                .thenAnswer(invocation -> {
                    ModelDescription model =
                            invocation.getArgument(0);

                    model.setId(1L);

                    return model;
                });

        viewModel.getName().set("  Space Marine  ");
        viewModel.getBasePoints().set(10);
        viewModel.getStats().set(infantryStats);
        viewModel.getTypes().add(UnitType.INFANTRY);

        viewModel.saveModel();

        assertEquals(
                "Space Marine",
                viewModel.getModels().get(0).getName()
        );
    }

    @Test
    void shouldUpdateExistingModel() {

        ModelDescription marine = createModel("Space Marine");
        marine.setId(1L);

        viewModel.getModels().add(marine);
        viewModel.selectModel(marine);

        when(repository.save(any(ModelDescription.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        viewModel.getName().set("Veteran Space Marine");
        viewModel.getBasePoints().set(15);

        viewModel.saveModel();

        assertEquals(1, viewModel.getModels().size());

        assertEquals(
                "Veteran Space Marine",
                viewModel.getModels().get(0).getName()
        );

        assertEquals(15,
                viewModel.getModels().get(0).getBasePoints());

        verify(repository).save(marine);
    }

    // Validation tests

    @Test
    void shouldRejectEmptyModelName() {

        viewModel.getName().set("");
        viewModel.getBasePoints().set(10);
        viewModel.getStats().set(infantryStats);
        viewModel.getTypes().add(UnitType.INFANTRY);

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.saveModel()
        );

        verify(repository, never()).save(any());
    }

    @Test
    void shouldRejectWhitespaceModelName() {

        viewModel.getName().set("   ");
        viewModel.getBasePoints().set(10);
        viewModel.getStats().set(infantryStats);
        viewModel.getTypes().add(UnitType.INFANTRY);

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.saveModel()
        );

        verify(repository, never()).save(any());
    }

    @Test
    void shouldRejectNegativeBasePoints() {

        viewModel.getName().set("Space Marine");
        viewModel.getBasePoints().set(-1);
        viewModel.getStats().set(infantryStats);
        viewModel.getTypes().add(UnitType.INFANTRY);

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.saveModel()
        );

        verify(repository, never()).save(any());
    }

    @Test
    void shouldRejectNullStatLine() {

        viewModel.getName().set("Space Marine");
        viewModel.getBasePoints().set(10);
        viewModel.getStats().set(null);
        viewModel.getTypes().add(UnitType.INFANTRY);

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.saveModel()
        );

        verify(repository, never()).save(any());
    }

    @Test
    void shouldRejectEmptyUnitTypes() {

        viewModel.getName().set("Space Marine");
        viewModel.getBasePoints().set(10);
        viewModel.getStats().set(infantryStats);

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.saveModel()
        );

        verify(repository, never()).save(any());
    }

    // Deletion tests

    @Test
    void shouldDeleteSelectedModel() {

        ModelDescription marine = createModel("Space Marine");
        marine.setId(1L);

        viewModel.getModels().add(marine);
        viewModel.selectModel(marine);

        boolean result = viewModel.deleteModel();

        assertTrue(result);
        assertTrue(viewModel.getModels().isEmpty());

        assertNull(viewModel.getSelectedModel().get());
        assertEquals("", viewModel.getName().get());

        verify(repository).delete(marine);
    }

    @Test
    void shouldNotDeleteWhenNothingIsSelected() {

        boolean result = viewModel.deleteModel();

        assertFalse(result);

        verify(repository, never()).delete(any());

        assertTrue(viewModel.getModels().isEmpty());
    }

    // Helper method

    private ModelDescription createModel(String name) {

        ModelDescription model = new ModelDescription(
                name,
                10,
                new HashSet<>(Set.of(UnitType.INFANTRY))
        );

        model.setStats(infantryStats);

        return model;
    }
}
