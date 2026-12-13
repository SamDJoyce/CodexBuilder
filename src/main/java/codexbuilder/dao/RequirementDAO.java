package codexbuilder.dao;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import codexbuilder.model.options.OptionChoice;
import codexbuilder.model.options.OptionGroup;
import codexbuilder.model.requirements.AbstractRequirement;
import codexbuilder.repository.RequirementRepository;

/**
 * Implementing class for RequirementRepository interface
 */
public class RequirementDAO implements RequirementRepository{

    private final SessionFactory sessionFactory;

    public RequirementDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }
    
    /**
     * Retrieve all Requirements from the DB
     * 
     * @return	a list of all Requirements in the DB
     */
    @Override
    public List<AbstractRequirement> findAll(){
    	try (Session session = sessionFactory.openSession()) {
    		List<AbstractRequirement> requirements = 
    				session.createQuery(
                     "FROM AbstractRequirement",
                     AbstractRequirement.class
             ).getResultList();
    		 
    		 requirements.forEach(this::initializeWargear);
    		 return requirements;
    	}
    }
    
    /**
     * Retrieve a Requirement from the DB by its ID
     * 
     * @param id	Requirement ID
     * @return		the Requirement matching the provided ID
     */
    @Override
    public AbstractRequirement findById(Long id) {

        if (id == null) {
            return null;
        }

        try (Session session = sessionFactory.openSession()) {

            AbstractRequirement req =
                session.find(AbstractRequirement.class, id);
            
            if (req != null) {
            	initializeWargear(req);
            }
           
            return req;
        }
    }
    
    /**
     * Save a Requirement to the DB
     * 
     * @param req	the Requirement to be saved
     * @return		the Requirement as saved in the DB
     */
    @Override
    public AbstractRequirement save(AbstractRequirement req) {
    	Transaction transaction = null;
    	
    	try(Session session = sessionFactory.openSession()){
    		transaction = session.beginTransaction();
    		
    		AbstractRequirement savedReq = session.merge(req);
    		initializeWargear(savedReq);
    		
    		transaction.commit();
    		
    		return savedReq;
    		
    	} catch (RuntimeException e) {
    		if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw e;
    	}
    }
    
    /**
     * Delete a Requirement from the DB
     * 
     * @param req	The Requirement to be deleted
     */
    @Override
    public void delete(AbstractRequirement req) {
    	Transaction transaction = null;
    	
    	try (Session session = sessionFactory.openSession()){
    		transaction = session.beginTransaction();
    		AbstractRequirement toDelete =
    			    session.find(AbstractRequirement.class, req.getId());

    			if (toDelete != null) {
    			    session.remove(toDelete);
    			}
    		transaction.commit();
    		
    	} catch (RuntimeException e) {
    		if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            throw e;
    	}
    }
    
    @Override
    public void initializeWargear(AbstractRequirement req) {

        if (req == null) {
            return;
        }

        if (req.getBlockingGear() != null) {
            Hibernate.initialize(req.getBlockingGear());
        }

        if (req.getRequiredGear() != null) {
            Hibernate.initialize(req.getRequiredGear());
        }

//        ModelDescription model = req.getModel();
//        if (model != null) {
//            Hibernate.initialize(model);
//        }
    }
    
    /**
     * Find all entities that reference a Requirement.
     *
     * @param requirementId ID of the Requirement being checked
     * @return descriptions of entities using the Requirement
     */
    @Override
    public List<String> findUsageDescriptions(Long requirementId) {

        if (requirementId == null) {
            return List.of();
        }

        Set<String> usages = new LinkedHashSet<>();

        try (Session session = sessionFactory.openSession()) {

            // Check OptionChoices
            List<OptionChoice> choices =
                    session.createQuery(
                            "FROM OptionChoice",
                            OptionChoice.class
                    ).getResultList();

            for (OptionChoice choice : choices) {

                Hibernate.initialize(choice.getRequirements());

                boolean isUsed = choice.getRequirements()
                        .stream()
                        .anyMatch(requirement ->
                                requirementId.equals(requirement.getId()));

                if (isUsed) {
                    usages.add("Option Choice " + choice.getName());
                }
            }

            // Check OptionGroups
            List<OptionGroup> groups =
                    session.createQuery(
                            "FROM OptionGroup",
                            OptionGroup.class
                    ).getResultList();

            for (OptionGroup group : groups) {

                Hibernate.initialize(group.getRequirements());

                boolean isUsed = group.getRequirements()
                        .stream()
                        .anyMatch(requirement ->
                                requirementId.equals(requirement.getId()));

                if (isUsed) {
                    usages.add("Option Group " + group.getName());
                }
            }
        }

        return List.copyOf(usages);
    }
    
}
