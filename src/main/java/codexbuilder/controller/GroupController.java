
package codexbuilder.controller;

import codexbuilder.model.options.OptionChoice;
import codexbuilder.model.options.OptionGroup;
import codexbuilder.model.requirements.AbstractRequirement;
import codexbuilder.viewmodel.GroupViewModel;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextField;

public class GroupController {

    private GroupViewModel viewModel;

    @FXML
    private ListView<OptionGroup> existingGroupListView;

    @FXML
    private TextField groupNameField;

    @FXML
    private TextField minSelectionsField;

    @FXML
    private TextField maxSelectionsField;

    @FXML
    private ListView<AbstractRequirement> groupRequirementsListView;

    @FXML
    private ListView<OptionChoice> groupOptionsListView;

    @FXML
    private Label errorLabel;

    private boolean updatingControls;

    @FXML
    private void initialize() {

        // Allow multiple requirements and options.
        groupRequirementsListView.getSelectionModel()
                .setSelectionMode(SelectionMode.MULTIPLE);

        groupOptionsListView.getSelectionModel()
                .setSelectionMode(SelectionMode.MULTIPLE);

        // Display group names.
        existingGroupListView.setCellFactory(listView ->
                new ListCell<>() {
                    @Override
                    protected void updateItem(
                            OptionGroup group,
                            boolean empty) {

                        super.updateItem(group, empty);

                        if (empty || group == null) {
                            setText(null);
                        } else {
                            setText(group.getName());
                        }
                    }
                });

        // Display requirement names.
        groupRequirementsListView.setCellFactory(listView ->
                new ListCell<>() {
                    @Override
                    protected void updateItem(
                            AbstractRequirement requirement,
                            boolean empty) {

                        super.updateItem(requirement, empty);

                        if (empty || requirement == null) {
                            setText(null);
                        } else {
                            setText(requirement.getName());
                        }
                    }
                });

        // Display option names and points.
        groupOptionsListView.setCellFactory(listView ->
                new ListCell<>() {
                    @Override
                    protected void updateItem(
                            OptionChoice option,
                            boolean empty) {

                        super.updateItem(option, empty);

                        if (empty || option == null) {
                            setText(null);
                        } else {
                            setText(option.getName()
                                    + " (" + option.getPoints() + " pts)");
                        }
                    }
                });

        // Handle selection of an existing group.
        existingGroupListView.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldGroup, newGroup) -> {

                    if (updatingControls || viewModel == null) {
                        return;
                    }

                    viewModel.selectGroup(newGroup);
                    updateFormFromViewModel();
                });

        // Handle requirement selections.
        groupRequirementsListView.getSelectionModel()
                .getSelectedItems()
                .addListener(
                        (ListChangeListener<AbstractRequirement>) change -> {

                    if (updatingControls || viewModel == null) {
                        return;
                    }

                    viewModel.getRequirements().clear();

                    viewModel.getRequirements().addAll(
                            groupRequirementsListView
                                    .getSelectionModel()
                                    .getSelectedItems()
                    );
                });

        // Handle option selections.
        groupOptionsListView.getSelectionModel()
                .getSelectedItems()
                .addListener(
                        (ListChangeListener<OptionChoice>) change -> {

                    if (updatingControls || viewModel == null) {
                        return;
                    }

                    viewModel.getOptions().clear();

                    viewModel.getOptions().addAll(
                            groupOptionsListView
                                    .getSelectionModel()
                                    .getSelectedItems()
                    );
                });

        // Restrict minimum selections to non-negative integers.
        minSelectionsField.setTextFormatter(
                new javafx.scene.control.TextFormatter<String>(
                        change -> {

                    String newText = change.getControlNewText();

                    if (newText.matches("\\d*")) {
                        return change;
                    }

                    return null;
                }));

        // Restrict maximum selections to non-negative integers.
        maxSelectionsField.setTextFormatter(
                new javafx.scene.control.TextFormatter<String>(
                        change -> {

                    String newText = change.getControlNewText();

                    if (newText.matches("\\d*")) {
                        return change;
                    }

                    return null;
                }));

        // Update the minimum selection property.
        minSelectionsField.textProperty().addListener(
                (observable, oldValue, newValue) -> {

            if (updatingControls || viewModel == null) {
                return;
            }

            viewModel.getMinSelections().set(
                    newValue == null || newValue.isBlank()
                            ? 0
                            : Integer.parseInt(newValue)
            );
        });

        // Update the maximum selection property.
        maxSelectionsField.textProperty().addListener(
                (observable, oldValue, newValue) -> {

            if (updatingControls || viewModel == null) {
                return;
            }

            viewModel.getMaxSelections().set(
                    newValue == null || newValue.isBlank()
                            ? 0
                            : Integer.parseInt(newValue)
            );
        });
    }

    /**
     * Supplies the available requirements and options.
     *
     * The ObservableLists are shared directly so changes
     * in their respective tabs are reflected automatically.
     */
    public void setReferenceData(
            ObservableList<AbstractRequirement> requirements,
            ObservableList<OptionChoice> options) {

        ObservableList<AbstractRequirement> availableRequirements =
                requirements == null
                        ? FXCollections.observableArrayList()
                        : requirements;

        ObservableList<OptionChoice> availableOptions =
                options == null
                        ? FXCollections.observableArrayList()
                        : options;

        groupRequirementsListView.setItems(availableRequirements);
        groupOptionsListView.setItems(availableOptions);

        // Remove deleted requirements from the current selection.
        availableRequirements.addListener(
                (ListChangeListener<AbstractRequirement>) change -> {

            if (viewModel == null) {
                return;
            }

            viewModel.getRequirements().retainAll(
                    availableRequirements
            );
        });

        // Remove deleted options from the current selection.
        availableOptions.addListener(
                (ListChangeListener<OptionChoice>) change -> {

            if (viewModel == null) {
                return;
            }

            viewModel.getOptions().retainAll(
                    availableOptions
            );
        });

        if (viewModel != null) {
            updateFormFromViewModel();
        }
    }

    /**
     * Connects the controller to its ViewModel.
     */
    public void setViewModel(GroupViewModel viewModel) {

        if (viewModel == null) {
            throw new IllegalArgumentException(
                    "GroupViewModel cannot be null."
            );
        }

        if (this.viewModel != null) {
            throw new IllegalStateException(
                    "GroupViewModel has already been set."
            );
        }

        this.viewModel = viewModel;

        // Populate the existing groups list.
        existingGroupListView.setItems(viewModel.getGroups());

        // Bind the group name.
        groupNameField.textProperty()
                .bindBidirectional(viewModel.getName());

        // Bind the validation message.
        errorLabel.textProperty()
                .bind(viewModel.getValidationMessage());

        // Update minimum selection field.
        viewModel.getMinSelections().addListener(
                (observable, oldValue, newValue) -> {

            if (updatingControls) {
                return;
            }

            updatingControls = true;

            try {
                minSelectionsField.setText(
                        String.valueOf(newValue.intValue())
                );
            } finally {
                updatingControls = false;
            }
        });

        // Update maximum selection field.
        viewModel.getMaxSelections().addListener(
                (observable, oldValue, newValue) -> {

            if (updatingControls) {
                return;
            }

            updatingControls = true;

            try {
                maxSelectionsField.setText(
                        String.valueOf(newValue.intValue())
                );
            } finally {
                updatingControls = false;
            }
        });

        // Update selected group in the ListView.
        viewModel.getSelectedGroup().addListener(
                (observable, oldGroup, newGroup) -> {

            if (updatingControls) {
                return;
            }

            updatingControls = true;

            try {
                if (newGroup == null) {
                    existingGroupListView
                            .getSelectionModel()
                            .clearSelection();
                } else {
                    existingGroupListView
                            .getSelectionModel()
                            .select(newGroup);
                }
            } finally {
                updatingControls = false;
            }

            updateFormFromViewModel();
        });

        updateFormFromViewModel();
    }

    /**
     * Updates the controls using the current ViewModel values.
     */
    private void updateFormFromViewModel() {

        if (viewModel == null) {
            return;
        }

        updatingControls = true;

        try {

            OptionGroup selectedGroup =
                    viewModel.getSelectedGroup().get();

            if (selectedGroup == null) {

                groupNameField.clear();
                minSelectionsField.setText("0");
                maxSelectionsField.setText("0");

                groupRequirementsListView
                        .getSelectionModel()
                        .clearSelection();

                groupOptionsListView
                        .getSelectionModel()
                        .clearSelection();

                return;
            }

            groupNameField.setText(viewModel.getName().get());

            minSelectionsField.setText(
                    String.valueOf(viewModel.getMinSelections().get())
            );

            maxSelectionsField.setText(
                    String.valueOf(viewModel.getMaxSelections().get())
            );

            // Restore requirement selections.
            groupRequirementsListView
                    .getSelectionModel()
                    .clearSelection();

            for (AbstractRequirement requirement :
                    viewModel.getRequirements()) {

                groupRequirementsListView
                        .getSelectionModel()
                        .select(requirement);
            }

            // Restore option selections.
            groupOptionsListView
                    .getSelectionModel()
                    .clearSelection();

            for (OptionChoice option : viewModel.getOptions()) {

                groupOptionsListView
                        .getSelectionModel()
                        .select(option);
            }

        } finally {
            updatingControls = false;
        }
    }

    @FXML
    private void handleNew() {

        if (viewModel == null) {
            return;
        }

        viewModel.newGroup();

        existingGroupListView
                .getSelectionModel()
                .clearSelection();

        updateFormFromViewModel();

        groupNameField.requestFocus();
    }

    @FXML
    private void handleSave() {

        if (viewModel == null) {
            return;
        }

        try {

            viewModel.saveGroup();

            OptionGroup savedGroup =
                    viewModel.getSelectedGroup().get();

            if (savedGroup != null) {
                existingGroupListView
                        .getSelectionModel()
                        .select(savedGroup);
            }

            updateFormFromViewModel();

        } catch (IllegalArgumentException ex) {

            viewModel.getValidationMessage().set(ex.getMessage());

        } catch (RuntimeException ex) {

            viewModel.getValidationMessage().set(
                    "Unable to save group: " + ex.getMessage()
            );
        }
    }

    @FXML
    private void handleDelete() {

        if (viewModel == null) {
            return;
        }

        try {

            viewModel.deleteGroup();

            existingGroupListView
                    .getSelectionModel()
                    .clearSelection();

            updateFormFromViewModel();

        } catch (IllegalStateException ex) {

            viewModel.getValidationMessage().set(ex.getMessage());

        } catch (RuntimeException ex) {

            viewModel.getValidationMessage().set(
                    "Unable to delete group: " + ex.getMessage()
            );
        }
    }
}
