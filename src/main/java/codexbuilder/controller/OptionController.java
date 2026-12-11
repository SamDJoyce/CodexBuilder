
package codexbuilder.controller;

import java.util.Collection;

import codexbuilder.model.effects.AbstractEffect;
import codexbuilder.model.options.OptionChoice;
import codexbuilder.model.requirements.AbstractRequirement;
import codexbuilder.viewmodel.OptionViewModel;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextField;

/**
 * Controller for OptionView.fxml.
 *
 * Handles the JavaFX controls used to create, edit,
 * and delete OptionChoice entities.
 */
public class OptionController {

    private OptionViewModel viewModel;

    @FXML
    private ListView<OptionChoice> existingOptionListView;

    @FXML
    private TextField optionNameField;

    @FXML
    private TextField optionPointsField;

    @FXML
    private ListView<AbstractRequirement> optionRequirementsListView;

    @FXML
    private ListView<AbstractEffect> optionEffectsListView;

    @FXML
    private Label errorLabel;

    private final ObservableList<AbstractRequirement> availableRequirements =
            FXCollections.observableArrayList();

    private final ObservableList<AbstractEffect> availableEffects =
            FXCollections.observableArrayList();

    /**
     * Prevents programmatic control updates from being
     * treated as user input.
     */
    private boolean updatingControls;

    /**
     * Initializes the JavaFX controls.
     */
    @FXML
    private void initialize() {

        // Allow multiple requirements and effects to be selected.
        optionRequirementsListView.getSelectionModel()
                .setSelectionMode(SelectionMode.MULTIPLE);

        optionEffectsListView.getSelectionModel()
                .setSelectionMode(SelectionMode.MULTIPLE);

        optionRequirementsListView.setItems(availableRequirements);
        optionEffectsListView.setItems(availableEffects);

        // Display option names in the existing options list.
        existingOptionListView.setCellFactory(listView ->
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

        // Display requirement names.
        optionRequirementsListView.setCellFactory(listView ->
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

        // Display effect names.
        optionEffectsListView.setCellFactory(listView ->
                new ListCell<>() {
                    @Override
                    protected void updateItem(
                            AbstractEffect effect,
                            boolean empty) {

                        super.updateItem(effect, empty);

                        if (empty || effect == null) {
                            setText(null);
                        } else {
                            setText(effect.getName());
                        }
                    }
                });

        // Handle selection of an existing option.
        existingOptionListView.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldOption, newOption) -> {

                    if (updatingControls || viewModel == null) {
                        return;
                    }

                    viewModel.selectOption(newOption);
                    updateFormFromViewModel();
                });

        // Handle multiple requirement selections.
        optionRequirementsListView.getSelectionModel()
                .getSelectedItems()
                .addListener((ListChangeListener<AbstractRequirement>) change -> {

                    if (updatingControls || viewModel == null) {
                        return;
                    }

                    viewModel.getRequirements().clear();

                    viewModel.getRequirements().addAll(
                            optionRequirementsListView
                                    .getSelectionModel()
                                    .getSelectedItems());
                });

        // Handle multiple effect selections.
        optionEffectsListView.getSelectionModel()
                .getSelectedItems()
                .addListener((ListChangeListener<AbstractEffect>) change -> {

                    if (updatingControls || viewModel == null) {
                        return;
                    }

                    viewModel.getEffects().clear();

                    viewModel.getEffects().addAll(
                            optionEffectsListView
                                    .getSelectionModel()
                                    .getSelectedItems());
                });

        // Restrict points input to non-negative whole numbers.
        optionPointsField.setTextFormatter(
                new javafx.scene.control.TextFormatter<String>(
                        change -> {
                            String newText = change.getControlNewText();

                            if (newText.matches("\\d*")) {
                                return change;
                            }

                            return null;
                        }));

        // Update the ViewModel when the points field changes.
        optionPointsField.textProperty().addListener(
                (observable, oldValue, newValue) -> {

                    if (updatingControls || viewModel == null) {
                        return;
                    }

                    if (newValue == null || newValue.isBlank()) {
                        viewModel.getPoints().set(0);
                        return;
                    }

                    try {
                        viewModel.getPoints().set(
                                Integer.parseInt(newValue));
                    } catch (NumberFormatException ex) {
                        // Ignore invalid intermediate input.
                    }
                });
    }

    /**
     * Supplies the requirements and effects that can be
     * associated with an OptionChoice.
     */
    public void setReferenceData(
            Collection<AbstractRequirement> requirements,
            Collection<AbstractEffect> effects) {

        availableRequirements.setAll(
                requirements == null
                        ? java.util.Collections.emptyList()
                        : requirements);

        availableEffects.setAll(
                effects == null
                        ? java.util.Collections.emptyList()
                        : effects);

        if (viewModel != null) {
            updateFormFromViewModel();
        }
    }

