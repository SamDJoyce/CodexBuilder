
package codexbuilder.model.options;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import codexbuilder.model.requirements.AbstractRequirement;
import codexbuilder.model.requirements.CharactersOnlyReq;

class OptionGroupTest {

    // Constructors

    @Test
    void defaultConstructor_CreatesEmptyGroup() {

        OptionGroup group = new OptionGroup();

        assertNull(group.getId());
        assertNull(group.getName());
        assertTrue(group.getChoices().isEmpty());
        assertTrue(group.getRequirements().isEmpty());
        assertEquals(0, group.getMinSelections());
        assertEquals(0, group.getMaxSelections());
    }

    @Test
    void constructor_WithNameAndSelectionLimits_SetsFields() {

        OptionGroup group = new OptionGroup(
                "Weapons",
                1,
                2
        );

        assertEquals("Weapons", group.getName());
        assertEquals(1, group.getMinSelections());
        assertEquals(2, group.getMaxSelections());
        assertTrue(group.getChoices().isEmpty());
        assertTrue(group.getRequirements().isEmpty());
    }

    @Test
    void constructor_WithChoicesAndRequirements_CopiesCollections() {

        OptionChoice choice = new OptionChoice("Sword", 10);
        AbstractRequirement requirement =
                new CharactersOnlyReq("Characters Only");

        Set<OptionChoice> choices = new HashSet<>();
        choices.add(choice);

        Set<AbstractRequirement> requirements = new HashSet<>();
        requirements.add(requirement);

        OptionGroup group = new OptionGroup(
                "Weapons",
                choices,
                requirements,
                1,
                1
        );

        assertEquals(choices, group.getChoices());
        assertEquals(requirements, group.getRequirements());
        assertNotSame(choices, group.getChoices());
        assertNotSame(requirements, group.getRequirements());
        assertEquals(1, group.getMinSelections());
        assertEquals(1, group.getMaxSelections());
    }

    // Factory methods

    @Test
    void create_WithSelectionLimits_CreatesEmptyGroup() {

        OptionGroup group = OptionGroup.create(
                "Weapons",
                0,
                2
        );

        assertEquals("Weapons", group.getName());
        assertEquals(0, group.getMinSelections());
        assertEquals(2, group.getMaxSelections());
        assertTrue(group.getChoices().isEmpty());
        assertTrue(group.getRequirements().isEmpty());
    }

    @Test
    void create_WithChoices_CreatesGroupWithoutRequirements() {

        OptionChoice choice = new OptionChoice("Sword", 10);
        Set<OptionChoice> choices = Set.of(choice);

        OptionGroup group = OptionGroup.create(
                "Weapons",
                choices,
                1,
                1
        );

        assertEquals("Weapons", group.getName());
        assertEquals(choices, group.getChoices());
        assertTrue(group.getRequirements().isEmpty());
        assertEquals(1, group.getMinSelections());
        assertEquals(1, group.getMaxSelections());
    }

    @Test
    void create_WithChoicesAndRequirements_CreatesCompleteGroup() {

        OptionChoice choice = new OptionChoice("Sword", 10);
        AbstractRequirement requirement =
                new CharactersOnlyReq("Characters Only");

        Set<OptionChoice> choices = Set.of(choice);
        Set<AbstractRequirement> requirements = Set.of(requirement);

        OptionGroup group = OptionGroup.create(
                "Weapons",
                choices,
                requirements,
                1,
                1
        );

        assertEquals("Weapons", group.getName());
        assertEquals(choices, group.getChoices());
        assertEquals(requirements, group.getRequirements());
        assertEquals(1, group.getMinSelections());
        assertEquals(1, group.getMaxSelections());
    }

    // Getters and setters

    @Test
    void setId_UpdatesId() {

        OptionGroup group = new OptionGroup();

        group.setId(10L);

        assertEquals(10L, group.getId());
    }

    @Test
    void setName_UpdatesName() {

        OptionGroup group = new OptionGroup();

        group.setName("Weapons");

        assertEquals("Weapons", group.getName());
    }

