
package codexbuilder.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import codexbuilder.model.ModelDescription;
import codexbuilder.model.UnitDescription;
import codexbuilder.model.UnitRole;
import codexbuilder.model.UnitType;
import codexbuilder.model.options.OptionGroup;
import codexbuilder.repository.UnitRepository;
import codexbuilder.viewmodel.UnitViewModel;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;

class UnitControllerTest {

    private static final String FXML_PATH =
            "/codexbuilder/view/UnitView.fxml";

    // ------------------------------------------------------------
    // JavaFX initialization
    // ------------------------------------------------------------

    @BeforeAll
    static void initializeJavaFX() throws InterruptedException {

        CountDownLatch latch = new CountDownLatch(1);

        try {
            Platform.startup(() -> {
                Platform.setImplicitExit(false);
                latch.countDown();
            });
        } catch (IllegalStateException ex) {
            latch.countDown();
        }

        assertTrue(
                latch.await(10, TimeUnit.SECONDS),
                "JavaFX toolkit did not initialize."
        );
    }

    private <T> T runOnFXThread(
            java.util.concurrent.Callable<T> task) {

        if (Platform.isFxApplicationThread()) {
            try {
                return task.call();
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }

        AtomicReference<T> result = new AtomicReference<>();
        AtomicReference<Throwable> error = new AtomicReference<>();

        CountDownLatch latch = new CountDownLatch(1);

        Platform.runLater(() -> {
            try {
                result.set(task.call());
            } catch (Throwable ex) {
                error.set(ex);
            } finally {
                latch.countDown();
            }
        });

        try {
            assertTrue(
                    latch.await(10, TimeUnit.SECONDS),
                    "JavaFX operation timed out."
            );
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(ex);
        }

        if (error.get() != null) {
            throw new RuntimeException(error.get());
        }

        return result.get();
    }

    // ------------------------------------------------------------
    // Test setup
    // ------------------------------------------------------------

    private TestContext createContext() {

        return runOnFXThread(() -> {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(FXML_PATH)
            );

            Parent root = loader.load();

            UnitController controller = loader.getController();

            UnitRepository repository = mock(UnitRepository.class);

            when(repository.findAll()).thenReturn(List.of());

            UnitViewModel viewModel = new UnitViewModel(
                    repository,
                    FXCollections.observableArrayList(),
                    FXCollections.observableArrayList()
            );

            controller.setViewModel(viewModel);

            return new TestContext(
                    root,
                    controller,
                    viewModel,
                    repository
            );
        });
    }

