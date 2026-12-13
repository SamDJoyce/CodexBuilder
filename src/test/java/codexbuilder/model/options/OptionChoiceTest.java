
package codexbuilder.model.options;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import codexbuilder.model.effects.AddModelEffect;
import codexbuilder.model.requirements.CharactersOnlyReq;
import codexbuilder.model.requirements.AbstractRequirement;
import codexbuilder.model.effects.AbstractEffect;

class OptionChoiceTest {

    private OptionChoice choice;
    private AbstractRequirement requirement;
    private AbstractEffect effect;

    @BeforeEach
    void setUp() {
        choice = new OptionChoice("Upgrade", 25);
        requirement = new CharactersOnlyReq("Characters Only");
        effect = new AddModelEffect("Add Model");
    }

    @Test
    void defaultConstructor_CreatesEmptyChoice() {
        OptionChoice result = new OptionChoice();

        assertNull(result.getId());
        assertNull(result.getName());
        assertEquals(0, result.getPoints());
        assertTrue(result.getRequirements().isEmpty());
        assertTrue(result.getEffects().isEmpty());
    }

    @Test
    void constructor_WithNameAndPoints_InitializesFields() {
        assertEquals("Upgrade", choice.getName());
        assertEquals(25, choice.getPoints());
        assertTrue(choice.getRequirements().isEmpty());
        assertTrue(choice.getEffects().isEmpty());
    }

    @Test
    void constructor_WithCollections_CopiesCollections() {
        Set<AbstractRequirement> requirements = new HashSet<>();
        requirements.add(requirement);

        Set<AbstractEffect> effects = new HashSet<>();
        effects.add(effect);

        OptionChoice result = new OptionChoice(
                "Upgrade",
                25,
                requirements,
                effects
        );

        requirements.clear();
        effects.clear();

        assertTrue(result.getRequirements().contains(requirement));
        assertTrue(result.getEffects().contains(effect));
    }

    @Test
    void setRequirements_WithNull_CreatesEmptyCollection() {
        choice.setRequirements(null);

        assertTrue(choice.getRequirements().isEmpty());
    }

    @Test
    void setEffects_WithNull_CreatesEmptyCollection() {
        choice.setEffects(null);

        assertTrue(choice.getEffects().isEmpty());
    }

    @Test
    void addRequirement_AddsRequirement() {
        choice.addRequirement(requirement);

        assertTrue(choice.getRequirements().contains(requirement));
    }

    @Test
    void addRequirement_WithNull_DoesNothing() {
        choice.addRequirement(null);

        assertTrue(choice.getRequirements().isEmpty());
    }

    @Test
    void removeRequirement_RemovesRequirement() {
        choice.addRequirement(requirement);
        choice.removeRequirement(requirement);

        assertFalse(choice.getRequirements().contains(requirement));
    }

    @Test
    void addEffect_AddsEffect() {
        choice.addEffect(effect);

        assertTrue(choice.getEffects().contains(effect));
    }

    @Test
    void addEffect_WithNull_DoesNothing() {
        choice.addEffect(null);

        assertTrue(choice.getEffects().isEmpty());
    }

    @Test
    void removeEffect_RemovesEffect() {
        choice.addEffect(effect);
        choice.removeEffect(effect);

        assertFalse(choice.getEffects().contains(effect));
    }

    @Test
    void getRequirements_ReturnsUnmodifiableCollection() {
        assertThrows(
                UnsupportedOperationException.class,
                () -> choice.getRequirements().add(requirement)
        );
    }

    @Test
    void getEffects_ReturnsUnmodifiableCollection() {
        assertThrows(
                UnsupportedOperationException.class,
                () -> choice.getEffects().add(effect)
        );
    }

    @Test
    void setId_UpdatesId() {
        choice.setId(5L);

        assertEquals(5L, choice.getId());
    }

    @Test
    void setName_UpdatesName() {
        choice.setName("New Upgrade");

        assertEquals("New Upgrade", choice.getName());
    }

    @Test
    void setPoints_UpdatesPoints() {
        choice.setPoints(40);

        assertEquals(40, choice.getPoints());
    }

    @Test
    void toString_ReturnsChoiceName() {
        assertEquals("Upgrade", choice.toString());
    }

    @Test
    void equals_SameInstance_ReturnsTrue() {
        assertEquals(choice, choice);
    }

    @Test
    void equals_DifferentTransientChoices_ReturnsFalse() {
        OptionChoice other = new OptionChoice("Upgrade", 25);

        assertNotEquals(choice, other);
    }

    @Test
    void equals_SameId_ReturnsTrue() {
        choice.setId(5L);

        OptionChoice other = new OptionChoice("Different Name", 50);
        other.setId(5L);

        assertEquals(choice, other);
    }

    @Test
    void equals_DifferentIds_ReturnsFalse() {
        choice.setId(5L);

        OptionChoice other = new OptionChoice("Upgrade", 25);
        other.setId(6L);

        assertNotEquals(choice, other);
    }

    @Test
    void hashCode_RemainsConsistentWhenIdChanges() {
        int originalHashCode = choice.hashCode();

        choice.setId(5L);

        assertEquals(originalHashCode, choice.hashCode());
    }
}
