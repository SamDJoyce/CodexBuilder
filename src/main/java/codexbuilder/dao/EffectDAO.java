package codexbuilder.dao;

import java.util.List;

import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import codexbuilder.model.effects.AbstractEffect;
import codexbuilder.repository.EffectRepository;

public class EffectDAO implements EffectRepository{
	private final SessionFactory sessionFactory;
	
	public EffectDAO(SessionFactory sessionFactory) {
		this.sessionFactory = sessionFactory;
	}
	
	// CRUD Operations
	
	/**
	 * Retrieve all Effects from the DB
	 * @return	a list of all Effects in the DB
	 */
	@Override
	public List<AbstractEffect> findAll(){
		 try(Session session = sessionFactory.openSession()){
			 List<AbstractEffect> effects = 
					 session.createQuery(
						"FROM AbstractEffect",
						AbstractEffect.class
					).getResultList();
			 effects.forEach(this::initializeWargear);
			 return effects;
		 }
		 
	}
	
	/**
	 * Retrieve an Effect from the DB by its ID
	 * 
	 * @param id	Effect ID
	 * @return		the Effect matching the provided ID
	 */
	@Override
	public AbstractEffect findById(Long id) {
		if (id == null) {
            return null;
        }
		try (Session session = sessionFactory.openSession()) {

            AbstractEffect effect =
                session.find(AbstractEffect.class, id);
            
            if (effect != null) {
            	initializeWargear(effect);
            }
           
            return effect;
        }
		
	}
	
	/**
	 * Save an Effect to the DB
	 * @param effect	The Effect to be saved
	 * @return			The Effect as saved in the DB
	 */
	@Override
	public AbstractEffect save(AbstractEffect effect) {
    	Transaction transaction = null;
    	
    	try(Session session = sessionFactory.openSession()){
    		transaction = session.beginTransaction();
    		
    		AbstractEffect savedEffect= session.merge(effect);
    		initializeWargear(savedEffect);
    
    		transaction.commit();
    		
    		return savedEffect;
    		
    	} catch (RuntimeException e) {
    		if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw e;
    	}
	}
	
	/**
	 * Delete an Effect from the DB
	 * @param effect	Effect to be deleted
	 */
	@Override
    public void delete(AbstractEffect effect) {
    	Transaction transaction = null;
    	
    	try (Session session = sessionFactory.openSession()){
    		transaction = session.beginTransaction();
    		AbstractEffect toDelete =
    			    session.find(AbstractEffect.class, effect.getId());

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
    
    // Initialize Dependencies
	@Override
	public void initializeWargear(AbstractEffect effect) {

	    if (effect == null) {
	        return;
	    }

	    if (effect.getGear() != null) {
	        Hibernate.initialize(effect.getGear());
	    }

	    if (effect.getAdd() != null) {
	        Hibernate.initialize(effect.getAdd());
	    }

	    if (effect.getRemove() != null) {
	        Hibernate.initialize(effect.getRemove());
	    }

	    // Initialize Model associations.
	    if (effect.getModel() != null) {
	        Hibernate.initialize(effect.getModel());
	    }

	    if (effect.getNewModel() != null) {
	        Hibernate.initialize(effect.getNewModel());
	    }

	    if (effect.getOldModel() != null) {
	        Hibernate.initialize(effect.getOldModel());
	    }
	}
    
	/**
	 * Finds the Option Choices that reference an Effect.
	 *
	 * @param effectId ID of the Effect being checked
	 * @return names of Option Choices using the Effect
	 */
	@Override
	public List<String> findUsageDescriptions(Long effectId) {

	    if (effectId == null) {
	        return List.of();
	    }

	    try (Session session = sessionFactory.openSession()) {

	        return session.createQuery(
	                "SELECT DISTINCT choice.name "
	                + "FROM OptionChoice choice "
	                + "JOIN choice.effects effect "
	                + "WHERE effect.id = :effectId "
	                + "ORDER BY choice.name",
	                String.class
	        )
	        .setParameter("effectId", effectId)
	        .getResultList();
	    }
	}
}