    @Test
    void setChoices_UpdatesChoices() {

        OptionGroup group = new OptionGroup();
        Set<OptionChoice> choices =
                Set.of(new OptionChoice("Sword", 10));

        group.setChoices(choices);

        assertSame(choices, group.getChoices());
        assertEquals(choices, group.getChoices());
    }

    @Test
    void setRequirements_UpdatesRequirements() {

        OptionGroup group = new OptionGroup();
        Set<AbstractRequirement> requirements =
                Set.of(new CharactersOnlyReq("Characters Only"));

        group.setRequirements(requirements);

        assertSame(requirements, group.getRequirements());
        assertEquals(requirements, group.getRequirements());
    }

    @Test
    void setMinSelections_UpdatesMinimum() {

        OptionGroup group = new OptionGroup();

        group.setMinSelections(2);

        assertEquals(2, group.getMinSelections());
    }

    @Test
    void setMaxSelections_UpdatesMaximum() {

        OptionGroup group = new OptionGroup();

        group.setMaxSelections(4);

        assertEquals(4, group.getMaxSelections());
    }

    // Choice management

    @Test
    void containsChoice_ReturnsTrueWhenChoiceExists() {

        OptionChoice choice = new OptionChoice("Sword", 10);
        OptionGroup group = OptionGroup.create(
                "Weapons",
                Set.of(choice),
                1,
                1
        );

        assertTrue(group.containsChoice(choice));
    }

    @Test
    void containsChoice_ReturnsFalseWhenChoiceDoesNotExist() {

        OptionChoice existingChoice =
                new OptionChoice("Sword", 10);

        OptionChoice otherChoice =
                new OptionChoice("Axe", 15);

        OptionGroup group = OptionGroup.create(
                "Weapons",
                Set.of(existingChoice),
                1,
                1
        );

        assertFalse(group.containsChoice(otherChoice));
    }

    // String representation

    @Test
    void toString_ReturnsGroupNameAndChoices() {

        OptionChoice choice = new OptionChoice("Sword", 10);

        OptionGroup group = OptionGroup.create(
                "Weapons",
                Set.of(choice),
                1,
                1
        );

        String expected =
                "\nGroup: Weapons\n"
                + "\tOption: Sword\n";

        assertEquals(expected, group.toString());
    }

    @Test
    void toString_WithNoChoices_ReturnsGroupName() {

        OptionGroup group = OptionGroup.create(
                "Weapons",
                0,
                1
        );

        assertEquals(
                "\nGroup: Weapons\n",
                group.toString()
        );
    }

    // Equality and hash code

    @Test
    void equals_ReturnsTrueForSameInstance() {

        OptionGroup group = new OptionGroup();

        assertEquals(group, group);
    }

    @Test
    void equals_ReturnsFalseForDifferentTransientGroups() {

        OptionGroup first = new OptionGroup();
        OptionGroup second = new OptionGroup();

        assertNotEquals(first, second);
    }

    @Test
    void equals_ReturnsTrueForGroupsWithSameId() {

        OptionGroup first = new OptionGroup();
        OptionGroup second = new OptionGroup();

        first.setId(1L);
        second.setId(1L);

        assertEquals(first, second);
    }

    @Test
    void equals_ReturnsFalseForGroupsWithDifferentIds() {

        OptionGroup first = new OptionGroup();
        OptionGroup second = new OptionGroup();

        first.setId(1L);
        second.setId(2L);

        assertNotEquals(first, second);
    }

    @Test
    void equals_ReturnsFalseWhenComparedWithNullOrDifferentType() {

        OptionGroup group = new OptionGroup();
        group.setId(1L);

        assertNotEquals(null, group);
        assertNotEquals("Weapons", group);
    }

    @Test
    void hashCode_IsConsistentForGroupsOfSameClass() {

        OptionGroup first = new OptionGroup();
        OptionGroup second = new OptionGroup();

        first.setId(1L);
        second.setId(2L);

        assertEquals(first.hashCode(), second.hashCode());
    }
}
