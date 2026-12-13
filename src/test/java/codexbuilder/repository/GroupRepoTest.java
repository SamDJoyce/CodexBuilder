
package codexbuilder.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

import codexbuilder.dao.GroupDAO;
import codexbuilder.model.effects.AbstractEffect;
import codexbuilder.model.options.OptionChoice;
import codexbuilder.model.options.OptionGroup;
import codexbuilder.model.requirements.AbstractRequirement;
import codexbuilder.model.requirements.CharactersOnlyReq;

class GroupRepoTest {

    private static SessionFactory sessionFactory;

    private GroupDAO repository;

    @BeforeAll
    static void setUpClass() {

        sessionFactory = new Configuration()
        	// Effects
        	.addAnnotatedClass(AbstractEffect.class)
        		
            // Option Groups
            .addAnnotatedClass(OptionGroup.class)

            // Option Choices
            .addAnnotatedClass(OptionChoice.class)

            // Requirements
            .addAnnotatedClass(CharactersOnlyReq.class)

            // Database configuration
            .setProperty(
                "hibernate.connection.driver_class",
                "org.h2.Driver"
            )
            .setProperty(
                "hibernate.connection.url",
                "jdbc:h2:mem:grouptest;DB_CLOSE_DELAY=-1"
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

        repository = new GroupDAO(sessionFactory);

        // Clear database before each test.
        try (Session session = sessionFactory.openSession()) {

            var transaction = session.beginTransaction();

            session.createMutationQuery(
                "DELETE FROM OptionGroup"
            ).executeUpdate();

            session.createMutationQuery(
                "DELETE FROM OptionChoice"
            ).executeUpdate();

            session.createMutationQuery(
                "DELETE FROM AbstractRequirement"
            ).executeUpdate();

            transaction.commit();
        }
    }

    // --------------------------------------------------
    // findAll()
    // --------------------------------------------------

    @Test
    void findAllReturnsAllGroups() {

        repository.save(
            OptionGroup.create("Weapons", 0, 2)
        );

        repository.save(
            OptionGroup.create("Equipment", 1, 3)
        );

        List<OptionGroup> results = repository.findAll();

        assertEquals(2, results.size());
    }

    @Test
    void findAllReturnsEmptyListWhenNoGroupsExist() {

        List<OptionGroup> results = repository.findAll();

        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    // --------------------------------------------------
    // findById()
    // --------------------------------------------------

    @Test
    void findByIdReturnsMatchingGroup() {

        OptionGroup group =
            OptionGroup.create("Weapons", 0, 2);

        OptionGroup saved = repository.save(group);

        OptionGroup result =
            repository.findById(saved.getId());

        assertNotNull(result);
        assertEquals(saved.getId(), result.getId());
        assertEquals("Weapons", result.getName());
        assertEquals(0, result.getMinSelections());
        assertEquals(2, result.getMaxSelections());
    }

    @Test
    void findByIdReturnsNullWhenGroupDoesNotExist() {

        OptionGroup result =
            repository.findById(-1L);

        assertNull(result);
    }

    @Test
    void findByIdReturnsNullWhenIdIsNull() {

        OptionGroup result =
            repository.findById(null);

        assertNull(result);
    }

    // --------------------------------------------------
    // save()
    // --------------------------------------------------

    @Test
    void saveCreatesNewGroup() {

        OptionGroup group =
            OptionGroup.create("Weapons", 0, 2);

        OptionGroup saved = repository.save(group);

        assertNotNull(saved);
        assertNotNull(saved.getId());

        OptionGroup result =
            repository.findById(saved.getId());

        assertNotNull(result);
        assertEquals("Weapons", result.getName());
    }

    @Test
    void saveUpdatesExistingGroup() {

        OptionGroup group =
            OptionGroup.create("Weapons", 0, 2);

        OptionGroup saved = repository.save(group);

        saved.setName("Weapon Upgrades");
        saved.setMinSelections(1);
        saved.setMaxSelections(3);

        repository.save(saved);

        OptionGroup result =
            repository.findById(saved.getId());

        assertNotNull(result);
        assertEquals("Weapon Upgrades", result.getName());
        assertEquals(1, result.getMinSelections());
        assertEquals(3, result.getMaxSelections());
    }

    @Test
    void saveThrowsExceptionWhenGroupIsNull() {

        assertThrows(
            IllegalArgumentException.class,
            () -> repository.save(null)
        );
    }

    @Test
    void savePersistsGroupWithMultipleChoices() {

        OptionChoice choice1 =
            new OptionChoice("Power Weapon", 15);

        OptionChoice choice2 =
            new OptionChoice("Plasma Pistol", 10);

        persistChoice(choice1);
        persistChoice(choice2);

        OptionGroup group =
            OptionGroup.create(
                "Weapons",
                new HashSet<>(Set.of(choice1, choice2)),
                0,
                2
            );

        OptionGroup saved = repository.save(group);

        OptionGroup result =
            repository.findById(saved.getId());

        assertNotNull(result);
        assertEquals(2, result.getChoices().size());

        assertTrue(
            result.getChoices().stream()
                .anyMatch(c -> c.getName().equals("Power Weapon"))
        );

        assertTrue(
            result.getChoices().stream()
                .anyMatch(c -> c.getName().equals("Plasma Pistol"))
        );
    }

    @Test
    void savePersistsGroupWithMultipleRequirements() {

        CharactersOnlyReq req1 =
            new CharactersOnlyReq("Characters Only");

        CharactersOnlyReq req2 =
            new CharactersOnlyReq("Another Requirement");

        persistRequirement(req1);
        persistRequirement(req2);

        OptionGroup group =
            OptionGroup.create(
                "Weapons",
                new HashSet<>(),
                new HashSet<>(
                    Set.of(req1, req2)
                ),
                0,
                2
            );

        OptionGroup saved = repository.save(group);

        OptionGroup result =
            repository.findById(saved.getId());

        assertNotNull(result);
        assertEquals(2, result.getRequirements().size());
    }

    @Test
    void savePersistsGroupWithChoicesAndRequirements() {

        OptionChoice choice =
            new OptionChoice("Power Weapon", 15);

        CharactersOnlyReq requirement =
            new CharactersOnlyReq("Characters Only");

        persistChoice(choice);
        persistRequirement(requirement);

        OptionGroup group =
            OptionGroup.create(
                "Weapons",
                new HashSet<>(Set.of(choice)),
                new HashSet<>(Set.of(requirement)),
                0,
                1
            );

        OptionGroup saved = repository.save(group);

        OptionGroup result =
            repository.findById(saved.getId());

        assertNotNull(result);
        assertEquals(1, result.getChoices().size());
        assertEquals(1, result.getRequirements().size());
    }

    // --------------------------------------------------
    // delete()
    // --------------------------------------------------

    @Test
    void deleteRemovesExistingGroup() {

        OptionGroup group =
            OptionGroup.create("Weapons", 0, 2);

        OptionGroup saved = repository.save(group);

        repository.delete(saved);

        OptionGroup result =
            repository.findById(saved.getId());

        assertNull(result);
    }

    @Test
    void deleteDoesNothingWhenGroupIsNull() {

        repository.delete(null);

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deleteDoesNothingWhenGroupHasNullId() {

        OptionGroup group =
            OptionGroup.create("Weapons", 0, 2);

        repository.delete(group);

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deleteDoesNothingWhenGroupDoesNotExist() {

        OptionGroup group =
            OptionGroup.create("Weapons", 0, 2);

        group.setId(-1L);

        repository.delete(group);

        assertTrue(repository.findAll().isEmpty());
    }

    // --------------------------------------------------
    // Helper methods
    // --------------------------------------------------

    private void persistChoice(OptionChoice choice) {

        try (Session session = sessionFactory.openSession()) {

            var transaction = session.beginTransaction();

            session.persist(choice);

            transaction.commit();
        }
    }

    private void persistRequirement(
            AbstractRequirement requirement) {

        try (Session session = sessionFactory.openSession()) {

            var transaction = session.beginTransaction();

            session.persist(requirement);

            transaction.commit();
        }
    }
}
