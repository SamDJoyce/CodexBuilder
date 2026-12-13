
package codexbuilder.controller;

import codexbuilder.model.ModelDescription;
import codexbuilder.model.UnitDescription;
import codexbuilder.model.UnitRole;
import codexbuilder.model.UnitType;
import codexbuilder.model.options.OptionGroup;
import codexbuilder.viewmodel.UnitViewModel;

import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.util.converter.IntegerStringConverter;

public class UnitController {

    private UnitViewModel viewModel;

    @FXML
    private ListView<UnitDescription> existingUnitsListView;

    @FXML
    private TextField unitNameField;

    @FXML
    private TextField minSizeField;

    @FXML
    private TextField maxSizeField;

    @FXML
    private ComboBox<ModelDescription> modelToAddComboBox;
    
    @FXML
    private ComboBox<UnitRole> unitRoleComboBox;

    @FXML
    private ListView<UnitType> unitTypesListView;

    @FXML
    private ListView<OptionGroup> optionGroupsListView;

    @FXML
    private ComboBox<ModelDescription> availableModelsComboBox;

    @FXML
    private ListView<ModelDescription> unitModelsListView;

    @FXML
    private Label errorLabel;

    @FXML
    private Button deleteUnitButton;

    private boolean updatingSelections;

    /**
     * Connect the controller to its ViewModel.
     */
    public void setViewModel(UnitViewModel viewModel) {

        this.viewModel = viewModel;

        initializeView();
    }

