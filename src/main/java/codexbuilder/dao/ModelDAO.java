
package codexbuilder.dao;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import codexbuilder.model.ModelDescription;
import codexbuilder.model.UnitDescription;
import codexbuilder.repository.ModelRepository;

/**
 * Implementation of ModelRepository.
 */
public class ModelDAO implements ModelRepository {

    private final SessionFactory sessionFactory;

    public ModelDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /**
     * Retrieve all Models from the database.
     *
     * @return all Models
     */
    @Override
    public List<ModelDescription> findAll() {

        try (Session session = sessionFactory.openSession()) {

            List<ModelDescription> models =
                    session.createQuery(
                            "FROM ModelDescription",
                            ModelDescription.class
                    ).getResultList();

            models.forEach(this::initializeAssociations);

            return models;
        }
    }

    /**
     * Retrieve a Model by ID.
     *
     * @param id Model ID
     * @return matching Model, or an empty Optional
     */
    @Override
    public Optional<ModelDescription> findById(Long id) {

        if (id == null) {
            return Optional.empty();
        }

        try (Session session = sessionFactory.openSession()) {

            ModelDescription model =
                    session.find(ModelDescription.class, id);

            if (model != null) {
                initializeAssociations(model);
            }

            return Optional.ofNullable(model);
        }
    }

    /**
     * Save a new or existing Model.
     *
     * @param model Model to save
     * @return persisted Model
     */
    @Override
    public ModelDescription save(ModelDescription model) {

        if (model == null) {
            throw new IllegalArgumentException(
                    "ModelDescription cannot be null."
            );
        }

        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {

            transaction = session.beginTransaction();

            ModelDescription savedModel =
                    session.merge(model);

            initializeAssociations(savedModel);

            transaction.commit();

            return savedModel;

        } catch (RuntimeException e) {

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            throw e;
        }
    }

    /**
     * Delete a Model from the database.
     *
     * @param model Model to delete
     */
    @Override
    public void delete(ModelDescription model) {

        if (model == null || model.getId() == null) {
            return;
        }

        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {

            transaction = session.beginTransaction();

            ModelDescription toDelete =
                    session.find(
                            ModelDescription.class,
                            model.getId()
                    );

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
     * Initialize lazy-loaded associations before
     * the Hibernate session closes.
     *
     * @param model Model to initialize
     */
    private void initializeAssociations(ModelDescription model) {

        if (model == null) {
            return;
        }

        // Initialize StatLine.
        if (model.getStats() != null) {
            Hibernate.initialize(model.getStats());
        }

        // Initialize UnitTypes.
        model.getTypes().size();

        // Initialize Wargear.
        model.getGear().size();
        model.getGear().forEach(Hibernate::initialize);

        // Initialize OptionGroups.
        model.getOptions().size();
        // Initialize OptionGroups and their associations.
        model.getOptions().size();

        model.getOptions().forEach(optionGroup -> {

            Hibernate.initialize(optionGroup);

            // Initialize OptionChoices.
            optionGroup.getChoices().size();

            // Initialize Requirements.
            optionGroup.getRequirements().size();
        });
    }
    
    
    /**
     * Find all Units that reference a Model.
     *
     * @param modelId ID of the Model being checked
     * @return descriptions of Units using the Model
     */
    @Override
    public List<String> findUsageDescriptions(Long modelId) {

        if (modelId == null) {
            return List.of();
        }

        Set<String> usages = new LinkedHashSet<>();

        try (Session session = sessionFactory.openSession()) {

            List<UnitDescription> units = session.createQuery(
                    "SELECT DISTINCT unit "
                    + "FROM UnitDescription unit "
                    + "JOIN unit.models model "
                    + "WHERE model.id = :modelId",
                    UnitDescription.class
            )
            .setParameter("modelId", modelId)
            .getResultList();

            for (UnitDescription unit : units) {
                usages.add("Unit " + unit.getName());
            }
        }

        return List.copyOf(usages);
    }
}
