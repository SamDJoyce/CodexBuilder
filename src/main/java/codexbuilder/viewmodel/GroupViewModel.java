package codexbuilder.viewmodel;

import java.util.HashSet;
import java.util.List;

import codexbuilder.model.options.OptionChoice;
import codexbuilder.model.options.OptionGroup;
import codexbuilder.model.requirements.AbstractRequirement;
import codexbuilder.repository.GroupRepository;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableSet;

public class GroupViewModel {

	// Repository
	private final GroupRepository groupRepo;
	
	// List of existing Groups
	private final ObservableList<OptionGroup> groups =
            FXCollections.observableArrayList();
	
	// Currently Selected OptionGroup
    private final ObjectProperty<OptionGroup> selectedGroup =
            new SimpleObjectProperty<>();
    
    private final StringProperty validationMessage =
            new SimpleStringProperty("");
    
    // OptionGroup properties
    
    private final StringProperty name = 
    		new SimpleStringProperty("");
    
    private final IntegerProperty minSelections =
    		new SimpleIntegerProperty(0);
    
    private final IntegerProperty maxSelections =
    		new SimpleIntegerProperty(0);
    
    private final ObservableSet<AbstractRequirement> requirements =
            FXCollections.observableSet(new HashSet<>());
    
    private final ObservableSet<OptionChoice> options =
            FXCollections.observableSet(new HashSet<>());
	
	// Constructor
	public GroupViewModel(GroupRepository groupRepo) {
		this.groupRepo = groupRepo;
	}
	
	// Methods
	
	public void loadGroups() {
		groups.setAll(groupRepo.findAll());
	}
	
	public void selectGroup(OptionGroup group) {
		selectedGroup.set(group);
		
		clearFields();
		
		if (group == null) {
			return;
		}
		
		name.set(group.getName());
		minSelections.set(group.getMinSelections());
		maxSelections.set(group.getMaxSelections());
		
		requirements.addAll(group.getRequirements());
		options.addAll(group.getChoices());
	}
	
	public void newGroup() {
		selectGroup(null);
	}
	
	/**
	 * Save a new or existing OptionGroup.
	 */
	public void saveGroup() {

	    validationMessage.set("");

	    // Validate name.
	    if (name.get() == null || name.get().isBlank()) {
	        validationMessage.set(
	                "Group name cannot be empty."
	        );
	        throw new IllegalArgumentException(validationMessage.get());
	    }

	    // Validate minimum selections.
	    if (minSelections.get() < 0) {
	        validationMessage.set(
	                "Minimum selections must be 0 or greater."
	        );
	        throw new IllegalArgumentException(validationMessage.get());
	    }

	    // Validate maximum selections.
	    if (maxSelections.get() < 1) {
	        validationMessage.set(
	                "Maximum selections must be at least 1."
	        );
	        throw new IllegalArgumentException(validationMessage.get());
	    }

	    // Minimum cannot exceed maximum.
	    if (minSelections.get() > maxSelections.get()) {
	        validationMessage.set(
	                "Minimum selections cannot exceed maximum selections."
	        );
	        throw new IllegalArgumentException(validationMessage.get());
	    }

	    // Validate options.
	    if (options.isEmpty()) {
	        validationMessage.set(
	                "Must select at least one Option Choice for a group."
	        );
	        throw new IllegalArgumentException(validationMessage.get());
	    }

	    OptionGroup group = selectedGroup.get();

	    // Create a new entity if necessary.
	    if (group == null) {
	        group = OptionGroup.create(
	                name.get().trim(),
	                minSelections.get(),
	                maxSelections.get()
	        );
	    }

	    // Apply current form values.
	    applyFields(group);

	    // Save the group.
	    OptionGroup savedGroup = groupRepo.save(group);

	    // Update the existing ObservableList.
	    boolean updated = false;

	    for (int i = 0; i < groups.size(); i++) {

	        if (groups.get(i).getId().equals(savedGroup.getId())) {
	            groups.set(i, savedGroup);
	            updated = true;
	            break;
	        }
	    }

	    if (!updated) {
	        groups.add(savedGroup);
	    }

	    // Select the entity returned by Hibernate.
	    selectGroup(savedGroup);
	}
	
	/**
	 * Delete an existing OptionGroup.
	 *
	 * @return true if a group was deleted
	 */
	public boolean deleteGroup() {

	    OptionGroup group = selectedGroup.get();

	    // Null check.
	    if (group == null) {
	        return false;
	    }

	    // Check whether this OptionGroup is referenced by Models or Units.
	    List<String> usages =
	            groupRepo.findUsageDescriptions(group.getId());

	    if (!usages.isEmpty()) {
	        throw new IllegalStateException(
	                "Cannot delete. This Option Group is used in: "
	                + String.join(", ", usages) + "."
	        );
	    }

	    // Delete from DB.
	    groupRepo.delete(group);

	    groups.removeIf(existingGroup ->
	            existingGroup.getId().equals(group.getId())
	    );

	    // Clear selection and form.
	    selectGroup(null);

	    validationMessage.set("");

	    return true;
	}
	
	private void clearFields() {
		name.set("");
		minSelections.set(0);
		maxSelections.set(0);
		
		requirements.clear();
		options.clear();
	}
	
	private void applyFields(OptionGroup group) {
		group.setName(name.get().trim());
		group.setMinSelections(minSelections.get());
		group.setMaxSelections(maxSelections.get());
		
		group.setRequirements(new HashSet<>(requirements));
		group.setChoices(new HashSet<>(options));
	}

	public GroupRepository getGroupRepo() {
		return groupRepo;
	}

	public ObservableList<OptionGroup> getGroups() {
		return groups;
	}

	public ObjectProperty<OptionGroup> getSelectedGroup() {
		return selectedGroup;
	}

	public StringProperty getValidationMessage() {
		return validationMessage;
	}

	public StringProperty getName() {
		return name;
	}

	public IntegerProperty getMinSelections() {
		return minSelections;
	}

	public IntegerProperty getMaxSelections() {
		return maxSelections;
	}

	public ObservableSet<AbstractRequirement> getRequirements() {
		return requirements;
	}

	public ObservableSet<OptionChoice> getOptions() {
		return options;
	}
}
