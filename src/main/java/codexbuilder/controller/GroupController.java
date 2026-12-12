package codexbuilder.controller;

import codexbuilder.model.options.OptionChoice;
import codexbuilder.model.options.OptionGroup;
import codexbuilder.model.requirements.AbstractRequirement;
import codexbuilder.viewmodel.GroupViewModel;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

public class GroupController {
	
	private GroupViewModel viewModel;
	
	@FXML
	private ListView<OptionGroup> existingGroupListView;
	
	@FXML
	private TextField groupNameField;
	
	@FXML
	private TextField minSelectionsField;
	
	@FXML
	private TextField maxSelectionsField;
	
	@FXML
	private ListView<AbstractRequirement> groupRequirementsListView;
	
	@FXML
	private ListView<OptionChoice> groupOptionsListView;
	
	@FXML
	private Label errorLabel;
	
	private boolean updatingControls;
	
	@FXML void initialize() {
		// TODO
	}
	
	public void setReferenceData(
			ObservableList<AbstractRequirement> requirements,
			ObservableList<OptionChoice> options
	) {
		// TODO
	}
	
	public void setViewModel(GroupViewModel viewModel) {
		// TODO
	}
	
	private void updateFormFromViewModel() {
		// TODO
	}
	
	@FXML
	private void handleNew() {
		// TODO
	}
	
	@FXML
	private void handleSave() {
		// TODO
	}
	
	@FXML
	private void handleDelete() {
		// TODO
	}
	
}
