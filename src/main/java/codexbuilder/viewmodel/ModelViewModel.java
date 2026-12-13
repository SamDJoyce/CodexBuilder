
package codexbuilder.viewmodel;

import java.util.HashSet;
import java.util.List;

import codexbuilder.model.AbstractStatLine;
import codexbuilder.model.ModelDescription;
import codexbuilder.model.UnitType;
import codexbuilder.model.WargearDescription;
import codexbuilder.model.options.OptionGroup;
import codexbuilder.repository.ModelRepository;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableSet;

public class ModelViewModel {

    // Repository
    private final ModelRepository modelRepo;

    // Shared reference lists
    private final ObservableList<AbstractStatLine> statLines;
    private final ObservableList<WargearDescription> wargearItems;
    private final ObservableList<OptionGroup> groups;

    // List of existing Models
    private final ObservableList<ModelDescription> models =
            FXCollections.observableArrayList();

    // Currently selected Model
    private final ObjectProperty<ModelDescription> selectedModel =
            new SimpleObjectProperty<>();

    private final StringProperty validationMessage =
            new SimpleStringProperty("");

    // Model properties
    private final StringProperty name =
            new SimpleStringProperty("");

    private final IntegerProperty basePoints =
            new SimpleIntegerProperty(0);

    private final ObjectProperty<AbstractStatLine> stats =
            new SimpleObjectProperty<>();

    // Model types, default gear, and option groups
    private final ObservableSet<UnitType> types =
            FXCollections.observableSet(new HashSet<>());

    private final ObservableSet<WargearDescription> defaultGear =
            FXCollections.observableSet(new HashSet<>());

    private final ObservableSet<OptionGroup> options =
            FXCollections.observableSet(new HashSet<>());

    // Constructor
    public ModelViewModel(
            ModelRepository modelRepo,
            ObservableList<AbstractStatLine> statLines,
            ObservableList<WargearDescription> wargearItems,
            ObservableList<OptionGroup> groups) {

        this.modelRepo = modelRepo;
        this.statLines = statLines;
        this.wargearItems = wargearItems;
        this.groups = groups;
    }

    // Methods

    /**
     * Load all Models from the Model Repository.
     */
    public void loadModels() {
        models.setAll(modelRepo.findAll());
    }

    /**
     * Select an existing Model for editing.
     */
    public void selectModel(ModelDescription model) {

        selectedModel.set(model);

        clearFields();

        if (model == null) {
            return;
        }

        name.set(model.getName());
        basePoints.set(model.getBasePoints());

        stats.set((AbstractStatLine) model.getStats());

        types.addAll(model.getTypes());
        defaultGear.addAll(model.getGear());
        options.addAll(model.getOptions());
    }

    /**
     * Prepare the ViewModel for creating a new Model.
     */
    public void newModel() {
        selectModel(null);
    }

    /**
     * Save a new or existing Model.
     */
    public void saveModel() {

        validationMessage.set("");

        // Validate name
        if (name.get() == null || name.get().isBlank()) {

            validationMessage.set(
                    "Model name cannot be empty."
            );

            throw new IllegalArgumentException(
                    validationMessage.get()
            );
        }

        // Validate points
        if (basePoints.get() < 0) {

            validationMessage.set(
                    "Model points cannot be negative."
            );

            throw new IllegalArgumentException(
                    validationMessage.get()
            );
        }

        // Validate StatLine
        if (stats.get() == null) {

            validationMessage.set(
                    "A StatLine must be selected."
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

        ModelDescription model = selectedModel.get();

        // Create a new Model if none is selected
        if (model == null) {
            model = new ModelDescription(
                    name.get().trim(),
                    basePoints.get(),
                    new HashSet<>(types)
            );
        }

        // Apply current form values
        applyFields(model);

        // Save and obtain the entity returned by Hibernate
        ModelDescription savedModel = modelRepo.save(model);

        // Update the selected Model
        selectModel(savedModel);

        // Update the ObservableList
        boolean updated = false;

        for (int i = 0; i < models.size(); i++) {

            if (models.get(i).getId()
                    .equals(savedModel.getId())) {

                models.set(i, savedModel);
                updated = true;
                break;
            }
        }

        // Add a new Model to the list
        if (!updated) {
            models.add(savedModel);
        }
    }

    /**
     * Delete the currently selected Model.
     *
     * @return true if a Model was deleted,
     *         false if no Model was selected
     */
    public boolean deleteModel() {

        ModelDescription model = selectedModel.get();

        if (model == null) {
            return false;
        }

        // Check whether this Model is referenced by any Units.
        List<String> usages =
                modelRepo.findUsageDescriptions(model.getId());

        if (!usages.isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete. This Model is used in: "
                    + String.join(", ", usages) + "."
            );
        }

        modelRepo.delete(model);

        models.removeIf(existingModel ->
                existingModel.getId().equals(model.getId())
        );

        selectModel(null);

        validationMessage.set("");

        return true;
    }

    /**
     * Clear all editable Model properties.
     */
    public void clearFields() {

        name.set("");
        basePoints.set(0);
        stats.set(null);

        types.clear();
        defaultGear.clear();
        options.clear();
    }

    /**
     * Apply the current form values to a ModelDescription.
     */
    private void applyFields(ModelDescription model) {

        model.setName(name.get().trim());
        model.setBasePoints(basePoints.get());
        model.setStats(stats.get());

        model.setTypes(new HashSet<>(types));
        model.setGear(new HashSet<>(defaultGear));
        model.setOptions(new HashSet<>(options));
    }

    // Getters / Property Accessors

    public ObservableList<ModelDescription> getModels() {
        return models;
    }

    public ObjectProperty<ModelDescription> getSelectedModel() {
        return selectedModel;
    }

    public StringProperty getName() {
        return name;
    }

    public IntegerProperty getBasePoints() {
        return basePoints;
    }

    public ObjectProperty<AbstractStatLine> getStats() {
        return stats;
    }

    public ObservableSet<UnitType> getTypes() {
        return types;
    }

    public ObservableSet<WargearDescription> getDefaultGear() {
        return defaultGear;
    }

    public ObservableSet<OptionGroup> getOptions() {
        return options;
    }

    public StringProperty getValidationMessage() {
        return validationMessage;
    }

    public ObservableList<AbstractStatLine> getStatLines() {
        return statLines;
    }

    public ObservableList<WargearDescription> getWargearItems() {
        return wargearItems;
    }

    public ObservableList<OptionGroup> getGroups() {
        return groups;
    }
}
