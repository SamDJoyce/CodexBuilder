
package codexbuilder.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import codexbuilder.viewmodel.EffectViewModel;
import codexbuilder.viewmodel.GroupViewModel;
import codexbuilder.viewmodel.ModelViewModel;
import codexbuilder.viewmodel.OptionViewModel;
import codexbuilder.viewmodel.RequirementViewModel;
import codexbuilder.viewmodel.StatLineViewModel;
import codexbuilder.viewmodel.UnitViewModel;
import codexbuilder.viewmodel.WargearViewModel;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.TabPane;

class MainControllerTest {

    private static final String FXML_PATH =
            "/codexbuilder/view/MainView.fxml";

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

        org.junit.jupiter.api.Assertions.assertTrue(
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
            org.junit.jupiter.api.Assertions.assertTrue(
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

            MainController controller = loader.getController();

            return new TestContext(root, controller);
        });
    }

    // Reflection helper

    private <T> T getField(
            Object target,
            String fieldName,
            Class<T> fieldType) {

        try {

            Field field =
                    target.getClass().getDeclaredField(fieldName);

            field.setAccessible(true);

            return fieldType.cast(field.get(target));

        } catch (ReflectiveOperationException ex) {

            throw new RuntimeException(
                    "Unable to access field: " + fieldName,
                    ex
            );
        }
    }

    private record TestContext(
            Parent root,
            MainController controller
    ) {}

    // FXML initialization

    @Test
    void loadMainView_InitializesSuccessfully() {

        runOnFXThread(() -> {

            TestContext context = createContext();

            assertNotNull(context.root());
            assertNotNull(context.controller());

            return null;
        });
    }

    @Test
    void initialize_CreatesSessionFactory() {

        runOnFXThread(() -> {

            TestContext context = createContext();

            SessionFactory sessionFactory = getField(
                    context.controller(),
                    "sessionFactory",
                    SessionFactory.class
            );

            assertNotNull(sessionFactory);
            assertEquals(false, sessionFactory.isClosed());

            return null;
        });
    }

    @Test
    void initialize_CreatesAllViewModels() {

        runOnFXThread(() -> {

            TestContext context = createContext();

            MainController controller = context.controller();

            assertNotNull(getField(
                    controller, "wargearViewModel",
                    WargearViewModel.class));

            assertNotNull(getField(
                    controller, "statViewModel",
                    StatLineViewModel.class));

            assertNotNull(getField(
                    controller, "reqViewModel",
                    RequirementViewModel.class));

            assertNotNull(getField(
                    controller, "effectViewModel",
                    EffectViewModel.class));

            assertNotNull(getField(
                    controller, "optionViewModel",
                    OptionViewModel.class));

            assertNotNull(getField(
                    controller, "groupViewModel",
                    GroupViewModel.class));

            assertNotNull(getField(
                    controller, "modelViewModel",
                    ModelViewModel.class));

            assertNotNull(getField(
                    controller, "unitViewModel",
                    UnitViewModel.class));

            return null;
        });
    }

    @Test
    void initialize_ConnectsAllIncludedControllers() {

        runOnFXThread(() -> {

            TestContext context = createContext();

            MainController controller = context.controller();

            assertNotNull(getField(
                    controller, "wargearViewController",
                    WargearController.class));

            assertNotNull(getField(
                    controller, "statLineViewController",
                    StatLineController.class));

            assertNotNull(getField(
                    controller, "requirementViewController",
                    RequirementController.class));

            assertNotNull(getField(
                    controller, "effectViewController",
                    EffectController.class));

            assertNotNull(getField(
                    controller, "optionViewController",
                    OptionController.class));

            assertNotNull(getField(
                    controller, "groupViewController",
                    GroupController.class));

            assertNotNull(getField(
                    controller, "modelViewController",
                    ModelController.class));

            assertNotNull(getField(
                    controller, "unitViewController",
                    UnitController.class));

            return null;
        });
    }

    // Tab layout

    @Test
    void loadMainView_DisplaysAllExpectedTabs() {

        runOnFXThread(() -> {

            TestContext context = createContext();

            TabPane tabPane = (TabPane)
                    context.root().lookup(".tab-pane");

            assertNotNull(tabPane);

            List<String> expectedTabs = List.of(
                    "Wargear",
                    "Units",
                    "Models",
                    "StatLines",
                    "Option groups",
                    "Options",
                    "Requirements",
                    "Effects"
            );

            List<String> actualTabs = tabPane.getTabs()
                    .stream()
                    .map(tab -> tab.getText())
                    .toList();

            assertEquals(expectedTabs, actualTabs);

            return null;
        });
    }

    // Shared reference data

    @Test
    void initialize_ModelViewModelSharesReferenceData() {

        runOnFXThread(() -> {

            MainController controller =
                    createContext().controller();

            WargearViewModel wargearViewModel = getField(
                    controller,
                    "wargearViewModel",
                    WargearViewModel.class
            );

            StatLineViewModel statViewModel = getField(
                    controller,
                    "statViewModel",
                    StatLineViewModel.class
            );

            GroupViewModel groupViewModel = getField(
                    controller,
                    "groupViewModel",
                    GroupViewModel.class
            );

            ModelViewModel modelViewModel = getField(
                    controller,
                    "modelViewModel",
                    ModelViewModel.class
            );

            assertSame(
                    statViewModel.getStatLines(),
                    modelViewModel.getStatLines()
            );

            assertSame(
                    wargearViewModel.getWargearItems(),
                    modelViewModel.getWargearItems()
            );

            assertSame(
                    groupViewModel.getGroups(),
                    modelViewModel.getGroups()
            );

            return null;
        });
    }

    @Test
    void initialize_UnitViewModelSharesReferenceData() {

        runOnFXThread(() -> {

            MainController controller =
                    createContext().controller();

            ModelViewModel modelViewModel = getField(
                    controller,
                    "modelViewModel",
                    ModelViewModel.class
            );

            GroupViewModel groupViewModel = getField(
                    controller,
                    "groupViewModel",
                    GroupViewModel.class
            );

            UnitViewModel unitViewModel = getField(
                    controller,
                    "unitViewModel",
                    UnitViewModel.class
            );

            assertSame(
                    modelViewModel.getModels(),
                    unitViewModel.getAvailableModels()
            );

            assertSame(
                    groupViewModel.getGroups(),
                    unitViewModel.getGroups()
            );

            return null;
        });
    }
}
