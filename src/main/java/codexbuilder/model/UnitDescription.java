
package codexbuilder.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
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
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "units")
public class UnitDescription {

    // Fields

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int minSize;

    @Column(nullable = false)
    private int maxSize;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UnitRole role;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "unit_types",
            joinColumns = @JoinColumn(name = "unit_id")
    )
    @Column(name = "unit_type")
    @Enumerated(EnumType.STRING)
    private Set<UnitType> types = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "unit_optiongroups",
            joinColumns = @JoinColumn(name = "unit_id"),
            inverseJoinColumns = @JoinColumn(name = "group_id")
    )
    private Set<OptionGroup> options = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "unit_models",
            joinColumns = @JoinColumn(name = "unit_id"),
            inverseJoinColumns = @JoinColumn(name = "model_id")
    )
    @OrderColumn(name = "model_order")
    private List<ModelDescription> models = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "model_to_add_id")
    private ModelDescription modelToAdd;

    // Constructors

    /**
     * Required by Hibernate.
     */
    protected UnitDescription() {
    }

    public UnitDescription(
            String name,
            int minSize,
            int maxSize,
            UnitRole role) {

        this.name = name;
        this.minSize = minSize;
        this.maxSize = maxSize;
        this.role = role;
    }

    public UnitDescription(
            String name,
            int minSize,
            int maxSize,
            UnitRole role,
            Set<UnitType> types,
            Set<OptionGroup> options,
            List<ModelDescription> models,
            ModelDescription modelToAdd) {

        this.name = name;
        this.minSize = minSize;
        this.maxSize = maxSize;
        this.role = role;
        this.types = types == null
                ? new HashSet<>()
                : new HashSet<>(types);
        this.options = options == null
                ? new HashSet<>()
                : new HashSet<>(options);
        this.models = models == null
                ? new ArrayList<>()
                : new ArrayList<>(models);
        this.modelToAdd = modelToAdd;
    }

    public UnitDescription(
            String name,
            int minSize,
            int maxSize,
            UnitRole role,
            Set<OptionGroup> options,
            List<ModelDescription> models,
            ModelDescription modelToAdd) {

        this.name = name;
        this.minSize = minSize;
        this.maxSize = maxSize;
        this.role = role;
        this.options = options == null
                ? new HashSet<>()
                : new HashSet<>(options);
        this.models = models == null
                ? new ArrayList<>()
                : new ArrayList<>(models);
        this.types = new HashSet<>();
        this.modelToAdd = modelToAdd;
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

    public Set<UnitType> getTypes() {
        return Collections.unmodifiableSet(this.types);
    }

    public Boolean isType(UnitType type) {

        for (UnitType t : types) {
            if (t.isType(type)) {
                return true;
            }
        }

        return false;
    }

    public UnitRole getRole() {
        return role;
    }

    public void setRole(UnitRole role) {
        this.role = role;
    }

    public int getMinSize() {
        return minSize;
    }

    public void setMinSize(int minSize) {
        this.minSize = minSize;
    }

    public int getMaxSize() {
        return maxSize;
    }

    public void setMaxSize(int maxSize) {
        this.maxSize = maxSize;
    }

    public Set<OptionGroup> getOptions() {
        return Collections.unmodifiableSet(options);
    }

    public List<ModelDescription> getModels() {
        return Collections.unmodifiableList(models);
    }

    public Boolean containsModel(ModelDescription model) {
        return models.contains(model);
    }

    public void setModelToAdd(ModelDescription model) {
        this.modelToAdd = model;
    }

    public ModelDescription getModelToAdd() {
        return this.modelToAdd;
    }

    public void setTypes(Set<UnitType> types) {
        this.types = types == null
                ? new HashSet<>()
                : new HashSet<>(types);
    }

    public void setOptions(Set<OptionGroup> options) {
        this.options = options == null
                ? new HashSet<>()
                : new HashSet<>(options);
    }

    public void setModels(List<ModelDescription> models) {
        this.models = models == null
                ? new ArrayList<>()
                : new ArrayList<>(models);
    }

    // toString

    @Override
    public String toString() {

        StringBuilder unit = new StringBuilder();

        for (ModelDescription model : models) {
            unit.append(model.toString()).append("\n");
        }

        unit.append("Unit Options:\n")
            .append(options)
            .append("\n");

        return unit.toString();
    }
}
