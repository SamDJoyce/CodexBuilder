package codexbuilder.controller;

import java.util.Collection;

import codexbuilder.model.ModelDescription;
import codexbuilder.model.UnitType;
import codexbuilder.model.WargearDescription;
import codexbuilder.model.effects.AbstractEffect;
import codexbuilder.viewmodel.EffectViewModel;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.util.Callback;

public class EffectController {

    private EffectViewModel viewModel;

    private boolean updatingEffectType = false;

    // Existing Effects
    @FXML private ListView<AbstractEffect> existingEffectsListView;

    // Common Effect Properties
    @FXML private TextField effectNameField;
    @FXML private ComboBox<String> effectTypeComboBox;

    // Effect Parameters
    @FXML private ComboBox<WargearDescription> gearComboBox;
    @FXML private TextField pointsPerModelField;

    @FXML private ComboBox<ModelDescription> modelComboBox;
    @FXML private ComboBox<UnitType> unitTypeComboBox;

    @FXML private TextField newNameField;
    @FXML private TextField statField;
    @FXML private TextField modifierField;

    @FXML private ComboBox<WargearDescription> removeComboBox;
    @FXML private ComboBox<WargearDescription> addComboBox;

    @FXML private ComboBox<ModelDescription> newModelComboBox;
    @FXML private ComboBox<ModelDescription> oldModelComboBox;

    // Dynamic Parameter Rows
    @FXML private HBox gearRow;
    @FXML private HBox pointsPerModelRow;
    @FXML private HBox modelRow;
    @FXML private HBox unitTypeRow;
    @FXML private HBox newNameRow;
    @FXML private HBox statRow;
    @FXML private HBox modifierRow;
    @FXML private HBox removeRow;
    @FXML private HBox addRow;
    @FXML private HBox newModelRow;
    @FXML private HBox oldModelRow;

