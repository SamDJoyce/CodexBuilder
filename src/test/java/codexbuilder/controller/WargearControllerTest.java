
package codexbuilder.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import codexbuilder.model.WargearDescription;
import codexbuilder.model.WargearType;
import codexbuilder.repository.WargearRepository;
import codexbuilder.viewmodel.WargearViewModel;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

class WargearControllerTest {

    private static final String FXML_PATH =
            "/codexbuilder/view/WargearView.fxml";

    // JavaFX initialization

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

    // Test setup

    private TestContext createContext() {

        return runOnFXThread(() -> {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(FXML_PATH)
            );

            Parent root = loader.load();

            WargearController controller = loader.getController();

            WargearRepository repository =
                    mock(WargearRepository.class);

            when(repository.findAll()).thenReturn(List.of());

            WargearViewModel viewModel =
                    new WargearViewModel(repository);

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
            WargearController controller,
            String fieldName,
            Class<T> fieldType) {

        try {

            Field field =
                    WargearController.class.getDeclaredField(fieldName);

            field.setAccessible(true);

            return fieldType.cast(field.get(controller));

        } catch (ReflectiveOperationException ex) {

            throw new RuntimeException(
                    "Unable to access controller field: " + fieldName,
                    ex
            );
        }
    }

    /**
     * Invokes a private Controller event handler.
     *
     * This is necessary because New and Save do not have
     * corresponding Button fields in WargearController.
     */
    private void invokeHandler(
            WargearController controller,
            String methodName) {

        try {

            Method method =
                    WargearController.class.getDeclaredMethod(methodName);

            method.setAccessible(true);
            method.invoke(controller);

        } catch (ReflectiveOperationException ex) {

            throw new RuntimeException(
                    "Unable to invoke Controller handler: " + methodName,
                    ex
            );
        }
    }

    private record TestContext(
            Parent root,
            WargearController controller,
            WargearViewModel viewModel,
            WargearRepository repository
    ) {}

    // ViewModel connection

    @Test
    void setViewModel_PopulatesWargearTypes() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ComboBox<WargearType> comboBox = getControl(
                    context.controller(),
                    "wargearTypeComboBox",
                    ComboBox.class
            );

            assertEquals(
                    Arrays.asList(WargearType.values()),
                    comboBox.getItems()
            );

            return null;
        });
    }

    @Test
    void setViewModel_BindsControlsToViewModel() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField nameField = getControl(
                    context.controller(),
                    "wargearNameField",
                    TextField.class
            );

            ComboBox<WargearType> typeComboBox = getControl(
                    context.controller(),
                    "wargearTypeComboBox",
                    ComboBox.class
            );

            nameField.setText("Power Sword");
            typeComboBox.setValue(WargearType.ONE_HANDED);

            assertEquals(
                    "Power Sword",
                    context.viewModel().nameProperty().get()
            );

            assertEquals(
                    WargearType.ONE_HANDED,
                    context.viewModel().typeProperty().get()
            );

            return null;
        });
    }

    @Test
    void setViewModel_PopulatesExistingWargear() {

        WargearDescription sword =
                new WargearDescription(
                        "Power Sword",
                        WargearType.ONE_HANDED
                );

        TestContext context = runOnFXThread(() -> {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(FXML_PATH)
            );

            Parent root = loader.load();

            WargearController controller = loader.getController();

            WargearRepository repository =
                    mock(WargearRepository.class);

            when(repository.findAll())
                    .thenReturn(List.of(sword));

            WargearViewModel viewModel =
                    new WargearViewModel(repository);

            controller.setViewModel(viewModel);

            return new TestContext(
                    root,
                    controller,
                    viewModel,
                    repository
            );
        });

        runOnFXThread(() -> {

            ListView<WargearDescription> listView = getControl(
                    context.controller(),
                    "existingWargearListView",
                    ListView.class
            );

            assertEquals(1, listView.getItems().size());
            assertEquals(sword, listView.getItems().get(0));

            return null;
        });
    }

    @Test
    void setViewModel_DisablesDeleteWhenNothingIsSelected() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            Button deleteButton = getControl(
                    context.controller(),
                    "deleteWargearButton",
                    Button.class
            );

            assertTrue(deleteButton.isDisabled());

            return null;
        });
    }

    // Selection

    @Test
    void selectingWargear_UpdatesViewModelAndFields() {

        WargearDescription sword =
                new WargearDescription(
                        "Power Sword",
                        WargearType.ONE_HANDED
                );

        TestContext context = createContext();

        runOnFXThread(() -> {

            ListView<WargearDescription> listView = getControl(
                    context.controller(),
                    "existingWargearListView",
                    ListView.class
            );

            context.viewModel().getWargearItems().add(sword);

            listView.getSelectionModel().select(sword);

            assertEquals(
                    sword,
                    context.viewModel().selectedWargearProperty().get()
            );

            assertEquals(
                    "Power Sword",
                    context.viewModel().nameProperty().get()
            );

            assertEquals(
                    WargearType.ONE_HANDED,
                    context.viewModel().typeProperty().get()
            );

            return null;
        });
    }

    // New Wargear

    @Test
    void handleNew_ClearsFieldsAndSelection() {

        TestContext context = createContext();

        WargearDescription sword =
                new WargearDescription(
                        "Power Sword",
                        WargearType.ONE_HANDED
                );

        runOnFXThread(() -> {

            ListView<WargearDescription> listView = getControl(
                    context.controller(),
                    "existingWargearListView",
                    ListView.class
            );

            TextField nameField = getControl(
                    context.controller(),
                    "wargearNameField",
                    TextField.class
            );

            ComboBox<WargearType> typeComboBox = getControl(
                    context.controller(),
                    "wargearTypeComboBox",
                    ComboBox.class
            );

            context.viewModel().getWargearItems().add(sword);
            listView.getSelectionModel().select(sword);

            invokeHandler(context.controller(), "handleNew");

            assertEquals("", nameField.getText());
            assertNull(typeComboBox.getValue());

            assertNull(
                    context.viewModel()
                            .selectedWargearProperty().get()
            );

            assertNull(
                    listView.getSelectionModel().getSelectedItem()
            );

            return null;
        });
    }

    // Saving

    @Test
    void handleSave_SavesNewWargear() {

        TestContext context = createContext();

        when(context.repository().save(any(WargearDescription.class)))
                .thenAnswer(invocation -> {

                    WargearDescription wargear =
                            invocation.getArgument(0);

                    wargear.setId(1L);

                    return wargear;
                });

        runOnFXThread(() -> {

            TextField nameField = getControl(
                    context.controller(),
                    "wargearNameField",
                    TextField.class
            );

            ComboBox<WargearType> typeComboBox = getControl(
                    context.controller(),
                    "wargearTypeComboBox",
                    ComboBox.class
            );

            nameField.setText("Power Sword");
            typeComboBox.setValue(WargearType.ONE_HANDED);

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    1,
                    context.viewModel().getWargearItems().size()
            );

            WargearDescription savedWargear =
                    context.viewModel().getWargearItems().get(0);

            assertEquals("Power Sword", savedWargear.getName());
            assertEquals(WargearType.ONE_HANDED, savedWargear.getType());

            assertEquals(
                    savedWargear,
                    context.viewModel().selectedWargearProperty().get()
            );

            ListView<WargearDescription> listView = getControl(
                    context.controller(),
                    "existingWargearListView",
                    ListView.class
            );

            assertEquals(
                    savedWargear,
                    listView.getSelectionModel().getSelectedItem()
            );

            return null;
        });

        verify(context.repository()).save(any(WargearDescription.class));
    }

    @Test
    void handleSave_DisplaysValidationErrorForMissingName() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ComboBox<WargearType> typeComboBox = getControl(
                    context.controller(),
                    "wargearTypeComboBox",
                    ComboBox.class
            );

            Label errorLabel = getControl(
                    context.controller(),
                    "errorLabel",
                    Label.class
            );

            typeComboBox.setValue(WargearType.ONE_HANDED);

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "Wargear name cannot be empty.",
                    errorLabel.getText()
            );

            return null;
        });
    }

    @Test
    void handleSave_DisplaysValidationErrorForMissingType() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField nameField = getControl(
                    context.controller(),
                    "wargearNameField",
                    TextField.class
            );

            Label errorLabel = getControl(
                    context.controller(),
                    "errorLabel",
                    Label.class
            );

            nameField.setText("Power Sword");

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "A wargear type must be selected.",
                    errorLabel.getText()
            );

            return null;
        });
    }

    // Deletion

    @Test
    void handleDelete_DisplaysErrorWhenWargearIsReferenced() {

        TestContext context = createContext();

        WargearDescription sword =
                new WargearDescription(
                        "Power Sword",
                        WargearType.ONE_HANDED
                );

        sword.setId(1L);

        when(context.repository().findUsageDescriptions(1L))
                .thenReturn(List.of("Space Marine"));

        runOnFXThread(() -> {

            ListView<WargearDescription> listView = getControl(
                    context.controller(),
                    "existingWargearListView",
                    ListView.class
            );

            Label errorLabel = getControl(
                    context.controller(),
                    "errorLabel",
                    Label.class
            );

            context.viewModel().getWargearItems().add(sword);

            listView.getSelectionModel().select(sword);

            invokeHandler(context.controller(), "handleDelete");

            assertEquals(
                    "Cannot delete. This Wargear is used in: "
                            + "Space Marine.",
                    errorLabel.getText()
            );

            assertTrue(
                    context.viewModel()
                            .getWargearItems().contains(sword)
            );

            return null;
        });

    }

    @Test
    void handleDelete_DeletesUnreferencedWargear() {

        TestContext context = createContext();

        WargearDescription sword =
                new WargearDescription(
                        "Power Sword",
                        WargearType.ONE_HANDED
                );

        sword.setId(1L);

        when(context.repository().findUsageDescriptions(1L))
                .thenReturn(List.of());

        runOnFXThread(() -> {

            ListView<WargearDescription> listView = getControl(
                    context.controller(),
                    "existingWargearListView",
                    ListView.class
            );

            context.viewModel().getWargearItems().add(sword);

            listView.getSelectionModel().select(sword);

            invokeHandler(context.controller(), "handleDelete");

            assertFalse(
                    context.viewModel()
                            .getWargearItems().contains(sword)
            );

            assertNull(
                    context.viewModel()
                            .selectedWargearProperty().get()
            );

            assertNull(
                    listView.getSelectionModel().getSelectedItem()
            );

            return null;
        });

        verify(context.repository()).delete(sword);
    }

    @Test
    void handleDelete_DoesNothingWhenNothingIsSelected() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            invokeHandler(context.controller(), "handleDelete");

            assertTrue(context.viewModel().getWargearItems().isEmpty());

            return null;
        });
    }
}
