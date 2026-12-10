package codexbuilder.controller;

import codexbuilder.model.effects.AbstractEffect;
import codexbuilder.model.options.OptionChoice;
import codexbuilder.model.requirements.AbstractRequirement;
import codexbuilder.viewmodel.OptionViewModel;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

public class OptionController {

	private OptionViewModel viewModel;
	
	@FXML
	private ListView<OptionChoice> existingOptionListView;
	
	@FXML
	private TextField optionNameField;
	
	@FXML
	private TextField optionPointsField;
	
	@FXML
	private ComboBox<AbstractRequirement> optionRequirementComboBox; 
	
	@FXML
	private ComboBox<AbstractEffect> optionEffectComboBox;
	
	public void setViewModel(OptionViewModel viewModel) {
		this.viewModel = viewModel;
	}
	
	private void initializeView() {
		// TODO populate Requirement combo box
		
		// TODO populate Effect ComboBox
		
		// TODO set existing OptionChoices
	}
	
	
	
}
