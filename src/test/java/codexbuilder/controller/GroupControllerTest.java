
package codexbuilder.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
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

import codexbuilder.model.options.OptionChoice;
import codexbuilder.model.options.OptionGroup;
import codexbuilder.model.requirements.AbstractRequirement;
import codexbuilder.model.requirements.CharactersOnlyReq;
import codexbuilder.repository.GroupRepository;
import codexbuilder.viewmodel.GroupViewModel;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

class GroupControllerTest {

    private static final String FXML_PATH =
            "/codexbuilder/view/GroupView.fxml";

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

            GroupController controller = loader.getController();

            GroupRepository repository = mock(GroupRepository.class);

            GroupViewModel viewModel =
                    new GroupViewModel(repository);

            ObservableList<AbstractRequirement> requirements =
                    FXCollections.observableArrayList(
                            new CharactersOnlyReq("Characters Only")
                    );

            ObservableList<OptionChoice> options =
                    FXCollections.observableArrayList(
                            new OptionChoice("Sword", 10),
                            new OptionChoice("Axe", 15)
                    );

            controller.setReferenceData(requirements, options);
            controller.setViewModel(viewModel);

            return new TestContext(
                    root,
                    controller,
                    viewModel,
                    repository,
                    requirements,
                    options
            );
        });
    }

    private <T> T getControl(
            GroupController controller,
            String fieldName,
            Class<T> fieldType) {

        try {

            Field field =
                    GroupController.class.getDeclaredField(fieldName);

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
            GroupController controller,
            String methodName) {

        try {

            Method method =
                    GroupController.class.getDeclaredMethod(methodName);

            method.setAccessible(true);
            method.invoke(controller);

        } catch (ReflectiveOperationException ex) {

            throw new RuntimeException(
                    "Unable to invoke controller method: " + methodName,
                    ex
            );
        }
    }

    private record TestContext(
            Parent root,
            GroupController controller,
            GroupViewModel viewModel,
            GroupRepository repository,
            ObservableList<AbstractRequirement> requirements,
            ObservableList<OptionChoice> options
    ) {}

    // ViewModel connection

    @Test
    void setViewModel_RejectsNullViewModel() {

        runOnFXThread(() -> {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(FXML_PATH)
            );

            loader.load();

            GroupController controller = loader.getController();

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

            assertThrows(
                    IllegalStateException.class,
                    () -> context.controller().setViewModel(
                            new GroupViewModel(context.repository())
                    )
            );

            return null;
        });
    }

    @Test
    void setViewModel_BindsInitialValuesToControls() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField nameField = getControl(
                    context.controller(),
                    "groupNameField",
                    TextField.class
            );

            TextField minField = getControl(
                    context.controller(),
                    "minSelectionsField",
                    TextField.class
            );

            TextField maxField = getControl(
                    context.controller(),
                    "maxSelectionsField",
                    TextField.class
            );

            Label errorLabel = getControl(
                    context.controller(),
                    "errorLabel",
                    Label.class
            );

            assertEquals("", nameField.getText());
            assertEquals("0", minField.getText());
            assertEquals("0", maxField.getText());

            assertEquals(
                    context.viewModel().getValidationMessage().get(),
                    errorLabel.getText()
            );

            return null;
        });
    }

    // Reference data

    @Test
    void setReferenceData_SuppliesRequirementsAndOptions() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ListView<AbstractRequirement> requirementList =
                    getControl(
                            context.controller(),
                            "groupRequirementsListView",
                            ListView.class
                    );

            ListView<OptionChoice> optionList =
                    getControl(
                            context.controller(),
                            "groupOptionsListView",
                            ListView.class
                    );

            assertEquals(
                    context.requirements(),
                    requirementList.getItems()
            );

            assertEquals(
                    context.options(),
                    optionList.getItems()
            );

            return null;
        });
    }

    @Test
    void setReferenceData_NullListsAreReplacedWithEmptyLists() {

        runOnFXThread(() -> {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(FXML_PATH)
            );

            loader.load();

            GroupController controller = loader.getController();

            controller.setReferenceData(null, null);

            ListView<AbstractRequirement> requirementList =
                    getControl(
                            controller,
                            "groupRequirementsListView",
                            ListView.class
                    );

            ListView<OptionChoice> optionList =
                    getControl(
                            controller,
                            "groupOptionsListView",
                            ListView.class
                    );

            assertNotNull(requirementList.getItems());
            assertNotNull(optionList.getItems());

            assertTrue(requirementList.getItems().isEmpty());
            assertTrue(optionList.getItems().isEmpty());

            return null;
        });
    }

    @Test
    void setReferenceData_RemovesDeletedChoicesFromSelection() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            OptionChoice choice = context.options().get(0);

            context.viewModel().getOptions().add(choice);

            context.options().remove(choice);

            assertFalse(
                    context.viewModel().getOptions().contains(choice)
            );

            return null;
        });
    }

    @Test
    void setReferenceData_RemovesDeletedRequirementsFromSelection() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            AbstractRequirement requirement =
                    context.requirements().get(0);

            context.viewModel().getRequirements().add(requirement);

            context.requirements().remove(requirement);

            assertFalse(
                    context.viewModel().getRequirements()
                            .contains(requirement)
            );

            return null;
        });
    }

    // Selection synchronization

    @Test
    void selectingGroup_UpdatesViewModelAndFormFields() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            OptionChoice choice = context.options().get(0);

            AbstractRequirement requirement =
                    context.requirements().get(0);

            OptionGroup group = OptionGroup.create(
                    "Weapons",
                    Set.of(choice),
                    Set.of(requirement),
                    1,
                    2
            );

            group.setId(1L);

            context.viewModel().getGroups().add(group);

            ListView<OptionGroup> groupList =
                    getControl(
                            context.controller(),
                            "existingGroupListView",
                            ListView.class
                    );

            groupList.getSelectionModel().select(group);

            assertEquals(
                    group,
                    context.viewModel().getSelectedGroup().get()
            );

            assertEquals(
                    "Weapons",
                    context.viewModel().getName().get()
            );

            assertEquals(
                    "1",
                    getControl(
                            context.controller(),
                            "minSelectionsField",
                            TextField.class
                    ).getText()
            );

            assertEquals(
                    "2",
                    getControl(
                            context.controller(),
                            "maxSelectionsField",
                            TextField.class
                    ).getText()
            );

            assertTrue(
                    context.viewModel().getOptions().contains(choice)
            );

            assertTrue(
                    context.viewModel().getRequirements()
                            .contains(requirement)
            );

            return null;
        });
    }

    @Test
    void editingSelectionFields_UpdatesViewModelProperties() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField minField = getControl(
                    context.controller(),
                    "minSelectionsField",
                    TextField.class
            );

            TextField maxField = getControl(
                    context.controller(),
                    "maxSelectionsField",
                    TextField.class
            );

            minField.setText("2");
            maxField.setText("4");

            assertEquals(2, context.viewModel().getMinSelections().get());
            assertEquals(4, context.viewModel().getMaxSelections().get());

            return null;
        });
    }

    @Test
    void selectionFields_RejectNonNumericInput() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            TextField minField = getControl(
                    context.controller(),
                    "minSelectionsField",
                    TextField.class
            );

            TextField maxField = getControl(
                    context.controller(),
                    "maxSelectionsField",
                    TextField.class
            );

            minField.setText("12");
            maxField.setText("34");

            // TextFormatter should reject non-numeric input.
            minField.replaceText(0, 2, "ab");
            maxField.replaceText(0, 2, "xy");

            assertEquals("12", minField.getText());
            assertEquals("34", maxField.getText());

            return null;
        });
    }

    @Test
    void selectingOptions_UpdatesViewModelOptions() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ListView<OptionChoice> optionList = getControl(
                    context.controller(),
                    "groupOptionsListView",
                    ListView.class
            );

            optionList.getSelectionModel().select(0);
            optionList.getSelectionModel().select(1);

            assertEquals(2, context.viewModel().getOptions().size());

            assertTrue(
                    context.viewModel().getOptions()
                            .containsAll(context.options())
            );

            return null;
        });
    }

    @Test
    void selectingRequirements_UpdatesViewModelRequirements() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            ListView<AbstractRequirement> requirementList =
                    getControl(
                            context.controller(),
                            "groupRequirementsListView",
                            ListView.class
                    );

            requirementList.getSelectionModel().select(0);

            assertTrue(
                    context.viewModel().getRequirements()
                            .contains(context.requirements().get(0))
            );

            return null;
        });
    }

    // New group

    @Test
    void handleNew_ClearsSelectionAndFormFields() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            OptionGroup group = OptionGroup.create(
                    "Weapons",
                    1,
                    2
            );

            group.setId(1L);

            context.viewModel().getGroups().add(group);
            context.viewModel().selectGroup(group);

            invokeHandler(context.controller(), "handleNew");

            assertEquals(
                    null,
                    context.viewModel().getSelectedGroup().get()
            );

            assertEquals("", context.viewModel().getName().get());
            assertEquals(0, context.viewModel().getMinSelections().get());
            assertEquals(0, context.viewModel().getMaxSelections().get());

            ListView<OptionGroup> groupList = getControl(
                    context.controller(),
                    "existingGroupListView",
                    ListView.class
            );

            assertEquals(
                    -1,
                    groupList.getSelectionModel().getSelectedIndex()
            );

            return null;
        });
    }

    // Save

    @Test
    void handleSave_SavesValidGroup() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            when(context.repository().save(any(OptionGroup.class)))
                    .thenAnswer(invocation -> {

                        OptionGroup group = invocation.getArgument(0);
                        group.setId(1L);

                        return group;
                    });

            getControl(
                    context.controller(),
                    "groupNameField",
                    TextField.class
            ).setText("Weapons");

            getControl(
                    context.controller(),
                    "minSelectionsField",
                    TextField.class
            ).setText("1");

            getControl(
                    context.controller(),
                    "maxSelectionsField",
                    TextField.class
            ).setText("2");

            getControl(
                    context.controller(),
                    "groupOptionsListView",
                    ListView.class
            ).getSelectionModel().select(0);

            invokeHandler(context.controller(), "handleSave");

            verify(context.repository()).save(any(OptionGroup.class));

            assertEquals(
                    "Weapons",
                    context.viewModel().getSelectedGroup().get().getName()
            );

            ListView<OptionGroup> groupList = getControl(
                    context.controller(),
                    "existingGroupListView",
                    ListView.class
            );

            assertEquals(
                    context.viewModel().getSelectedGroup().get(),
                    groupList.getSelectionModel().getSelectedItem()
            );

            return null;
        });
    }

    @Test
    void handleSave_DisplaysValidationError() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            invokeHandler(context.controller(), "handleSave");

            Label errorLabel = getControl(
                    context.controller(),
                    "errorLabel",
                    Label.class
            );

            assertEquals(
                    "Group name cannot be empty.",
                    errorLabel.getText()
            );

            verify(context.repository(), never())
                    .save(any(OptionGroup.class));

            return null;
        });
    }

    @Test
    void handleSave_DisplaysRepositoryError() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            when(context.repository().save(any(OptionGroup.class)))
                    .thenThrow(
                            new RuntimeException("Database unavailable")
                    );

            context.viewModel().getName().set("Weapons");
            context.viewModel().getMinSelections().set(1);
            context.viewModel().getMaxSelections().set(1);

            context.viewModel().getOptions()
                    .add(context.options().get(0));

            invokeHandler(context.controller(), "handleSave");

            assertEquals(
                    "Unable to save group: Database unavailable",
                    context.viewModel().getValidationMessage().get()
            );

            return null;
        });
    }

    // Delete

    @Test
    void handleDelete_DeletesSelectedGroup() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            OptionGroup group = OptionGroup.create(
                    "Weapons",
                    1,
                    1
            );

            group.setId(1L);

            context.viewModel().getGroups().add(group);
            context.viewModel().selectGroup(group);

            when(context.repository().findUsageDescriptions(1L))
                    .thenReturn(List.of());

            invokeHandler(context.controller(), "handleDelete");

            verify(context.repository()).delete(group);

            assertFalse(context.viewModel().getGroups().contains(group));

            assertEquals(
                    null,
                    context.viewModel().getSelectedGroup().get()
            );

            return null;
        });
    }

    @Test
    void handleDelete_DisplaysErrorWhenGroupIsInUse() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            OptionGroup group = OptionGroup.create(
                    "Weapons",
                    1,
                    1
            );

            group.setId(1L);

            context.viewModel().getGroups().add(group);
            context.viewModel().selectGroup(group);

            when(context.repository().findUsageDescriptions(1L))
                    .thenReturn(List.of("Model: Space Marine"));

            invokeHandler(context.controller(), "handleDelete");

            assertTrue(
                    context.viewModel().getValidationMessage().get()
                            .contains("Model: Space Marine")
            );

            verify(context.repository(), never()).delete(group);

            return null;
        });
    }

    @Test
    void handleDelete_DisplaysRepositoryError() {

        TestContext context = createContext();

        runOnFXThread(() -> {

            OptionGroup group = OptionGroup.create(
                    "Weapons",
                    1,
                    1
            );

            group.setId(1L);

            context.viewModel().getGroups().add(group);
            context.viewModel().selectGroup(group);

            when(context.repository().findUsageDescriptions(1L))
                    .thenReturn(List.of());

            doThrow(
                    new RuntimeException("Database unavailable")
            ).when(context.repository()).delete(group);

            invokeHandler(context.controller(), "handleDelete");

            assertEquals(
                    "Unable to delete group: Database unavailable",
                    context.viewModel().getValidationMessage().get()
            );

            return null;
        });
    }
}
