package codexbuilder.model.options;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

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
import jakarta.persistence.Table;

@Entity
@Table(name = "option_groups")
public class OptionGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
	
    @Column(nullable = false)
	private String name;
	
	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
			name = "group_choices",
			joinColumns = @JoinColumn(name = "group_id"),
			inverseJoinColumns = @JoinColumn(name = "option_id")
	)
	private Set<OptionChoice> choices = new HashSet<>();
	
	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
			name = "group_requirements",
			joinColumns = @JoinColumn(name = "group_id"),
			inverseJoinColumns = @JoinColumn(name = "requirement_id")
	)
	private Set<AbstractRequirement> requirements = new HashSet<>();
	
	@Column
	private int minSelections;
	
	@Column
	private int maxSelections;
	
	// Constructors
	
	public OptionGroup() {};
	
	public OptionGroup(
			String name,
			int minSelections,
			int maxSelections) {
		this.name = name;
		this.minSelections = minSelections;
		this.maxSelections = maxSelections;
		this.choices = new HashSet<>();
		this.requirements = new HashSet<>();
	}
	
	public OptionGroup(
			String name,
			Set<OptionChoice> choices,
			Set<AbstractRequirement> requirements,
			int minSelections,
			int maxSelections) {
		this.name 		   = name;
		this.choices 	   = new HashSet<>(choices) ;
		this.requirements  = new HashSet<>(requirements);
		this.minSelections = minSelections;
		this.maxSelections = maxSelections;
	}
	

	public Long getId() {
		return this.id;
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

	public Set<OptionChoice> getChoices() {
		return choices;
	}
	
	public void setChoices(Set<OptionChoice> choices) {
		this.choices = choices;
	}
	
	public boolean containsChoice(OptionChoice choice) {
		return choices.contains(choice);
	}

	public Set<AbstractRequirement> getRequirements() {
		return requirements;
	}
	
	public void setRequirements(Set<AbstractRequirement> requirements) {
		this.requirements = requirements;
	}
	
	public void setMinSelections(int minSelections) {
		this.minSelections = minSelections;
	}
	
	public int getMinSelections() {
		return minSelections;
	}
	
	public void setMaxSelections(int maxSelections) {
		this.maxSelections = maxSelections;
	}
	
	public int getMaxSelections() {
		return maxSelections;
	}

	public static OptionGroup create(
			String name,
			int minSelections,
			int maxSelections) {
		return new OptionGroup(
					name,
					new HashSet<OptionChoice>(),
					new HashSet<AbstractRequirement>(),
					minSelections,
					maxSelections);
	}

	public static OptionGroup create(
			String name,
			Set<OptionChoice> choices,
			int minSelections,
			int maxSelections) {
		return new OptionGroup(
					name,
					choices,
					new HashSet<AbstractRequirement>(),
					minSelections,
					maxSelections);
	}
	
	public static OptionGroup create(
			String name,
			Set<OptionChoice> choices,
			Set<AbstractRequirement> requirements,
			int minSelections,
			int maxSelections) {
		return new OptionGroup(
					name,
					choices,
					requirements,
					minSelections,
					maxSelections);
	}
	
	@Override
	public String toString() {
		String group = "\nGroup: " + name + "\n";
		
		for (OptionChoice c : choices) {
			group += "	Option: " + c.getName() + "\n";
		}
		
		return group;
	}
	
	@Override
	public boolean equals(Object obj) {
	    if (this == obj) {
	        return true;
	    }

	    if (!(obj instanceof OptionGroup other)) {
	        return false;
	    }

	    return id != null && id.equals(other.id);
	}

	@Override
	public int hashCode() {
	    return OptionGroup.class.hashCode();
	}
	
}
