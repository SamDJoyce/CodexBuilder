
package codexbuilder.controller;

import java.util.Collections;

import org.hibernate.SessionFactory;

import codexbuilder.config.HibernateUtil;
import codexbuilder.dao.EffectDAO;
import codexbuilder.dao.GroupDAO;
import codexbuilder.dao.ModelDAO;
import codexbuilder.dao.OptionDAO;
import codexbuilder.dao.RequirementDAO;
import codexbuilder.dao.StatLineDAO;
import codexbuilder.dao.UnitDAO;
import codexbuilder.dao.WargearDAO;
import codexbuilder.repository.EffectRepository;
import codexbuilder.repository.GroupRepository;
import codexbuilder.repository.ModelRepository;
import codexbuilder.repository.OptionRepository;
import codexbuilder.repository.RequirementRepository;
import codexbuilder.repository.StatLineRepository;
import codexbuilder.repository.UnitRepository;
import codexbuilder.repository.WargearRepository;
import codexbuilder.viewmodel.EffectViewModel;
import codexbuilder.viewmodel.GroupViewModel;
import codexbuilder.viewmodel.ModelViewModel;
import codexbuilder.viewmodel.OptionViewModel;
import codexbuilder.viewmodel.RequirementViewModel;
import codexbuilder.viewmodel.StatLineViewModel;
import codexbuilder.viewmodel.UnitViewModel;
import codexbuilder.viewmodel.WargearViewModel;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;

public class MainController {

    @FXML
    private WargearController wargearViewController;
    @FXML
    private StatLineController statLineViewController;
    @FXML
    private GroupController groupViewController;
    @FXML 
    private OptionController optionViewController;
    @FXML
    private RequirementController requirementViewController;
    @FXML
    private EffectController effectViewController;
    @FXML
    private ModelController modelViewController;
    @FXML
    private UnitController unitViewController;
    

    private SessionFactory sessionFactory;
    
    // Repositories
    private WargearRepository     	wargearRepository;
    private StatLineRepository 	  	statRepository;
    private RequirementRepository 	reqRepository;
    private EffectRepository		effectRepository;
    private OptionRepository		optionRepository;
    private GroupRepository 		groupRepository;
    private ModelRepository			modelRepo;
    private UnitRepository			unitRepo;
    
    // ViewModels
    private WargearViewModel 	 	wargearViewModel;
    private StatLineViewModel 	 	statViewModel;
    private RequirementViewModel	reqViewModel;
    private EffectViewModel			effectViewModel;
    private OptionViewModel			optionViewModel;
    private GroupViewModel 			groupViewModel;
    private ModelViewModel			modelViewModel;
    private UnitViewModel			unitViewModel;
    
    /**
     * Initializes the main application view and its tab views.
     */
    @FXML
    private void initialize() {
       sessionFactory = HibernateUtil.getSessionFactory();
       initializeWargear();
       initializeStatLines();
       initializeRequirements();
       initializeEffects();
       initializeOptions();
       initializeGroups();
       initializeModels();
       initializeUnits();
    } 
    
    /**
     * Sets up and connects the wargear repository and view model.
     */
    private void initializeWargear() {
        // Create the Wargear repository.
        wargearRepository =
                new WargearDAO(sessionFactory);
        // Create the Wargear ViewModel.
        wargearViewModel =
                new WargearViewModel(wargearRepository);
        // Connect the ViewModel to the Wargear controller.
        wargearViewController.setViewModel(wargearViewModel);
    }
    
    /**
     * Sets up and connects the StatLine repository and view model
     */
    private void initializeStatLines() {
    	// Create the StatLine repository
        statRepository =
            new StatLineDAO(sessionFactory);
        // Create the StatLine viewmodel
        statViewModel =
            new StatLineViewModel(statRepository);
        // Connect the viewmodel to the StatLine controller
        statLineViewController.setViewModel(statViewModel);
    }
    
    /**
     * Sets up and connects the Requirements repository and view model
     */
    private void initializeRequirements() {
    	// Create the Requirement repository
        reqRepository =
                new RequirementDAO(sessionFactory);

        reqViewModel =
                new RequirementViewModel(reqRepository);

        requirementViewController.setViewModel(reqViewModel);

        requirementViewController.setReferenceData(
                wargearViewModel.getWargearItems(),
                FXCollections.observableArrayList()
        );
    }
    
    /**
     * Sets up and connects the Effects repository and view model
     */
    private void initializeEffects() {
    	effectRepository = new EffectDAO(sessionFactory);
    	
    	effectViewModel = new EffectViewModel(effectRepository);
    	
    	// Load previously saved Effects from the database
        effectViewModel.loadEffects();
    	
    	effectViewController.setViewModel(effectViewModel);
    	
    	effectViewController.setReferenceData(
    			wargearViewModel.getWargearItems(),
    			Collections.emptyList()
    	);
    }
    
    /**
     * Sets up and connects the Options repository and ViewModel.
     */
    private void initializeOptions() {

        // Create the Option repository.
        optionRepository = new OptionDAO(sessionFactory);

        // Create the Option ViewModel.
        optionViewModel = new OptionViewModel(optionRepository);

        // Load existing OptionChoices.
        optionViewModel.loadOptions();

        // Connect the ViewModel to the Option controller.
        optionViewController.setViewModel(optionViewModel);

        // Supply available Requirements and Effects.
        optionViewController.setReferenceData(
                reqViewModel.getRequirements(),
                effectViewModel.getEffects()
        );
    }
   
    /**
     * Sets up and connects the OptionGroup repository and ViewModel.
     */
    private void initializeGroups() {

        // Create the Group repository.
        groupRepository = new GroupDAO(sessionFactory);

        // Create the Group ViewModel.
        groupViewModel = new GroupViewModel(groupRepository);

        // Load existing OptionGroups.
        groupViewModel.loadGroups();

        // Connect the ViewModel to the Group controller.
        groupViewController.setViewModel(groupViewModel);

        // Supply the shared Requirements and Options lists.
        groupViewController.setReferenceData(
                reqViewModel.getRequirements(),
                optionViewModel.getOptions()
        );
    }
    
    /**
     * Sets up and connects the model repository and view model
     */
    private void initializeModels() {

        // Create the Model repository.
        modelRepo = new ModelDAO(sessionFactory);

        // Create the Model ViewModel using shared reference lists.
        modelViewModel = new ModelViewModel(
                modelRepo,
                statViewModel.getStatLines(),
                wargearViewModel.getWargearItems(),
                groupViewModel.getGroups()
        );

        // Connect the ViewModel to the Model controller.
        modelViewController.setViewModel(modelViewModel);

        // Refresh Requirement and Effect reference data.
        requirementViewController.setReferenceData(
                wargearViewModel.getWargearItems(),
                modelViewModel.getModels()
        );

        effectViewController.setReferenceData(
                wargearViewModel.getWargearItems(),
                modelViewModel.getModels()
        );
        
        // Refresh Requirement reference data.
        requirementViewController.setReferenceData(
                wargearViewModel.getWargearItems(),
                modelViewModel.getModels()
        );

        // Refresh Effect reference data.
        effectViewController.setReferenceData(
                wargearViewModel.getWargearItems(),
                modelViewModel.getModels()
        );
    }
    
    /**
     * Sets up and connects the Unit repository and view model
     */
    private void initializeUnits() {

        unitRepo= new UnitDAO(sessionFactory);

        unitViewModel = new UnitViewModel(
                unitRepo,
                modelViewModel.getModels(),
                groupViewModel.getGroups()
        );

        unitViewController.setViewModel(unitViewModel);
    }
    



}