    private TestContext createContextWithUnit(UnitDescription unit) {

        return runOnFXThread(() -> {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(FXML_PATH)
            );

            Parent root = loader.load();

            UnitController controller = loader.getController();

            UnitRepository repository = mock(UnitRepository.class);

            when(repository.findAll()).thenReturn(List.of(unit));

            UnitViewModel viewModel = new UnitViewModel(
                    repository,
                    FXCollections.observableArrayList(
                            createModel("Space Marine")
                    ),
                    FXCollections.observableArrayList()
            );

            controller.setViewModel(viewModel);

            return new TestContext(
                    root,
                    controller,
                    viewModel,
                    repository
            );
        });
    }

    private <T> T getControl(
            UnitController controller,
            String fieldName,
            Class<T> fieldType) {

        try {
            Field field =
                    UnitController.class.getDeclaredField(fieldName);

            field.setAccessible(true);

            return fieldType.cast(field.get(controller));

        } catch (ReflectiveOperationException ex) {
            throw new RuntimeException(
                    "Unable to access controller field: " + fieldName,
                    ex
            );
        }
    }

    private void invokeHandler(
            UnitController controller,
            String methodName) {

        try {
            Method method =
                    UnitController.class.getDeclaredMethod(methodName);

            method.setAccessible(true);
            method.invoke(controller);

        } catch (ReflectiveOperationException ex) {
            throw new RuntimeException(
                    "Unable to invoke controller method: " + methodName,
                    ex
            );
        }
    }

    private ModelDescription createModel(String name) {

        return new ModelDescription(
                name,
                15,
                Set.of(UnitType.INFANTRY)
        );
    }

    private OptionGroup createOptionGroup(String name) {
        return new OptionGroup(name, 0, 1);
    }

    private UnitDescription createUnit() {

        UnitDescription unit = new UnitDescription(
                "Tactical Squad",
                5,
                10,
                UnitRole.TROOPS
        );

        unit.setId(1L);
        unit.setTypes(Set.of(UnitType.INFANTRY));
        unit.setModels(List.of(createModel("Space Marine")));

        return unit;
    }

    private record TestContext(
            Parent root,
            UnitController controller,
            UnitViewModel viewModel,
            UnitRepository repository
    ) {}

    // ------------------------------------------------------------
    // Initial setup and reference data
    // ------------------------------------------------------------

    @Test
    void setViewModel_LoadsExistingUnits() {

        UnitDescription unit = createUnit();

        TestContext context = runOnFXThread(() -> {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(FXML_PATH)
            );

            Parent root = loader.load();

            UnitController controller = loader.getController();

            UnitRepository repository = mock(UnitRepository.class);

            when(repository.findAll()).thenReturn(List.of(unit));

            UnitViewModel viewModel = new UnitViewModel(
                    repository,
                    FXCollections.observableArrayList(),
                    FXCollections.observableArrayList()
            );

            controller.setViewModel(viewModel);

            return new TestContext(
                    root,
                    controller,
                    viewModel,
                    repository
            );
        });

        runOnFXThread(() -> {

            ListView<UnitDescription> listView = getControl(
                    context.controller(),
                    "existingUnitsListView",
                    ListView.class
            );

            assertEquals(1, listView.getItems().size());
            assertSame(unit, listView.getItems().get(0));

            return null;
        });
    }

    @Test
    void setViewModel_PopulatesUnitRoles() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ComboBox<UnitRole> roleComboBox = getControl(
                    context.controller(),
                    "unitRoleComboBox",
                    ComboBox.class
            );

            assertEquals(
                    List.of(UnitRole.values()),
                    roleComboBox.getItems()
            );

            return null;
        });
    }

    @Test
    void setViewModel_PopulatesUnitTypes() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ListView<UnitType> typesList = getControl(
                    context.controller(),
                    "unitTypesListView",
                    ListView.class
            );

            assertEquals(
                    List.of(UnitType.values()),
                    typesList.getItems()
            );

            return null;
        });
    }


    @Test
    void setViewModel_EnablesMultipleSelectionForCollections() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ListView<UnitType> typesList = getControl(
                    context.controller(),
                    "unitTypesListView",
                    ListView.class
            );

            ListView<OptionGroup> groupsList = getControl(
                    context.controller(),
                    "optionGroupsListView",
                    ListView.class
            );

            assertEquals(
                    SelectionMode.MULTIPLE,
                    typesList.getSelectionModel().getSelectionMode()
            );

            assertEquals(
                    SelectionMode.MULTIPLE,
                    groupsList.getSelectionModel().getSelectionMode()
            );

            return null;
        });
    }

    @Test
    void setViewModel_BindsEditableFields() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField nameField = getControl(
                    context.controller(),
                    "unitNameField",
                    TextField.class
            );

            TextField minField = getControl(
                    context.controller(),
                    "minSizeField",
                    TextField.class
            );

            TextField maxField = getControl(
                    context.controller(),
                    "maxSizeField",
                    TextField.class
            );

            ComboBox<UnitRole> roleComboBox = getControl(
                    context.controller(),
                    "unitRoleComboBox",
                    ComboBox.class
            );

            context.viewModel().getName().set("Tactical Squad");
            context.viewModel().getMinSize().set(5);
            context.viewModel().getMaxSize().set(10);
            context.viewModel().getRole().set(UnitRole.TROOPS);

            assertEquals("Tactical Squad", nameField.getText());
            assertEquals("5", minField.getText());
            assertEquals("10", maxField.getText());
            assertEquals(UnitRole.TROOPS, roleComboBox.getValue());

            nameField.setText("Assault Squad");

            assertEquals(
                    "Assault Squad",
                    context.viewModel().getName().get()
            );

            return null;
        });
    }

    @Test
    void setViewModel_BindsValidationMessage() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            javafx.scene.control.Label errorLabel = getControl(
                    context.controller(),
                    "errorLabel",
                    javafx.scene.control.Label.class
            );

            context.viewModel().getValidationMessage()
                    .set("Test validation message");

            assertEquals(
                    "Test validation message",
                    errorLabel.getText()
            );

            return null;
        });
    }

    @Test
    void setViewModel_DisablesDeleteWhenNoUnitSelected() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            javafx.scene.control.Button deleteButton = getControl(
                    context.controller(),
                    "deleteUnitButton",
                    javafx.scene.control.Button.class
            );

            assertTrue(deleteButton.isDisabled());

            return null;
        });
    }

    // ------------------------------------------------------------
    // Selecting existing Units
    // ------------------------------------------------------------

    @Test
    void selectingUnit_UpdatesViewModelFields() {

        UnitDescription unit = createUnit();
        TestContext context = createContextWithUnit(unit);

        runOnFXThread(() -> {

            ListView<UnitDescription> unitsList = getControl(
                    context.controller(),
                    "existingUnitsListView",
                    ListView.class
            );

            unitsList.getSelectionModel().select(unit);

            assertSame(
                    unit,
                    context.viewModel().getSelectedUnit().get()
            );

            assertEquals(
                    "Tactical Squad",
                    context.viewModel().getName().get()
            );

            assertEquals(5, context.viewModel().getMinSize().get());
            assertEquals(10, context.viewModel().getMaxSize().get());
            assertEquals(UnitRole.TROOPS, context.viewModel().getRole().get());

            assertEquals(
                    Set.of(UnitType.INFANTRY),
                    context.viewModel().getTypes()
            );

            assertEquals(1, context.viewModel().getModels().size());

            return null;
        });
    }

    @Test
    void selectingUnit_SynchronizesCollectionSelections() {

        UnitDescription unit = createUnit();

        OptionGroup group = createOptionGroup("Weapons");
        unit.setOptions(Set.of(group));

        TestContext context = runOnFXThread(() -> {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(FXML_PATH)
            );

            Parent root = loader.load();

            UnitController controller = loader.getController();

            UnitRepository repository = mock(UnitRepository.class);

            when(repository.findAll()).thenReturn(List.of(unit));

            UnitViewModel viewModel = new UnitViewModel(
                    repository,
                    FXCollections.observableArrayList(),
                    FXCollections.observableArrayList(group)
            );

            controller.setViewModel(viewModel);

            return new TestContext(
                    root,
                    controller,
                    viewModel,
                    repository
            );
        });

        runOnFXThread(() -> {

            ListView<UnitDescription> unitsList = getControl(
                    context.controller(),
                    "existingUnitsListView",
                    ListView.class
            );

            ListView<UnitType> typesList = getControl(
                    context.controller(),
                    "unitTypesListView",
                    ListView.class
            );

            ListView<OptionGroup> groupsList = getControl(
                    context.controller(),
                    "optionGroupsListView",
                    ListView.class
            );

            unitsList.getSelectionModel().select(unit);

            assertTrue(
                    typesList.getSelectionModel()
                            .getSelectedItems()
                            .contains(UnitType.INFANTRY)
            );

            assertTrue(
                    groupsList.getSelectionModel()
                            .getSelectedItems()
                            .contains(group)
            );

            return null;
        });
    }

    @Test
    void selectingNullUnit_ClearsFieldsAndSelections() {

        UnitDescription unit = createUnit();
        TestContext context = createContextWithUnit(unit);

        runOnFXThread(() -> {

            ListView<UnitDescription> unitsList = getControl(
                    context.controller(),
                    "existingUnitsListView",
                    ListView.class
            );

            unitsList.getSelectionModel().select(unit);
            unitsList.getSelectionModel().clearSelection();

            assertNull(context.viewModel().getSelectedUnit().get());

            assertEquals("", context.viewModel().getName().get());
            assertEquals(1, context.viewModel().getMinSize().get());
            assertEquals(1, context.viewModel().getMaxSize().get());
            assertNull(context.viewModel().getRole().get());

            assertTrue(context.viewModel().getTypes().isEmpty());
            assertTrue(context.viewModel().getOptions().isEmpty());
            assertTrue(context.viewModel().getModels().isEmpty());

            return null;
        });
    }

    // ------------------------------------------------------------
    // Unit Type and Option Group selection
    // ------------------------------------------------------------

    @Test
    void selectingUnitTypes_UpdatesViewModel() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ListView<UnitType> typesList = getControl(
                    context.controller(),
                    "unitTypesListView",
                    ListView.class
            );

            typesList.getSelectionModel().select(UnitType.INFANTRY);
            typesList.getSelectionModel().select(UnitType.CHARACTER);

            assertEquals(
                    Set.of(UnitType.INFANTRY, UnitType.CHARACTER),
                    context.viewModel().getTypes()
            );

            return null;
        });
    }

    @Test
    void selectingOptionGroups_UpdatesViewModel() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            OptionGroup group1 = createOptionGroup("Weapons");
            OptionGroup group2 = createOptionGroup("Equipment");

            context.viewModel().getGroups().addAll(group1, group2);

            ListView<OptionGroup> groupsList = getControl(
                    context.controller(),
                    "optionGroupsListView",
                    ListView.class
            );

            groupsList.getSelectionModel().select(group1);
            groupsList.getSelectionModel().select(group2);

            assertEquals(
                    Set.of(group1, group2),
                    context.viewModel().getOptions()
            );

            return null;
        });
    }

    // ------------------------------------------------------------
    // Integer field validation
    // ------------------------------------------------------------

    @Test
    void minSizeField_AcceptsNonNegativeWholeNumbers() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField minField = getControl(
                    context.controller(),
                    "minSizeField",
                    TextField.class
            );

            minField.setText("5");

            assertEquals("5", minField.getText());
            assertEquals(5, context.viewModel().getMinSize().get());

            return null;
        });
    }

    @Test
    void maxSizeField_AcceptsNonNegativeWholeNumbers() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField maxField = getControl(
                    context.controller(),
                    "maxSizeField",
                    TextField.class
            );

            maxField.setText("10");

            assertEquals("10", maxField.getText());
            assertEquals(10, context.viewModel().getMaxSize().get());

            return null;
        });
    }

    @Test
    void sizeFields_RejectNegativeAndNonNumericInput() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField minField = getControl(
                    context.controller(),
                    "minSizeField",
                    TextField.class
            );

            TextField maxField = getControl(
                    context.controller(),
                    "maxSizeField",
                    TextField.class
            );

            minField.setText("5");
            maxField.setText("10");

            minField.setText("-2");
            maxField.setText("abc");

            assertEquals("5", minField.getText());
            assertEquals("10", maxField.getText());

            assertEquals(5, context.viewModel().getMinSize().get());
            assertEquals(10, context.viewModel().getMaxSize().get());

            return null;
        });
    }

    // ------------------------------------------------------------
    // Add Model
    // ------------------------------------------------------------

    @Test
    void handleAddModel_AddsSelectedModel() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ModelDescription model = createModel("Space Marine");

            context.viewModel().getAvailableModels().add(model);

            ComboBox<ModelDescription> modelsComboBox = getControl(
                    context.controller(),
                    "availableModelsComboBox",
                    ComboBox.class
            );

            modelsComboBox.getSelectionModel().select(model);

            invokeHandler(context.controller(), "handleAddModel");

            assertEquals(1, context.viewModel().getModels().size());

            assertSame(
                    model,
                    context.viewModel().getModels().get(0)
            );

            assertNull(context.viewModel().getModelToAdd().get());

            return null;
        });
    }

    @Test
    void handleAddModel_AllowsDuplicateModels() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ModelDescription model = createModel("Space Marine");

            context.viewModel().getAvailableModels().add(model);

            ComboBox<ModelDescription> modelsComboBox = getControl(
                    context.controller(),
                    "availableModelsComboBox",
                    ComboBox.class
            );

            modelsComboBox.getSelectionModel().select(model);
            invokeHandler(context.controller(), "handleAddModel");

            modelsComboBox.getSelectionModel().select(model);
            invokeHandler(context.controller(), "handleAddModel");

            assertEquals(2, context.viewModel().getModels().size());

            assertSame(model, context.viewModel().getModels().get(0));
            assertSame(model, context.viewModel().getModels().get(1));

            return null;
        });
    }

    @Test
    void handleAddModel_WithoutSelectedModel_DoesNothing() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            invokeHandler(context.controller(), "handleAddModel");

            assertTrue(context.viewModel().getModels().isEmpty());

            return null;
        });
    }

    // ------------------------------------------------------------
    // Remove Model
    // ------------------------------------------------------------

    @Test
    void handleRemoveModel_RemovesSelectedModel() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ModelDescription model1 = createModel("Space Marine");
            ModelDescription model2 = createModel("Sergeant");

            context.viewModel().getModels().addAll(model1, model2);

            ListView<ModelDescription> modelsList = getControl(
                    context.controller(),
                    "unitModelsListView",
                    ListView.class
            );

            modelsList.getSelectionModel().select(model2);

            invokeHandler(context.controller(), "handleRemoveModel");

            assertEquals(1, context.viewModel().getModels().size());
            assertSame(model1, context.viewModel().getModels().get(0));

            return null;
        });
    }

    @Test
    void handleRemoveModel_RemovesOnlySelectedDuplicateOccurrence() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ModelDescription model = createModel("Space Marine");

            context.viewModel().getModels().addAll(
                    model,
                    model,
                    model
            );

            ListView<ModelDescription> modelsList = getControl(
                    context.controller(),
                    "unitModelsListView",
                    ListView.class
            );

            modelsList.getSelectionModel().select(1);

            invokeHandler(context.controller(), "handleRemoveModel");

            assertEquals(2, context.viewModel().getModels().size());

            assertSame(model, context.viewModel().getModels().get(0));
            assertSame(model, context.viewModel().getModels().get(1));

            return null;
        });
    }

    @Test
    void handleRemoveModel_WithoutSelection_DoesNothing() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ModelDescription model = createModel("Space Marine");

            context.viewModel().getModels().add(model);

            invokeHandler(context.controller(), "handleRemoveModel");

            assertEquals(1, context.viewModel().getModels().size());

            return null;
        });
    }

    // ------------------------------------------------------------
    // New Unit
    // ------------------------------------------------------------

    @Test
    void handleNew_ClearsCurrentSelectionAndFields() {

        UnitDescription unit = createUnit();
        TestContext context = createContextWithUnit(unit);

        runOnFXThread(() -> {

            ListView<UnitDescription> unitsList = getControl(
                    context.controller(),
                    "existingUnitsListView",
                    ListView.class
            );

            unitsList.getSelectionModel().select(unit);

            invokeHandler(context.controller(), "handleNew");

            assertNull(context.viewModel().getSelectedUnit().get());

            assertEquals("", context.viewModel().getName().get());
            assertEquals(1, context.viewModel().getMinSize().get());
            assertEquals(1, context.viewModel().getMaxSize().get());
            assertNull(context.viewModel().getRole().get());

            assertTrue(context.viewModel().getTypes().isEmpty());
            assertTrue(context.viewModel().getOptions().isEmpty());
            assertTrue(context.viewModel().getModels().isEmpty());

            assertNull(context.viewModel().getModelToAdd().get());

            return null;
        });
    }

    // ------------------------------------------------------------
    // Save Unit
    // ------------------------------------------------------------

    private void prepareValidUnit(TestContext context) {

        context.viewModel().getName().set("Tactical Squad");
        context.viewModel().getMinSize().set(5);
        context.viewModel().getMaxSize().set(10);
        context.viewModel().getRole().set(UnitRole.TROOPS);

        context.viewModel().getTypes().add(UnitType.INFANTRY);

        context.viewModel().getModels().add(
                createModel("Space Marine")
        );
    }

    @Test
    void handleSave_SavesNewUnit() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            prepareValidUnit(context);

            when(context.repository().save(any(UnitDescription.class)))
                    .thenAnswer(invocation -> {

                        UnitDescription saved =
                                invocation.getArgument(0);

                        saved.setId(10L);

                        return saved;
                    });

            invokeHandler(context.controller(), "handleSave");

            verify(context.repository()).save(any(UnitDescription.class));

            assertEquals(1, context.viewModel().getUnits().size());

            UnitDescription saved =
                    context.viewModel().getUnits().get(0);

            assertEquals("Tactical Squad", saved.getName());
            assertEquals(5, saved.getMinSize());
            assertEquals(10, saved.getMaxSize());
            assertEquals(UnitRole.TROOPS, saved.getRole());

            assertEquals(
                    Set.of(UnitType.INFANTRY),
                    saved.getTypes()
            );

            assertEquals(1, saved.getModels().size());

            assertSame(
                    saved,
                    context.viewModel().getSelectedUnit().get()
            );

            return null;
        });
    }

    @Test
    void handleSave_UpdatesExistingUnit() {

        UnitDescription unit = createUnit();
        TestContext context = createContextWithUnit(unit);

        runOnFXThread(() -> {

            ListView<UnitDescription> unitsList = getControl(
                    context.controller(),
                    "existingUnitsListView",
                    ListView.class
            );

            unitsList.getSelectionModel().select(unit);

            context.viewModel().getName().set("Updated Tactical Squad");
            context.viewModel().getMinSize().set(6);
            context.viewModel().getMaxSize().set(12);

            when(context.repository().save(unit)).thenReturn(unit);

            invokeHandler(context.controller(), "handleSave");

            verify(context.repository()).save(unit);

            assertEquals(1, context.viewModel().getUnits().size());

            assertEquals("Updated Tactical Squad", unit.getName());
            assertEquals(6, unit.getMinSize());
            assertEquals(12, unit.getMaxSize());

            return null;
        });
    }

    @Test
    void handleSave_WithoutName_DisplaysValidationMessage() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().getMinSize().set(5);
            context.viewModel().getMaxSize().set(10);
            context.viewModel().getRole().set(UnitRole.TROOPS);
            context.viewModel().getTypes().add(UnitType.INFANTRY);
            context.viewModel().getModels().add(
                    createModel("Space Marine")
            );

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "Unit name cannot be empty.",
                    context.viewModel().getValidationMessage().get()
            );

            verify(context.repository(), never())
                    .save(any(UnitDescription.class));

            return null;
        });
    }

    @Test
    void handleSave_InvalidMinimumSize_DisplaysValidationMessage() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().getName().set("Tactical Squad");
            context.viewModel().getMinSize().set(0);
            context.viewModel().getMaxSize().set(10);
            context.viewModel().getRole().set(UnitRole.TROOPS);
            context.viewModel().getTypes().add(UnitType.INFANTRY);
            context.viewModel().getModels().add(
                    createModel("Space Marine")
            );

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "Minimum unit size must be at least 1.",
                    context.viewModel().getValidationMessage().get()
            );

            verify(context.repository(), never())
                    .save(any(UnitDescription.class));

            return null;
        });
    }

    @Test
    void handleSave_MaximumSizeLessThanMinimum_DisplaysValidationMessage() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().getName().set("Tactical Squad");
            context.viewModel().getMinSize().set(10);
            context.viewModel().getMaxSize().set(5);
            context.viewModel().getRole().set(UnitRole.TROOPS);
            context.viewModel().getTypes().add(UnitType.INFANTRY);
            context.viewModel().getModels().add(
                    createModel("Space Marine")
            );

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "Maximum unit size cannot be less than minimum unit size.",
                    context.viewModel().getValidationMessage().get()
            );

            verify(context.repository(), never())
                    .save(any(UnitDescription.class));

            return null;
        });
    }

    @Test
    void handleSave_WithoutRole_DisplaysValidationMessage() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().getName().set("Tactical Squad");
            context.viewModel().getMinSize().set(5);
            context.viewModel().getMaxSize().set(10);
            context.viewModel().getTypes().add(UnitType.INFANTRY);
            context.viewModel().getModels().add(
                    createModel("Space Marine")
            );

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "A Unit Role must be selected.",
                    context.viewModel().getValidationMessage().get()
            );

            verify(context.repository(), never())
                    .save(any(UnitDescription.class));

            return null;
        });
    }

    @Test
    void handleSave_WithoutUnitType_DisplaysValidationMessage() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().getName().set("Tactical Squad");
            context.viewModel().getMinSize().set(5);
            context.viewModel().getMaxSize().set(10);
            context.viewModel().getRole().set(UnitRole.TROOPS);
            context.viewModel().getModels().add(
                    createModel("Space Marine")
            );

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "At least one Unit Type must be selected.",
                    context.viewModel().getValidationMessage().get()
            );

            verify(context.repository(), never())
                    .save(any(UnitDescription.class));

            return null;
        });
    }

    @Test
    void handleSave_WithoutModels_DisplaysValidationMessage() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().getName().set("Tactical Squad");
            context.viewModel().getMinSize().set(5);
            context.viewModel().getMaxSize().set(10);
            context.viewModel().getRole().set(UnitRole.TROOPS);
            context.viewModel().getTypes().add(UnitType.INFANTRY);

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "At least one Model must be added to the Unit.",
                    context.viewModel().getValidationMessage().get()
            );

            verify(context.repository(), never())
                    .save(any(UnitDescription.class));

            return null;
        });
    }

    @Test
    void handleSave_WhenRepositoryThrows_DisplaysError() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            prepareValidUnit(context);

            when(context.repository().save(any(UnitDescription.class)))
                    .thenThrow(new RuntimeException("Database error"));

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "Unable to save Unit: Database error",
                    context.viewModel().getValidationMessage().get()
            );

            return null;
        });
    }

    // ------------------------------------------------------------
    // Delete Unit
    // ------------------------------------------------------------

    @Test
    void handleDelete_DeletesSelectedUnit() {

        UnitDescription unit = createUnit();
        TestContext context = createContextWithUnit(unit);

        runOnFXThread(() -> {

            ListView<UnitDescription> unitsList = getControl(
                    context.controller(),
                    "existingUnitsListView",
                    ListView.class
            );

            unitsList.getSelectionModel().select(unit);

            invokeHandler(context.controller(), "handleDelete");

            verify(context.repository()).delete(unit);

            assertTrue(context.viewModel().getUnits().isEmpty());
            assertNull(context.viewModel().getSelectedUnit().get());

            assertEquals("", context.viewModel().getName().get());
            assertEquals("", context.viewModel().getValidationMessage().get());

            return null;
        });
    }

    @Test
    void handleDelete_WithoutSelectedUnit_DoesNothing() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            invokeHandler(context.controller(), "handleDelete");

            verify(context.repository(), never())
                    .delete(any(UnitDescription.class));

            assertTrue(context.viewModel().getUnits().isEmpty());
            assertNull(context.viewModel().getSelectedUnit().get());

            return null;
        });
    }

    @Test
    void handleDelete_WhenRepositoryThrows_DisplaysError() {

        UnitDescription unit = createUnit();
        TestContext context = createContextWithUnit(unit);

        doThrow(new RuntimeException("Database error"))
                .when(context.repository()).delete(unit);

        runOnFXThread(() -> {

            ListView<UnitDescription> unitsList = getControl(
                    context.controller(),
                    "existingUnitsListView",
                    ListView.class
            );

            unitsList.getSelectionModel().select(unit);

            invokeHandler(context.controller(), "handleDelete");

            assertEquals(
                    "Unable to delete Unit: Database error",
                    context.viewModel().getValidationMessage().get()
            );

            assertSame(
                    unit,
                    context.viewModel().getSelectedUnit().get()
            );

            return null;
        });
    }
}
