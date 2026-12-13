package codexbuilder.dao;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import codexbuilder.model.ModelDescription;
import codexbuilder.model.UnitDescription;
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
    
    
    /**
     * Find all Models and Units that reference an OptionGroup.
     *
     * @param groupId ID of the OptionGroup being checked
     * @return descriptions of Models and Units using the OptionGroup
     */
    @Override
    public List<String> findUsageDescriptions(Long groupId) {

        if (groupId == null) {
            return List.of();
        }

        Set<String> usages = new LinkedHashSet<>();

        try (Session session = sessionFactory.openSession()) {

            // Find Models referencing this OptionGroup.
            List<ModelDescription> models = session.createQuery(
                    "FROM ModelDescription model "
                    + "JOIN model.options optionGroup "
                    + "WHERE optionGroup.id = :groupId",
                    ModelDescription.class
            )
            .setParameter("groupId", groupId)
            .getResultList();

            for (ModelDescription model : models) {
                usages.add("Model " + model.getName());
            }

            // Find Units referencing this OptionGroup.
            List<UnitDescription> units = session.createQuery(
                    "FROM UnitDescription unit "
                    + "JOIN unit.options optionGroup "
                    + "WHERE optionGroup.id = :groupId",
                    UnitDescription.class
            )
            .setParameter("groupId", groupId)
            .getResultList();

            for (UnitDescription unit : units) {
                usages.add("Unit " + unit.getName());
            }
        }

        return List.copyOf(usages);
    }
	
}
