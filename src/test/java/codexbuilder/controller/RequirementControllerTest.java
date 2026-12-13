
package codexbuilder.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import codexbuilder.model.UnitType;
import codexbuilder.model.requirements.AbstractRequirement;
import codexbuilder.model.requirements.ReqFactory;
import codexbuilder.repository.RequirementRepository;
import codexbuilder.viewmodel.RequirementViewModel;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

class RequirementControllerTest {

    private static final String FXML_PATH =
            "/codexbuilder/view/RequirementView.fxml";

    // ---------------------------------------------------------
    // JavaFX initialization
    // ---------------------------------------------------------

    @BeforeAll
    static void initializeJavaFX() throws InterruptedException {

        CountDownLatch latch = new CountDownLatch(1);

        try {
            Platform.startup(() -> {
                Platform.setImplicitExit(false);
                latch.countDown();
            });
        } catch (IllegalStateException ex) {
            // JavaFX has already been initialized.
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

    // ---------------------------------------------------------
    // Test setup
    // ---------------------------------------------------------

    private TestContext createContext() {

        return runOnFXThread(() -> {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(FXML_PATH)
            );

            Parent root = loader.load();

            RequirementController controller = loader.getController();

            RequirementRepository repository =
                    mock(RequirementRepository.class);

            when(repository.findAll()).thenReturn(List.of());

            RequirementViewModel viewModel =
                    new RequirementViewModel(repository);

            controller.setReferenceData(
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
            RequirementController controller,
            String fieldName,
            Class<T> fieldType) {

        try {
            Field field =
                    RequirementController.class.getDeclaredField(fieldName);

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
            RequirementController controller,
            String methodName) {

        try {
            Method method =
                    RequirementController.class.getDeclaredMethod(methodName);

            method.setAccessible(true);
            method.invoke(controller);

        } catch (ReflectiveOperationException ex) {
            throw new RuntimeException(
                    "Unable to invoke controller method: " + methodName,
                    ex
            );
        }
    }

    /**
     * Simulates selecting a requirement type in the ComboBox.
     *
     * setValue() alone does not fire the FXML onAction handler.
     * Firing the ActionEvent ensures the controller's actual
     * requirement-type handling logic is executed.
     */
    private void selectRequirementType(
            RequirementController controller,
            String type) {

        ComboBox<String> requirementTypeComboBox = getControl(
                controller,
                "requirementTypeComboBox",
                ComboBox.class
        );

        requirementTypeComboBox.setValue(type);
        requirementTypeComboBox.fireEvent(new ActionEvent());
    }

    private void assertRowVisible(
            RequirementController controller,
            String fieldName) {

        HBox row = getControl(controller, fieldName, HBox.class);

        assertTrue(
                row.isVisible(),
                fieldName + " should be visible."
        );

        assertTrue(
                row.isManaged(),
                fieldName + " should be managed."
        );
    }

    private void assertRowHidden(
            RequirementController controller,
            String fieldName) {

        HBox row = getControl(controller, fieldName, HBox.class);

        assertFalse(
                row.isVisible(),
                fieldName + " should be hidden."
        );

        assertFalse(
                row.isManaged(),
                fieldName + " should not be managed."
        );
    }

    private record TestContext(
            Parent root,
            RequirementController controller,
            RequirementViewModel viewModel,
            RequirementRepository repository
    ) {}

    // ---------------------------------------------------------
    // ViewModel connection
    // ---------------------------------------------------------

    @Test
    void setViewModel_RejectsNullViewModel() {

        runOnFXThread(() -> {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(FXML_PATH)
            );

            loader.load();

            RequirementController controller = loader.getController();

            assertThrows(
                    IllegalArgumentException.class,
                    () -> controller.setViewModel(null)
            );

            return null;
        });
    }

    @Test
    void setViewModel_RejectsSecondViewModel() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            RequirementViewModel secondViewModel =
                    new RequirementViewModel(context.repository());

            assertThrows(
                    IllegalStateException.class,
                    () -> context.controller().setViewModel(secondViewModel)
            );

            return null;
        });
    }

    @Test
    void setViewModel_BindsRequirementNameField() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField requirementNameField = getControl(
                    context.controller(),
                    "requirementNameField",
                    TextField.class
            );

            requirementNameField.setText("Test Requirement");

            assertEquals(
                    "Test Requirement",
                    context.viewModel().nameProperty().get()
            );

            context.viewModel().nameProperty().set("Updated Requirement");

            assertEquals(
                    "Updated Requirement",
                    requirementNameField.getText()
            );

            return null;
        });
    }

    @Test
    void setViewModel_BindsRequirementTypeComboBox() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ComboBox<String> requirementTypeComboBox = getControl(
                    context.controller(),
                    "requirementTypeComboBox",
                    ComboBox.class
            );

            requirementTypeComboBox.setValue("model_count");

            assertEquals(
                    "model_count",
                    context.viewModel().typeProperty().get()
            );

            return null;
        });
    }

    @Test
    void setViewModel_DisplaysValidationMessage() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().validationMessageProperty()
                    .set("Test validation message.");

            assertEquals(
                    "Test validation message.",
                    getControl(
                            context.controller(),
                            "errorLabel",
                            javafx.scene.control.Label.class
                    ).getText()
            );

            return null;
        });
    }

    // ---------------------------------------------------------
    // Requirement type ComboBox
    // ---------------------------------------------------------

    @Test
    void initialize_LoadsRequirementTypes() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ComboBox<String> requirementTypeComboBox = getControl(
                    context.controller(),
                    "requirementTypeComboBox",
                    ComboBox.class
            );

            assertNotNull(requirementTypeComboBox.getItems());
            assertTrue(requirementTypeComboBox.getItems().contains(
                    "armoury_points_limit"));
            assertTrue(requirementTypeComboBox.getItems().contains(
                    "cannot_have_gear"));
            assertTrue(requirementTypeComboBox.getItems().contains(
                    "model_count"));
            assertTrue(requirementTypeComboBox.getItems().contains(
                    "must_have_type"));

            return null;
        });
    }

    @Test
    void requirementTypeComboBox_FormatsTypeLabels() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ComboBox<String> requirementTypeComboBox = getControl(
                    context.controller(),
                    "requirementTypeComboBox",
                    ComboBox.class
            );

            assertEquals(
                    "Armoury Points Limit",
                    requirementTypeComboBox.getConverter()
                            .toString("armoury_points_limit")
            );

            assertEquals(
                    "Must Have Gear",
                    requirementTypeComboBox.getConverter()
                            .toString("must_have_gear")
            );

            return null;
        });
    }

    @Test
    void requirementTypeComboBox_ConvertsLabelsBackToTypes() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ComboBox<String> requirementTypeComboBox = getControl(
                    context.controller(),
                    "requirementTypeComboBox",
                    ComboBox.class
            );

            assertEquals(
                    "armoury_points_limit",
                    requirementTypeComboBox.getConverter()
                            .fromString("Armoury Points Limit")
            );

            assertEquals(
                    "must_have_gear",
                    requirementTypeComboBox.getConverter()
                            .fromString("Must Have Gear")
            );

            return null;
        });
    }

    // ---------------------------------------------------------
    // Initial row visibility
    // ---------------------------------------------------------

    @Test
    void initialize_HidesAllParameterRows() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            assertRowHidden(context.controller(), "limitRow");
            assertRowHidden(context.controller(), "blockingGearRow");
            assertRowHidden(context.controller(), "rateRow");
            assertRowHidden(context.controller(), "modelRow");
            assertRowHidden(context.controller(), "maxSelectionRow");
            assertRowHidden(context.controller(), "modelCountRow");
            assertRowHidden(context.controller(), "requiredGearRow");
            assertRowHidden(context.controller(), "requiredTypeRow");

            return null;
        });
    }

    // ---------------------------------------------------------
    // Requirement type selection and row visibility
    // ---------------------------------------------------------

    @Test
    void selectingArmouryPointsLimit_ShowsLimitRow() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "armoury_points_limit"
            );

            assertRowVisible(context.controller(), "limitRow");

            assertEquals(
                    "armoury_points_limit",
                    context.viewModel().typeProperty().get()
            );

            assertRowHidden(context.controller(), "blockingGearRow");
            assertRowHidden(context.controller(), "rateRow");

            return null;
        });
    }

    @Test
    void selectingCannotHaveGear_ShowsBlockingGearRow() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "cannot_have_gear"
            );

            assertRowVisible(context.controller(), "blockingGearRow");

            return null;
        });
    }

    @Test
    void selectingMaxPerModelCount_ShowsRateAndModelRows() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "max_per_model_count"
            );

            assertRowVisible(context.controller(), "rateRow");
            assertRowVisible(context.controller(), "modelRow");

            assertRowHidden(context.controller(), "limitRow");
            assertRowHidden(context.controller(), "maxSelectionRow");

            return null;
        });
    }

    @Test
    void selectingMaxSelection_ShowsMaxSelectionRow() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "max_selection"
            );

            assertRowVisible(context.controller(), "maxSelectionRow");

            return null;
        });
    }

    @Test
    void selectingModelCount_ShowsModelCountRow() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "model_count"
            );

            assertRowVisible(context.controller(), "modelCountRow");

            return null;
        });
    }

    @Test
    void selectingMustHaveGear_ShowsRequiredGearRow() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "must_have_gear"
            );

            assertRowVisible(context.controller(), "requiredGearRow");

            return null;
        });
    }

    @Test
    void selectingMustStartWithGear_ShowsRequiredGearRow() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "must_start_with_gear"
            );

            assertRowVisible(context.controller(), "requiredGearRow");

            return null;
        });
    }

    @Test
    void selectingMustHaveType_ShowsRequiredTypeRow() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "must_have_type"
            );

            assertRowVisible(context.controller(), "requiredTypeRow");

            return null;
        });
    }

    @Test
    void selectingArmouryWeaponLimit_HidesAllParameterRows() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "armoury_weapon_limit"
            );

            assertRowHidden(context.controller(), "limitRow");
            assertRowHidden(context.controller(), "blockingGearRow");
            assertRowHidden(context.controller(), "rateRow");
            assertRowHidden(context.controller(), "modelRow");
            assertRowHidden(context.controller(), "maxSelectionRow");
            assertRowHidden(context.controller(), "modelCountRow");
            assertRowHidden(context.controller(), "requiredGearRow");
            assertRowHidden(context.controller(), "requiredTypeRow");

            return null;
        });
    }

    @Test
    void selectingCharactersOnly_HidesAllParameterRows() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "characters_only"
            );

            assertRowHidden(context.controller(), "limitRow");
            assertRowHidden(context.controller(), "blockingGearRow");
            assertRowHidden(context.controller(), "rateRow");
            assertRowHidden(context.controller(), "modelRow");
            assertRowHidden(context.controller(), "maxSelectionRow");
            assertRowHidden(context.controller(), "modelCountRow");
            assertRowHidden(context.controller(), "requiredGearRow");
            assertRowHidden(context.controller(), "requiredTypeRow");

            return null;
        });
    }

    @Test
    void selectingDifferentRequirementType_HidesPreviousRows() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "model_count"
            );

            assertRowVisible(context.controller(), "modelCountRow");

            selectRequirementType(
                    context.controller(),
                    "max_selection"
            );

            assertRowVisible(context.controller(), "maxSelectionRow");
            assertRowHidden(context.controller(), "modelCountRow");

            return null;
        });
    }

    // ---------------------------------------------------------
    // New requirement
    // ---------------------------------------------------------

    @Test
    void handleNew_ClearsSelectedRequirementAndFields() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "model_count"
            );

            TextField requirementNameField = getControl(
                    context.controller(),
                    "requirementNameField",
                    TextField.class
            );

            requirementNameField.setText("Test Requirement");

            invokeHandler(context.controller(), "handleNew");

            assertNull(context.viewModel().getSelectedRequirement());
            assertEquals("", requirementNameField.getText());
            assertNull(context.viewModel().typeProperty().get());

            assertRowHidden(context.controller(), "modelCountRow");

            return null;
        });
    }

    // ---------------------------------------------------------
    // Numeric fields
    // ---------------------------------------------------------

    @Test
    void limitField_UpdatesViewModel() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "armoury_points_limit"
            );

            TextField limitField = getControl(
                    context.controller(),
                    "limitField",
                    TextField.class
            );

            limitField.setText("150");

            assertEquals(
                    150,
                    context.viewModel().limitProperty().get()
            );

            return null;
        });
    }

    @Test
    void rateField_UpdatesViewModel() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "max_per_model_count"
            );

            TextField rateField = getControl(
                    context.controller(),
                    "rateField",
                    TextField.class
            );

            rateField.setText("3");

            assertEquals(
                    3,
                    context.viewModel().rateProperty().get()
            );

            return null;
        });
    }

    @Test
    void maxSelectionField_UpdatesViewModel() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "max_selection"
            );

            TextField maxSelectionField = getControl(
                    context.controller(),
                    "maxSelectionField",
                    TextField.class
            );

            maxSelectionField.setText("2");

            assertEquals(
                    2,
                    context.viewModel().maxSelectionProperty().get()
            );

            return null;
        });
    }

    @Test
    void minimumField_UpdatesViewModel() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "model_count"
            );

            TextField minimumField = getControl(
                    context.controller(),
                    "minimumField",
                    TextField.class
            );

            minimumField.setText("1");

            assertEquals(
                    1,
                    context.viewModel().minimumProperty().get()
            );

            return null;
        });
    }

    @Test
    void maximumField_UpdatesViewModel() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "model_count"
            );

            TextField maximumField = getControl(
                    context.controller(),
                    "maximumField",
                    TextField.class
            );

            maximumField.setText("5");

            assertEquals(
                    5,
                    context.viewModel().maximumProperty().get()
            );

            return null;
        });
    }

    @Test
    void numericFields_RejectNonNumericInput() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "armoury_points_limit"
            );

            TextField limitField = getControl(
                    context.controller(),
                    "limitField",
                    TextField.class
            );

            limitField.setText("123");

            // The TextFormatter should reject alphabetic characters.
            limitField.setText("12a");

            assertEquals("123", limitField.getText());
            assertEquals(123, context.viewModel().limitProperty().get());

            return null;
        });
    }

    @Test
    void numericFields_RejectValuesOutsideIntegerRange() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "armoury_points_limit"
            );

            TextField limitField = getControl(
                    context.controller(),
                    "limitField",
                    TextField.class
            );

            limitField.setText("999999999999999999999");

            assertEquals(
                    "Enter a valid whole number.",
                    context.viewModel().validationMessageProperty().get()
            );

            return null;
        });
    }

    @Test
    void numericFields_AllowBlankInputAsZero() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "armoury_points_limit"
            );

            TextField limitField = getControl(
                    context.controller(),
                    "limitField",
                    TextField.class
            );

            limitField.setText("25");
            limitField.clear();

            assertEquals("", limitField.getText());
            assertEquals(0, context.viewModel().limitProperty().get());

            return null;
        });
    }

    // ---------------------------------------------------------
    // Save
    // ---------------------------------------------------------

    @Test
    void handleSave_RejectsRequirementWithoutName() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "characters_only"
            );

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "A Requirement name is required.",
                    context.viewModel().validationMessageProperty().get()
            );

            verify(context.repository(), never()).save(any());

            return null;
        });
    }

    @Test
    void handleSave_RejectsWhenNoRequirementIsSelected() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "Select or create a Requirement first.",
                    context.viewModel().validationMessageProperty().get()
            );

            verify(context.repository(), never()).save(any());

            return null;
        });
    }

    @Test
    void handleSave_SavesValidRequirement() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            selectRequirementType(
                    context.controller(),
                    "characters_only"
            );

            TextField requirementNameField = getControl(
                    context.controller(),
                    "requirementNameField",
                    TextField.class
            );

            requirementNameField.setText("Characters Only");

            when(context.repository().save(any(AbstractRequirement.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            invokeHandler(context.controller(), "handleSave");

            verify(context.repository()).save(any(AbstractRequirement.class));

            assertNotNull(context.viewModel().getSelectedRequirement());

            assertEquals(
                    "Characters Only",
                    context.viewModel().getSelectedRequirement().getName()
            );

            assertEquals(
                    1,
                    context.viewModel().getRequirements().size()
            );

            return null;
        });
    }

    // ---------------------------------------------------------
    // Delete
    // ---------------------------------------------------------

    @Test
    void handleDelete_DoesNothingWhenNoRequirementIsSelected() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            invokeHandler(context.controller(), "handleDelete");

            verify(context.repository(), never()).delete(any());

            assertNull(context.viewModel().getSelectedRequirement());

            return null;
        });
    }

    @Test
    void handleDelete_DeletesUnusedRequirement() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            AbstractRequirement requirement =
                    ReqFactory.create("characters_only");

            requirement.setName("Characters Only");

            when(context.repository().findUsageDescriptions(null))
                    .thenReturn(List.of());

            when(context.repository().findAll())
                    .thenReturn(List.of(requirement));

            // Reload the ViewModel so the requirement is in its list.
            context.viewModel().loadRequirements();
            context.viewModel().selectRequirement(requirement);

            invokeHandler(context.controller(), "handleDelete");

            verify(context.repository()).delete(requirement);

            assertNull(context.viewModel().getSelectedRequirement());
            assertTrue(context.viewModel().getRequirements().isEmpty());

            return null;
        });
    }

    @Test
    void handleDelete_RejectsRequirementThatIsInUse() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            AbstractRequirement requirement =
                    ReqFactory.create("characters_only");

            requirement.setName("Characters Only");

            when(context.repository().findUsageDescriptions(null))
                    .thenReturn(List.of("Test Unit"));

            when(context.repository().findAll())
                    .thenReturn(List.of(requirement));

            context.viewModel().loadRequirements();
            context.viewModel().selectRequirement(requirement);

            invokeHandler(context.controller(), "handleDelete");

            verify(context.repository(), never()).delete(requirement);

            assertEquals(
                    "Cannot delete. This Requirement is used in: Test Unit.",
                    context.viewModel().validationMessageProperty().get()
            );

            return null;
        });
    }

    // ---------------------------------------------------------
    // Reference data
    // ---------------------------------------------------------

    @Test
    void setReferenceData_UpdatesWargearComboBoxes() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ObservableList<codexbuilder.model.WargearDescription> wargear =
                    FXCollections.observableArrayList();

            context.controller().setReferenceData(
                    wargear,
                    FXCollections.observableArrayList()
            );

            ComboBox<codexbuilder.model.WargearDescription> blockingGearComboBox =
                    getControl(
                            context.controller(),
                            "blockingGearComboBox",
                            ComboBox.class
                    );

            ComboBox<codexbuilder.model.WargearDescription> requiredGearComboBox =
                    getControl(
                            context.controller(),
                            "requiredGearComboBox",
                            ComboBox.class
                    );

            assertEquals(wargear, blockingGearComboBox.getItems());
            assertEquals(wargear, requiredGearComboBox.getItems());

            return null;
        });
    }

    @Test
    void setReferenceData_UpdatesModelComboBox() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ObservableList<codexbuilder.model.ModelDescription> models =
                    FXCollections.observableArrayList();

            context.controller().setReferenceData(
                    FXCollections.observableArrayList(),
                    models
            );

            ComboBox<codexbuilder.model.ModelDescription> modelComboBox =
                    getControl(
                            context.controller(),
                            "modelComboBox",
                            ComboBox.class
                    );

            assertEquals(models, modelComboBox.getItems());

            return null;
        });
    }

    @Test
    void setReferenceData_HandlesNullLists() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.controller().setReferenceData(null, null);

            ComboBox<?> blockingGearComboBox = getControl(
                    context.controller(),
                    "blockingGearComboBox",
                    ComboBox.class
            );

            ComboBox<?> requiredGearComboBox = getControl(
                    context.controller(),
                    "requiredGearComboBox",
                    ComboBox.class
            );

            ComboBox<?> modelComboBox = getControl(
                    context.controller(),
                    "modelComboBox",
                    ComboBox.class
            );

            assertNotNull(blockingGearComboBox.getItems());
            assertNotNull(requiredGearComboBox.getItems());
            assertNotNull(modelComboBox.getItems());

            assertTrue(blockingGearComboBox.getItems().isEmpty());
            assertTrue(requiredGearComboBox.getItems().isEmpty());
            assertTrue(modelComboBox.getItems().isEmpty());

            return null;
        });
    }
}
