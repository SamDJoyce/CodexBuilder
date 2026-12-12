package codexbuilder.viewmodel;

import java.util.HashSet;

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
	
	public void SaveGroup() {
		// TODO
	}
	
	public boolean deleteGroup() {
		// TODO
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
}
