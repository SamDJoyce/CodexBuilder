
package codexbuilder.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import codexbuilder.dao.OptionDAO;
import codexbuilder.model.effects.AbstractEffect;
import codexbuilder.model.effects.ChangeModelNameEffect;
import codexbuilder.model.options.OptionChoice;
import codexbuilder.model.requirements.AbstractRequirement;
import codexbuilder.model.requirements.CharactersOnlyReq;

class OptionRepoTest {

    private static SessionFactory sessionFactory;

    private OptionDAO repository;

    @BeforeAll
    static void setUpClass() {

        sessionFactory = new Configuration()

            // OptionChoice
            .addAnnotatedClass(OptionChoice.class)

            // Requirements
            .addAnnotatedClass(CharactersOnlyReq.class)

            // Effects
            .addAnnotatedClass(ChangeModelNameEffect.class)

            // Database configuration
            .setProperty(
                "hibernate.connection.driver_class",
                "org.h2.Driver"
            )
            .setProperty(
                "hibernate.connection.url",
                "jdbc:h2:mem:optiontest;DB_CLOSE_DELAY=-1"
            )
            .setProperty(
                "hibernate.connection.username",
                "sa"
            )
            .setProperty(
                "hibernate.connection.password",
                ""
            )
            .setProperty(
                "hibernate.dialect",
                "org.hibernate.dialect.H2Dialect"
            )
            .setProperty(
                "hibernate.hbm2ddl.auto",
                "create-drop"
            )
            .buildSessionFactory();
    }

    @AfterAll
    static void tearDownClass() {

        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }

    @BeforeEach
    void setUp() {

        repository = new OptionDAO(sessionFactory);

        // Clear database before each test.
        try (Session session = sessionFactory.openSession()) {

            var transaction = session.beginTransaction();

            session.createMutationQuery(
                "DELETE FROM OptionChoice"
            ).executeUpdate();

            session.createMutationQuery(
                "DELETE FROM AbstractRequirement"
            ).executeUpdate();

            session.createMutationQuery(
                "DELETE FROM AbstractEffect"
            ).executeUpdate();

            transaction.commit();
        }
    }

    // --------------------------------------------------
    // findAll()
    // --------------------------------------------------

    @Test
    void findAllReturnsAllOptions() {

        repository.save(
            new OptionChoice("Power Weapon", 15)
        );

        repository.save(
            new OptionChoice("Plasma Pistol", 10)
        );

        List<OptionChoice> results = repository.findAll();

        assertEquals(2, results.size());
    }

