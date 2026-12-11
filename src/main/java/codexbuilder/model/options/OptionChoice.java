
package codexbuilder.model.options;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import codexbuilder.model.effects.AbstractEffect;
import codexbuilder.model.requirements.AbstractRequirement;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Transient;

@Entity
public class OptionChoice {

    // Fields

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int points;

    // TODO OptionGroups are not implemented yet
    @Transient
    private OptionGroup parentGroup;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "option_requirement",
        joinColumns = @JoinColumn(name = "option_id"),
        inverseJoinColumns = @JoinColumn(name = "requirement_id")
    )
    private Set<AbstractRequirement> requirements = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "option_effect",
        joinColumns = @JoinColumn(name = "option_id"),
        inverseJoinColumns = @JoinColumn(name = "effect_id")
    )
    private Set<AbstractEffect> effects = new HashSet<>();

    // Constructors

    public OptionChoice() {}

    public OptionChoice(
            String name,
            int points,
            Set<AbstractRequirement> requirements,
            Set<AbstractEffect> effects) {

        this.name = name;
        this.points = points;
        setRequirements(requirements);
        setEffects(effects);
    }

    public OptionChoice(String name, int points) {
        this.name = name;
        this.points = points;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public OptionGroup getParentGroup() {
        return parentGroup;
    }

    public void setParentGroup(OptionGroup parentGroup) {
        this.parentGroup = parentGroup;
    }

    public Set<AbstractRequirement> getRequirements() {
        return Collections.unmodifiableSet(requirements);
    }

    public void setRequirements(Set<AbstractRequirement> requirements) {
        this.requirements = requirements == null
                ? new HashSet<>()
                : new HashSet<>(requirements);
    }

    public Set<AbstractEffect> getEffects() {
        return Collections.unmodifiableSet(effects);
    }

    public void setEffects(Set<AbstractEffect> effects) {
        this.effects = effects == null
                ? new HashSet<>()
                : new HashSet<>(effects);
    }

    // Collection Management

    public void addRequirement(AbstractRequirement requirement) {
        if (requirement != null) {
            requirements.add(requirement);
        }
    }

    public void removeRequirement(AbstractRequirement requirement) {
        requirements.remove(requirement);
    }

    public void addEffect(AbstractEffect effect) {
        if (effect != null) {
            effects.add(effect);
        }
    }

    public void removeEffect(AbstractEffect effect) {
        effects.remove(effect);
    }

    // Other Methods

    @Override
    public String toString() {
        return name;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof OptionChoice other)) {
            return false;
        }

        // Two transient entities with no ID are not equal.
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return OptionChoice.class.hashCode();
    }

    public static OptionChoice create(String name, int points) {
        return new OptionChoice(name, points);
    }
}
