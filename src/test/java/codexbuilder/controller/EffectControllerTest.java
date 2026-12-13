
package codexbuilder.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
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

import codexbuilder.model.effects.AbstractEffect;
import codexbuilder.model.effects.EffectFactory;
import codexbuilder.repository.EffectRepository;
import codexbuilder.viewmodel.EffectViewModel;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

class EffectControllerTest {

    private static final String FXML_PATH =
            "/codexbuilder/view/EffectView.fxml";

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

            EffectController controller = loader.getController();

            EffectRepository repository =
                    mock(EffectRepository.class);

            EffectViewModel viewModel =
                    new EffectViewModel(repository);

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
            EffectController controller,
            String fieldName,
            Class<T> fieldType) {

        try {
            Field field =
                    EffectController.class.getDeclaredField(fieldName);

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
            EffectController controller,
            String methodName) {

        try {
            Method method =
                    EffectController.class.getDeclaredMethod(methodName);

            method.setAccessible(true);
            method.invoke(controller);

        } catch (ReflectiveOperationException ex) {
            throw new RuntimeException(
                    "Unable to invoke controller method: " + methodName,
                    ex
            );
        }
    }

    private TestContext createContextWithEffect(
            String type,
            String name) {

        TestContext context = createContext();

        runOnFXThread(() -> {

            AbstractEffect effect = EffectFactory.create(type);
            effect.setName(name);
            effect.setid(1L);

            context.viewModel().getEffects().add(effect);

            return null;
        });

        return context;
    }

    private record TestContext(
            Parent root,
            EffectController controller,
            EffectViewModel viewModel,
            EffectRepository repository
    ) {}

    // ---------------------------------------------------------
    // FXML initialization
    // ---------------------------------------------------------

    @Test
    void initialize_PopulatesEffectTypes() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ComboBox<String> effectTypeComboBox =
                    getControl(
                            context.controller(),
                            "effectTypeComboBox",
                            ComboBox.class
                    );

            assertEquals(
                    List.of(
                            "add_gear_to_squad",
                            "add_model",
                            "add_model_type",
                            "add_wargear",
                            "change_model_name",
                            "modify_stat",
                            "remove_wargear",
                            "replace_model",
                            "replace_wargear"
                    ),
                    effectTypeComboBox.getItems()
            );

            return null;
        });
    }

    @Test
    void initialize_PopulatesUnitTypes() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ComboBox<?> unitTypeComboBox =
                    getControl(
                            context.controller(),
                            "unitTypeComboBox",
                            ComboBox.class
                    );

            assertEquals(
                    List.of(codexbuilder.model.UnitType.values()),
                    unitTypeComboBox.getItems()
            );

            return null;
        });
    }

    @Test
    void initialize_ConfiguresIntegerFields() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField pointsPerModelField =
                    getControl(
                            context.controller(),
                            "pointsPerModelField",
                            TextField.class
                    );

            TextField modifierField =
                    getControl(
                            context.controller(),
                            "modifierField",
                            TextField.class
                    );

            pointsPerModelField.setText("25");
            assertEquals("25", pointsPerModelField.getText());

            pointsPerModelField.setText("25a");
            assertEquals("25", pointsPerModelField.getText());

            modifierField.setText("-3");
            assertEquals("-3", modifierField.getText());

            modifierField.setText("3b");
            assertEquals("-3", modifierField.getText());

            return null;
        });
    }

    // ---------------------------------------------------------
    // ViewModel connection
    // ---------------------------------------------------------

    @Test
    void setViewModel_BindsCommonProperties() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField effectNameField =
                    getControl(
                            context.controller(),
                            "effectNameField",
                            TextField.class
                    );

            ComboBox<String> effectTypeComboBox =
                    getControl(
                            context.controller(),
                            "effectTypeComboBox",
                            ComboBox.class
                    );

            context.viewModel().getName().set("Test Effect");
            context.viewModel().getType().set("add_wargear");

            assertEquals(
                    "Test Effect",
                    effectNameField.getText()
            );

            assertEquals(
                    "add_wargear",
                    effectTypeComboBox.getValue()
            );

            effectNameField.setText("Updated Effect");

            assertEquals(
                    "Updated Effect",
                    context.viewModel().getName().get()
            );

            return null;
        });
    }

    @Test
    void setViewModel_BindsExistingEffectsList() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ListView<AbstractEffect> existingEffectsListView =
                    getControl(
                            context.controller(),
                            "existingEffectsListView",
                            ListView.class
                    );

            AbstractEffect effect =
                    EffectFactory.create("add_wargear");

            effect.setName("Add Equipment");

            context.viewModel().getEffects().add(effect);

            assertEquals(
                    1,
                    existingEffectsListView.getItems().size()
            );

            assertEquals(
                    effect,
                    existingEffectsListView.getItems().get(0)
            );

            return null;
        });
    }

    @Test
    void setReferenceData_PopulatesReferenceComboBoxes() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.controller().setReferenceData(
                    FXCollections.observableArrayList(),
                    List.of()
            );

            ComboBox<?> gearComboBox =
                    getControl(
                            context.controller(),
                            "gearComboBox",
                            ComboBox.class
                    );

            ComboBox<?> addComboBox =
                    getControl(
                            context.controller(),
                            "addComboBox",
                            ComboBox.class
                    );

            ComboBox<?> removeComboBox =
                    getControl(
                            context.controller(),
                            "removeComboBox",
                            ComboBox.class
                    );

            ComboBox<?> modelComboBox =
                    getControl(
                            context.controller(),
                            "modelComboBox",
                            ComboBox.class
                    );

            ComboBox<?> newModelComboBox =
                    getControl(
                            context.controller(),
                            "newModelComboBox",
                            ComboBox.class
                    );

            ComboBox<?> oldModelComboBox =
                    getControl(
                            context.controller(),
                            "oldModelComboBox",
                            ComboBox.class
                    );

            assertNotNull(gearComboBox.getItems());
            assertNotNull(addComboBox.getItems());
            assertNotNull(removeComboBox.getItems());
            assertNotNull(modelComboBox.getItems());
            assertNotNull(newModelComboBox.getItems());
            assertNotNull(oldModelComboBox.getItems());

            assertTrue(gearComboBox.getItems().isEmpty());
            assertTrue(modelComboBox.getItems().isEmpty());

            return null;
        });
    }

    // ---------------------------------------------------------
    // Effect selection
    // ---------------------------------------------------------

    @Test
    void selectingEffect_LoadsEffectIntoViewModel() {

        TestContext context =
                createContextWithEffect(
                        "add_wargear",
                        "Add Equipment"
                );

        runOnFXThread(() -> {

            ListView<AbstractEffect> existingEffectsListView =
                    getControl(
                            context.controller(),
                            "existingEffectsListView",
                            ListView.class
                    );

            AbstractEffect effect =
                    existingEffectsListView.getItems().get(0);

            existingEffectsListView
                    .getSelectionModel()
                    .select(effect);

            assertEquals(
                    effect,
                    context.viewModel().getSelectedEffect().get()
            );

            assertEquals(
                    "Add Equipment",
                    context.viewModel().getName().get()
            );

            assertEquals(
                    "add_wargear",
                    context.viewModel().getType().get()
            );

            return null;
        });
    }

    // ---------------------------------------------------------
    // Creating new Effects
    // ---------------------------------------------------------

    @Test
    void handleNew_ClearsSelectionAndFields() {

        TestContext context =
                createContextWithEffect(
                        "add_wargear",
                        "Add Equipment"
                );

        runOnFXThread(() -> {

            ListView<AbstractEffect> existingEffectsListView =
                    getControl(
                            context.controller(),
                            "existingEffectsListView",
                            ListView.class
                    );

            TextField effectNameField =
                    getControl(
                            context.controller(),
                            "effectNameField",
                            TextField.class
                    );

            existingEffectsListView
                    .getSelectionModel()
                    .select(0);

            invokeHandler(context.controller(), "handleNew");

            assertNull(
                    context.viewModel().getSelectedEffect().get()
            );

            assertEquals("", effectNameField.getText());

            assertNull(
                    existingEffectsListView
                            .getSelectionModel()
                            .getSelectedItem()
            );

            assertEquals(
                    "",
                    context.viewModel().getValidationMessage().get()
            );

            return null;
        });
    }

    @Test
    void handleEffectTypeChanged_CreatesNewEffect() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ComboBox<String> effectTypeComboBox =
                    getControl(
                            context.controller(),
                            "effectTypeComboBox",
                            ComboBox.class
                    );

            effectTypeComboBox.setValue("add_wargear");

            invokeHandler(
                    context.controller(),
                    "handleEffectTypeChanged"
            );

            assertNotNull(
                    context.viewModel().getSelectedEffect().get()
            );

            assertEquals(
                    "add_wargear",
                    context.viewModel().getSelectedEffect()
                            .get()
                            .getType()
            );

            return null;
        });
    }

    @Test
    void handleEffectTypeChanged_DisplaysUnsupportedTypeError() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ComboBox<String> effectTypeComboBox =
                    getControl(
                            context.controller(),
                            "effectTypeComboBox",
                            ComboBox.class
                    );

            effectTypeComboBox.setValue("unsupported_effect");

            invokeHandler(
                    context.controller(),
                    "handleEffectTypeChanged"
            );

            assertEquals(
                    "Unsupported Effect type: unsupported_effect",
                    context.viewModel().getValidationMessage().get()
            );

            return null;
        });
    }

    // ---------------------------------------------------------
    // Dynamic parameter rows
    // ---------------------------------------------------------

    @Test
    void selectingAddWargear_ShowsGearRowOnly() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().getType().set("add_wargear");

            assertRowVisible(context.controller(), "gearRow", true);
            assertRowVisible(context.controller(), "pointsPerModelRow", false);
            assertRowVisible(context.controller(), "modelRow", false);
            assertRowVisible(context.controller(), "unitTypeRow", false);

            return null;
        });
    }

    @Test
    void selectingAddGearToSquad_ShowsGearAndPointsRows() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().getType().set("add_gear_to_squad");

            assertRowVisible(context.controller(), "gearRow", true);
            assertRowVisible(context.controller(), "pointsPerModelRow", true);

            return null;
        });
    }

    @Test
    void selectingModifyStat_ShowsStatAndModifierRows() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().getType().set("modify_stat");

            assertRowVisible(context.controller(), "statRow", true);
            assertRowVisible(context.controller(), "modifierRow", true);

            assertRowVisible(context.controller(), "gearRow", false);
            assertRowVisible(context.controller(), "modelRow", false);

            return null;
        });
    }

    @Test
    void selectingReplaceModel_ShowsNewAndOldModelRows() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().getType().set("replace_model");

            assertRowVisible(context.controller(), "newModelRow", true);
            assertRowVisible(context.controller(), "oldModelRow", true);

            assertRowVisible(context.controller(), "gearRow", false);

            return null;
        });
    }

    @Test
    void clearingEffectType_HidesAllParameterRows() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().getType().set("add_wargear");
            context.viewModel().getType().set("");

            assertRowVisible(context.controller(), "gearRow", false);
            assertRowVisible(context.controller(), "pointsPerModelRow", false);
            assertRowVisible(context.controller(), "modelRow", false);
            assertRowVisible(context.controller(), "unitTypeRow", false);
            assertRowVisible(context.controller(), "newNameRow", false);
            assertRowVisible(context.controller(), "statRow", false);
            assertRowVisible(context.controller(), "modifierRow", false);
            assertRowVisible(context.controller(), "removeRow", false);
            assertRowVisible(context.controller(), "addRow", false);
            assertRowVisible(context.controller(), "newModelRow", false);
            assertRowVisible(context.controller(), "oldModelRow", false);

            return null;
        });
    }

    private void assertRowVisible(
            EffectController controller,
            String fieldName,
            boolean expected) {

        HBox row = getControl(
                controller,
                fieldName,
                HBox.class
        );

        assertEquals(expected, row.isVisible(), fieldName + " visibility");
        assertEquals(expected, row.isManaged(), fieldName + " managed state");
    }

    // ---------------------------------------------------------
    // Saving Effects
    // ---------------------------------------------------------

    @Test
    void handleSave_DisplaysErrorWhenNoEffectIsSelected() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "Select or create an Effect first",
                    context.viewModel().getValidationMessage().get()
            );

            verify(context.repository(), never()).save(any());

            return null;
        });
    }

    @Test
    void handleSave_DisplaysErrorWhenEffectNameIsMissing() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().newEffect("add_wargear");
            context.viewModel().getName().set("");

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "An Effect name is required",
                    context.viewModel().getValidationMessage().get()
            );

            verify(context.repository(), never()).save(any());

            return null;
        });
    }

    @Test
    void handleSave_SavesNewEffect() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            when(context.repository().save(any(AbstractEffect.class)))
                    .thenAnswer(invocation -> {

                        AbstractEffect effect = invocation.getArgument(0);
                        effect.setid(1L);

                        return effect;
                    });

            context.viewModel().newEffect("add_wargear");
            context.viewModel().getName().set("Add Equipment");

            invokeHandler(context.controller(), "handleSave");

            verify(context.repository()).save(any(AbstractEffect.class));

            assertEquals(
                    "Add Equipment",
                    context.viewModel().getSelectedEffect().get().getName()
            );

            assertEquals(
                    1,
                    context.viewModel().getEffects().size()
            );

            assertEquals(
                    "",
                    context.viewModel().getValidationMessage().get()
            );

            return null;
        });
    }

    // ---------------------------------------------------------
    // Deleting Effects
    // ---------------------------------------------------------

    @Test
    void handleDelete_DoesNothingWhenNoEffectIsSelected() {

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
    void handleDelete_DisplaysErrorWhenEffectIsReferenced() {

        TestContext context =
                createContextWithEffect(
                        "add_wargear",
                        "Add Equipment"
                );

        runOnFXThread(() -> {

            AbstractEffect effect =
                    context.viewModel().getEffects().get(0);

            context.viewModel().selectEffect(effect);

            when(context.repository().findUsageDescriptions(1L))
                    .thenReturn(List.of("Space Marine"));

            invokeHandler(context.controller(), "handleDelete");

            assertEquals(
                    "Cannot delete. This Effect is used in: Space Marine.",
                    context.viewModel().getValidationMessage().get()
            );

            verify(context.repository(), never()).delete(any());

            return null;
        });
    }

    @Test
    void handleDelete_DeletesUnreferencedEffect() {

        TestContext context =
                createContextWithEffect(
                        "add_wargear",
                        "Add Equipment"
                );

        runOnFXThread(() -> {

            AbstractEffect effect =
                    context.viewModel().getEffects().get(0);

            context.viewModel().selectEffect(effect);

            when(context.repository().findUsageDescriptions(1L))
                    .thenReturn(List.of());

            invokeHandler(context.controller(), "handleDelete");

            verify(context.repository()).delete(effect);

            assertTrue(context.viewModel().getEffects().isEmpty());

            assertNull(
                    context.viewModel().getSelectedEffect().get()
            );

            assertEquals(
                    "",
                    context.viewModel().getValidationMessage().get()
            );

            return null;
        });
    }
}
