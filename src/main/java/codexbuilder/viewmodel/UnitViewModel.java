
package codexbuilder.viewmodel;

import java.util.ArrayList;
import java.util.HashSet;

import codexbuilder.model.ModelDescription;
import codexbuilder.model.UnitDescription;
import codexbuilder.model.UnitRole;
import codexbuilder.model.UnitType;
import codexbuilder.model.options.OptionGroup;
import codexbuilder.repository.UnitRepository;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableSet;

public class UnitViewModel {

    // Repository
    private final UnitRepository unitRepo;

    // Shared reference lists
    private final ObservableList<ModelDescription> availableModels;
    private final ObservableList<OptionGroup> groups;

    // List of existing Units
    private final ObservableList<UnitDescription> units =
            FXCollections.observableArrayList();

    // Currently selected Unit
    private final ObjectProperty<UnitDescription> selectedUnit =
            new SimpleObjectProperty<>();

    private final StringProperty validationMessage =
            new SimpleStringProperty("");

    // Unit properties
    private final StringProperty name =
            new SimpleStringProperty("");

    private final IntegerProperty minSize =
            new SimpleIntegerProperty(1);

    private final IntegerProperty maxSize =
            new SimpleIntegerProperty(1);

    private final ObjectProperty<UnitRole> role =
            new SimpleObjectProperty<>();

    // Unit types, option groups, and models
    private final ObservableSet<UnitType> types =
            FXCollections.observableSet(new HashSet<>());

    private final ObservableSet<OptionGroup> options =
            FXCollections.observableSet(new HashSet<>());

    private final ObservableList<ModelDescription> models =
            FXCollections.observableArrayList();

    // Model selected to add to the Unit
    private final ObjectProperty<ModelDescription> modelSelection =
            new SimpleObjectProperty<>();
    
    // Model assigned as the default model to add to the unit
    private final ObjectProperty<ModelDescription> modelToAdd =
            new SimpleObjectProperty<>();

    // Constructor
    public UnitViewModel(
            UnitRepository unitRepo,
            ObservableList<ModelDescription> availableModels,
            ObservableList<OptionGroup> groups) {

        this.unitRepo = unitRepo;
        this.availableModels = availableModels;
        this.groups = groups;
    }

    // Methods

    /**
     * Load all Units from the Unit Repository.
     */
    public void loadUnits() {
        units.setAll(unitRepo.findAll());
    }

    /**
     * Select an existing Unit for editing.
     */
    public void selectUnit(UnitDescription unit) {

        selectedUnit.set(unit);

        clearFields();

        if (unit == null) {
            return;
        }

        name.set(unit.getName());
        minSize.set(unit.getMinSize());
        maxSize.set(unit.getMaxSize());
        role.set(unit.getRole());

        types.addAll(unit.getTypes());
        options.addAll(unit.getOptions());
        models.setAll(unit.getModels());
        modelToAdd.set(unit.getModelToAdd());
    }

    /**
     * Prepare the ViewModel for creating a new Unit.
     */
    public void newUnit() {
        selectUnit(null);
    }

    /**
     * Add the selected Model to the Unit.
     * Multiple instances of the same Model are permitted.
     */
    public void addModel() {

        ModelDescription model = modelSelection.get();

        if (model == null) {
            return;
        }

        models.add(model);

        modelSelection.set(null);
    }

    /**
     * Remove a Model from the Unit.
     */
    public void removeModel(ModelDescription model) {

        if (model == null) {
            return;
        }

        models.remove(model);
    }

