
package codexbuilder.dao;

import java.util.List;
import java.util.Optional;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import codexbuilder.model.WargearDescription;
import codexbuilder.repository.WargearRepository;

public class WargearDAO implements WargearRepository{

    private final SessionFactory sessionFactory;

    public WargearDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public List<WargearDescription> findAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                "FROM WargearDescription",
                WargearDescription.class
            ).list();
        }
    }

    @Override
    public Optional<WargearDescription> findById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            return Optional.ofNullable(
                session.get(WargearDescription.class, id)
            );
        }
    }

    @Override
    public WargearDescription save(WargearDescription wargear) {
        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            WargearDescription savedWargear = session.merge(wargear);

            transaction.commit();

            return savedWargear;

        } catch (RuntimeException e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw e;
        }
    }

    @Override
    public void delete(WargearDescription wargear) {
        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            WargearDescription managed = session.merge(wargear);
            session.remove(managed);

            transaction.commit();
        } catch (RuntimeException e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw e;
        }
    }
}
