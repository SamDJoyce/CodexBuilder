
package codexbuilder.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import codexbuilder.dao.RequirementDAO;
import codexbuilder.model.requirements.AbstractRequirement;

@ExtendWith(MockitoExtension.class)
class RequirementRepoTest {

    @Mock
    private SessionFactory sessionFactory;

    @Mock
    private Session session;

    @Mock
    private Transaction transaction;

    private RequirementDAO reqRepo;

    @BeforeEach
    void setUp() {
        reqRepo = new RequirementDAO(sessionFactory);
    }

    // --------------------------------------------------
    // findAll()
    // --------------------------------------------------

    @Test
    void findAllReturnsAllRequirements() {
        AbstractRequirement req1 = mock(AbstractRequirement.class);
        AbstractRequirement req2 = mock(AbstractRequirement.class);

        List<AbstractRequirement> expected =
                List.of(req1, req2);

        @SuppressWarnings("unchecked")
        Query<AbstractRequirement> query =
                mock(Query.class);

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.createQuery(
                "FROM AbstractRequirement",
                AbstractRequirement.class
        )).thenReturn(query);

        when(query.getResultList()).thenReturn(expected);

        List<AbstractRequirement> result = reqRepo.findAll();

        assertEquals(2, result.size());
        assertSame(req1, result.get(0));
        assertSame(req2, result.get(1));

        verify(session).close();
    }

    @Test
    void findAllReturnsEmptyListWhenNoRequirementsExist() {
        @SuppressWarnings("unchecked")
        Query<AbstractRequirement> query =
                mock(Query.class);

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.createQuery(
                "FROM AbstractRequirement",
                AbstractRequirement.class
        )).thenReturn(query);

        when(query.getResultList()).thenReturn(List.of());

        List<AbstractRequirement> result = reqRepo.findAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(session).close();
    }

    // --------------------------------------------------
    // findById()
    // --------------------------------------------------

    @Test
    void findByIdReturnsMatchingRequirement() {
        Long id = 1L;
        AbstractRequirement expected =
                mock(AbstractRequirement.class);

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.find(AbstractRequirement.class, id))
                .thenReturn(expected);

        AbstractRequirement result = reqRepo.findById(id);

        assertSame(expected, result);

        verify(session).find(AbstractRequirement.class, id);
        verify(session).close();
    }

    @Test
    void findByIdReturnsNullWhenRequirementDoesNotExist() {
        Long id = 999L;

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.find(AbstractRequirement.class, id))
                .thenReturn(null);

        AbstractRequirement result = reqRepo.findById(id);

        assertNull(result);

        verify(session).find(AbstractRequirement.class, id);
        verify(session).close();
    }

    @Test
    void findByIdReturnsNullWhenIdIsNull() {
        AbstractRequirement result = reqRepo.findById(null);

        assertNull(result);

        verifyNoInteractions(sessionFactory);
    }

    // --------------------------------------------------
    // save()
    // --------------------------------------------------

    @Test
    void saveReturnsSavedRequirementAndCommitsTransaction() {
        AbstractRequirement req =
                mock(AbstractRequirement.class);

        AbstractRequirement savedReq =
                mock(AbstractRequirement.class);

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(session.merge(req)).thenReturn(savedReq);

        AbstractRequirement result = reqRepo.save(req);

        assertSame(savedReq, result);

        verify(session).merge(req);
        verify(transaction).commit();
        verify(session).close();
        verify(transaction, never()).rollback();
    }

    @Test
    void saveRollsBackTransactionWhenMergeFails() {
        AbstractRequirement req =
                mock(AbstractRequirement.class);

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(session.merge(req))
                .thenThrow(new RuntimeException("Database error"));

        when(transaction.isActive()).thenReturn(true);

        assertThrows(
                RuntimeException.class,
                () -> reqRepo.save(req)
        );

        verify(transaction).rollback();
        verify(transaction, never()).commit();
        verify(session).close();
    }

    @Test
    void saveDoesNotRollbackInactiveTransaction() {
        AbstractRequirement req =
                mock(AbstractRequirement.class);

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(session.merge(req))
                .thenThrow(new RuntimeException("Database error"));

        when(transaction.isActive()).thenReturn(false);

        assertThrows(
                RuntimeException.class,
                () -> reqRepo.save(req)
        );

        verify(transaction, never()).rollback();
        verify(transaction, never()).commit();
        verify(session).close();
    }

    // --------------------------------------------------
    // delete()
    // --------------------------------------------------

    @Test
    void deleteRemovesExistingRequirementAndCommits() {
        Long id = 1L;

        AbstractRequirement req =
                mock(AbstractRequirement.class);

        AbstractRequirement toDelete =
                mock(AbstractRequirement.class);

        when(req.getId()).thenReturn(id);

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(session.find(AbstractRequirement.class, id))
                .thenReturn(toDelete);

        reqRepo.delete(req);

        verify(session).find(AbstractRequirement.class, id);
        verify(session).remove(toDelete);
        verify(transaction).commit();
        verify(session).close();
        verify(transaction, never()).rollback();
    }

    @Test
    void deleteDoesNotRemoveAnythingWhenRequirementDoesNotExist() {
        Long id = 999L;

        AbstractRequirement req =
                mock(AbstractRequirement.class);

        when(req.getId()).thenReturn(id);

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(session.find(AbstractRequirement.class, id))
                .thenReturn(null);

        reqRepo.delete(req);

        verify(session).find(AbstractRequirement.class, id);
        verify(session, never()).remove(any());
        verify(transaction).commit();
        verify(session).close();
    }

    @Test
    void deleteRollsBackTransactionWhenDatabaseOperationFails() {
        Long id = 1L;

        AbstractRequirement req =
                mock(AbstractRequirement.class);

        when(req.getId()).thenReturn(id);

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(session.find(AbstractRequirement.class, id))
                .thenThrow(new RuntimeException("Database error"));

        when(transaction.isActive()).thenReturn(true);

        assertThrows(
                RuntimeException.class,
                () -> reqRepo.delete(req)
        );

        verify(transaction).rollback();
        verify(transaction, never()).commit();
        verify(session).close();
    }
}
