package codexbuilder.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import codexbuilder.model.options.OptionGroup;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "models")
public class ModelDescription {
	
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false)
	private String name;
	
	@Column
	private int basePoints;
	
	@ManyToOne(fetch = FetchType.LAZY, targetEntity = AbstractStatLine.class)
	@JoinColumn(name = "statline_id")
	private StatLine stats;
	
	@ElementCollection(fetch = FetchType.LAZY)
	@CollectionTable(
	    name = "model_types",
	    joinColumns = @JoinColumn(name = "model_id")
	)
	@Column(name = "unit_type")
	@Enumerated(EnumType.STRING)
	private Set<UnitType> types = new HashSet<>();
	
	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
			name = "model_wargear",
			joinColumns = @JoinColumn(name = "model_id"),
			inverseJoinColumns = @JoinColumn(name = "wargear_id")
	)
	private Set<WargearDescription> defaultGear 
				= new HashSet<>();
	
	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
			name = "model_optiongroups",
			joinColumns = @JoinColumn(name = "model_id"),
			inverseJoinColumns = @JoinColumn(name = "group_id")
	)
	private Set<OptionGroup> options 
				= new HashSet<>();
	
	// Contructor
	public ModelDescription() {}
	
	public ModelDescription(
			String   name, 
			int      basePoints,
			StatLine stats,
			Set<UnitType> types,
			Set<OptionGroup> options,
			Set<WargearDescription> defaultGear) {
		this.name = name;
		this.basePoints = basePoints;
		this.stats = StatLineFactory.copy(stats);
		this.types = new HashSet<>(types);
		this.options = new HashSet<>(options);
		this.defaultGear = new HashSet<>(defaultGear);
	}
	
	public ModelDescription(String name, int basePoints, Set<UnitType> types) {
		this.name = name;
		this.basePoints = basePoints;
		this.types = types;
		this.options = new HashSet<>();
		this.defaultGear = new HashSet<>();
	}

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

	public int getBasePoints() {
		return basePoints;
	}
	
	public void setBasePoints(int basePoints) {
		this.basePoints = basePoints;
	}
	
	public void setStats(StatLine stats) {
		this.stats = stats;
	}

	public StatLine getStats() {
		return stats;
	}
	
	public void setTypes(Set<UnitType> types) {
	    this.types = types == null
	            ? new HashSet<>()
	            : new HashSet<>(types);
	}
	
	public Set<UnitType> getTypes(){
		return Collections.unmodifiableSet(types);
	}

	public void setGear(Set<WargearDescription> gear) {
	    this.defaultGear = gear == null
	            ? new HashSet<>()
	            : new HashSet<>(gear);
	}
	
	public Set<WargearDescription> getGear(){
		return Collections.unmodifiableSet(defaultGear);
	}
	
	public boolean startsWithGear(WargearDescription gear) {
		return defaultGear.contains(gear);
	}
	
	public void setOptions(Set<OptionGroup> options) {
	    this.options = options == null
	            ? new HashSet<>()
	            : new HashSet<>(options);
	}
	
	public Set<OptionGroup> getOptions() {
		return Collections.unmodifiableSet(this.options) ;
	}
	
	@Override
	public String toString() {
		return String.format(
				"Name: %s\nPoints: %d\nTypes: %s\nStats:\n%s\nGear: %s\nOptions: %s\n",
				name, basePoints,types, stats.toString(), defaultGear, options);
	}
	
	@Override
	public boolean equals(Object obj) {

	    if (this == obj) {
	        return true;
	    }

	    if (!(obj instanceof ModelDescription other)) {
	        return false;
	    }

	    return id != null && id.equals(other.id);
	}

	@Override
	public int hashCode() {
	    return ModelDescription.class.hashCode();
	}

}
