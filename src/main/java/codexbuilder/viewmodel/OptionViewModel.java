package codexbuilder.viewmodel;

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

public class OptionViewModel {

	// Repository
	private final OptionRepository optionRepo;
	
	// List of Existing Options
	private ObservableList<OptionChoice> options = 
				FXCollections.observableArrayList();
	
	// Currently selected OptionChoice
	private final ObjectProperty<OptionChoice> selectedOption = 
					new SimpleObjectProperty<>();
	
	private final StringProperty validationMessage 
	= new SimpleStringProperty();
	
	// OptionChoice Properties
	private final StringProperty  name   = new SimpleStringProperty();
	private final IntegerProperty points = new SimpleIntegerProperty();
	
	
	// TODO should be a list
	private final ObjectProperty<AbstractRequirement> requirement = 
					new SimpleObjectProperty<>();
	// TODO should be a list
	private final ObjectProperty<AbstractEffect>      effect = 
					new SimpleObjectProperty<>();
	
	// Constructor
	
	public OptionViewModel(OptionRepository optionRepo) {
		this.optionRepo = optionRepo;
	}
	
	// Methods
	
	/**
	 * Load all OptionChoices from the repository
	 */
	public void loadOptions() {
		options.setAll(optionRepo.findAll());
	}
	
	/**
	 * Selected the OptionChoice to be worked on
	 * 
	 * @param option the option choice to be manipulated
	 */
	public void selectOption(OptionChoice option) {
		selectedOption.set(option);
		
		if (option == null) {
			clearFields();
			return;
		}
		
		name.set(option.getName());
		points.set(option.getPoints());
		// TODO adjust to accommodate these being lists
		//requirement.set(option.getRequirements());
		//effect.set(option.getEffects());
		
	}
	
	/**
	 * Clear the form and de-select any existing option
	 */
	public void newOption() {
		selectOption(null);
		clearFields();
	}
	
	/**
	 * Save a new or updated OptionChoice
	 * 
	 * @return	the saved OptionChoice
	 */
	public void saveOption() {
		
		if (name.get() == null
		||  name.get().isBlank()		
		) {
			throw new IllegalArgumentException(
                    "Option name cannot be empty.");
		}
		
		if (points.get() < 0) {
			throw new IllegalArgumentException(
                    "Option points cannot be negative.");
		}
		
		OptionChoice option = selectedOption.get();
		
		// Create a new entity if no existing record is selected
		// TODO adjust this to work with requirement and effect lists
		if (option == null) {
			option = OptionChoice.create(
					name.get().trim(), 
					points.get()
			);
		} else {
			option.setName(name.get().trim());
			option.setPoints(points.get());
		}
		
		// Save and obtain the managed entity return by Hibernate
		OptionChoice savedOption = optionRepo.save(option);
		selectOption(savedOption);
		
		// Update the Obersabel List
		boolean updated = false;
		
		for (int i = 0; i < options.size(); i++) {
			if(options.get(i).getId()
				.equals(savedOption.getId())
			){
				options.set(i, savedOption);
				updated = true;
				break;
			}
		}
		
		if (!updated) {
			options.add(savedOption);
		}
		
	}
	
	/**
	 * Delete an existing OptionChoice
	 * 
	 * @return
	 */
	public boolean deleteOption() {
		OptionChoice option = selectedOption.get();
		if (option == null) {
			return false;
		}
		
		optionRepo.delete(option);
		options.removeIf(
				existingOption ->
					existingOption
						.getId()
						.equals(option.getId())
		);
		
		// Clear selectiona and message
		selectOption(null);
		validationMessage.set("");
		
		return true;
	}
	
	/**
	 * Return the form to a blank state
	 */
	public void clearFields() {
		name.set("");
		points.set(0);
		requirement.set(null);
		effect.set(null);
	}
	
	/**
	 * 
	 */
	public void applyFields(OptionChoice option) {
		option.setName(name.get());
		option.setPoints(points.get());
		// TODO Adjust this to work with lists of effects and requirements
		option.setEffects(null);
		option.setRequirements(null);
	}
	
	// Getters/ Setters
	
	public OptionRepository getRepository() {
		return this.optionRepo;
	}
	
	public ObservableList<OptionChoice> getOptions(){
		return this.options;
	}
	
	public ObjectProperty<OptionChoice> getSelectedOption(){
		return this.selectedOption;
	}
	
	public StringProperty getName() {
		return this.name;
	}
	
	public IntegerProperty getPoints() {
		return this.points;
	}
	
	public ObjectProperty<AbstractRequirement> getRequirement(){
		return this.requirement;
	}
	
	public ObjectProperty<AbstractEffect> getEffect(){
		return this.effect;
	}
}