    /**
     * Connects the controller to its ViewModel.
     */
    public void setViewModel(OptionViewModel viewModel) {

        if (viewModel == null) {
            throw new IllegalArgumentException(
                    "OptionViewModel cannot be null.");
        }

        if (this.viewModel != null) {
            throw new IllegalStateException(
                    "OptionViewModel has already been set.");
        }

        this.viewModel = viewModel;

        // Populate the existing options list.
        existingOptionListView.setItems(viewModel.getOptions());

        // Bind the name field.
        optionNameField.textProperty()
                .bindBidirectional(viewModel.getName());

        // Bind the validation message.
        errorLabel.textProperty()
                .bind(viewModel.getValidationMessage());

        // Update the points field when the ViewModel changes.
        viewModel.getPoints().addListener(
                (observable, oldValue, newValue) -> {

                    if (updatingControls) {
                        return;
                    }

                    updatingControls = true;

                    try {
                        optionPointsField.setText(
                                String.valueOf(newValue.intValue()));
                    } finally {
                        updatingControls = false;
                    }
                });

        // Update the selected option when the ViewModel changes.
        viewModel.getSelectedOption().addListener(
                (observable, oldOption, newOption) -> {

                    if (updatingControls) {
                        return;
                    }

                    updatingControls = true;

                    try {
                        if (newOption == null) {
                            existingOptionListView
                                    .getSelectionModel()
                                    .clearSelection();
                        } else {
                            existingOptionListView
                                    .getSelectionModel()
                                    .select(newOption);
                        }
                    } finally {
                        updatingControls = false;
                    }

                    updateFormFromViewModel();
                });

        updateFormFromViewModel();
    }

    /**
     * Updates the form controls using the current ViewModel values.
     */
    private void updateFormFromViewModel() {

        if (viewModel == null) {
            return;
        }

        updatingControls = true;

        try {
            OptionChoice selectedOption =
                    viewModel.getSelectedOption().get();

            if (selectedOption == null) {
                optionNameField.clear();
                optionPointsField.setText("0");

                optionRequirementsListView
                        .getSelectionModel()
                        .clearSelection();

                optionEffectsListView
                        .getSelectionModel()
                        .clearSelection();

                return;
            }

            optionNameField.setText(viewModel.getName().get());

            optionPointsField.setText(
                    String.valueOf(viewModel.getPoints().get()));

            optionRequirementsListView
                    .getSelectionModel()
                    .clearSelection();

            for (AbstractRequirement requirement :
                    viewModel.getRequirements()) {

                optionRequirementsListView
                        .getSelectionModel()
                        .select(requirement);
            }

            optionEffectsListView
                    .getSelectionModel()
                    .clearSelection();

            for (AbstractEffect effect : viewModel.getEffects()) {

                optionEffectsListView
                        .getSelectionModel()
                        .select(effect);
            }

        } finally {
            updatingControls = false;
        }
    }

    /**
     * Creates a new OptionChoice.
     */
    @FXML
    private void handleNew() {

        if (viewModel == null) {
            return;
        }

        viewModel.newOption();

        existingOptionListView
                .getSelectionModel()
                .clearSelection();

        updateFormFromViewModel();

        optionNameField.requestFocus();
    }

    /**
     * Saves the current OptionChoice.
     */
    @FXML
    private void handleSave() {

        if (viewModel == null) {
            return;
        }

        try {
            viewModel.saveOption();

            // Refresh the list selection after saving.
            OptionChoice savedOption =
                    viewModel.getSelectedOption().get();

            if (savedOption != null) {
                existingOptionListView
                        .getSelectionModel()
                        .select(savedOption);
            }

            updateFormFromViewModel();

        } catch (IllegalArgumentException ex) {
            viewModel.getValidationMessage().set(ex.getMessage());

        } catch (RuntimeException ex) {
            viewModel.getValidationMessage().set(
                    "Unable to save option: " + ex.getMessage());
        }
    }

    /**
     * Deletes the currently selected OptionChoice.
     */
    @FXML
    private void handleDelete() {

        if (viewModel == null) {
            return;
        }

        try {
            viewModel.deleteOption();

            existingOptionListView
                    .getSelectionModel()
                    .clearSelection();

            updateFormFromViewModel();

        } catch (RuntimeException ex) {
            viewModel.getValidationMessage().set(
                    "Unable to delete option: " + ex.getMessage());
        }
    }
}
