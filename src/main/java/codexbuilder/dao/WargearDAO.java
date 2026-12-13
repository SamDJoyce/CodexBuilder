
package codexbuilder.dao;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import codexbuilder.model.WargearDescription;
import codexbuilder.model.effects.AbstractEffect;
import codexbuilder.model.options.OptionChoice;
import codexbuilder.model.requirements.AbstractRequirement;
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
    
    @Override
    public List<String> findUsageDescriptions(Long wargearId) {

        if (wargearId == null) {
            return List.of();
        }

        Set<String> usages = new LinkedHashSet<>();

        try (Session session = sessionFactory.openSession()) {

            // Check Effects.
            List<AbstractEffect> effects =
                    session.createQuery(
                            "FROM AbstractEffect",
                            AbstractEffect.class
                    ).getResultList();

            for (AbstractEffect effect : effects) {

                WargearDescription gear = effect.getGear();
                WargearDescription added = effect.getAdd();
                WargearDescription removed = effect.getRemove();

                if (referencesWargear(gear, wargearId)
                ||  referencesWargear(added, wargearId)
                ||  referencesWargear(removed, wargearId)
                ) {
                    usages.add("Effect " + effect.getName());
                }
            }

            // Check Requirements.
            List<AbstractRequirement> requirements =
                    session.createQuery(
                            "FROM AbstractRequirement",
                            AbstractRequirement.class
                    ).getResultList();

            for (AbstractRequirement requirement : requirements) {

                WargearDescription blockingGear =
                        requirement.getBlockingGear();

                WargearDescription requiredGear =
                        requirement.getRequiredGear();

                if (referencesWargear(blockingGear, wargearId)
                        || referencesWargear(requiredGear, wargearId)) {

                    usages.add(
                            "Requirement " + requirement.getName()
                    );
                }
            }

            // Check Option Choices.
            List<OptionChoice> choices =
                    session.createQuery(
                            "FROM OptionChoice",
                            OptionChoice.class
                    ).getResultList();

            for (OptionChoice choice : choices) {

                Hibernate.initialize(choice.getEffects());
                Hibernate.initialize(choice.getRequirements());

                boolean usedByChoice = false;

                // Check Effects assigned to this Option Choice.
                for (AbstractEffect effect : choice.getEffects()) {

                    if (referencesWargear(effect.getGear(), wargearId)
                    ||  referencesWargear(effect.getAdd(), wargearId)
                    ||  referencesWargear(effect.getRemove(), wargearId)
                    ) {
                        usedByChoice = true;
                        break;
                    }
                }

                // Check Requirements assigned to this Option Choice.
                if (!usedByChoice) {

                    for (AbstractRequirement requirement :
                            choice.getRequirements()) {

                        if (referencesWargear(
                                requirement.getBlockingGear(), wargearId)
                                || referencesWargear(
                                        requirement.getRequiredGear(), wargearId)) {

                            usedByChoice = true;
                            break;
                        }
                    }
                }

                if (usedByChoice) {
                    usages.add("Option Choice " + choice.getName());
                }
            }
        }

        return new ArrayList<>(usages);
    }

    /**
     * Determine whether a Wargear reference matches the requested ID.
     */
    private boolean referencesWargear(
            WargearDescription gear,
            Long wargearId) {

        return gear != null
                && wargearId.equals(gear.getId());
    }
}
