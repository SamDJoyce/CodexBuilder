package codexbuilder.model.options;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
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
	
    @Column
	private String name;
	
    @Column
	private int	points;
	
    //TODO OptionGroups are not implemented yet
    @Transient
	private OptionGroup parentGroup;
	
	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
			name = "option_requirement",
			joinColumns = { @JoinColumn(name="option_id") },
			inverseJoinColumns = { @JoinColumn(name="requirement_id") }
	)
	private Set<AbstractRequirement> requirements = new HashSet<>();
	
	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
			name = "option_effect",
			joinColumns = { @JoinColumn(name="option_id") },
			inverseJoinColumns = { @JoinColumn(name="effect_id") }
	)
	private Set<AbstractEffect> effects = new HashSet<>();
	
	// Constructors
	
	public OptionChoice() {}
	
	public OptionChoice(
			String name,
			int points,
			Set<AbstractRequirement> requirements,
			Set<AbstractEffect> effects
	) {
		this.name = name;
		this.points = points;
		this.requirements = new HashSet<>(requirements);
		this.effects = new HashSet<>(effects);
	}
	
	public OptionChoice(
			String name,
			int points
	) {
		this.name = name;
		this.points = points;
		this.effects = new HashSet<>();
		this.requirements = new HashSet<>();
	}
	
	// Getters/Setters
	
	public void setId(Long id) {
		this.id = id;
	}
	
	public Long getId() {
		return this.id;
	}

	public void setName(String name) {
		this.name = name;
	}
	
	public String getName() {
		return name;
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
						  : new HashSet<>(requirements)	  ;
	}
	
	public Set<AbstractEffect> getEffects(){
		return Collections.unmodifiableSet(effects);
	}
	
	public void setEffects(Set<AbstractEffect> effects) {
		this.effects = effects == null
					 ? new HashSet<>()
					 : new HashSet<>(effects);
	}
	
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

	    return points == other.points
	            && Objects.equals(name, other.name)
	            && Objects.equals(requirements, other.requirements)
	            && Objects.equals(effects, other.effects);
	}
	
	@Override
	public int hashCode() {
	    return Objects.hash(name, points, requirements, effects);
	}
	
	public static OptionChoice create(String name, int points) {
		return new OptionChoice(name, points);
	}

}
