
package codexbuilder.dao;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import codexbuilder.model.AbstractStatLine;
import codexbuilder.model.ModelDescription;
import codexbuilder.repository.StatLineRepository;

public class StatLineDAO implements StatLineRepository{

    private final SessionFactory sessionFactory;

    public StatLineDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /**
     * Retrieve all StatLines from the DB
     * 
     * @return	a list of all StatLines in the DB
     */
    @Override
    public List<AbstractStatLine> findAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                    "FROM AbstractStatLine",
                    AbstractStatLine.class
            ).list();
        }
    }

    /**
     * Retrieve a StatLine from the DB by its ID
     * 
     * @param id	StatLine ID
     * @return		the StatLine matching the provided ID
     */
    @Override
    public AbstractStatLine findById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            return session.find(AbstractStatLine.class, id);
        }
    }

    /**
     * Save a StatLine to the DB
     * 
     * @param statLine	the StatLine to be saved
     * @return			the StatLine as saved in the DB
     */
    @Override
    public AbstractStatLine save(AbstractStatLine statLine) {
        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            AbstractStatLine savedStatLine = session.merge(statLine);

            transaction.commit();

            return savedStatLine;

        } catch (RuntimeException e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            throw e;
        }
    }

    /**
     * Delete a StatLine from the DB
     * 
     * @param statLine		The StatLine to be deleted
     */
    @Override
    public void delete(AbstractStatLine statLine) {
        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            AbstractStatLine toDelete = session.merge(statLine);
            session.remove(toDelete);

            transaction.commit();

        } catch (RuntimeException e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            throw e;
        }
    }
    
    /**
     * Find all Models that reference a StatLine.
     *
     * @param statLineId ID of the StatLine being checked
     * @return descriptions of Models using the StatLine
     */
    @Override
    public List<String> findUsageDescriptions(Long statLineId) {

        if (statLineId == null) {
            return List.of();
        }

        Set<String> usages = new LinkedHashSet<>();

        try (Session session = sessionFactory.openSession()) {

            List<ModelDescription> models = session.createQuery(
                    "FROM ModelDescription model "
                    + "WHERE model.stats.id = :statLineId",
                    ModelDescription.class
            )
            .setParameter("statLineId", statLineId)
            .getResultList();

            for (ModelDescription model : models) {
                usages.add("Model " + model.getName());
            }
        }

        return List.copyOf(usages);
    }
}
