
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

import codexbuilder.model.AbstractStatLine;
import codexbuilder.model.ModelDescription;
import codexbuilder.model.StatLineInfantry;
import codexbuilder.model.UnitType;
import codexbuilder.model.WargearDescription;
import codexbuilder.model.options.OptionGroup;
import codexbuilder.repository.ModelRepository;
import codexbuilder.viewmodel.ModelViewModel;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;

class ModelControllerTest {

    private static final String FXML_PATH =
            "/codexbuilder/view/ModelView.fxml";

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
    // Test setup and helpers
    // ------------------------------------------------------------

    private TestContext createContext() {

        return runOnFXThread(() -> {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(FXML_PATH)
            );

            Parent root = loader.load();

            ModelController controller = loader.getController();

            ModelRepository repository = mock(ModelRepository.class);

            when(repository.findAll()).thenReturn(List.of());

            ModelViewModel viewModel = new ModelViewModel(
                    repository,
                    FXCollections.observableArrayList(),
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

    private <T> T getControl(
            ModelController controller,
            String fieldName,
            Class<T> fieldType) {

        try {
            Field field =
                    ModelController.class.getDeclaredField(fieldName);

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
            ModelController controller,
            String methodName) {

        try {
            Method method =
                    ModelController.class.getDeclaredMethod(methodName);

            method.setAccessible(true);
            method.invoke(controller);

        } catch (ReflectiveOperationException ex) {
            throw new RuntimeException(
                    "Unable to invoke controller method: " + methodName,
                    ex
            );
        }
    }

    private StatLineInfantry createStatLine() {
        return new StatLineInfantry(
                "Space Marine",
                4, 4, 4, 4, 1, 4, 1, 8, 3
        );
    }

    private ModelDescription createModel() {

        ModelDescription model = new ModelDescription(
                "Space Marine",
                15,
                createStatLine(),
                Set.of(UnitType.INFANTRY),
                Set.of(),
                Set.of()
        );

        model.setId(1L);

        return model;
    }

    private TestContext createContextWithModel(
            ModelDescription model) {

        return runOnFXThread(() -> {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(FXML_PATH)
            );

            Parent root = loader.load();

            ModelController controller = loader.getController();

            ModelRepository repository = mock(ModelRepository.class);

            when(repository.findAll()).thenReturn(List.of(model));
            when(repository.findUsageDescriptions(model.getId()))
                    .thenReturn(List.of());

            ModelViewModel viewModel = new ModelViewModel(
                    repository,
                    FXCollections.observableArrayList(createStatLine()),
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

    private record TestContext(
            Parent root,
            ModelController controller,
            ModelViewModel viewModel,
            ModelRepository repository
    ) {}

    // ------------------------------------------------------------
    // Initial setup and reference data
    // ------------------------------------------------------------

    @Test
    void setViewModel_LoadsExistingModels() {

        ModelDescription model = createModel();

        TestContext context = runOnFXThread(() -> {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(FXML_PATH)
            );

            Parent root = loader.load();

            ModelController controller = loader.getController();

            ModelRepository repository = mock(ModelRepository.class);

            when(repository.findAll()).thenReturn(List.of(model));

            ModelViewModel viewModel = new ModelViewModel(
                    repository,
                    FXCollections.observableArrayList(),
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

            ListView<ModelDescription> listView = getControl(
                    context.controller(),
                    "existingModelsListView",
                    ListView.class
            );

            assertEquals(1, listView.getItems().size());
            assertSame(model, listView.getItems().get(0));

            return null;
        });
    }

    @Test
    void setViewModel_PopulatesReferenceDataLists() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ListView<UnitType> unitTypes = getControl(
                    context.controller(),
                    "unitTypesListView",
                    ListView.class
            );

            assertEquals(
                    List.of(UnitType.values()),
                    unitTypes.getItems()
            );

            assertTrue(context.viewModel().getStatLines().isEmpty());
            assertTrue(context.viewModel().getWargearItems().isEmpty());
            assertTrue(context.viewModel().getGroups().isEmpty());

            return null;
        });
    }

    @Test
    void setViewModel_EnablesMultipleSelectionForCollections() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ListView<UnitType> unitTypes = getControl(
                    context.controller(),
                    "unitTypesListView",
                    ListView.class
            );

            ListView<WargearDescription> gear = getControl(
                    context.controller(),
                    "defaultGearListView",
                    ListView.class
            );

            ListView<OptionGroup> groups = getControl(
                    context.controller(),
                    "optionGroupsListView",
                    ListView.class
            );

            assertEquals(
                    javafx.scene.control.SelectionMode.MULTIPLE,
                    unitTypes.getSelectionModel().getSelectionMode()
            );

            assertEquals(
                    javafx.scene.control.SelectionMode.MULTIPLE,
                    gear.getSelectionModel().getSelectionMode()
            );

            assertEquals(
                    javafx.scene.control.SelectionMode.MULTIPLE,
                    groups.getSelectionModel().getSelectionMode()
            );

            return null;
        });
    }

    @Test
    void setViewModel_BindsNameAndValidationMessage() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField nameField = getControl(
                    context.controller(),
                    "modelNameField",
                    TextField.class
            );

            javafx.scene.control.Label errorLabel = getControl(
                    context.controller(),
                    "errorLabel",
                    javafx.scene.control.Label.class
            );

            context.viewModel().getName().set("Test Model");

            assertEquals("Test Model", nameField.getText());

            nameField.setText("Updated Model");

            assertEquals(
                    "Updated Model",
                    context.viewModel().getName().get()
            );

            context.viewModel().getValidationMessage()
                    .set("Validation error");

            assertEquals("Validation error", errorLabel.getText());

            return null;
        });
    }

    @Test
    void setViewModel_DisablesDeleteWhenNoModelSelected() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            Button deleteButton = getControl(
                    context.controller(),
                    "deleteModelButton",
                    Button.class
            );

            assertTrue(deleteButton.isDisabled());

            return null;
        });
    }

    // ------------------------------------------------------------
    // Selecting Models
    // ------------------------------------------------------------

    @Test
    void selectingModel_UpdatesViewModelAndFields() {

        ModelDescription model = createModel();
        TestContext context = createContextWithModel(model);

        runOnFXThread(() -> {

            ListView<ModelDescription> listView = getControl(
                    context.controller(),
                    "existingModelsListView",
                    ListView.class
            );

            TextField nameField = getControl(
                    context.controller(),
                    "modelNameField",
                    TextField.class
            );

            TextField pointsField = getControl(
                    context.controller(),
                    "basePointsField",
                    TextField.class
            );

            listView.getSelectionModel().select(model);

            assertSame(
                    model,
                    context.viewModel().getSelectedModel().get()
            );

            assertEquals("Space Marine", nameField.getText());
            assertEquals("15", pointsField.getText());

            assertEquals(
                    Set.of(UnitType.INFANTRY),
                    context.viewModel().getTypes()
            );

            return null;
        });
    }

    @Test
    void selectingNullModel_ClearsViewModelFields() {

        ModelDescription model = createModel();
        TestContext context = createContextWithModel(model);

        runOnFXThread(() -> {

            ListView<ModelDescription> listView = getControl(
                    context.controller(),
                    "existingModelsListView",
                    ListView.class
            );

            listView.getSelectionModel().select(model);
            listView.getSelectionModel().clearSelection();

            assertNull(context.viewModel().getSelectedModel().get());
            assertEquals("", context.viewModel().getName().get());
            assertEquals(0, context.viewModel().getBasePoints().get());
            assertNull(context.viewModel().getStats().get());

            assertTrue(context.viewModel().getTypes().isEmpty());
            assertTrue(context.viewModel().getDefaultGear().isEmpty());
            assertTrue(context.viewModel().getOptions().isEmpty());

            return null;
        });
    }

    @Test
    void selectingModel_SynchronizesStatLineSelection() {

        ModelDescription model = createModel();
        TestContext context = createContextWithModel(model);

        runOnFXThread(() -> {

            ListView<ModelDescription> models = getControl(
                    context.controller(),
                    "existingModelsListView",
                    ListView.class
            );

            ListView<AbstractStatLine> statLines = getControl(
                    context.controller(),
                    "statLineListView",
                    ListView.class
            );

            models.getSelectionModel().select(model);

            AbstractStatLine selectedStatLine =
                    statLines.getSelectionModel().getSelectedItem();

            assertNotNull(selectedStatLine);

            assertEquals(
                    model.getStats().getName(),
                    selectedStatLine.getName()
            );

            assertEquals(
                    model.getStats().toString(),
                    selectedStatLine.toString()
            );

            return null;
        });
    }

    // ------------------------------------------------------------
    // Multiple-selection synchronization
    // ------------------------------------------------------------

    @Test
    void selectingUnitTypes_UpdatesViewModel() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ListView<UnitType> listView = getControl(
                    context.controller(),
                    "unitTypesListView",
                    ListView.class
            );

            listView.getSelectionModel().select(UnitType.INFANTRY);
            listView.getSelectionModel().select(UnitType.CHARACTER);

            assertEquals(
                    Set.of(UnitType.INFANTRY, UnitType.CHARACTER),
                    context.viewModel().getTypes()
            );

            return null;
        });
    }

    @Test
    void selectingDefaultGear_UpdatesViewModel() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            WargearDescription gear1 = mock(WargearDescription.class);
            WargearDescription gear2 = mock(WargearDescription.class);

            context.viewModel().getWargearItems().addAll(
                    gear1,
                    gear2
            );

            ListView<WargearDescription> listView = getControl(
                    context.controller(),
                    "defaultGearListView",
                    ListView.class
            );

            listView.getSelectionModel().select(gear1);
            listView.getSelectionModel().select(gear2);

            assertEquals(
                    Set.of(gear1, gear2),
                    context.viewModel().getDefaultGear()
            );

            return null;
        });
    }

    @Test
    void selectingOptionGroups_UpdatesViewModel() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            OptionGroup group1 = new OptionGroup("Weapons", 0, 1);
            OptionGroup group2 = new OptionGroup("Equipment", 0, 2);

            context.viewModel().getGroups().addAll(
                    group1,
                    group2
            );

            ListView<OptionGroup> listView = getControl(
                    context.controller(),
                    "optionGroupsListView",
                    ListView.class
            );

            listView.getSelectionModel().select(group1);
            listView.getSelectionModel().select(group2);

            assertEquals(
                    Set.of(group1, group2),
                    context.viewModel().getOptions()
            );

            return null;
        });
    }

    // ------------------------------------------------------------
    // Base Points field
    // ------------------------------------------------------------

    @Test
    void basePointsField_AcceptsWholeNumbers() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField pointsField = getControl(
                    context.controller(),
                    "basePointsField",
                    TextField.class
            );

            pointsField.setText("25");

            assertEquals("25", pointsField.getText());
            assertEquals(25, context.viewModel().getBasePoints().get());

            pointsField.setText("0");

            assertEquals("0", pointsField.getText());
            assertEquals(0, context.viewModel().getBasePoints().get());

            return null;
        });
    }

    @Test
    void basePointsField_RejectsNegativeAndNonNumericInput() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField pointsField = getControl(
                    context.controller(),
                    "basePointsField",
                    TextField.class
            );

            pointsField.setText("25");

            pointsField.setText("-5");

            assertEquals("25", pointsField.getText());
            assertEquals(25, context.viewModel().getBasePoints().get());

            pointsField.setText("abc");

            assertEquals("25", pointsField.getText());
            assertEquals(25, context.viewModel().getBasePoints().get());

            return null;
        });
    }

    @Test
    void changingBasePointsProperty_UpdatesTextField() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField pointsField = getControl(
                    context.controller(),
                    "basePointsField",
                    TextField.class
            );

            context.viewModel().getBasePoints().set(40);

            assertEquals("40", pointsField.getText());

            return null;
        });
    }

    // ------------------------------------------------------------
    // New Model
    // ------------------------------------------------------------

    @Test
    void handleNew_ClearsSelectionAndFormFields() {

        ModelDescription model = createModel();
        TestContext context = createContextWithModel(model);

        runOnFXThread(() -> {

            ListView<ModelDescription> models = getControl(
                    context.controller(),
                    "existingModelsListView",
                    ListView.class
            );

            models.getSelectionModel().select(model);

            invokeHandler(context.controller(), "handleNew");

            assertNull(context.viewModel().getSelectedModel().get());

            assertNull(
                    models.getSelectionModel().getSelectedItem()
            );

            assertEquals("", context.viewModel().getName().get());
            assertEquals(0, context.viewModel().getBasePoints().get());
            assertNull(context.viewModel().getStats().get());

            assertTrue(context.viewModel().getTypes().isEmpty());

            return null;
        });
    }

    // ------------------------------------------------------------
    // Save Model
    // ------------------------------------------------------------

    @Test
    void handleSave_SavesNewModel() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            StatLineInfantry statLine = createStatLine();

            context.viewModel().getStatLines().add(statLine);

            context.viewModel().getName().set("New Model");
            context.viewModel().getBasePoints().set(20);
            context.viewModel().getTypes().add(UnitType.INFANTRY);

            ListView<AbstractStatLine> statLineList = getControl(
                    context.controller(),
                    "statLineListView",
                    ListView.class
            );

            statLineList.getSelectionModel().select(statLine);

            when(context.repository().save(any(ModelDescription.class)))
                    .thenAnswer(invocation -> {
                        ModelDescription saved =
                                invocation.getArgument(0);
                        saved.setId(10L);
                        return saved;
                    });

            invokeHandler(context.controller(), "handleSave");

            verify(context.repository()).save(any(ModelDescription.class));

            assertEquals(1, context.viewModel().getModels().size());

            ModelDescription saved =
                    context.viewModel().getModels().get(0);

            assertEquals("New Model", saved.getName());
            assertEquals(20, saved.getBasePoints());
            assertEquals(Set.of(UnitType.INFANTRY), saved.getTypes());
            assertSame(saved, context.viewModel().getSelectedModel().get());

            return null;
        });
    }

    @Test
    void handleSave_UpdatesExistingModel() {

        ModelDescription model = createModel();
        TestContext context = createContextWithModel(model);

        runOnFXThread(() -> {

            ListView<ModelDescription> models = getControl(
                    context.controller(),
                    "existingModelsListView",
                    ListView.class
            );

            models.getSelectionModel().select(model);

            context.viewModel().getName().set("Updated Model");
            context.viewModel().getBasePoints().set(30);

            when(context.repository().save(model)).thenReturn(model);

            invokeHandler(context.controller(), "handleSave");

            verify(context.repository()).save(model);

            assertEquals(1, context.viewModel().getModels().size());
            assertEquals("Updated Model", model.getName());
            assertEquals(30, model.getBasePoints());

            return null;
        });
    }

    @Test
    void handleSave_WithoutName_DisplaysValidationError() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().getStats().set(createStatLine());
            context.viewModel().getTypes().add(UnitType.INFANTRY);

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "Model name cannot be empty.",
                    context.viewModel().getValidationMessage().get()
            );

            verify(context.repository(), never())
                    .save(any(ModelDescription.class));

            return null;
        });
    }

    @Test
    void handleSave_WithoutStatLine_DisplaysValidationError() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().getName().set("Test Model");
            context.viewModel().getTypes().add(UnitType.INFANTRY);

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "A StatLine must be selected.",
                    context.viewModel().getValidationMessage().get()
            );

            verify(context.repository(), never())
                    .save(any(ModelDescription.class));

            return null;
        });
    }

    @Test
    void handleSave_WithoutUnitType_DisplaysValidationError() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            StatLineInfantry statLine = createStatLine();

            context.viewModel().getStatLines().add(statLine);

            ListView<AbstractStatLine> statLineList = getControl(
                    context.controller(),
                    "statLineListView",
                    ListView.class
            );

            statLineList.getSelectionModel().select(statLine);

            context.viewModel().getName().set("Test Model");

            // Intentionally leave Unit Types empty.
            assertTrue(context.viewModel().getTypes().isEmpty());

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "At least one Unit Type must be selected.",
                    context.viewModel().getValidationMessage().get()
            );

            verify(context.repository(), never())
                    .save(any(ModelDescription.class));

            return null;
        });
    }

    @Test
    void handleSave_WhenRepositoryThrows_DisplaysError() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            StatLineInfantry statLine = createStatLine();

            context.viewModel().getName().set("Test Model");
            context.viewModel().getStats().set(statLine);
            context.viewModel().getTypes().add(UnitType.INFANTRY);

            ListView<AbstractStatLine> statLineList = getControl(
                    context.controller(),
                    "statLineListView",
                    ListView.class
            );

            statLineList.getSelectionModel().select(statLine);

            when(context.repository().save(any(ModelDescription.class)))
                    .thenThrow(new RuntimeException("Database error"));

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "Unable to save Model: Database error",
                    context.viewModel().getValidationMessage().get()
            );

            return null;
        });
    }

    // ------------------------------------------------------------
    // Delete Model
    // ------------------------------------------------------------

    @Test
    void handleDelete_DeletesUnusedModel() {

        ModelDescription model = createModel();
        TestContext context = createContextWithModel(model);

        runOnFXThread(() -> {

            ListView<ModelDescription> models = getControl(
                    context.controller(),
                    "existingModelsListView",
                    ListView.class
            );

            models.getSelectionModel().select(model);

            invokeHandler(context.controller(), "handleDelete");

            verify(context.repository()).findUsageDescriptions(model.getId());
            verify(context.repository()).delete(model);

            assertTrue(context.viewModel().getModels().isEmpty());
            assertNull(context.viewModel().getSelectedModel().get());
            assertEquals("", context.viewModel().getName().get());

            return null;
        });
    }

    @Test
    void handleDelete_WhenModelIsInUse_DisplaysError() {

        ModelDescription model = createModel();
        TestContext context = createContextWithModel(model);

        when(context.repository().findUsageDescriptions(model.getId()))
                .thenReturn(List.of("Space Marine Tactical Squad"));

        runOnFXThread(() -> {

            ListView<ModelDescription> models = getControl(
                    context.controller(),
                    "existingModelsListView",
                    ListView.class
            );

            models.getSelectionModel().select(model);

            invokeHandler(context.controller(), "handleDelete");

            assertEquals(
                    "Cannot delete. This Model is used in: "
                    + "Space Marine Tactical Squad.",
                    context.viewModel().getValidationMessage().get()
            );

            verify(context.repository(), never()).delete(model);

            assertSame(
                    model,
                    context.viewModel().getSelectedModel().get()
            );

            return null;
        });
    }

    @Test
    void handleDelete_WhenRepositoryThrows_DisplaysError() {

        ModelDescription model = createModel();
        TestContext context = createContextWithModel(model);

        doThrow(new RuntimeException("Database error"))
                .when(context.repository()).delete(model);

        runOnFXThread(() -> {

            ListView<ModelDescription> models = getControl(
                    context.controller(),
                    "existingModelsListView",
                    ListView.class
            );

            models.getSelectionModel().select(model);

            invokeHandler(context.controller(), "handleDelete");

            assertEquals(
                    "Unable to delete Model: Database error",
                    context.viewModel().getValidationMessage().get()
            );

            assertSame(
                    model,
                    context.viewModel().getSelectedModel().get()
            );

            return null;
        });
    }

    @Test
    void handleDelete_WithoutSelectedModel_DoesNothing() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            invokeHandler(context.controller(), "handleDelete");

            verify(context.repository(), never())
                    .delete(any(ModelDescription.class));

            assertNull(context.viewModel().getSelectedModel().get());
            assertTrue(context.viewModel().getModels().isEmpty());

            return null;
        });
    }
}
