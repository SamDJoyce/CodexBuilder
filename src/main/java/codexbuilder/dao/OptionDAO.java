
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
import codexbuilder.repository.OptionRepository;

/**
 * Implementation of OptionRepository.
 */
public class OptionDAO implements OptionRepository {

    private final SessionFactory sessionFactory;

    public OptionDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /**
     * Retrieve all OptionChoices from the database.
     *
     * @return all OptionChoices
     */
    @Override
    public List<OptionChoice> findAll() {

        try (Session session = sessionFactory.openSession()) {

            List<OptionChoice> options =
                    session.createQuery(
                            "FROM OptionChoice",
                            OptionChoice.class
                    ).getResultList();

            options.forEach(this::initializeCollections);

            return options;
        }
    }

    /**
     * Retrieve an OptionChoice by ID.
     *
     * @param id OptionChoice ID
     * @return matching OptionChoice, or null
     */
    @Override
    public OptionChoice findById(Long id) {

        if (id == null) {
            return null;
        }

        try (Session session = sessionFactory.openSession()) {

            OptionChoice option =
                    session.find(OptionChoice.class, id);

            if (option != null) {
                initializeCollections(option);
            }

            return option;
        }
    }

    /**
     * Save a new or existing OptionChoice.
     *
     * @param option OptionChoice to save
     * @return persisted OptionChoice
     */
    @Override
    public OptionChoice save(OptionChoice option) {

        if (option == null) {
            throw new IllegalArgumentException(
                    "OptionChoice cannot be null."
            );
        }

        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {

            transaction = session.beginTransaction();

            OptionChoice savedOption = session.merge(option);

            initializeCollections(savedOption);

            transaction.commit();

            return savedOption;

        } catch (RuntimeException e) {

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            throw e;
        }
    }

    /**
     * Delete an OptionChoice.
     *
     * @param option OptionChoice to delete
     */
    @Override
    public void delete(OptionChoice option) {

        if (option == null || option.getId() == null) {
            return;
        }

        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {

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

    /**
     * Initialize lazy-loaded collections before
     * the Hibernate session closes.
     *
     * @param option OptionChoice to initialize
     */
    private void initializeCollections(OptionChoice option) {

        if (option == null) {
            return;
        }

        // Force initialization of the underlying collections.
        option.getRequirements().size();
        option.getEffects().size();

        // Initialize the associated entities.
        option.getRequirements().forEach(Hibernate::initialize);
        option.getEffects().forEach(Hibernate::initialize);
    }
    
    /**
     * Find all OptionGroups that reference an OptionChoice.
     *
     * @param optionId ID of the OptionChoice being checked
     * @return descriptions of OptionGroups using the OptionChoice
     */
    @Override
    public List<String> findUsageDescriptions(Long optionId) {

        if (optionId == null) {
            return List.of();
        }

        Set<String> usages = new LinkedHashSet<>();

        try (Session session = sessionFactory.openSession()) {

            List<OptionGroup> groups = session.createQuery(
                    "SELECT DISTINCT optionGroup "
                    + "FROM OptionGroup optionGroup "
                    + "JOIN optionGroup.choices choice "
                    + "WHERE choice.id = :optionId",
                    OptionGroup.class
            )
            .setParameter("optionId", optionId)
            .getResultList();

            for (OptionGroup group : groups) {
                usages.add("Option Group " + group.getName());
            }
        }

        return List.copyOf(usages);
    }
}