    @Test
    void findAllReturnsEmptyListWhenNoOptionsExist() {

        List<OptionChoice> results = repository.findAll();

        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    // --------------------------------------------------
    // findById()
    // --------------------------------------------------

    @Test
    void findByIdReturnsMatchingOption() {

        OptionChoice option =
            new OptionChoice("Power Weapon", 15);

        OptionChoice saved = repository.save(option);

        OptionChoice result =
            repository.findById(saved.getId());

        assertNotNull(result);
        assertEquals(saved.getId(), result.getId());
        assertEquals("Power Weapon", result.getName());
        assertEquals(15, result.getPoints());
    }

    @Test
    void findByIdReturnsNullWhenOptionDoesNotExist() {

        OptionChoice result =
            repository.findById(-1L);

        assertNull(result);
    }

    @Test
    void findByIdReturnsNullWhenIdIsNull() {

        OptionChoice result =
            repository.findById(null);

        assertNull(result);
    }

    // --------------------------------------------------
    // save()
    // --------------------------------------------------

    @Test
    void saveCreatesOptionWithoutRequirementsOrEffects() {

        OptionChoice option =
            new OptionChoice("Power Weapon", 15);

        OptionChoice saved = repository.save(option);

        assertNotNull(saved);
        assertNotNull(saved.getId());

        OptionChoice result =
            repository.findById(saved.getId());

        assertNotNull(result);
        assertTrue(result.getRequirements().isEmpty());
        assertTrue(result.getEffects().isEmpty());
    }

    @Test
    void savePersistsOptionWithMultipleRequirements() {

        CharactersOnlyReq req1 =
            new CharactersOnlyReq("Characters Only");

        CharactersOnlyReq req2 =
            new CharactersOnlyReq("Another Requirement");

        persistRequirement(req1);
        persistRequirement(req2);

        OptionChoice option =
            new OptionChoice("Power Weapon", 15);

        option.setRequirements(
            new HashSet<>(Set.of(req1, req2))
        );

        OptionChoice saved = repository.save(option);

        OptionChoice result =
            repository.findById(saved.getId());

        assertNotNull(result);
        assertEquals(2, result.getRequirements().size());
    }

    @Test
    void savePersistsOptionWithMultipleEffects() {

        ChangeModelNameEffect effect1 =
            new ChangeModelNameEffect(
                "Rename Model",
                "Veteran"
            );

        ChangeModelNameEffect effect2 =
            new ChangeModelNameEffect(
                "Rename Another Model",
                "Champion"
            );

        persistEffect(effect1);
        persistEffect(effect2);

        OptionChoice option =
            new OptionChoice("Veteran Upgrade", 20);

        option.setEffects(
            new HashSet<>(Set.of(effect1, effect2))
        );

        OptionChoice saved = repository.save(option);

        OptionChoice result =
            repository.findById(saved.getId());

        assertNotNull(result);
        assertEquals(2, result.getEffects().size());
    }

    @Test
    void savePersistsOptionWithRequirementsAndEffects() {

        CharactersOnlyReq req1 =
            new CharactersOnlyReq("Characters Only");

        CharactersOnlyReq req2 =
            new CharactersOnlyReq("Another Requirement");

        ChangeModelNameEffect effect1 =
            new ChangeModelNameEffect(
                "Rename Model",
                "Veteran"
            );

        ChangeModelNameEffect effect2 =
            new ChangeModelNameEffect(
                "Rename Model Again",
                "Champion"
            );

        persistRequirement(req1);
        persistRequirement(req2);

        persistEffect(effect1);
        persistEffect(effect2);

        OptionChoice option =
            new OptionChoice("Veteran Upgrade", 20);

        option.setRequirements(
            new HashSet<>(Set.of(req1, req2))
        );

        option.setEffects(
            new HashSet<>(Set.of(effect1, effect2))
        );

        OptionChoice saved = repository.save(option);

        // Retrieve in a new Hibernate session.
        OptionChoice result =
            repository.findById(saved.getId());

        assertNotNull(result);

        assertEquals(2, result.getRequirements().size());
        assertEquals(2, result.getEffects().size());
    }

    @Test
    void saveUpdatesExistingOption() {

        OptionChoice option =
            new OptionChoice("Power Weapon", 15);

        OptionChoice saved = repository.save(option);

        saved.setName("Master Crafted Power Weapon");
        saved.setPoints(25);

        repository.save(saved);

        OptionChoice result =
            repository.findById(saved.getId());

        assertNotNull(result);
        assertEquals(
            "Master Crafted Power Weapon",
            result.getName()
        );
        assertEquals(25, result.getPoints());
    }

    @Test
    void saveUpdatesExistingRequirementsAndEffects() {

        CharactersOnlyReq req1 =
            new CharactersOnlyReq("Characters Only");

        CharactersOnlyReq req2 =
            new CharactersOnlyReq("Additional Requirement");

        ChangeModelNameEffect effect1 =
            new ChangeModelNameEffect(
                "Rename Model",
                "Veteran"
            );

        ChangeModelNameEffect effect2 =
            new ChangeModelNameEffect(
                "Rename Model",
                "Champion"
            );

        persistRequirement(req1);
        persistRequirement(req2);

        persistEffect(effect1);
        persistEffect(effect2);

        OptionChoice option =
            new OptionChoice("Upgrade", 15);

        option.setRequirements(
            new HashSet<>(Set.of(req1))
        );

        option.setEffects(
            new HashSet<>(Set.of(effect1))
        );

        OptionChoice saved = repository.save(option);

        // Replace the existing associations.
        saved.setRequirements(
            new HashSet<>(Set.of(req2))
        );

        saved.setEffects(
            new HashSet<>(Set.of(effect2))
        );

        repository.save(saved);

        OptionChoice result =
            repository.findById(saved.getId());

        assertNotNull(result);

        assertEquals(1, result.getRequirements().size());
        assertEquals(1, result.getEffects().size());

        assertEquals(
            "Additional Requirement",
            result.getRequirements().iterator().next().getName()
        );

        assertEquals(
            "Champion",
            result.getEffects().iterator().next().getNewName()
        );
    }

    // --------------------------------------------------
    // delete()
    // --------------------------------------------------

    @Test
    void deleteRemovesExistingOption() {

        OptionChoice option =
            new OptionChoice("Power Weapon", 15);

        OptionChoice saved = repository.save(option);

        repository.delete(saved);

        OptionChoice result =
            repository.findById(saved.getId());

        assertNull(result);
    }

    @Test
    void deleteDoesNotDeleteAssociatedRequirementsOrEffects() {

        CharactersOnlyReq requirement =
            new CharactersOnlyReq("Characters Only");

        ChangeModelNameEffect effect =
            new ChangeModelNameEffect(
                "Rename Model",
                "Veteran"
            );

        persistRequirement(requirement);
        persistEffect(effect);

        OptionChoice option =
            new OptionChoice("Veteran Upgrade", 20);

        option.setRequirements(
            new HashSet<>(Set.of(requirement))
        );

        option.setEffects(
            new HashSet<>(Set.of(effect))
        );

        OptionChoice saved = repository.save(option);

        repository.delete(saved);

        // Verify associated entities still exist.
        try (Session session = sessionFactory.openSession()) {

            CharactersOnlyReq foundRequirement =
                session.find(
                    CharactersOnlyReq.class,
                    requirement.getId()
                );

            ChangeModelNameEffect foundEffect =
                session.find(
                    ChangeModelNameEffect.class,
                    effect.getId()
                );

            assertNotNull(foundRequirement);
            assertNotNull(foundEffect);
        }
    }

    // --------------------------------------------------
    // Persistence Helpers
    // --------------------------------------------------

    private void persistRequirement(
            AbstractRequirement requirement) {

        try (Session session = sessionFactory.openSession()) {

            var transaction = session.beginTransaction();

            session.persist(requirement);

            transaction.commit();
        }
    }

    private void persistEffect(AbstractEffect effect) {

        try (Session session = sessionFactory.openSession()) {

            var transaction = session.beginTransaction();

            session.persist(effect);

            transaction.commit();
        }
    }
}
