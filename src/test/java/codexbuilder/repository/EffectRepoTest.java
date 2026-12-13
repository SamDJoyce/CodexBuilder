package codexbuilder.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import codexbuilder.dao.EffectDAO;
import codexbuilder.model.effects.AbstractEffect;

@ExtendWith(MockitoExtension.class)
class EffectRepoTest {

    @Mock
    private SessionFactory sessionFactory;

    @Mock
    private Session session;

    @Mock
    private Transaction transaction;

    @Mock
    private Query<AbstractEffect> query;

    @InjectMocks
    private EffectDAO effectRepository;


    // findAll()

    @Test
    void findAllReturnsAllEffects() {
        when(sessionFactory.openSession()).thenReturn(session);

        List<AbstractEffect> effects = List.of(
            mock(AbstractEffect.class),
            mock(AbstractEffect.class)
        );

        when(session.createQuery(
            "FROM AbstractEffect",
            AbstractEffect.class
        )).thenReturn(query);

        when(query.getResultList()).thenReturn(effects);

        List<AbstractEffect> result = effectRepository.findAll();

        assertEquals(2, result.size());
        assertEquals(effects, result);
    }

    @Test
    void findAllReturnsEmptyListWhenNoEffectsExist() {
        when(sessionFactory.openSession()).thenReturn(session);

        when(session.createQuery(
            "FROM AbstractEffect",
            AbstractEffect.class
        )).thenReturn(query);

        when(query.getResultList()).thenReturn(List.of());

        List<AbstractEffect> result = effectRepository.findAll();

        assertTrue(result.isEmpty());
    }


    // findById()

    @Test
    void findByIdReturnsMatchingEffect() {
        when(sessionFactory.openSession()).thenReturn(session);

        Long id = 1L;
        AbstractEffect effect = mock(AbstractEffect.class);

        when(session.find(AbstractEffect.class, id))
            .thenReturn(effect);

        AbstractEffect result = effectRepository.findById(id);

        assertSame(effect, result);
        verify(session).find(AbstractEffect.class, id);
    }

    @Test
    void findByIdReturnsNullWhenEffectDoesNotExist() {
        when(sessionFactory.openSession()).thenReturn(session);

        Long id = 1L;

        when(session.find(AbstractEffect.class, id))
            .thenReturn(null);

        AbstractEffect result = effectRepository.findById(id);

        assertNull(result);
    }

    @Test
    void findByIdReturnsNullWhenIdIsNull() {
        AbstractEffect result = effectRepository.findById(null);

        assertNull(result);
        verify(sessionFactory, never()).openSession();
    }


    // save()

    @Test
    void saveReturnsSavedEffectAndCommitsTransaction() {
        when(sessionFactory.openSession()).thenReturn(session);

        AbstractEffect effect = mock(AbstractEffect.class);
        AbstractEffect savedEffect = mock(AbstractEffect.class);

        when(session.beginTransaction()).thenReturn(transaction);
        when(session.merge(effect)).thenReturn(savedEffect);

        AbstractEffect result = effectRepository.save(effect);

        assertSame(savedEffect, result);

        verify(session).merge(effect);
        verify(transaction).commit();
        verify(transaction, never()).rollback();
    }

    @Test
    void saveRollsBackTransactionWhenMergeFails() {
        when(sessionFactory.openSession()).thenReturn(session);

        AbstractEffect effect = mock(AbstractEffect.class);

        when(session.beginTransaction()).thenReturn(transaction);
        when(session.merge(effect))
            .thenThrow(new RuntimeException("Database error"));

        when(transaction.isActive()).thenReturn(true);

        assertThrows(
            RuntimeException.class,
            () -> effectRepository.save(effect)
        );

        verify(transaction).rollback();
        verify(transaction, never()).commit();
    }

    @Test
    void saveDoesNotRollbackInactiveTransaction() {
        when(sessionFactory.openSession()).thenReturn(session);

        AbstractEffect effect = mock(AbstractEffect.class);

        when(session.beginTransaction()).thenReturn(transaction);
        when(session.merge(effect))
            .thenThrow(new RuntimeException("Database error"));

        when(transaction.isActive()).thenReturn(false);

        assertThrows(
            RuntimeException.class,
            () -> effectRepository.save(effect)
        );

        verify(transaction, never()).rollback();
    }


    // delete()

    @Test
    void deleteRemovesExistingEffectAndCommitsTransaction() {
        when(sessionFactory.openSession()).thenReturn(session);

        Long id = 1L;
        AbstractEffect effect = mock(AbstractEffect.class);

        when(effect.getId()).thenReturn(id);
        when(session.beginTransaction()).thenReturn(transaction);
        when(session.find(AbstractEffect.class, id)).thenReturn(effect);

        effectRepository.delete(effect);

        verify(session).remove(effect);
        verify(transaction).commit();
        verify(transaction, never()).rollback();
    }

    @Test
    void deleteDoesNotRemoveAnythingWhenEffectDoesNotExist() {
        when(sessionFactory.openSession()).thenReturn(session);

        Long id = 1L;
        AbstractEffect effect = mock(AbstractEffect.class);

        when(effect.getId()).thenReturn(id);
        when(session.beginTransaction()).thenReturn(transaction);
        when(session.find(AbstractEffect.class, id)).thenReturn(null);

        effectRepository.delete(effect);

        verify(session, never()).remove(any());
        verify(transaction).commit();
    }

    @Test
    void deleteRollsBackTransactionWhenDatabaseOperationFails() {
        when(sessionFactory.openSession()).thenReturn(session);

        Long id = 1L;
        AbstractEffect effect = mock(AbstractEffect.class);

        when(effect.getId()).thenReturn(id);
        when(session.beginTransaction()).thenReturn(transaction);

        when(session.find(AbstractEffect.class, id))
            .thenThrow(new RuntimeException("Database error"));

        when(transaction.isActive()).thenReturn(true);

        assertThrows(
            RuntimeException.class,
            () -> effectRepository.delete(effect)
        );

        verify(transaction).rollback();
        verify(transaction, never()).commit();
    }
    
    
}