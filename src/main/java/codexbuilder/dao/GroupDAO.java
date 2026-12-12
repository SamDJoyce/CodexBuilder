package codexbuilder.dao;

import java.util.List;

import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import codexbuilder.model.options.OptionGroup;
import codexbuilder.repository.GroupRepository;

/**
 * Implementation of OptionGroupRepository
 */
public class GroupDAO implements GroupRepository {

    private final SessionFactory sessionFactory;
    
    public GroupDAO(SessionFactory sessionFactory) {
    	this.sessionFactory = sessionFactory;
    }
    
	
	@Override
	public List<OptionGroup> findAll() {
        try (Session session = sessionFactory.openSession()) {

            List<OptionGroup> groups =
                    session.createQuery(
                            "FROM OptionGroup",
                            OptionGroup.class
                    ).getResultList();

            groups.forEach(this::initializeCollections);

            return groups;
        }
	}

	@Override
	public OptionGroup findById(Long id) {
		
       if (id == null) {
            return null;
        }

        try (Session session = sessionFactory.openSession()) {

            OptionGroup group =
                    session.find(OptionGroup.class, id);

            if (group != null) {
                initializeCollections(group);
            }

            return group;
        }
	}

	@Override
	public OptionGroup save(OptionGroup group) {
        if (group == null) {
            throw new IllegalArgumentException(
                    "OptionGroup cannot be null."
            );
        }

        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {

            transaction = session.beginTransaction();

            OptionGroup savedGroup = session.merge(group);

            initializeCollections(savedGroup);

            transaction.commit();

            return savedGroup;

        } catch (RuntimeException e) {

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            throw e;
        }
	}

	@Override
	public void delete(OptionGroup group) {
        if (group == null 
        ||  group.getId() == null
        ) {
            return;
        }

        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {

            transaction = session.beginTransaction();

            OptionGroup toDelete =
                    session.find(OptionGroup.class, group.getId());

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

    /**
     * Initialize lazy-loaded collections before
     * the Hibernate session closes.
     *
     * @param option OptionChoice to initialize
     */
    private void initializeCollections(OptionGroup group) {

    	if (group == null) {
    		return;
    	}
    	
    	// Force initialization of the collections
    	group.getChoices().size();
    	group.getRequirements().size();
    	
    	// Initialize the associated entities
    	group.getChoices().forEach(Hibernate::initialize);
    	group.getRequirements().forEach(Hibernate::initialize);
    }
	
}
