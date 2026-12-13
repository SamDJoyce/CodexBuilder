
package codexbuilder.controller;

import codexbuilder.model.AbstractStatLine;
import codexbuilder.model.ModelDescription;
import codexbuilder.model.UnitType;
import codexbuilder.model.WargearDescription;
import codexbuilder.model.options.OptionGroup;
import codexbuilder.viewmodel.ModelViewModel;

import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.util.converter.IntegerStringConverter;

public class ModelController {

    private ModelViewModel viewModel;

    @FXML
    private ListView<ModelDescription> existingModelsListView;

    @FXML
    private TextField modelNameField;

    @FXML
    private TextField basePointsField;

    @FXML
    private ListView<AbstractStatLine> statLineListView;

    @FXML
    private ListView<UnitType> unitTypesListView;

    @FXML
    private ListView<WargearDescription> defaultGearListView;

    @FXML
    private ListView<OptionGroup> optionGroupsListView;

    @FXML
    private Label errorLabel;

    @FXML
    private Button deleteModelButton;

    private boolean updatingSelections;

    /**
     * Connect the controller to its ViewModel.
     */
    public void setViewModel(ModelViewModel viewModel) {

        this.viewModel = viewModel;

        initializeView();
    }

    /**
     * Initialize controls and bindings.
     */
    private void initializeView() {

        // Existing Models
        existingModelsListView.setItems(viewModel.getModels());

        existingModelsListView.setCellFactory(listView ->
            new ListCell<ModelDescription>() {
                @Override
                protected void updateItem(
                        ModelDescription model,
                        boolean empty) {

                    super.updateItem(model, empty);

                    if (empty || model == null) {
                        setText(null);
                    } else {
                        setText(model.getName());
                    }
                }
            }
        );

        // StatLines
        statLineListView.setItems(viewModel.getStatLines());

        statLineListView.setCellFactory(listView ->
            new ListCell<AbstractStatLine>() {
                @Override
                protected void updateItem(
                        AbstractStatLine statLine,
                        boolean empty) {

                    super.updateItem(statLine, empty);

                    setText(empty || statLine == null
                            ? null
                            : statLine.getName());
                }
            }
        );

        // Unit Types
        unitTypesListView.getItems().setAll(UnitType.values());

        // Default Wargear
        defaultGearListView.setItems(viewModel.getWargearItems());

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

        // Enable multiple selection for collections.
        unitTypesListView.getSelectionModel()
                .setSelectionMode(
                        javafx.scene.control.SelectionMode.MULTIPLE);

        defaultGearListView.getSelectionModel()
                .setSelectionMode(
                        javafx.scene.control.SelectionMode.MULTIPLE);

        optionGroupsListView.getSelectionModel()
                .setSelectionMode(
                        javafx.scene.control.SelectionMode.MULTIPLE);

        // Bind editable properties.
        modelNameField.textProperty().bindBidirectional(
                viewModel.getName());

        bindBasePointsField();

        errorLabel.textProperty().bind(
                viewModel.getValidationMessage());

        // Disable Delete when no Model is selected.
        deleteModelButton.disableProperty().bind(
                viewModel.getSelectedModel().isNull());

        // Handle Model selection.
        existingModelsListView.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {

                    viewModel.selectModel(newValue);

                    updateSelectionsFromViewModel();
                });

        // Keep the multi-selection controls synchronized.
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

        defaultGearListView.getSelectionModel()
                .getSelectedItems()
                .addListener(
                    (ListChangeListener<WargearDescription>) change -> {

                        if (!updatingSelections) {

                            viewModel.getDefaultGear().clear();

                            viewModel.getDefaultGear().addAll(
                                    defaultGearListView.getSelectionModel()
                                            .getSelectedItems());
                        }
                    }
                );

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

        // Load existing Models.
        try {
            viewModel.loadModels();
        } catch (RuntimeException e) {
            viewModel.getValidationMessage().set(
                    "Unable to load Models: " + e.getMessage());
        }
    }

    /**
     * Bind the integer base points property to its TextField.
     */
    private void bindBasePointsField() {

        TextFormatter<Integer> formatter =
                new TextFormatter<>(
                        new IntegerStringConverter(),
                        0,
                        change -> {

                            String newText =
                                    change.getControlNewText();

                            if (newText.isEmpty()
                                    || newText.matches("\\d+")) {
                                return change;
                            }

                            return null;
                        });

        basePointsField.setTextFormatter(formatter);

        formatter.valueProperty().addListener(
                (observable, oldValue, newValue) -> {

                    viewModel.getBasePoints().set(
                            newValue == null ? 0 : newValue);
                });

        viewModel.getBasePoints().addListener(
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

            defaultGearListView.getSelectionModel().clearSelection();

            for (WargearDescription gear :
                    viewModel.getDefaultGear()) {

                defaultGearListView.getSelectionModel().select(gear);
            }

            optionGroupsListView.getSelectionModel().clearSelection();

            for (OptionGroup group : viewModel.getOptions()) {
                optionGroupsListView.getSelectionModel().select(group);
            }

            // Select the currently assigned StatLine.
            statLineListView.getSelectionModel().select(
                    viewModel.getStats().get());

        } finally {
            updatingSelections = false;
        }
    }

    /**
     * Create a new Model.
     */
    @FXML
    private void handleNew() {

        viewModel.newModel();

        existingModelsListView.getSelectionModel()
                .clearSelection();

        statLineListView.getSelectionModel()
                .clearSelection();

        updateSelectionsFromViewModel();

        clearError();

        modelNameField.requestFocus();
    }

    /**
     * Save a new or existing Model.
     */
    @FXML
    private void handleSave() {

        clearError();

        try {

            // Update the selected StatLine.
            viewModel.getStats().set(
                    statLineListView.getSelectionModel()
                            .getSelectedItem());

            viewModel.saveModel();

            // Select the saved Model.
            existingModelsListView.getSelectionModel().select(
                    viewModel.getSelectedModel().get());

            updateSelectionsFromViewModel();

        } catch (RuntimeException e) {

            if (viewModel.getValidationMessage().get().isBlank()) {
                viewModel.getValidationMessage().set(
                        "Unable to save Model: " + e.getMessage());
            }
        }
    }

    /**
     * Delete the selected Model.
     */
    @FXML
    private void handleDelete() {

        clearError();

        try {

            viewModel.deleteModel();

            existingModelsListView.getSelectionModel()
                    .clearSelection();

            updateSelectionsFromViewModel();

        } catch (IllegalStateException e) {

            viewModel.getValidationMessage().set(e.getMessage());

        } catch (RuntimeException e) {

            viewModel.getValidationMessage().set(
                    "Unable to delete Model: " + e.getMessage()
            );
        }
    }

    private void clearError() {
        viewModel.getValidationMessage().set("");
    }
}
