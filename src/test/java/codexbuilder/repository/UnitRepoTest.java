
package codexbuilder.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import codexbuilder.dao.UnitDAO;
import codexbuilder.model.AbstractStatLine;
import codexbuilder.model.ModelDescription;
import codexbuilder.model.StatLineInfantry;
import codexbuilder.model.StatLineVehicle;
import codexbuilder.model.StatLineWalker;
import codexbuilder.model.UnitDescription;
import codexbuilder.model.UnitRole;
import codexbuilder.model.UnitType;
import codexbuilder.model.WargearDescription;
import codexbuilder.model.effects.AbstractEffect;
import codexbuilder.model.options.OptionChoice;
import codexbuilder.model.options.OptionGroup;
import codexbuilder.model.requirements.AbstractRequirement;

class UnitRepoTest {

    private static StandardServiceRegistry registry;
    private static SessionFactory sessionFactory;

    private UnitDAO unitRepository;

    private StatLineInfantry infantryStats;
    private ModelDescription spaceMarine;
    private ModelDescription sergeant;

    @BeforeAll
    static void setUpClass() {

        registry = new StandardServiceRegistryBuilder()
                .applySetting(
                        "hibernate.connection.driver_class",
                        "org.h2.Driver")
                .applySetting(
                        "hibernate.connection.url",
                        "jdbc:h2:mem:unit_test;DB_CLOSE_DELAY=-1")
                .applySetting(
                        "hibernate.connection.username",
                        "sa")
                .applySetting(
                        "hibernate.connection.password",
                        "")
                .applySetting(
                        "hibernate.dialect",
                        "org.hibernate.dialect.H2Dialect")
                .applySetting(
                        "hibernate.hbm2ddl.auto",
                        "create-drop")
                .applySetting(
                        "hibernate.show_sql",
                        "false")
                .build();

        sessionFactory = new MetadataSources(registry)
                .addAnnotatedClass(UnitDescription.class)
                .addAnnotatedClass(ModelDescription.class)
                .addAnnotatedClass(OptionGroup.class)
                .addAnnotatedClass(OptionChoice.class)
                .addAnnotatedClass(WargearDescription.class)
                .addAnnotatedClass(AbstractStatLine.class)
                .addAnnotatedClass(StatLineInfantry.class)
                .addAnnotatedClass(StatLineVehicle.class)
                .addAnnotatedClass(StatLineWalker.class)
                .addAnnotatedClass(AbstractRequirement.class)
                .addAnnotatedClass(AbstractEffect.class)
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

        unitRepository = new UnitDAO(sessionFactory);

        // Clear database between tests.
        try (Session session = sessionFactory.openSession()) {

            var transaction = session.beginTransaction();

            session.createMutationQuery(
                    "DELETE FROM UnitDescription")
                    .executeUpdate();

            session.createMutationQuery(
                    "DELETE FROM ModelDescription")
                    .executeUpdate();

            session.createMutationQuery(
                    "DELETE FROM OptionGroup")
                    .executeUpdate();

            session.createMutationQuery(
                    "DELETE FROM WargearDescription")
                    .executeUpdate();

            session.createMutationQuery(
                    "DELETE FROM AbstractStatLine")
                    .executeUpdate();

            transaction.commit();
        }

        // Create reference data.
        infantryStats = new StatLineInfantry(
                "Space Marine",
                4, 4, 4, 4, 1, 4, 1, 8, 3
        );

        spaceMarine = new ModelDescription(
                "Space Marine",
                10,
                new HashSet<>(Set.of(UnitType.INFANTRY))
        );

        spaceMarine.setStats(infantryStats);

        sergeant = new ModelDescription(
                "Sergeant",
                15,
                new HashSet<>(Set.of(UnitType.INFANTRY))
        );

        sergeant.setStats(infantryStats);
    }

    // Save tests

    @Test
    void shouldSaveUnit() {

        UnitDescription unit = new UnitDescription(
                "Tactical Squad",
                5,
                10,
                UnitRole.TROOPS
        );

        UnitDescription saved = unitRepository.save(unit);

        assertNotNull(saved.getId());
        assertEquals("Tactical Squad", saved.getName());
        assertEquals(5, saved.getMinSize());
        assertEquals(10, saved.getMaxSize());
        assertEquals(UnitRole.TROOPS, saved.getRole());
    }

    @Test
    void shouldSaveUnitWithTypes() {

        UnitDescription unit = new UnitDescription(
                "Assault Squad",
                5,
                10,
                UnitRole.FAST_ATTACK,
                Set.of(UnitType.INFANTRY, UnitType.JUMP),
                Set.of(),
                List.of(),
                null
        );

        UnitDescription saved = unitRepository.save(unit);

        Optional<UnitDescription> result =
                unitRepository.findById(saved.getId());

        assertTrue(result.isPresent());

        assertEquals(
                Set.of(UnitType.INFANTRY, UnitType.JUMP),
                result.get().getTypes()
        );
    }

