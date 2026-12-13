
package codexbuilder.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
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

import codexbuilder.model.AbstractStatLine;
import codexbuilder.model.StatLineInfantry;
import codexbuilder.model.StatLineVehicle;
import codexbuilder.model.StatLineWalker;
import codexbuilder.repository.StatLineRepository;
import codexbuilder.viewmodel.StatLineViewModel;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

class StatLineControllerTest {

    private static final String FXML_PATH =
            "/codexbuilder/view/StatLineView.fxml";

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

    // ------------------------------------------------------------
    // Test setup
    // ------------------------------------------------------------

    private TestContext createContext() {

        return runOnFXThread(() -> {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(FXML_PATH)
            );

            Parent root = loader.load();

            StatLineController controller = loader.getController();

            StatLineRepository repository =
                    mock(StatLineRepository.class);

            when(repository.findAll()).thenReturn(List.of());

            StatLineViewModel viewModel =
                    new StatLineViewModel(repository);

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
            StatLineController controller,
            String fieldName,
            Class<T> fieldType) {

        try {
            Field field =
                    StatLineController.class.getDeclaredField(fieldName);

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
            StatLineController controller,
            String methodName) {

        try {
            Method method =
                    StatLineController.class.getDeclaredMethod(methodName);

            method.setAccessible(true);
            method.invoke(controller);

        } catch (ReflectiveOperationException ex) {
            throw new RuntimeException(
                    "Unable to invoke controller method: " + methodName,
                    ex
            );
        }
    }

    private StatLineInfantry createInfantry() {
        StatLineInfantry statLine = new StatLineInfantry(
                "Space Marine",
                4, 4, 4, 4, 1, 4, 1, 8, 3
        );

        statLine.setId(1L);

        return statLine;
    }

    private StatLineVehicle createVehicle() {
        StatLineVehicle statLine = new StatLineVehicle(
                "Rhino",
                4, 11, 11, 10
        );

        statLine.setId(2L);

        return statLine;
    }

    private StatLineWalker createWalker() {
        StatLineWalker statLine = new StatLineWalker(
                "Dreadnought",
                4, 4, 6, 4, 2, 12, 12, 12
        );

        statLine.setId(3L);

        return statLine;
    }

    private record TestContext(
            Parent root,
            StatLineController controller,
            StatLineViewModel viewModel,
            StatLineRepository repository
    ) {}

    // ------------------------------------------------------------
    // ViewModel connection and initial controls
    // ------------------------------------------------------------

    @Test
    void setViewModel_PopulatesStatLineTypeComboBox() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ComboBox<String> typeComboBox = getControl(
                    context.controller(),
                    "statLineTypeComboBox",
                    ComboBox.class
            );

            assertEquals(
                    List.of("Infantry", "Vehicle", "Walker"),
                    typeComboBox.getItems()
            );

            return null;
        });
    }

    @Test
    void setViewModel_PopulatesExistingStatLinesList() {

        StatLineInfantry infantry = createInfantry();
        StatLineVehicle vehicle = createVehicle();

        TestContext context = runOnFXThread(() -> {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(FXML_PATH)
            );

            Parent root = loader.load();

            StatLineController controller = loader.getController();

            StatLineRepository repository =
                    mock(StatLineRepository.class);

            when(repository.findAll()).thenReturn(
                    List.of(infantry, vehicle)
            );

            StatLineViewModel viewModel =
                    new StatLineViewModel(repository);

            controller.setViewModel(viewModel);

            return new TestContext(
                    root,
                    controller,
                    viewModel,
                    repository
            );
        });

        runOnFXThread(() -> {

            ListView<AbstractStatLine> listView = getControl(
                    context.controller(),
                    "existingStatLinesListView",
                    ListView.class
            );

            assertEquals(2, listView.getItems().size());
            assertSame(infantry, listView.getItems().get(0));
            assertSame(vehicle, listView.getItems().get(1));

            return null;
        });
    }

    @Test
    void setViewModel_BindsNameAndValidationMessage() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField nameField = getControl(
                    context.controller(),
                    "statLineNameField",
                    TextField.class
            );

            Label errorLabel = getControl(
                    context.controller(),
                    "errorLabel",
                    Label.class
            );

            context.viewModel().nameProperty().set("Test StatLine");
            context.viewModel().validationMessageProperty()
                    .set("Test validation message");

            assertEquals("Test StatLine", nameField.getText());
            assertEquals(
                    "Test validation message",
                    errorLabel.getText()
            );

            nameField.setText("Updated StatLine");

            assertEquals(
                    "Updated StatLine",
                    context.viewModel().nameProperty().get()
            );

            return null;
        });
    }

    // ------------------------------------------------------------
    // Selecting existing StatLines
    // ------------------------------------------------------------

    @Test
    void selectingInfantryStatLine_UpdatesViewModelAndFields() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            StatLineInfantry infantry = createInfantry();

            context.viewModel().getStatLines().add(infantry);

            ListView<AbstractStatLine> listView = getControl(
                    context.controller(),
                    "existingStatLinesListView",
                    ListView.class
            );

            listView.getSelectionModel().select(infantry);

            TextField nameField = getControl(
                    context.controller(),
                    "statLineNameField",
                    TextField.class
            );

            TextField wsField = getControl(
                    context.controller(),
                    "wsField",
                    TextField.class
            );

            TextField bsField = getControl(
                    context.controller(),
                    "bsField",
                    TextField.class
            );

            assertSame(
                    infantry,
                    context.viewModel().getSelectedStatLine()
            );

            assertEquals("Space Marine", nameField.getText());
            assertEquals("4", wsField.getText());
            assertEquals("4", bsField.getText());

            return null;
        });
    }

    @Test
    void selectingVehicleStatLine_ShowsVehicleCharacteristics() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            StatLineVehicle vehicle = createVehicle();

            context.viewModel().getStatLines().add(vehicle);

            ListView<AbstractStatLine> listView = getControl(
                    context.controller(),
                    "existingStatLinesListView",
                    ListView.class
            );

            listView.getSelectionModel().select(vehicle);

            VBox infantry = getControl(
                    context.controller(),
                    "infantryCharacteristics",
                    VBox.class
            );

            VBox vehiclePanel = getControl(
                    context.controller(),
                    "vehicleCharacteristics",
                    VBox.class
            );

            VBox walker = getControl(
                    context.controller(),
                    "walkerCharacteristics",
                    VBox.class
            );

            assertFalse(infantry.isVisible());
            assertTrue(vehiclePanel.isVisible());
            assertFalse(walker.isVisible());

            assertTrue(vehiclePanel.isManaged());
            assertFalse(infantry.isManaged());
            assertFalse(walker.isManaged());

            return null;
        });
    }

    @Test
    void selectingWalkerStatLine_ShowsWalkerCharacteristics() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            StatLineWalker walkerStatLine = createWalker();

            context.viewModel().getStatLines().add(walkerStatLine);

            ListView<AbstractStatLine> listView = getControl(
                    context.controller(),
                    "existingStatLinesListView",
                    ListView.class
            );

            listView.getSelectionModel().select(walkerStatLine);

            VBox infantry = getControl(
                    context.controller(),
                    "infantryCharacteristics",
                    VBox.class
            );

            VBox vehicle = getControl(
                    context.controller(),
                    "vehicleCharacteristics",
                    VBox.class
            );

            VBox walker = getControl(
                    context.controller(),
                    "walkerCharacteristics",
                    VBox.class
            );

            assertFalse(infantry.isVisible());
            assertFalse(vehicle.isVisible());
            assertTrue(walker.isVisible());

            return null;
        });
    }

    @Test
    void selectingNullStatLine_ClearsFieldsAndHidesCharacteristics() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            StatLineInfantry infantry = createInfantry();

            context.viewModel().getStatLines().add(infantry);

            ListView<AbstractStatLine> listView = getControl(
                    context.controller(),
                    "existingStatLinesListView",
                    ListView.class
            );

            listView.getSelectionModel().select(infantry);
            listView.getSelectionModel().clearSelection();

            assertNull(context.viewModel().getSelectedStatLine());
            assertEquals("", context.viewModel().nameProperty().get());

            assertFalse(getControl(
                    context.controller(),
                    "infantryCharacteristics",
                    VBox.class
            ).isVisible());

            assertFalse(getControl(
                    context.controller(),
                    "vehicleCharacteristics",
                    VBox.class
            ).isVisible());

            assertFalse(getControl(
                    context.controller(),
                    "walkerCharacteristics",
                    VBox.class
            ).isVisible());

            return null;
        });
    }

    // ------------------------------------------------------------
    // New StatLine
    // ------------------------------------------------------------

    @Test
    void handleNew_CreatesInfantryStatLine() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ComboBox<String> typeComboBox = getControl(
                    context.controller(),
                    "statLineTypeComboBox",
                    ComboBox.class
            );

            typeComboBox.setValue("Infantry");

            invokeHandler(context.controller(), "handleNew");

            assertNotNull(context.viewModel().getSelectedStatLine());
            assertTrue(
                    context.viewModel().getSelectedStatLine()
                            instanceof StatLineInfantry
            );

            assertEquals(
                    "infantry",
                    context.viewModel().getSelectedStatLine().getType()
            );

            assertTrue(getControl(
                    context.controller(),
                    "infantryCharacteristics",
                    VBox.class
            ).isVisible());

            return null;
        });
    }

    @Test
    void handleNew_CreatesVehicleStatLine() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ComboBox<String> typeComboBox = getControl(
                    context.controller(),
                    "statLineTypeComboBox",
                    ComboBox.class
            );

            typeComboBox.setValue("Vehicle");

            invokeHandler(context.controller(), "handleNew");

            assertTrue(
                    context.viewModel().getSelectedStatLine()
                            instanceof StatLineVehicle
            );

            assertEquals(
                    "vehicle",
                    context.viewModel().getSelectedStatLine().getType()
            );

            assertTrue(getControl(
                    context.controller(),
                    "vehicleCharacteristics",
                    VBox.class
            ).isVisible());

            return null;
        });
    }

    @Test
    void handleNew_CreatesWalkerStatLine() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ComboBox<String> typeComboBox = getControl(
                    context.controller(),
                    "statLineTypeComboBox",
                    ComboBox.class
            );

            typeComboBox.setValue("Walker");

            invokeHandler(context.controller(), "handleNew");

            assertTrue(
                    context.viewModel().getSelectedStatLine()
                            instanceof StatLineWalker
            );

            assertEquals(
                    "walker",
                    context.viewModel().getSelectedStatLine().getType()
            );

            assertTrue(getControl(
                    context.controller(),
                    "walkerCharacteristics",
                    VBox.class
            ).isVisible());

            return null;
        });
    }

    @Test
    void handleNew_WithoutSelectedType_DisplaysValidationMessage() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            invokeHandler(context.controller(), "handleNew");

            assertEquals(
                    "Select a StatLine type before creating a new entry.",
                    context.viewModel().validationMessageProperty().get()
            );

            assertNull(context.viewModel().getSelectedStatLine());

            return null;
        });
    }

    // ------------------------------------------------------------
    // Characteristic field binding and validation
    // ------------------------------------------------------------

    @Test
    void editingInfantryFields_UpdatesViewModelProperties() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().newStatLine("infantry");

            TextField wsField = getControl(
                    context.controller(),
                    "wsField",
                    TextField.class
            );

            TextField bsField = getControl(
                    context.controller(),
                    "bsField",
                    TextField.class
            );

            TextField strengthField = getControl(
                    context.controller(),
                    "sField",
                    TextField.class
            );

            wsField.setText("5");
            bsField.setText("4");
            strengthField.setText("6");

            assertEquals(5, context.viewModel().wsProperty().get());
            assertEquals(4, context.viewModel().bsProperty().get());
            assertEquals(6, context.viewModel().sProperty().get());

            return null;
        });
    }

    @Test
    void editingVehicleFields_UpdatesViewModelProperties() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().newStatLine("vehicle");

            TextField bsField = getControl(
                    context.controller(),
                    "vehicleBsField",
                    TextField.class
            );

            TextField frontField = getControl(
                    context.controller(),
                    "frontField",
                    TextField.class
            );

            TextField sideField = getControl(
                    context.controller(),
                    "sideField",
                    TextField.class
            );

            TextField rearField = getControl(
                    context.controller(),
                    "rearField",
                    TextField.class
            );

            bsField.setText("4");
            frontField.setText("13");
            sideField.setText("12");
            rearField.setText("11");

            assertEquals(4, context.viewModel().bsProperty().get());
            assertEquals(13, context.viewModel().frontProperty().get());
            assertEquals(12, context.viewModel().sideProperty().get());
            assertEquals(11, context.viewModel().rearProperty().get());

            return null;
        });
    }

    @Test
    void editingWalkerFields_UpdatesViewModelProperties() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().newStatLine("walker");

            TextField wsField = getControl(
                    context.controller(),
                    "walkerWsField",
                    TextField.class
            );

            TextField bsField = getControl(
                    context.controller(),
                    "walkerBsField",
                    TextField.class
            );

            TextField frontField = getControl(
                    context.controller(),
                    "walkerFrontField",
                    TextField.class
            );

            wsField.setText("4");
            bsField.setText("4");
            frontField.setText("12");

            assertEquals(4, context.viewModel().wsProperty().get());
            assertEquals(4, context.viewModel().bsProperty().get());
            assertEquals(12, context.viewModel().frontProperty().get());

            return null;
        });
    }

    @Test
    void characteristicFields_RejectNonNumericInput() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().newStatLine("infantry");

            TextField wsField = getControl(
                    context.controller(),
                    "wsField",
                    TextField.class
            );

            wsField.setText("5");
            wsField.setText("5a");

            assertEquals("5", wsField.getText());
            assertEquals(5, context.viewModel().wsProperty().get());

            wsField.setText("-1");

            assertEquals("5", wsField.getText());
            assertEquals(5, context.viewModel().wsProperty().get());

            return null;
        });
    }

    @Test
    void changingViewModelProperty_UpdatesCharacteristicField() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField wsField = getControl(
                    context.controller(),
                    "wsField",
                    TextField.class
            );

            context.viewModel().wsProperty().set(7);

            assertEquals("7", wsField.getText());

            return null;
        });
    }

    // ------------------------------------------------------------
    // Save
    // ------------------------------------------------------------

    @Test
    void handleSave_SavesValidStatLine() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().newStatLine("infantry");

            TextField nameField = getControl(
                    context.controller(),
                    "statLineNameField",
                    TextField.class
            );

            TextField wsField = getControl(
                    context.controller(),
                    "wsField",
                    TextField.class
            );

            nameField.setText("New Infantry");
            wsField.setText("5");

            AbstractStatLine selected =
                    context.viewModel().getSelectedStatLine();

            when(context.repository().save(selected))
                    .thenReturn(selected);

            invokeHandler(context.controller(), "handleSave");

            verify(context.repository()).save(selected);

            assertEquals(1, context.viewModel().getStatLines().size());
            assertSame(
                    selected,
                    context.viewModel().getStatLines().get(0)
            );

            assertEquals("New Infantry", selected.getName());
            assertEquals(5, selected.getWs());

            assertSame(
                    selected,
                    context.viewModel().getSelectedStatLine()
            );

            return null;
        });
    }

    @Test
    void handleSave_UpdatesExistingStatLine() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            StatLineInfantry infantry = createInfantry();

            context.viewModel().getStatLines().add(infantry);
            context.viewModel().selectStatLine(infantry);

            TextField nameField = getControl(
                    context.controller(),
                    "statLineNameField",
                    TextField.class
            );

            nameField.setText("Updated Space Marine");

            when(context.repository().save(infantry))
                    .thenReturn(infantry);

            invokeHandler(context.controller(), "handleSave");

            verify(context.repository()).save(infantry);

            assertEquals(1, context.viewModel().getStatLines().size());
            assertEquals(
                    "Updated Space Marine",
                    context.viewModel().getStatLines().get(0).getName()
            );

            return null;
        });
    }

    @Test
    void handleSave_WithoutSelectedStatLine_DisplaysValidationMessage() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "Select or create a stat line first.",
                    context.viewModel().validationMessageProperty().get()
            );

            return null;
        });
    }

    @Test
    void handleSave_WithoutName_DisplaysValidationMessage() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            context.viewModel().newStatLine("infantry");

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "A stat line name is required.",
                    context.viewModel().validationMessageProperty().get()
            );

            return null;
        });
    }

    // ------------------------------------------------------------
    // Delete
    // ------------------------------------------------------------

    @Test
    void handleDelete_DeletesSelectedStatLine() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            StatLineInfantry infantry = createInfantry();

            context.viewModel().getStatLines().add(infantry);
            context.viewModel().selectStatLine(infantry);

            invokeHandler(context.controller(), "handleDelete");

            verify(context.repository()).delete(infantry);

            assertTrue(context.viewModel().getStatLines().isEmpty());
            assertNull(context.viewModel().getSelectedStatLine());
            assertEquals(
                    "",
                    context.viewModel().nameProperty().get()
            );

            return null;
        });
    }

    @Test
    void handleDelete_WithoutSelectedStatLine_DoesNothing() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            invokeHandler(context.controller(), "handleDelete");

            assertTrue(context.viewModel().getStatLines().isEmpty());
            assertNull(context.viewModel().getSelectedStatLine());

            return null;
        });
    }

    @Test
    void handleDelete_WhenRepositoryThrows_DisplaysError() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            StatLineInfantry infantry = createInfantry();

            context.viewModel().getStatLines().add(infantry);
            context.viewModel().selectStatLine(infantry);

            org.mockito.Mockito.doThrow(
                    new RuntimeException("Database error")
            ).when(context.repository()).delete(infantry);

            invokeHandler(context.controller(), "handleDelete");

            assertEquals(
                    "Unable to delete StatLine: Database error",
                    context.viewModel().validationMessageProperty().get()
            );

            assertSame(
                    infantry,
                    context.viewModel().getSelectedStatLine()
            );

            return null;
        });
    }
}
