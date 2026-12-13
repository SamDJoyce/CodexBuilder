
package codexbuilder.viewmodel;

import java.util.HashSet;
import java.util.List;

import codexbuilder.model.effects.AbstractEffect;
import codexbuilder.model.options.OptionChoice;
import codexbuilder.model.requirements.AbstractRequirement;
import codexbuilder.repository.OptionRepository;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableSet;

public class OptionViewModel {

    // Repository

    private final OptionRepository optionRepo;

    // List of Existing Options

    private final ObservableList<OptionChoice> options =
            FXCollections.observableArrayList();

    // Currently selected OptionChoice

    private final ObjectProperty<OptionChoice> selectedOption =
            new SimpleObjectProperty<>();

    private final StringProperty validationMessage =
            new SimpleStringProperty("");

    // OptionChoice Properties

    private final StringProperty name =
            new SimpleStringProperty("");

    private final IntegerProperty points =
            new SimpleIntegerProperty(0);

    // Associated Requirements and Effects

    private final ObservableSet<AbstractRequirement> requirements =
            FXCollections.observableSet(new HashSet<>());

    private final ObservableSet<AbstractEffect> effects =
            FXCollections.observableSet(new HashSet<>());

    // Constructor

    public OptionViewModel(OptionRepository optionRepo) {
        this.optionRepo = optionRepo;
    }

    // Methods

    /**
     * Load all OptionChoices from the repository.
     */
    public void loadOptions() {
        options.setAll(optionRepo.findAll());
    }

    /**
     * Select the OptionChoice to be worked on.
     *
     * @param option the option choice to be manipulated
     */
    public void selectOption(OptionChoice option) {
        selectedOption.set(option);

        clearFields();

        if (option == null) {
            return;
        }

        name.set(option.getName());
        points.set(option.getPoints());

        requirements.addAll(option.getRequirements());
        effects.addAll(option.getEffects());
    }

    /**
     * Clear the form and deselect any existing option.
     */
    public void newOption() {
        selectOption(null);
    }

    /**
     * Save a new or updated OptionChoice.
     */
    public void saveOption() {

        validationMessage.set("");

        // Validate name.
        if (name.get() == null 
        ||  name.get().isBlank()) {

            validationMessage.set(
                    "Option name cannot be empty."
            );

            throw new IllegalArgumentException(
                    validationMessage.get()
            );
        }

        // Validate points.
        if (points.get() < 0) {

            validationMessage.set(
                    "Option points cannot be negative."
            );

            throw new IllegalArgumentException(
                    validationMessage.get()
            );
        }

        OptionChoice option = selectedOption.get();

        // Create a new entity if no existing record is selected.
        if (option == null) {

            option = OptionChoice.create(
                    name.get().trim(),
                    points.get()
            );
        }

        // Apply the current form values.
        applyFields(option);

        // Save and obtain the entity returned by Hibernate.
        OptionChoice savedOption = optionRepo.save(option);

        // Update the selected option.
        selectOption(savedOption);

        // Update the existing ObservableList.
        boolean updated = false;

        for (int i = 0; i < options.size(); i++) {

            if (options.get(i).getId()
                    .equals(savedOption.getId())) {

                options.set(i, savedOption);
                updated = true;
                break;
            }
        }

        // Add new options to the list.
        if (!updated) {
            options.add(savedOption);
        }
    }

    /**
     * Delete an existing OptionChoice.
     *
     * @return true if an option was deleted,
     *         false if no option was selected
     */
    public boolean deleteOption() {

        OptionChoice option = selectedOption.get();

        if (option == null) {
            return false;
        }

        // Check whether this OptionChoice is referenced by any OptionGroups.
        List<String> usages =
                optionRepo.findUsageDescriptions(option.getId());

        if (!usages.isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete. This Option Choice is used in: "
                    + String.join(", ", usages) + "."
            );
        }

        optionRepo.delete(option);

        options.removeIf(existingOption ->
                existingOption.getId().equals(option.getId())
        );

        // Clear selection and form.
        selectOption(null);

        validationMessage.set("");

        return true;
    }

    /**
     * Return the form to a blank state.
     */
    public void clearFields() {

        name.set("");
        points.set(0);

        requirements.clear();
        effects.clear();
    }

    /**
     * Apply the current form values to an OptionChoice.
     *
     * @param option the OptionChoice to update
     */
    public void applyFields(OptionChoice option) {
    	
    	if (option == null) {
    		throw new IllegalArgumentException(
    				"Option cannot be null."
    				);
    	}
    	
        option.setName(name.get().trim());
        option.setPoints(points.get());

        option.setRequirements(new HashSet<>(requirements));
        option.setEffects(new HashSet<>(effects));
    }

    // Getters / Property Accessors

    public OptionRepository getRepository() {
        return this.optionRepo;
    }

    public ObservableList<OptionChoice> getOptions() {
        return this.options;
    }

    public ObjectProperty<OptionChoice> getSelectedOption() {
        return this.selectedOption;
    }

    public StringProperty getName() {
        return this.name;
    }

    public IntegerProperty getPoints() {
        return this.points;
    }

    public StringProperty getValidationMessage() {
        return this.validationMessage;
    }

    public ObservableSet<AbstractRequirement> getRequirements() {
        return this.requirements;
    }

    public ObservableSet<AbstractEffect> getEffects() {
        return this.effects;
    }
}
