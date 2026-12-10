package codexbuilder.dao;

import java.util.List;

import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import codexbuilder.model.effects.AbstractEffect;
import codexbuilder.model.options.OptionChoice;
import codexbuilder.model.requirements.AbstractRequirement;
import codexbuilder.repository.OptionRepository;

/**
 * Implementing class for OptionRepository interface
 */
public class OptionDAO implements OptionRepository {

    private final SessionFactory sessionFactory;

    public OptionDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }
	
	@Override
	public List<OptionChoice> findAll() {
    	try (Session session = sessionFactory.openSession()) {
    		List<OptionChoice> options = 
    				session.createQuery(
                     "FROM OptionChoice",
                     OptionChoice.class
             ).getResultList();
    		 
    		 return options;
    	}
	}

	@Override
	public OptionChoice findById(Long id) {
		
        if (id == null) {
            return null;
        }

        try (Session session = sessionFactory.openSession()) {

        	OptionChoice option =
                session.find(OptionChoice.class, id);
        
           
            return option;
        }
        
	}

	@Override
	public OptionChoice save(OptionChoice option) {
    	Transaction transaction = null;
    	
    	try(Session session = sessionFactory.openSession()){
    		transaction = session.beginTransaction();
    		
    		OptionChoice savedOption = session.merge(option);
    		
    		transaction.commit();
    		
    		return savedOption;
    		
    	} catch (RuntimeException e) {
    		if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw e;
    	}
	}

	@Override
	public void delete(OptionChoice option) {
    	Transaction transaction = null;
    	
    	try (Session session = sessionFactory.openSession()){
    		transaction = session.beginTransaction();
    		OptionChoice toDelete =
    			    session.find(OptionChoice.class, option.getId());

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
	public void initializeComponents(OptionChoice option) {
		initializeRequirements(option);
		initializeEffects(option);
	}

	
	private void initializeRequirements(OptionChoice option) {
		
		if (option == null) {
			return;
		}
		
		if (option.getRequirements() != null
		&& !option.getRequirements().isEmpty()
		) {
			// Initialize each
			for (AbstractRequirement req : option.getRequirements()) {
				if (req == null) continue;
				// Else
				Hibernate.initialize(req);
			}
		}
	}
	

	private void initializeEffects(OptionChoice option) {
		if (option == null) {
			return;
		}
		
		if (option.getEffects() != null
		&& !option.getEffects().isEmpty()
		) {
			// Initialize each
			for (AbstractEffect effect : option.getEffects()) {
				if (effect == null) continue;
				// Else
				Hibernate.initialize(effect);
			}
		}
	}

}
