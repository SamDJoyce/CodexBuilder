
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
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import codexbuilder.model.effects.AbstractEffect;
import codexbuilder.model.effects.AddWargearEffect;
import codexbuilder.model.options.OptionChoice;
import codexbuilder.model.requirements.AbstractRequirement;
import codexbuilder.model.requirements.CharactersOnlyReq;
import codexbuilder.repository.OptionRepository;
import codexbuilder.viewmodel.OptionViewModel;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextField;

class OptionControllerTest {

    private static final String FXML_PATH =
            "/codexbuilder/view/OptionView.fxml";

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

            OptionController controller = loader.getController();

            OptionRepository repository =
                    mock(OptionRepository.class);

            OptionViewModel viewModel =
                    new OptionViewModel(repository);

            ObservableList<AbstractRequirement> requirements =
                    FXCollections.observableArrayList(
                            new CharactersOnlyReq("Characters Only"),
                            new CharactersOnlyReq("Second Requirement")
                    );

            ObservableList<AbstractEffect> effects =
                    FXCollections.observableArrayList(
                            new AddWargearEffect("Add Equipment"),
                            new AddWargearEffect("Add Weapon")
                    );

            controller.setReferenceData(requirements, effects);
            controller.setViewModel(viewModel);

            return new TestContext(
                    root,
                    controller,
                    viewModel,
                    repository,
                    requirements,
                    effects
            );
        });
    }

    private <T> T getControl(
            OptionController controller,
            String fieldName,
            Class<T> fieldType) {

        try {
            Field field =
                    OptionController.class.getDeclaredField(fieldName);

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
            OptionController controller,
            String methodName) {

        try {
            Method method =
                    OptionController.class.getDeclaredMethod(methodName);

            method.setAccessible(true);
            method.invoke(controller);

        } catch (ReflectiveOperationException ex) {
            throw new RuntimeException(
                    "Unable to invoke controller method: " + methodName,
                    ex
            );
        }
    }

    private TestContext createContextWithOption(
            String name,
            int points) {

        TestContext context = createContext();

        runOnFXThread(() -> {

            OptionChoice option =
                    new OptionChoice(name, points);

            option.setId(1L);

            context.viewModel().getOptions().add(option);

            return null;
        });

        return context;
    }

    private record TestContext(
            Parent root,
            OptionController controller,
            OptionViewModel viewModel,
            OptionRepository repository,
            ObservableList<AbstractRequirement> requirements,
            ObservableList<AbstractEffect> effects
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

            OptionController controller = loader.getController();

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

            OptionViewModel secondViewModel =
                    new OptionViewModel(mock(OptionRepository.class));

            assertThrows(
                    IllegalStateException.class,
                    () -> context.controller().setViewModel(secondViewModel)
            );

            return null;
        });
    }

    @Test
    void setViewModel_BindsNameField() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField optionNameField =
                    getControl(
                            context.controller(),
                            "optionNameField",
                            TextField.class
                    );

            context.viewModel().getName().set("Power Sword");

            assertEquals(
                    "Power Sword",
                    optionNameField.getText()
            );

            optionNameField.setText("Power Axe");

            assertEquals(
                    "Power Axe",
                    context.viewModel().getName().get()
            );

            return null;
        });
    }

    @Test
    void setViewModel_BindsPointsField() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField optionPointsField =
                    getControl(
                            context.controller(),
                            "optionPointsField",
                            TextField.class
                    );

            context.viewModel().getPoints().set(25);

            assertEquals("25", optionPointsField.getText());

            optionPointsField.setText("40");

            assertEquals(
                    40,
                    context.viewModel().getPoints().get()
            );

            return null;
        });
    }

    @Test
    void setViewModel_BindsValidationMessage() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel()
                    .getValidationMessage()
                    .set("Test validation message");

            assertEquals(
                    "Test validation message",
                    getControl(
                            context.controller(),
                            "errorLabel",
                            javafx.scene.control.Label.class
                    ).getText()
            );

            return null;
        });
    }

    @Test
    void setViewModel_PopulatesExistingOptionsList() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            OptionChoice option =
                    new OptionChoice("Power Sword", 25);

            context.viewModel().getOptions().add(option);

            ListView<OptionChoice> existingOptionListView =
                    getControl(
                            context.controller(),
                            "existingOptionListView",
                            ListView.class
                    );

            assertEquals(
                    1,
                    existingOptionListView.getItems().size()
            );

            assertEquals(
                    option,
                    existingOptionListView.getItems().get(0)
            );

            return null;
        });
    }

    // ---------------------------------------------------------
    // Reference data
    // ---------------------------------------------------------

    @Test
    void setReferenceData_PopulatesRequirementAndEffectLists() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ListView<AbstractRequirement> requirementsListView =
                    getControl(
                            context.controller(),
                            "optionRequirementsListView",
                            ListView.class
                    );

            ListView<AbstractEffect> effectsListView =
                    getControl(
                            context.controller(),
                            "optionEffectsListView",
                            ListView.class
                    );

            assertEquals(
                    context.requirements(),
                    requirementsListView.getItems()
            );

            assertEquals(
                    context.effects(),
                    effectsListView.getItems()
            );

            assertEquals(
                    2,
                    requirementsListView.getItems().size()
            );

            assertEquals(
                    2,
                    effectsListView.getItems().size()
            );

            return null;
        });
    }

    @Test
    void setReferenceData_NullListsAreReplacedWithEmptyLists() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.controller().setReferenceData(null, null);

            ListView<AbstractRequirement> requirementsListView =
                    getControl(
                            context.controller(),
                            "optionRequirementsListView",
                            ListView.class
                    );

            ListView<AbstractEffect> effectsListView =
                    getControl(
                            context.controller(),
                            "optionEffectsListView",
                            ListView.class
                    );

            assertNotNull(requirementsListView.getItems());
            assertNotNull(effectsListView.getItems());

            assertTrue(requirementsListView.getItems().isEmpty());
            assertTrue(effectsListView.getItems().isEmpty());

            return null;
        });
    }

    // ---------------------------------------------------------
    // Selection configuration
    // ---------------------------------------------------------

    @Test
    void initialize_UsesMultipleSelectionForRequirementsAndEffects() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ListView<AbstractRequirement> requirementsListView =
                    getControl(
                            context.controller(),
                            "optionRequirementsListView",
                            ListView.class
                    );

            ListView<AbstractEffect> effectsListView =
                    getControl(
                            context.controller(),
                            "optionEffectsListView",
                            ListView.class
                    );

            assertEquals(
                    SelectionMode.MULTIPLE,
                    requirementsListView.getSelectionModel()
                            .getSelectionMode()
            );

            assertEquals(
                    SelectionMode.MULTIPLE,
                    effectsListView.getSelectionModel()
                            .getSelectionMode()
            );

            return null;
        });
    }

    @Test
    void selectingRequirements_UpdatesViewModelRequirements() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ListView<AbstractRequirement> requirementsListView =
                    getControl(
                            context.controller(),
                            "optionRequirementsListView",
                            ListView.class
                    );

            AbstractRequirement first =
                    context.requirements().get(0);

            AbstractRequirement second =
                    context.requirements().get(1);

            requirementsListView.getSelectionModel().select(first);
            requirementsListView.getSelectionModel().select(second);

            assertEquals(
                    2,
                    context.viewModel().getRequirements().size()
            );

            assertTrue(
                    context.viewModel().getRequirements().contains(first)
            );

            assertTrue(
                    context.viewModel().getRequirements().contains(second)
            );

            return null;
        });
    }

    @Test
    void selectingEffects_UpdatesViewModelEffects() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ListView<AbstractEffect> effectsListView =
                    getControl(
                            context.controller(),
                            "optionEffectsListView",
                            ListView.class
                    );

            AbstractEffect first = context.effects().get(0);
            AbstractEffect second = context.effects().get(1);

            effectsListView.getSelectionModel().select(first);
            effectsListView.getSelectionModel().select(second);

            assertEquals(
                    2,
                    context.viewModel().getEffects().size()
            );

            assertTrue(
                    context.viewModel().getEffects().contains(first)
            );

            assertTrue(
                    context.viewModel().getEffects().contains(second)
            );

            return null;
        });
    }

    // ---------------------------------------------------------
    // Existing option selection
    // ---------------------------------------------------------

    @Test
    void selectingOption_LoadsOptionIntoForm() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            AbstractRequirement requirement =
                    context.requirements().get(0);

            AbstractEffect effect =
                    context.effects().get(0);

            OptionChoice option = new OptionChoice(
                    "Power Sword",
                    25,
                    Set.of(requirement),
                    Set.of(effect)
            );

            option.setId(1L);

            context.viewModel().getOptions().add(option);

            ListView<OptionChoice> existingOptionListView =
                    getControl(
                            context.controller(),
                            "existingOptionListView",
                            ListView.class
                    );

            existingOptionListView.getSelectionModel().select(option);

            TextField optionNameField =
                    getControl(
                            context.controller(),
                            "optionNameField",
                            TextField.class
                    );

            TextField optionPointsField =
                    getControl(
                            context.controller(),
                            "optionPointsField",
                            TextField.class
                    );

            assertEquals(
                    option,
                    context.viewModel().getSelectedOption().get()
            );

            assertEquals("Power Sword", optionNameField.getText());
            assertEquals("25", optionPointsField.getText());

            assertTrue(
                    context.viewModel().getRequirements().contains(requirement)
            );

            assertTrue(
                    context.viewModel().getEffects().contains(effect)
            );

            return null;
        });
    }

    @Test
    void selectingOption_UpdatesRequirementAndEffectSelections() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            AbstractRequirement requirement =
                    context.requirements().get(0);

            AbstractEffect effect =
                    context.effects().get(0);

            OptionChoice option = new OptionChoice(
                    "Power Sword",
                    25,
                    Set.of(requirement),
                    Set.of(effect)
            );

            option.setId(1L);

            context.viewModel().getOptions().add(option);

            ListView<OptionChoice> existingOptionListView =
                    getControl(
                            context.controller(),
                            "existingOptionListView",
                            ListView.class
                    );

            existingOptionListView.getSelectionModel().select(option);

            ListView<AbstractRequirement> requirementsListView =
                    getControl(
                            context.controller(),
                            "optionRequirementsListView",
                            ListView.class
                    );

            ListView<AbstractEffect> effectsListView =
                    getControl(
                            context.controller(),
                            "optionEffectsListView",
                            ListView.class
                    );

            assertTrue(
                    requirementsListView.getSelectionModel()
                            .getSelectedItems()
                            .contains(requirement)
            );

            assertTrue(
                    effectsListView.getSelectionModel()
                            .getSelectedItems()
                            .contains(effect)
            );

            return null;
        });
    }

    // ---------------------------------------------------------
    // New option
    // ---------------------------------------------------------

    @Test
    void handleNew_ClearsSelectionAndFields() {

        TestContext context =
                createContextWithOption("Power Sword", 25);

        runOnFXThread(() -> {

            ListView<OptionChoice> existingOptionListView =
                    getControl(
                            context.controller(),
                            "existingOptionListView",
                            ListView.class
                    );

            TextField optionNameField =
                    getControl(
                            context.controller(),
                            "optionNameField",
                            TextField.class
                    );

            TextField optionPointsField =
                    getControl(
                            context.controller(),
                            "optionPointsField",
                            TextField.class
                    );

            existingOptionListView.getSelectionModel().select(0);

            invokeHandler(context.controller(), "handleNew");

            assertNull(
                    context.viewModel().getSelectedOption().get()
            );

            assertNull(
                    existingOptionListView.getSelectionModel()
                            .getSelectedItem()
            );

            assertEquals("", optionNameField.getText());
            assertEquals("0", optionPointsField.getText());

            assertTrue(context.viewModel().getRequirements().isEmpty());
            assertTrue(context.viewModel().getEffects().isEmpty());

            return null;
        });
    }

    // ---------------------------------------------------------
    // Points input validation
    // ---------------------------------------------------------

    @Test
    void optionPointsField_RejectsNonNumericInput() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField optionPointsField =
                    getControl(
                            context.controller(),
                            "optionPointsField",
                            TextField.class
                    );

            optionPointsField.setText("25");

            assertEquals("25", optionPointsField.getText());

            optionPointsField.setText("25abc");

            assertEquals(
                    "25",
                    optionPointsField.getText()
            );

            optionPointsField.setText("-10");

            assertEquals(
                    "25",
                    optionPointsField.getText()
            );

            return null;
        });
    }

    @Test
    void optionPointsField_AllowsBlankInput() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField optionPointsField =
                    getControl(
                            context.controller(),
                            "optionPointsField",
                            TextField.class
                    );

            optionPointsField.setText("25");
            optionPointsField.clear();

            // A blank input is interpreted as zero points.
            assertEquals("0", optionPointsField.getText());

            assertEquals(
                    0,
                    context.viewModel().getPoints().get()
            );

            return null;
        });
    }

    // ---------------------------------------------------------
    // Save option
    // ---------------------------------------------------------

    @Test
    void handleSave_DisplaysValidationErrorWhenNameIsMissing() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().newOption();
            context.viewModel().getName().set("");

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "Option name cannot be empty.",
                    context.viewModel().getValidationMessage().get()
            );

            verify(context.repository(), never()).save(any());

            return null;
        });
    }

    @Test
    void handleSave_DisplaysValidationErrorWhenPointsAreNegative() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().newOption();
            context.viewModel().getName().set("Power Sword");
            context.viewModel().getPoints().set(-10);

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "Option points cannot be negative.",
                    context.viewModel().getValidationMessage().get()
            );

            verify(context.repository(), never()).save(any());

            return null;
        });
    }

    @Test
    void handleSave_SavesNewOption() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            when(context.repository().save(any(OptionChoice.class)))
                    .thenAnswer(invocation -> {

                        OptionChoice option = invocation.getArgument(0);
                        option.setId(1L);

                        return option;
                    });

            context.viewModel().newOption();
            context.viewModel().getName().set("Power Sword");
            context.viewModel().getPoints().set(25);

            invokeHandler(context.controller(), "handleSave");

            verify(context.repository()).save(any(OptionChoice.class));

            assertEquals(
                    1,
                    context.viewModel().getOptions().size()
            );

            OptionChoice savedOption =
                    context.viewModel().getSelectedOption().get();

            assertNotNull(savedOption);
            assertEquals(1L, savedOption.getId());
            assertEquals("Power Sword", savedOption.getName());
            assertEquals(25, savedOption.getPoints());

            assertEquals(
                    "",
                    context.viewModel().getValidationMessage().get()
            );

            return null;
        });
    }

    @Test
    void handleSave_SavesAssociatedRequirementsAndEffects() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            AbstractRequirement requirement =
                    context.requirements().get(0);

            AbstractEffect effect =
                    context.effects().get(0);

            when(context.repository().save(any(OptionChoice.class)))
                    .thenAnswer(invocation -> {

                        OptionChoice option = invocation.getArgument(0);
                        option.setId(1L);

                        return option;
                    });

            context.viewModel().newOption();
            context.viewModel().getName().set("Power Sword");
            context.viewModel().getPoints().set(25);

            context.viewModel().getRequirements().add(requirement);
            context.viewModel().getEffects().add(effect);

            invokeHandler(context.controller(), "handleSave");

            OptionChoice savedOption =
                    context.viewModel().getSelectedOption().get();

            assertTrue(
                    savedOption.getRequirements().contains(requirement)
            );

            assertTrue(
                    savedOption.getEffects().contains(effect)
            );

            return null;
        });
    }

    // ---------------------------------------------------------
    // Delete option
    // ---------------------------------------------------------

    @Test
    void handleDelete_DoesNothingWhenNoOptionIsSelected() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            invokeHandler(context.controller(), "handleDelete");

            verify(context.repository(), never())
                    .findUsageDescriptions(any());

            verify(context.repository(), never()).delete(any());

            return null;
        });
    }

    @Test
    void handleDelete_DisplaysErrorWhenOptionIsReferenced() {

        TestContext context =
                createContextWithOption("Power Sword", 25);

        runOnFXThread(() -> {

            OptionChoice option =
                    context.viewModel().getOptions().get(0);

            context.viewModel().selectOption(option);

            when(context.repository().findUsageDescriptions(1L))
                    .thenReturn(List.of("Space Marine Weapons"));

            invokeHandler(context.controller(), "handleDelete");

            assertEquals(
                    "Cannot delete. This Option Choice is used in: "
                            + "Space Marine Weapons.",
                    context.viewModel().getValidationMessage().get()
            );

            verify(context.repository(), never()).delete(any());

            assertEquals(
                    1,
                    context.viewModel().getOptions().size()
            );

            return null;
        });
    }

    @Test
    void handleDelete_DeletesUnreferencedOption() {

        TestContext context =
                createContextWithOption("Power Sword", 25);

        runOnFXThread(() -> {

            OptionChoice option =
                    context.viewModel().getOptions().get(0);

            context.viewModel().selectOption(option);

            when(context.repository().findUsageDescriptions(1L))
                    .thenReturn(List.of());

            invokeHandler(context.controller(), "handleDelete");

            verify(context.repository()).delete(option);

            assertTrue(context.viewModel().getOptions().isEmpty());

            assertNull(
                    context.viewModel().getSelectedOption().get()
            );

            assertEquals(
                    "",
                    context.viewModel().getName().get()
            );

            assertEquals(
                    0,
                    context.viewModel().getPoints().get()
            );

            return null;
        });
    }
}