    @Test
    void shouldSaveUnitWithModelsInOrder() {

        UnitDescription unit = new UnitDescription(
                "Tactical Squad",
                5,
                10,
                UnitRole.TROOPS
        );

        // Persist the referenced Models first.
        spaceMarine = saveModel(spaceMarine);
        sergeant = saveModel(sergeant);

        unit.setModels(List.of(sergeant, spaceMarine));

        UnitDescription saved = unitRepository.save(unit);

        Optional<UnitDescription> result =
                unitRepository.findById(saved.getId());

        assertTrue(result.isPresent());
        assertEquals(2, result.get().getModels().size());

        assertEquals(
                "Sergeant",
                result.get().getModels().get(0).getName()
        );

        assertEquals(
                "Space Marine",
                result.get().getModels().get(1).getName()
        );
    }

    // Find tests

    @Test
    void shouldFindAllUnits() {

        unitRepository.save(new UnitDescription(
                "Tactical Squad",
                5,
                10,
                UnitRole.TROOPS
        ));

        unitRepository.save(new UnitDescription(
                "Assault Squad",
                5,
                10,
                UnitRole.FAST_ATTACK
        ));

        List<UnitDescription> results =
                unitRepository.findAll();

        assertEquals(2, results.size());
    }

    @Test
    void shouldReturnEmptyListWhenNoUnitsExist() {

        List<UnitDescription> results =
                unitRepository.findAll();

        assertTrue(results.isEmpty());
    }

    @Test
    void shouldFindUnitById() {

        UnitDescription unit = new UnitDescription(
                "Tactical Squad",
                5,
                10,
                UnitRole.TROOPS
        );

        UnitDescription saved = unitRepository.save(unit);

        Optional<UnitDescription> result =
                unitRepository.findById(saved.getId());

        assertTrue(result.isPresent());
        assertEquals(saved.getId(), result.get().getId());
        assertEquals("Tactical Squad", result.get().getName());
    }

    @Test
    void shouldReturnEmptyWhenUnitIdDoesNotExist() {

        Optional<UnitDescription> result =
                unitRepository.findById(-1L);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyWhenUnitIdIsNull() {

        Optional<UnitDescription> result =
                unitRepository.findById(null);

        assertTrue(result.isEmpty());
    }

    // Update tests

    @Test
    void shouldUpdateExistingUnit() {

        UnitDescription unit = new UnitDescription(
                "Tactical Squad",
                5,
                10,
                UnitRole.TROOPS
        );

        UnitDescription saved = unitRepository.save(unit);

        saved.setName("Veteran Tactical Squad");
        saved.setMinSize(3);
        saved.setMaxSize(8);
        saved.setRole(UnitRole.ELITES);

        unitRepository.save(saved);

        Optional<UnitDescription> result =
                unitRepository.findById(saved.getId());

        assertTrue(result.isPresent());

        assertEquals(
                "Veteran Tactical Squad",
                result.get().getName()
        );

        assertEquals(3, result.get().getMinSize());
        assertEquals(8, result.get().getMaxSize());
        assertEquals(UnitRole.ELITES, result.get().getRole());
    }

    // Delete tests

    @Test
    void shouldDeleteUnit() {

        UnitDescription unit = new UnitDescription(
                "Tactical Squad",
                5,
                10,
                UnitRole.TROOPS
        );

        UnitDescription saved = unitRepository.save(unit);

        unitRepository.delete(saved);

        Optional<UnitDescription> result =
                unitRepository.findById(saved.getId());

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldNotDeleteWhenUnitIsNull() {

        unitRepository.delete(null);

        assertTrue(unitRepository.findAll().isEmpty());
    }

    @Test
    void shouldNotDeleteWhenUnitHasNullId() {

        UnitDescription unit = new UnitDescription(
                "Tactical Squad",
                5,
                10,
                UnitRole.TROOPS
        );

        unitRepository.delete(unit);

        assertTrue(unitRepository.findAll().isEmpty());
    }

    @Test
    void shouldNotDeleteAssociatedModelsWhenUnitIsDeleted() {

        spaceMarine = saveModel(spaceMarine);

        UnitDescription unit = new UnitDescription(
                "Tactical Squad",
                5,
                10,
                UnitRole.TROOPS
        );

        unit.setModels(List.of(spaceMarine));

        UnitDescription saved = unitRepository.save(unit);

        unitRepository.delete(saved);

        // Confirm the Unit was deleted.
        assertTrue(unitRepository.findById(saved.getId()).isEmpty());

        // Confirm the associated Model still exists.
        try (Session session = sessionFactory.openSession()) {

            ModelDescription result =
                    session.find(ModelDescription.class,
                            spaceMarine.getId());

            assertNotNull(result);
            assertEquals("Space Marine", result.getName());
        }
    }

    // Persistence tests

    @Test
    void shouldPersistUnitAcrossSessions() {

        UnitDescription unit = new UnitDescription(
                "Tactical Squad",
                5,
                10,
                UnitRole.TROOPS
        );

        UnitDescription saved = unitRepository.save(unit);

        Long id = saved.getId();

        // findById opens a separate Hibernate session.
        Optional<UnitDescription> result =
                unitRepository.findById(id);

        assertTrue(result.isPresent());
        assertEquals("Tactical Squad", result.get().getName());
    }

    // Helper method

    private ModelDescription saveModel(ModelDescription model) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            // Save the stat line before saving the model.
            if (model.getStats() != null) {
                AbstractStatLine savedStats = session.merge(
                    (AbstractStatLine) model.getStats()
                );

                model.setStats(savedStats);
            }

            ModelDescription savedModel = session.merge(model);

            transaction.commit();

            return savedModel;
        }
    }
}
