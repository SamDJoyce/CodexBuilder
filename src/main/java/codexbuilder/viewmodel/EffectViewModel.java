package codexbuilder.viewmodel;

import java.util.List;

import codexbuilder.model.ModelDescription;
import codexbuilder.model.UnitType;
import codexbuilder.model.WargearDescription;
import codexbuilder.model.effects.AbstractEffect;
import codexbuilder.model.effects.EffectFactory;
import codexbuilder.repository.EffectRepository;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class EffectViewModel {

	// Repository
	private final EffectRepository effectRepo;
	
	// List of Existing Effects
	private ObservableList<AbstractEffect> effects = 
				FXCollections.observableArrayList();
	
	// Currently Selected Effect
	private final ObjectProperty<AbstractEffect> selectedEffect = 
					new SimpleObjectProperty<>();
	
	// Effect Properties
	private final StringProperty name 	 = new SimpleStringProperty();
	private final StringProperty type 	 = new SimpleStringProperty();
	private final StringProperty newName = new SimpleStringProperty();
	private final StringProperty stat 	 = new SimpleStringProperty();
	private final StringProperty validationMessage 
					= new SimpleStringProperty();
	
	private final IntegerProperty pointsPerModel = new SimpleIntegerProperty();
	private final IntegerProperty modifier 		 = new SimpleIntegerProperty();
	
	private final ObjectProperty<WargearDescription> gear = 
					new SimpleObjectProperty<>();
	private final ObjectProperty<WargearDescription> add = 
					new SimpleObjectProperty<>();
	private final ObjectProperty<WargearDescription> remove = 
					new SimpleObjectProperty<>();
	
	private final ObjectProperty<UnitType> unitType = 
					new SimpleObjectProperty<>();
	
	private final ObjectProperty<ModelDescription> model =
					new SimpleObjectProperty<>();
	private final ObjectProperty<ModelDescription> newModel =
					new SimpleObjectProperty<>();
	private final ObjectProperty<ModelDescription> oldModel = 
					new SimpleObjectProperty<>();
	
	// Constructor
	public EffectViewModel(EffectRepository effectRepository) {
		this.effectRepo = effectRepository;
	}
	
	// Methods
	
	/**
	 * Load all Effects from the effect repository
	 */
	public void loadEffects() {
		effects.setAll(effectRepo.findAll());
	}
	
	/**
	 * Select the Effect to be worked on
	 * 
	 * @param effect the effect to be manipulated
	 */
	public void selectEffect(AbstractEffect effect) {
		selectedEffect.set(effect);
		
		if (effect == null) {
			clearFields();
			return;
		}
		
		name.set(effect.getName());
		type.set(effect.getType());
		newName.set(effect.getNewName());
		stat.set(effect.getStat());
		
		pointsPerModel.set(effect.getPointsPerModel());
		modifier.set(effect.getModifier());
		
		gear.set(effect.getGear());
		add.set(effect.getAdd());
		remove.set(effect.getRemove());
		
		unitType.set(effect.getUnitType());
		
		model.set(effect.getModel());
		newModel.set(effect.getNewModel());
		oldModel.set(effect.getOldModel());
	}
	
	/**
	 * Instance a new Effect based on user selected type
	 * @param type	Variety of Effect to be created
	 */
	public void newEffect (String type) {
		if (type == null) {
			throw new IllegalArgumentException(
						"Effect type cannot be null");
		}
		
		switch (type.toLowerCase()) {
			case "add_gear_to_squad":
			case "add_model":
			case "add_model_type":
			case "add_wargear":
			case "change_model_name":
			case "modify_stat":
			case "remove_wargear":
			case "replace_model":
			case "replace_wargear":
				break;
			default:
				throw new IllegalArgumentException(
						"Unsupported Effect type: " + type
						);
		}
		AbstractEffect newEffect = EffectFactory.create(type.toLowerCase());
		selectEffect(newEffect);
	}
	
	public boolean saveEffect() {
		// Validate there is an Effect present
		if (selectedEffect.get() == null) {
			validationMessage.set("Select or create an Effect first");
			return false;
		}
		// validate a name is present
		if (name.get() == null || name.get().isBlank()) {
			validationMessage.set("An Effect name is required");
			return false;
		}
		// Validate ReplaceModelEffect parameters.
		if ("replace_model".equals(type.get())) {

		    if (oldModel.get() == null) {
		        validationMessage.set(
		                "Select the Model that will be replaced."
		        );
		        return false;
		    }

		    if (newModel.get() == null) {
		        validationMessage.set(
		                "Select the replacement Model."
		        );
		        return false;
		    }

		    if (oldModel.get().equals(newModel.get())) {
		        validationMessage.set(
		                "The replacement Model must be different "
		                + "from the Model being replaced."
		        );
		        return false;
		    }
		}
		// AddModelEffect requires exactly one Model.
		if ("add_model".equals(type.get()) 
		&&  model.get() == null
		) {
		    validationMessage.set(
		            "Select a Model for the Add Model Effect."
		    );
		    return false;
		}
		// Save the Effect to the Repository
		AbstractEffect effect = selectedEffect.get();
		applyFields(effect);
		AbstractEffect savedEffect = effectRepo.save(effect);
		
		selectEffect(savedEffect);
		
        int existingIndex = -1;
        
        for (int i = 0; i < effects.size(); i ++) {
        	if (effects
        			.get(i)
        			.getId()
        			.equals(savedEffect
        					.getId())
        	){
        		existingIndex = i;
        		break;
        	}
        }
        
        if (existingIndex >= 0) {
        	effects.set(existingIndex, savedEffect);
        } else {
        	effects.add(savedEffect);
        }
        
        return true;
	}
	
	public void deleteEffect() {

	    AbstractEffect effect = selectedEffect.get();

	    // Verify an Effect is present
	    if (effect == null) {
	        return;
	    }

	    // Check whether this Effect is used by an Option Choice
	    List<String> usages =
	            effectRepo.findUsageDescriptions(effect.getId());

	    if (!usages.isEmpty()) {
	        throw new IllegalStateException(
	                "Cannot delete. This Effect is used in: "
	                + String.join(", ", usages) + "."
	        );
	    }

	    // Delete the Effect
	    effectRepo.delete(effect);

	    effects.removeIf(
	        existingEffect ->
	            existingEffect.getId().equals(effect.getId())
	    );

	    // Set selection to null
	    selectEffect(null);

	    // Clear the validation message
	    validationMessage.set("");
	}
	
	/**
	 * Clear all form fields of data
	 */
	private void clearFields() {
		name.set("");
		type.set("");
		newName.set("");
		stat.set("");
		
		pointsPerModel.set(0);
		modifier.set(0);
		
		gear.set(null);
		add.set(null);
		remove.set(null);
		
		unitType.set(null);
		
		model.set(null);
		newModel.set(null);
		oldModel.set(null);
	}
	
	/**
	 * Apply values entered in the form fields
	 * to the selected Effect.
	 * @param effect	The Effect to be modified
	 */
	private void applyFields(AbstractEffect effect) {
		effect.setName(name.get());
		effect.setNewName(newName.get());
		effect.setStat(stat.get());
		effect.setPointsPerModel(pointsPerModel.get());
		effect.setModifier(modifier.get());
		effect.setGear(gear.get());
		effect.setAdd(add.get());
		effect.setRemove(remove.get());
		effect.setUnitType(unitType.get());
		effect.setModel(model.get());
		effect.setNewModel(newModel.get());
		effect.setOldModel(oldModel.get());
	}

	// Property Getters
	
	public EffectRepository getEffectRepo() {
		return effectRepo;
	}

	public ObservableList<AbstractEffect> getEffects() {
		return effects;
	}

	public ObjectProperty<AbstractEffect> getSelectedEffect() {
		return selectedEffect;
	}

	public StringProperty getName() {
		return name;
	}

	public StringProperty getType() {
		return type;
	}

	public StringProperty getNewName() {
		return newName;
	}

	public StringProperty getStat() {
		return stat;
	}

	public StringProperty getValidationMessage() {
		return validationMessage;
	}

	public IntegerProperty getPointsPerModel() {
		return pointsPerModel;
	}

	public IntegerProperty getModifier() {
		return modifier;
	}

	public ObjectProperty<WargearDescription> getGear() {
		return gear;
	}

	public ObjectProperty<WargearDescription> getAdd() {
		return add;
	}

	public ObjectProperty<WargearDescription> getRemove() {
		return remove;
	}

	public ObjectProperty<UnitType> getUnitType() {
		return unitType;
	}

	public ObjectProperty<ModelDescription> getModel() {
		return model;
	}

	public ObjectProperty<ModelDescription> getNewModel() {
		return newModel;
	}

	public ObjectProperty<ModelDescription> getOldModel() {
		return oldModel;
	}
}