    // Other Controls
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {

        // Effect types
        effectTypeComboBox.setItems(FXCollections.observableArrayList(
                "add_gear_to_squad",
                "add_model",
                "add_model_type",
                "add_wargear",
                "change_model_name",
                "modify_stat",
                "remove_wargear",
                "replace_model",
                "replace_wargear"
        ));
        configureEffectTypeComboBox();

        // Unit types
        unitTypeComboBox.setItems(
                FXCollections.observableArrayList(UnitType.values())
        );

        // Display Effect names in the existing Effects list
        existingEffectsListView.setCellFactory(listView ->
            new ListCell<AbstractEffect>() {
                @Override
                protected void updateItem(AbstractEffect effect, boolean empty) {
                    super.updateItem(effect, empty);

                    if (empty || effect == null) {
                        setText(null);
                    } else {
                        setText(effect.getName());
                    }
                }
            }
        );

        // Selecting an Effect loads its properties into the ViewModel
        existingEffectsListView.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldEffect, newEffect) -> {
                    if (viewModel != null) {
                        updatingEffectType = true;

                        try {
                            viewModel.selectEffect(newEffect);
                            updateEffectRows();
                        } finally {
                            updatingEffectType = false;
                        }
                    }
                });

        // Only allow integer values in the numeric fields
        pointsPerModelField.setTextFormatter(
                new javafx.scene.control.TextFormatter<String>(change ->
                        change.getControlNewText().matches("-?\\d*")
                                ? change : null
                )
        );

        modifierField.setTextFormatter(
                new javafx.scene.control.TextFormatter<String>(change ->
                        change.getControlNewText().matches("-?\\d*")
                                ? change : null
                )
        );
    }

    /**
     * Connects this controller to its EffectViewModel.
     */
    public void setViewModel(EffectViewModel viewModel) {

        this.viewModel = viewModel;

        // Common properties
        effectNameField.textProperty()
                .bindBidirectional(viewModel.getName());

        effectTypeComboBox.valueProperty()
                .bindBidirectional(viewModel.getType());

        // Effect parameters
        newNameField.textProperty()
                .bindBidirectional(viewModel.getNewName());

        statField.textProperty()
                .bindBidirectional(viewModel.getStat());

        // Numeric properties
        bindIntegerField(pointsPerModelField,
                viewModel.getPointsPerModel());

        bindIntegerField(modifierField,
                viewModel.getModifier());

        // Wargear properties
        gearComboBox.valueProperty()
                .bindBidirectional(viewModel.getGear());

        addComboBox.valueProperty()
                .bindBidirectional(viewModel.getAdd());

        removeComboBox.valueProperty()
                .bindBidirectional(viewModel.getRemove());

        // Model properties
        modelComboBox.valueProperty()
                .bindBidirectional(viewModel.getModel());

        newModelComboBox.valueProperty()
                .bindBidirectional(viewModel.getNewModel());

        oldModelComboBox.valueProperty()
                .bindBidirectional(viewModel.getOldModel());

        // Unit type
        unitTypeComboBox.valueProperty()
                .bindBidirectional(viewModel.getUnitType());

        // Existing Effects
        existingEffectsListView.setItems(viewModel.getEffects());

        // Display validation messages
        errorLabel.textProperty()
                .bind(viewModel.getValidationMessage());

        // Update parameter rows when the Effect type changes
        viewModel.getType().addListener(
                (observable, oldType, newType) -> updateEffectRows()
        );

        updateEffectRows();
    }

    /**
     * Supplies the reference data used by the parameter ComboBoxes.
     * The Wargear list is shared with WargearViewModel.
     */
    public void setReferenceData(
            ObservableList<WargearDescription> wargear,
            Collection<ModelDescription> models) {

        gearComboBox.setItems(wargear);
        addComboBox.setItems(wargear);
        removeComboBox.setItems(wargear);

        ObservableList<ModelDescription> modelList =
                FXCollections.observableArrayList(models);

        modelComboBox.setItems(modelList);
        newModelComboBox.setItems(modelList);
        oldModelComboBox.setItems(modelList);
    }

    /**
     * Keeps an IntegerProperty synchronized with a TextField.
     */
    private void bindIntegerField(
            TextField field,
            javafx.beans.property.IntegerProperty property) {

        field.setText(String.valueOf(property.get()));

        field.textProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue == null || newValue.isBlank()
                            || "-".equals(newValue)) {
                        property.set(0);
                    } else {
                        try {
                            property.set(Integer.parseInt(newValue));
                        } catch (NumberFormatException e) {
                            errorLabel.setText("Please enter a valid integer.");
                        }
                    }
                }
        );

        property.addListener(
                (observable, oldValue, newValue) -> {
                    String value = String.valueOf(newValue.intValue());

                    if (!field.getText().equals(value)) {
                        field.setText(value);
                    }
                }
        );
    }

    /**
     * Handles selecting an Effect type.
     */
    @FXML
    private void handleEffectTypeChanged() {

        if (updatingEffectType || viewModel == null) {
            return;
        }

        String selectedType = effectTypeComboBox.getValue();

        if (selectedType == null) {
            updateEffectRows();
            return;
        }

        try {
            viewModel.newEffect(selectedType);
            existingEffectsListView.getSelectionModel().clearSelection();
            updateEffectRows();

        } catch (IllegalArgumentException e) {
        	viewModel.getValidationMessage().set(e.getMessage());
        }
    }

    /**
     * Starts creating a new Effect.
     */
    @FXML
    private void handleNew() {

        existingEffectsListView.getSelectionModel().clearSelection();

        updatingEffectType = true;
        effectTypeComboBox.getSelectionModel().clearSelection();
        updatingEffectType = false;

        viewModel.selectEffect(null);

        viewModel.getValidationMessage().set("");
        updateEffectRows();
    }

    /**
     * Saves the currently selected or newly created Effect.
     */
    @FXML
    private void handleSave() {

    	if (viewModel.saveEffect()) {
    	    viewModel.getValidationMessage().set("");
    	}
    }

    /**
     * Deletes the currently selected Effect.
     */
    /**
     * Deletes the currently selected Effect.
     */
    @FXML
    private void handleDelete() {

        if (viewModel.getSelectedEffect().get() == null) {
            return;
        }

        viewModel.getValidationMessage().set("");

        try {

            viewModel.deleteEffect();

            existingEffectsListView.getSelectionModel().clearSelection();
            updateEffectRows();

        } catch (IllegalStateException e) {

            viewModel.getValidationMessage().set(e.getMessage());

        } catch (RuntimeException e) {

            viewModel.getValidationMessage().set(
                    "Unable to delete Effect: " + e.getMessage()
            );
        }
    }

    /**
     * Controls which parameter rows are visible for the selected Effect type.
     */
    private void updateEffectRows() {

        String type = viewModel == null
                ? null
                : viewModel.getType().get();

        // Hide all parameter rows first
        setRowVisible(gearRow, false);
        setRowVisible(pointsPerModelRow, false);
        setRowVisible(modelRow, false);
        setRowVisible(unitTypeRow, false);
        setRowVisible(newNameRow, false);
        setRowVisible(statRow, false);
        setRowVisible(modifierRow, false);
        setRowVisible(removeRow, false);
        setRowVisible(addRow, false);
        setRowVisible(newModelRow, false);
        setRowVisible(oldModelRow, false);

        if (type == null) {
            return;
        }

        switch (type) {

            case "add_gear_to_squad":
                setRowVisible(gearRow, true);
                setRowVisible(pointsPerModelRow, true);
                break;

            case "add_model":
                setRowVisible(modelRow, true);
                break;

            case "add_model_type":
                setRowVisible(unitTypeRow, true);
                break;

            case "add_wargear":
                setRowVisible(gearRow, true);
                break;

            case "change_model_name":
                setRowVisible(newNameRow, true);
                break;

            case "modify_stat":
                setRowVisible(statRow, true);
                setRowVisible(modifierRow, true);
                break;

            case "remove_wargear":
                setRowVisible(removeRow, true);
                break;

            case "replace_wargear":
                setRowVisible(removeRow, true);
                setRowVisible(addRow, true);
                break;

            case "replace_model":
                setRowVisible(newModelRow, true);
                setRowVisible(oldModelRow, true);
                break;

            default:
                break;
        }
    }

    /**
     * Sets both visibility and managed state so hidden rows
     * do not occupy layout space.
     */
    private void setRowVisible(HBox row, boolean visible) {

        row.setVisible(visible);
        row.setManaged(visible);
    }
    
    /**
     * Format the Effect type names to remove underscores
     * and capitalize.
     * @param type	
     * @return		formatted Effect type names
     */
    private String formatEffectType(String type) {
        if (type == null || type.isBlank()) {
            return "";
        }

        String[] words = type.split("_");
        StringBuilder formatted = new StringBuilder();

        for (String word : words) {
            if (formatted.length() > 0) {
                formatted.append(" ");
            }

            formatted.append(
                word.substring(0, 1).toUpperCase()
                    + word.substring(1).toLowerCase()
            );
        }

        return formatted.toString();
    }
    
    private void configureEffectTypeComboBox() {

        Callback<ListView<String>, ListCell<String>> cellFactory =
                listView -> new ListCell<>() {

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(formatEffectType(item));
                }
            }
        };

        effectTypeComboBox.setCellFactory(cellFactory);
        effectTypeComboBox.setButtonCell(cellFactory.call(null));
    }
}