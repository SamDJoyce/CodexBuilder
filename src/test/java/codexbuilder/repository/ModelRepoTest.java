
package codexbuilder.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.boot.MetadataSources;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import codexbuilder.dao.ModelDAO;
import codexbuilder.model.AbstractStatLine;
import codexbuilder.model.ModelDescription;
import codexbuilder.model.StatLineInfantry;
import codexbuilder.model.StatLineVehicle;
import codexbuilder.model.StatLineWalker;
import codexbuilder.model.UnitType;
import codexbuilder.model.WargearDescription;
import codexbuilder.model.WargearType;
import codexbuilder.model.effects.AbstractEffect;
import codexbuilder.model.effects.ChangeModelNameEffect;
import codexbuilder.model.options.OptionChoice;
import codexbuilder.model.options.OptionGroup;
import codexbuilder.model.requirements.AbstractRequirement;
import codexbuilder.model.requirements.CharactersOnlyReq;

class ModelRepoTest {

    private static StandardServiceRegistry registry;
    private static SessionFactory sessionFactory;

    private ModelDAO repository;

    @BeforeAll
    static void setUpClass() {

        registry = new StandardServiceRegistryBuilder()
                .applySetting("hibernate.connection.driver_class", "org.h2.Driver")
                .applySetting("hibernate.connection.url",
                        "jdbc:h2:mem:model_test;DB_CLOSE_DELAY=-1")
                .applySetting("hibernate.connection.username", "sa")
                .applySetting("hibernate.connection.password", "")
                .applySetting("hibernate.dialect", "org.hibernate.dialect.H2Dialect")
                .applySetting("hibernate.hbm2ddl.auto", "create-drop")
                .applySetting("hibernate.show_sql", "false")
                .build();

        sessionFactory = new MetadataSources(registry)

                // Model
                .addAnnotatedClass(ModelDescription.class)

                // Stat lines
                .addAnnotatedClass(AbstractStatLine.class)
                .addAnnotatedClass(StatLineInfantry.class)
                .addAnnotatedClass(StatLineVehicle.class)
                .addAnnotatedClass(StatLineWalker.class)

                // Wargear
                .addAnnotatedClass(WargearDescription.class)

                // Option groups and choices
                .addAnnotatedClass(OptionGroup.class)
                .addAnnotatedClass(OptionChoice.class)

                // Requirements
                .addAnnotatedClass(AbstractRequirement.class)
                .addAnnotatedClass(CharactersOnlyReq.class)

                // Effects
                .addAnnotatedClass(AbstractEffect.class)
                .addAnnotatedClass(ChangeModelNameEffect.class)

                .buildMetadata()
                .buildSessionFactory();
    }

    @AfterAll
    static void tearDownClass() {

        if (sessionFactory != null) {
            sessionFactory.close();
        }

        if (registry != null) {
            StandardServiceRegistryBuilder.destroy(registry);
        }
    }

    @BeforeEach
    void setUp() {

        repository = new ModelDAO(sessionFactory);

        // Clear association tables first.
        try (Session session = sessionFactory.openSession()) {

            var transaction = session.beginTransaction();

            session.createNativeMutationQuery(
                    "DELETE FROM model_optiongroups").executeUpdate();

            session.createNativeMutationQuery(
                    "DELETE FROM model_wargear").executeUpdate();

            session.createNativeMutationQuery(
                    "DELETE FROM model_types").executeUpdate();

            session.createMutationQuery(
                    "DELETE FROM ModelDescription").executeUpdate();

            session.createMutationQuery(
                    "DELETE FROM OptionGroup").executeUpdate();

            session.createMutationQuery(
                    "DELETE FROM WargearDescription").executeUpdate();

            session.createMutationQuery(
                    "DELETE FROM AbstractStatLine").executeUpdate();

            session.createMutationQuery(
                    "DELETE FROM OptionChoice").executeUpdate();

            session.createMutationQuery(
                    "DELETE FROM AbstractRequirement").executeUpdate();

            session.createMutationQuery(
                    "DELETE FROM AbstractEffect").executeUpdate();

            transaction.commit();
        }
    }

    // --------------------------------------------------
    // Test helpers
    // --------------------------------------------------

    private StatLineInfantry createStatLine() {

        StatLineInfantry statLine = new StatLineInfantry(
                "Space Marine",
                4, 4, 4, 4, 1, 4, 1, 8, 3
        );

        try (Session session = sessionFactory.openSession()) {

            var transaction = session.beginTransaction();

            session.persist(statLine);

            transaction.commit();
        }

        return statLine;
    }

    private ModelDescription createModel() {

        StatLineInfantry statLine = createStatLine();

        ModelDescription model = new ModelDescription(
                "Space Marine",
                15,
                statLine,
                Set.of(UnitType.INFANTRY),
                Set.of(),
                Set.of()
        );

        // The constructor copies the supplied StatLine.
        // Replace that copy with the persisted association.
        model.setStats(statLine);

        return model;
    }