    /**
     * Save a new or existing Unit.
     */
    public void saveUnit() {

        validationMessage.set("");

        // Validate name
        if (name.get() == null || name.get().isBlank()) {

            validationMessage.set(
                    "Unit name cannot be empty."
            );

            throw new IllegalArgumentException(
                    validationMessage.get()
            );
        }

        // Validate minimum size
        if (minSize.get() < 1) {

            validationMessage.set(
                    "Minimum unit size must be at least 1."
            );

            throw new IllegalArgumentException(
                    validationMessage.get()
            );
        }

        // Validate maximum size
        if (maxSize.get() < minSize.get()) {

            validationMessage.set(
                    "Maximum unit size cannot be less than minimum unit size."
            );

            throw new IllegalArgumentException(
                    validationMessage.get()
            );
        }

        // Validate role
        if (role.get() == null) {

            validationMessage.set(
                    "A Unit Role must be selected."
            );

            throw new IllegalArgumentException(
                    validationMessage.get()
            );
        }

        // Validate Unit Types
        if (types.isEmpty()) {

            validationMessage.set(
                    "At least one Unit Type must be selected."
            );

            throw new IllegalArgumentException(
                    validationMessage.get()
            );
        }

        // Validate Models
        if (models.isEmpty()) {

            validationMessage.set(
                    "At least one Model must be added to the Unit."
            );

            throw new IllegalArgumentException(
                    validationMessage.get()
            );
        }

        UnitDescription unit = selectedUnit.get();

        // Create a new Unit if none is selected
        if (unit == null) {

            unit = new UnitDescription(
                    name.get().trim(),
                    minSize.get(),
                    maxSize.get(),
                    role.get()
            );
        }

        // Apply current form values
        applyFields(unit);

        // Save and obtain the entity returned by Hibernate
        UnitDescription savedUnit = unitRepo.save(unit);

        // Update the selected Unit
        selectUnit(savedUnit);

        // Update the ObservableList
        boolean updated = false;

        for (int i = 0; i < units.size(); i++) {

            if (units.get(i).getId()
                    .equals(savedUnit.getId())) {

                units.set(i, savedUnit);
                updated = true;
                break;
            }
        }

        // Add a new Unit to the list
        if (!updated) {
            units.add(savedUnit);
        }
    }

    /**
     * Delete the currently selected Unit.
     *
     * @return true if a Unit was deleted,
     *         false if no Unit was selected
     */
    public boolean deleteUnit() {

        UnitDescription unit = selectedUnit.get();

        if (unit == null) {
            return false;
        }

        unitRepo.delete(unit);

        units.removeIf(existingUnit ->
                existingUnit.getId().equals(unit.getId())
        );

        selectUnit(null);

        validationMessage.set("");

        return true;
    }

    /**
     * Clear all editable Unit properties.
     */
    public void clearFields() {

        name.set("");
        minSize.set(1);
        maxSize.set(1);
        role.set(null);

        types.clear();
        options.clear();
        models.clear();

        modelToAdd.set(null);
        modelSelection.set(null);
    }

    /**
     * Apply the current form values to a UnitDescription.
     */
    private void applyFields(UnitDescription unit) {

        unit.setName(name.get().trim());
        unit.setMinSize(minSize.get());
        unit.setMaxSize(maxSize.get());
        unit.setRole(role.get());

        unit.setTypes(new HashSet<>(types));
        unit.setOptions(new HashSet<>(options));
        unit.setModels(new ArrayList<>(models));
        unit.setModelToAdd(modelToAdd.get());
    }

    // Getters / Property Accessors

    public ObservableList<UnitDescription> getUnits() {
        return units;
    }

    public ObjectProperty<UnitDescription> getSelectedUnit() {
        return selectedUnit;
    }

    public StringProperty getName() {
        return name;
    }

    public IntegerProperty getMinSize() {
        return minSize;
    }

    public IntegerProperty getMaxSize() {
        return maxSize;
    }

    public ObjectProperty<UnitRole> getRole() {
        return role;
    }

    public ObservableSet<UnitType> getTypes() {
        return types;
    }

    public ObservableSet<OptionGroup> getOptions() {
        return options;
    }

    public ObservableList<ModelDescription> getModels() {
        return models;
    }

    public ObjectProperty<ModelDescription> getModelSelection(){
    	return modelSelection;
    }
    
    public ObjectProperty<ModelDescription> getModelToAdd() {
        return modelToAdd;
    }

    public StringProperty getValidationMessage() {
        return validationMessage;
    }

    public ObservableList<ModelDescription> getAvailableModels() {
        return availableModels;
    }

    public ObservableList<OptionGroup> getGroups() {
        return groups;
    }
}