    /**
     * Initialize controls and bindings.
     */
    private void initializeView() {

        // Existing Units
        existingUnitsListView.setItems(viewModel.getUnits());

        existingUnitsListView.setCellFactory(listView ->
            new ListCell<UnitDescription>() {
                @Override
                protected void updateItem(
                        UnitDescription unit,
                        boolean empty) {

                    super.updateItem(unit, empty);

                    setText(empty || unit == null
                            ? null
                            : unit.getName());
                }
            }
        );
        // Set available models
        modelToAddComboBox.setItems(viewModel.getAvailableModels());
        // Unit Roles
        unitRoleComboBox.getItems().setAll(UnitRole.values());

        // Unit Types
        unitTypesListView.getItems().setAll(UnitType.values());

        // Option Groups
        optionGroupsListView.setItems(viewModel.getGroups());

        optionGroupsListView.setCellFactory(listView ->
            new ListCell<OptionGroup>() {
                @Override
                protected void updateItem(
                        OptionGroup group,
                        boolean empty) {

                    super.updateItem(group, empty);

                    setText(empty || group == null
                            ? null
                            : group.getName());
                }
            }
        );

        // Available Models
        availableModelsComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) -> {
                    viewModel.getModelSelection().set(newValue);
                });

        availableModelsComboBox.setCellFactory(listView ->
            new ListCell<ModelDescription>() {
                @Override
                protected void updateItem(
                        ModelDescription model,
                        boolean empty) {

                    super.updateItem(model, empty);

                    setText(empty || model == null
                            ? null
                            : model.getName());
                }
            }
        );

        availableModelsComboBox.setButtonCell(
            new ListCell<ModelDescription>() {
                @Override
                protected void updateItem(
                        ModelDescription model,
                        boolean empty) {

                    super.updateItem(model, empty);

                    setText(empty || model == null
                            ? null
                            : model.getName());
                }
            }
        );

        // Unit Models
        unitModelsListView.setItems(viewModel.getModels());

        unitModelsListView.setCellFactory(listView ->
            new ListCell<ModelDescription>() {
                @Override
                protected void updateItem(
                        ModelDescription model,
                        boolean empty) {

                    super.updateItem(model, empty);

                    setText(empty || model == null
                            ? null
                            : model.getName());
                }
            }
        );

        // Enable multiple selection for collections.
        unitTypesListView.getSelectionModel()
                .setSelectionMode(SelectionMode.MULTIPLE);

        optionGroupsListView.getSelectionModel()
                .setSelectionMode(SelectionMode.MULTIPLE);

        // Bind editable properties.
        unitNameField.textProperty().bindBidirectional(
                viewModel.getName());

        bindIntegerField(
                minSizeField,
                viewModel.getMinSize());

        bindIntegerField(
                maxSizeField,
                viewModel.getMaxSize());

        modelToAddComboBox.valueProperty()
        .bindBidirectional(viewModel.getModelToAdd());
        
        unitRoleComboBox.valueProperty().bindBidirectional(
                viewModel.getRole());

        errorLabel.textProperty().bind(
                viewModel.getValidationMessage());

        // Disable Delete when no Unit is selected.
        deleteUnitButton.disableProperty().bind(
                viewModel.getSelectedUnit().isNull());

        // Handle Unit selection.
        existingUnitsListView.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {

                    viewModel.selectUnit(newValue);

                    updateSelectionsFromViewModel();
                });

        // Keep Unit Type selections synchronized.
        unitTypesListView.getSelectionModel()
                .getSelectedItems()
                .addListener((ListChangeListener<UnitType>) change -> {

                    if (!updatingSelections) {

                        viewModel.getTypes().clear();

                        viewModel.getTypes().addAll(
                                unitTypesListView.getSelectionModel()
                                        .getSelectedItems());
                    }
                });

        // Keep Option Group selections synchronized.
        optionGroupsListView.getSelectionModel()
                .getSelectedItems()
                .addListener((ListChangeListener<OptionGroup>) change -> {

                    if (!updatingSelections) {

                        viewModel.getOptions().clear();

                        viewModel.getOptions().addAll(
                                optionGroupsListView.getSelectionModel()
                                        .getSelectedItems());
                    }
                });

        // Keep the selected Model synchronized with the ViewModel.
        availableModelsComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) -> {

                    viewModel.getModelToAdd().set(newValue);
                });

        // Load existing Units.
        try {
            viewModel.loadUnits();
        } catch (RuntimeException e) {
            viewModel.getValidationMessage().set(
                    "Unable to load Units: " + e.getMessage());
        }
    }

    /**
     * Bind an integer property to a TextField.
     * Only non-negative whole numbers are accepted.
     */
    private void bindIntegerField(
            TextField field,
            javafx.beans.property.IntegerProperty property) {

        TextFormatter<Integer> formatter =
                new TextFormatter<>(
                        new IntegerStringConverter(),
                        property.get(),
                        change -> {

                            String newText =
                                    change.getControlNewText();

                            if (newText.isEmpty()
                                    || newText.matches("\\d+")) {
                                return change;
                            }

                            return null;
                        });

        field.setTextFormatter(formatter);

        formatter.valueProperty().addListener(
                (observable, oldValue, newValue) -> {

                    property.set(newValue == null ? 0 : newValue);
                });

        property.addListener(
                (observable, oldValue, newValue) -> {

                    if (newValue.intValue() != formatter.getValue()) {
                        formatter.setValue(newValue.intValue());
                    }
                });
    }

    /**
     * Synchronize multi-selection controls with the ViewModel.
     */
    private void updateSelectionsFromViewModel() {

        updatingSelections = true;

        try {

            unitTypesListView.getSelectionModel().clearSelection();

            for (UnitType type : viewModel.getTypes()) {
                unitTypesListView.getSelectionModel().select(type);
            }

            optionGroupsListView.getSelectionModel().clearSelection();

            for (OptionGroup group : viewModel.getOptions()) {
                optionGroupsListView.getSelectionModel().select(group);
            }

            unitModelsListView.getSelectionModel().clearSelection();

            // Select the first occurrence of each Model.
            // The list itself retains all duplicate entries.
            if (!viewModel.getModels().isEmpty()) {
                unitModelsListView.getSelectionModel().select(0);
            }

        } finally {
            updatingSelections = false;
        }
    }

    /**
     * Create a new Unit.
     */
    @FXML
    private void handleNew() {

        viewModel.newUnit();

        existingUnitsListView.getSelectionModel()
                .clearSelection();

        unitModelsListView.getSelectionModel()
                .clearSelection();

        availableModelsComboBox.getSelectionModel()
                .clearSelection();

        updateSelectionsFromViewModel();

        clearError();

        unitNameField.requestFocus();
    }

    /**
     * Add the selected Model to the Unit.
     * Duplicate Model entries are permitted.
     */
    @FXML
    private void handleAddModel() {

        clearError();

        try {

        	viewModel.getModelSelection().set(
        	        availableModelsComboBox.getValue());

        	viewModel.addModel();

            viewModel.addModel();

            availableModelsComboBox.getSelectionModel()
                    .clearSelection();

        } catch (RuntimeException e) {

            viewModel.getValidationMessage().set(
                    "Unable to add Model: " + e.getMessage());
        }
    }

    /**
     * Remove only the selected occurrence of a Model.
     */
    @FXML
    private void handleRemoveModel() {

        clearError();

        int selectedIndex =
                unitModelsListView.getSelectionModel()
                        .getSelectedIndex();

        if (selectedIndex < 0) {
            return;
        }

        if (selectedIndex < viewModel.getModels().size()) {
            viewModel.getModels().remove(selectedIndex);
        }

        unitModelsListView.getSelectionModel()
                .clearSelection();
    }

    /**
     * Save a new or existing Unit.
     */
    @FXML
    private void handleSave() {

        clearError();

        try {

            viewModel.saveUnit();

            // Select the saved Unit.
            existingUnitsListView.getSelectionModel().select(
                    viewModel.getSelectedUnit().get());

            updateSelectionsFromViewModel();

        } catch (RuntimeException e) {

            if (viewModel.getValidationMessage().get().isBlank()) {
                viewModel.getValidationMessage().set(
                        "Unable to save Unit: " + e.getMessage());
            }
        }
    }

    /**
     * Delete the selected Unit.
     */
    @FXML
    private void handleDelete() {

        clearError();

        try {

            viewModel.deleteUnit();

            existingUnitsListView.getSelectionModel()
                    .clearSelection();

            updateSelectionsFromViewModel();

        } catch (RuntimeException e) {

            viewModel.getValidationMessage().set(
                    "Unable to delete Unit: " + e.getMessage());
        }
    }

    private void clearError() {
        viewModel.getValidationMessage().set("");
    }
}
