
package codexbuilder.dao;

import java.util.List;
import java.util.Optional;

import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import codexbuilder.model.ModelDescription;
import codexbuilder.model.UnitDescription;
import codexbuilder.model.options.OptionGroup;
import codexbuilder.repository.UnitRepository;

/**
 * Implementation of UnitRepository.
 */
public class UnitDAO implements UnitRepository {

    private final SessionFactory sessionFactory;

    public UnitDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /**
     * Retrieve all Units from the database.
     *
     * @return all Units
     */
    @Override
    public List<UnitDescription> findAll() {

        try (Session session = sessionFactory.openSession()) {

            List<UnitDescription> units =
                    session.createQuery(
                            "FROM UnitDescription",
                            UnitDescription.class
                    ).getResultList();

            units.forEach(this::initializeAssociations);

            return units;
        }
    }

    /**
     * Retrieve a Unit by ID.
     *
     * @param id Unit ID
     * @return matching Unit, or Optional.empty()
     */
    @Override
    public Optional<UnitDescription> findById(Long id) {

        if (id == null) {
            return Optional.empty();
        }

        try (Session session = sessionFactory.openSession()) {

            UnitDescription unit =
                    session.find(UnitDescription.class, id);

            if (unit != null) {
                initializeAssociations(unit);
            }

            return Optional.ofNullable(unit);
        }
    }

    /**
     * Save a new or existing Unit.
     *
     * @param unit Unit to save
     * @return persisted Unit
     */
    @Override
    public UnitDescription save(UnitDescription unit) {

        if (unit == null) {
            throw new IllegalArgumentException(
                    "Unit cannot be null."
            );
        }

        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {

            transaction = session.beginTransaction();

            UnitDescription savedUnit = session.merge(unit);

            initializeAssociations(savedUnit);

            transaction.commit();

            return savedUnit;

        } catch (RuntimeException e) {

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            throw e;
        }
    }

    /**
     * Delete a Unit.
     *
     * @param unit Unit to delete
     */
    @Override
    public void delete(UnitDescription unit) {

        if (unit == null || unit.getId() == null) {
            return;
        }

        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {

            transaction = session.beginTransaction();

            UnitDescription toDelete =
                    session.find(UnitDescription.class, unit.getId());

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
     * Initialize lazy-loaded Unit associations before
     * the Hibernate session closes.
     *
     * @param unit Unit to initialize
     */
    private void initializeAssociations(UnitDescription unit) {

        if (unit == null) {
            return;
        }

        // Initialize Unit Types.
        unit.getTypes().size();

        // Initialize the default growth Model.
        if (unit.getModelToAdd() != null) {
            initializeModel(unit.getModelToAdd());
        }
        
        // Initialize Option Groups.
        unit.getOptions().size();

        unit.getOptions().forEach(this::initializeOptionGroup);

        // Initialize Models.
        unit.getModels().size();

        unit.getModels().forEach(this::initializeModel);
    }

    /**
     * Initialize an OptionGroup and its collections.
     *
     * @param group OptionGroup to initialize
     */
    private void initializeOptionGroup(OptionGroup group) {

        if (group == null) {
            return;
        }

        Hibernate.initialize(group);

        group.getChoices().size();
        group.getRequirements().size();

        group.getChoices().forEach(Hibernate::initialize);
        group.getRequirements().forEach(Hibernate::initialize);
    }

    /**
     * Initialize a Model and its associations.
     *
     * @param model ModelDescription to initialize
     */
    private void initializeModel(ModelDescription model) {

        if (model == null) {
            return;
        }

        Hibernate.initialize(model);

        // Initialize StatLine.
        if (model.getStats() != null) {
            Hibernate.initialize(model.getStats());
        }

        // Initialize Unit Types.
        model.getTypes().size();

        // Initialize Default Wargear.
        model.getGear().size();

        model.getGear().forEach(Hibernate::initialize);

        
        
        // Initialize Model Option Groups.
        model.getOptions().size();

        model.getOptions().forEach(this::initializeOptionGroup);
    }
}