    // --------------------------------------------------
    // findAll()
    // --------------------------------------------------

    @Test
    void findAllReturnsAllModels() {

        repository.save(createModel());

        ModelDescription secondModel = createModel();
        secondModel.setTypes(Set.of(UnitType.INFANTRY, UnitType.JUMP));

        repository.save(secondModel);

        List<ModelDescription> results = repository.findAll();

        assertEquals(2, results.size());
    }

    @Test
    void findAllReturnsEmptyListWhenNoModelsExist() {

        List<ModelDescription> results = repository.findAll();

        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    // --------------------------------------------------
    // findById()
    // --------------------------------------------------

    @Test
    void findByIdReturnsMatchingModel() {

        ModelDescription model = createModel();

        ModelDescription savedModel = repository.save(model);

        Optional<ModelDescription> result =
                repository.findById(savedModel.getId());

        assertTrue(result.isPresent());
        assertEquals(savedModel.getId(), result.get().getId());
        assertEquals("Space Marine", result.get().getName());
        assertEquals(15, result.get().getBasePoints());
    }

    @Test
    void findByIdReturnsEmptyWhenModelDoesNotExist() {

        Optional<ModelDescription> result =
                repository.findById(-1L);

        assertFalse(result.isPresent());
    }

    @Test
    void findByIdReturnsEmptyWhenIdIsNull() {

        Optional<ModelDescription> result =
                repository.findById(null);

        assertFalse(result.isPresent());
    }

    // --------------------------------------------------
    // save()
    // --------------------------------------------------

    @Test
    void saveCreatesNewModel() {

        ModelDescription model = createModel();

        ModelDescription savedModel = repository.save(model);

        assertNotNull(savedModel);
        assertNotNull(savedModel.getId());

        Optional<ModelDescription> retrieved =
                repository.findById(savedModel.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("Space Marine", retrieved.get().getName());
    }

    @Test
    void saveUpdatesExistingModel() {

        ModelDescription model = createModel();

        ModelDescription savedModel = repository.save(model);

        savedModel.setTypes(
                Set.of(UnitType.INFANTRY, UnitType.CHARACTER)
        );

        repository.save(savedModel);

        Optional<ModelDescription> retrieved =
                repository.findById(savedModel.getId());

        assertTrue(retrieved.isPresent());

        assertEquals(
                Set.of(UnitType.INFANTRY, UnitType.CHARACTER),
                retrieved.get().getTypes()
        );
    }

    @Test
    void savePreservesModelAssociations() {

        StatLineInfantry statLine = createStatLine();

        WargearDescription gear = new WargearDescription(
                "Boltgun",
                WargearType.ONE_HANDED
        );

        OptionGroup optionGroup = new OptionGroup(
                "Weapon Options",
                0,
                1
        );

        try (Session session = sessionFactory.openSession()) {

            var transaction = session.beginTransaction();

            session.persist(gear);
            session.persist(optionGroup);

            transaction.commit();
        }

        ModelDescription model = new ModelDescription(
                "Space Marine",
                15,
                statLine,
                Set.of(UnitType.INFANTRY),
                Set.of(optionGroup),
                Set.of(gear)
        );

        // Use the persisted StatLine rather than the constructor copy.
        model.setStats(statLine);

        ModelDescription savedModel = repository.save(model);

        Optional<ModelDescription> retrieved =
                repository.findById(savedModel.getId());

        assertTrue(retrieved.isPresent());

        ModelDescription result = retrieved.get();

        assertNotNull(result.getStats());
        assertEquals("Space Marine", result.getStats().getName());

        assertEquals(
                Set.of(UnitType.INFANTRY),
                result.getTypes()
        );

        assertEquals(1, result.getGear().size());
        assertTrue(result.getGear().stream()
                .anyMatch(g -> g.getName().equals("Boltgun")));

        assertEquals(1, result.getOptions().size());
        assertTrue(result.getOptions().stream()
                .anyMatch(g -> g.getName().equals("Weapon Options")));
    }

    @Test
    void saveThrowsExceptionWhenModelIsNull() {

        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> repository.save(null)
        );
    }

    // --------------------------------------------------
    // delete()
    // --------------------------------------------------

    @Test
    void deleteRemovesModel() {

        ModelDescription model = createModel();

        ModelDescription savedModel = repository.save(model);

        assertTrue(repository.findById(savedModel.getId()).isPresent());

        repository.delete(savedModel);

        assertFalse(repository.findById(savedModel.getId()).isPresent());
    }

    @Test
    void deleteDoesNothingWhenModelIsNull() {

        repository.delete(null);

        assertTrue(repository.findAll().isEmpty());
    }
}
