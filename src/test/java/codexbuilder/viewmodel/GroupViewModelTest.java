
package codexbuilder.viewmodel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import codexbuilder.model.options.OptionChoice;
import codexbuilder.model.options.OptionGroup;
import codexbuilder.model.requirements.CharactersOnlyReq;
import codexbuilder.repository.GroupRepository;

class GroupViewModelTest {

    private GroupRepository repository;
    private GroupViewModel viewModel;

    @BeforeEach
    void setUp() {

        repository = mock(GroupRepository.class);

        viewModel = new GroupViewModel(repository);
    }

    // --------------------------------------------------
    // Loading tests
    // --------------------------------------------------

    @Test
    void loadGroups_LoadsAllGroups() {

        OptionGroup group1 =
                OptionGroup.create("Weapons", 0, 2);

        OptionGroup group2 =
                OptionGroup.create("Equipment", 1, 3);

        when(repository.findAll())
                .thenReturn(List.of(group1, group2));

        viewModel.loadGroups();

        assertEquals(2, viewModel.getGroups().size());

        assertTrue(viewModel.getGroups().contains(group1));
        assertTrue(viewModel.getGroups().contains(group2));

        verify(repository).findAll();
    }

    @Test
    void loadGroups_LoadsEmptyList() {

        when(repository.findAll())
                .thenReturn(List.of());

        viewModel.loadGroups();

        assertTrue(viewModel.getGroups().isEmpty());

        verify(repository).findAll();
    }

    @Test
    void loadGroups_ReplacesExistingGroups() {

        OptionGroup group1 =
                OptionGroup.create("Weapons", 0, 2);

        OptionGroup group2 =
                OptionGroup.create("Equipment", 1, 3);

        when(repository.findAll())
                .thenReturn(List.of(group1));

        viewModel.loadGroups();

        assertEquals(1, viewModel.getGroups().size());

        when(repository.findAll())
                .thenReturn(List.of(group2));

        viewModel.loadGroups();

        assertEquals(1, viewModel.getGroups().size());
        assertTrue(viewModel.getGroups().contains(group2));
        assertFalse(viewModel.getGroups().contains(group1));
    }

    // --------------------------------------------------
    // Selection tests
    // --------------------------------------------------

    @Test
    void selectGroup_LoadsGroupFields() {

        OptionGroup group =
                OptionGroup.create("Weapons", 1, 3);

        viewModel.selectGroup(group);

        assertEquals(group, viewModel.getSelectedGroup().get());

        assertEquals("Weapons", viewModel.getName().get());
        assertEquals(1, viewModel.getMinSelections().get());
        assertEquals(3, viewModel.getMaxSelections().get());
    }

    @Test
    void selectGroup_LoadsChoicesAndRequirements() {

        OptionChoice choice =
                new OptionChoice("Power Weapon", 15);

        CharactersOnlyReq requirement =
                new CharactersOnlyReq("Characters Only");

        OptionGroup group =
                OptionGroup.create(
                        "Weapons",
                        Set.of(choice),
                        Set.of(requirement),
                        0,
                        1
                );

        viewModel.selectGroup(group);

        assertEquals(1, viewModel.getOptions().size());
        assertTrue(viewModel.getOptions().contains(choice));

        assertEquals(1, viewModel.getRequirements().size());
        assertTrue(viewModel.getRequirements().contains(requirement));
    }

    @Test
    void selectGroup_ClearsPreviousCollections() {

        OptionChoice firstChoice =
                new OptionChoice("Power Weapon", 15);

        CharactersOnlyReq firstRequirement =
                new CharactersOnlyReq("Characters Only");

        OptionGroup firstGroup =
                OptionGroup.create(
                        "Weapons",
                        Set.of(firstChoice),
                        Set.of(firstRequirement),
                        0,
                        1
                );

        OptionGroup secondGroup =
                OptionGroup.create("Equipment", 0, 2);

        viewModel.selectGroup(firstGroup);
        viewModel.selectGroup(secondGroup);

        assertTrue(viewModel.getOptions().isEmpty());
        assertTrue(viewModel.getRequirements().isEmpty());

        assertEquals("Equipment", viewModel.getName().get());
    }

    @Test
    void selectGroupNull_ClearsFields() {

        OptionChoice choice =
                new OptionChoice("Power Weapon", 15);

        CharactersOnlyReq requirement =
                new CharactersOnlyReq("Characters Only");

        OptionGroup group =
                OptionGroup.create(
                        "Weapons",
                        Set.of(choice),
                        Set.of(requirement),
                        1,
                        2
                );

        viewModel.selectGroup(group);
        viewModel.selectGroup(null);

        assertNull(viewModel.getSelectedGroup().get());

        assertEquals("", viewModel.getName().get());
        assertEquals(0, viewModel.getMinSelections().get());
        assertEquals(0, viewModel.getMaxSelections().get());

        assertTrue(viewModel.getOptions().isEmpty());
        assertTrue(viewModel.getRequirements().isEmpty());
    }

    @Test
    void newGroup_ClearsSelectionAndFields() {

        OptionChoice choice =
                new OptionChoice("Power Weapon", 15);

        OptionGroup group =
                OptionGroup.create(
                        "Weapons",
                        Set.of(choice),
                        1,
                        2
                );

        viewModel.selectGroup(group);
        viewModel.newGroup();

        assertNull(viewModel.getSelectedGroup().get());

        assertEquals("", viewModel.getName().get());
        assertEquals(0, viewModel.getMinSelections().get());
        assertEquals(0, viewModel.getMaxSelections().get());

        assertTrue(viewModel.getOptions().isEmpty());
        assertTrue(viewModel.getRequirements().isEmpty());
    }

    // --------------------------------------------------
    // Saving tests
    // --------------------------------------------------

    @Test
    void saveGroup_CreatesNewGroup() {

        when(repository.save(any(OptionGroup.class)))
                .thenAnswer(invocation -> {
                    OptionGroup group =
                            invocation.getArgument(0);

                    group.setId(1L);

                    return group;
                });

        viewModel.getName().set("Weapons");
        viewModel.getMinSelections().set(0);
        viewModel.getMaxSelections().set(2);

        viewModel.getOptions().add(
                new OptionChoice("Power Weapon", 15)
        );

        viewModel.saveGroup();

        assertEquals(1, viewModel.getGroups().size());

        OptionGroup savedGroup =
                viewModel.getGroups().get(0);

        assertEquals(1L, savedGroup.getId());
        assertEquals("Weapons", savedGroup.getName());
        assertEquals(0, savedGroup.getMinSelections());
        assertEquals(2, savedGroup.getMaxSelections());

        assertEquals(
                savedGroup,
                viewModel.getSelectedGroup().get()
        );

        verify(repository).save(any(OptionGroup.class));
    }

    @Test
    void saveGroup_UpdatesExistingGroup() {

        OptionGroup group =
                OptionGroup.create("Weapons", 0, 2);

        group.setId(1L);

        viewModel.getGroups().add(group);
        viewModel.selectGroup(group);

        when(repository.save(any(OptionGroup.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0)
                );

        viewModel.getName().set("Weapon Upgrades");
        viewModel.getMinSelections().set(1);
        viewModel.getMaxSelections().set(3);

        viewModel.getOptions().add(
                new OptionChoice("Power Weapon", 15)
        );

        viewModel.saveGroup();

        assertEquals(1, viewModel.getGroups().size());

        assertEquals(
                "Weapon Upgrades",
                viewModel.getGroups().get(0).getName()
        );

        assertEquals(1, viewModel.getGroups().get(0)
                .getMinSelections());

        assertEquals(3, viewModel.getGroups().get(0)
                .getMaxSelections());

        verify(repository).save(group);
    }

    @Test
    void saveGroup_TrimsGroupName() {

        when(repository.save(any(OptionGroup.class)))
                .thenAnswer(invocation -> {
                    OptionGroup group =
                            invocation.getArgument(0);

                    group.setId(1L);

                    return group;
                });

        viewModel.getName().set("  Weapons  ");
        viewModel.getMinSelections().set(0);
        viewModel.getMaxSelections().set(2);

        viewModel.getOptions().add(
                new OptionChoice("Power Weapon", 15)
        );

        viewModel.saveGroup();

        assertEquals(
                "Weapons",
                viewModel.getGroups().get(0).getName()
        );
    }

    @Test
    void saveGroup_SavesChoicesAndRequirements() {

        OptionChoice choice =
                new OptionChoice("Power Weapon", 15);

        CharactersOnlyReq requirement =
                new CharactersOnlyReq("Characters Only");

        when(repository.save(any(OptionGroup.class)))
                .thenAnswer(invocation -> {
                    OptionGroup group =
                            invocation.getArgument(0);

                    group.setId(1L);

                    return group;
                });

        viewModel.getName().set("Weapons");
        viewModel.getMinSelections().set(0);
        viewModel.getMaxSelections().set(2);

        viewModel.getOptions().add(choice);
        viewModel.getRequirements().add(requirement);

        viewModel.saveGroup();

        OptionGroup savedGroup =
                viewModel.getGroups().get(0);

        assertEquals(1, savedGroup.getChoices().size());
        assertTrue(savedGroup.getChoices().contains(choice));

        assertEquals(1, savedGroup.getRequirements().size());
        assertTrue(savedGroup.getRequirements().contains(requirement));
    }

    // --------------------------------------------------
    // Validation tests
    // --------------------------------------------------

    @Test
    void saveGroup_RejectsEmptyName() {

        viewModel.getName().set("   ");

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.saveGroup()
        );

        assertEquals(
                "Group name cannot be empty.",
                viewModel.getValidationMessage().get()
        );

        verify(repository, never()).save(any());
    }

    @Test
    void saveGroup_RejectsNegativeMinimumSelections() {

        viewModel.getName().set("Weapons");
        viewModel.getMinSelections().set(-1);
        viewModel.getMaxSelections().set(2);

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.saveGroup()
        );

        assertEquals(
                "Minimum selections must be 0 or greater.",
                viewModel.getValidationMessage().get()
        );

        verify(repository, never()).save(any());
    }

    @Test
    void saveGroup_RejectsMaximumSelectionsBelowOne() {

        viewModel.getName().set("Weapons");
        viewModel.getMinSelections().set(0);
        viewModel.getMaxSelections().set(0);

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.saveGroup()
        );

        assertEquals(
                "Maximum selections must be at least 1.",
                viewModel.getValidationMessage().get()
        );

        verify(repository, never()).save(any());
    }

    @Test
    void saveGroup_RejectsMinimumGreaterThanMaximum() {

        viewModel.getName().set("Weapons");
        viewModel.getMinSelections().set(3);
        viewModel.getMaxSelections().set(2);

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.saveGroup()
        );

        assertEquals(
                "Minimum selections cannot exceed maximum selections.",
                viewModel.getValidationMessage().get()
        );

        verify(repository, never()).save(any());
    }

    @Test
    void saveGroup_RejectsEmptyOptions() {

        viewModel.getName().set("Weapons");
        viewModel.getMinSelections().set(0);
        viewModel.getMaxSelections().set(2);

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.saveGroup()
        );

        assertEquals(
                "Must select at least one Option Choice for a group.",
                viewModel.getValidationMessage().get()
        );

        verify(repository, never()).save(any());
    }

    // --------------------------------------------------
    // Deletion tests
    // --------------------------------------------------

    @Test
    void deleteGroup_DeletesExistingGroup() {

        OptionGroup group =
                OptionGroup.create("Weapons", 0, 2);

        group.setId(1L);

        viewModel.getGroups().add(group);
        viewModel.selectGroup(group);

        when(repository.findUsageDescriptions(1L))
                .thenReturn(List.of());

        boolean result = viewModel.deleteGroup();

        assertTrue(result);

        assertTrue(viewModel.getGroups().isEmpty());

        assertNull(viewModel.getSelectedGroup().get());

        assertEquals("", viewModel.getName().get());

        verify(repository).findUsageDescriptions(1L);
        verify(repository).delete(group);
    }

    @Test
    void deleteGroup_ReturnsFalseWhenNothingIsSelected() {

        boolean result = viewModel.deleteGroup();

        assertFalse(result);

        verify(repository, never()).delete(any());
        verify(repository, never()).findUsageDescriptions(any());
    }

    @Test
    void deleteGroup_RejectsGroupUsedByModel() {

        OptionGroup group =
                OptionGroup.create("Weapons", 0, 2);

        group.setId(1L);

        viewModel.selectGroup(group);

        when(repository.findUsageDescriptions(1L))
                .thenReturn(List.of("Model: Space Marine"));

        assertThrows(
                IllegalStateException.class,
                () -> viewModel.deleteGroup()
        );

        assertEquals(
                group,
                viewModel.getSelectedGroup().get()
        );

        verify(repository).findUsageDescriptions(1L);
        verify(repository, never()).delete(any());
    }

    @Test
    void deleteGroup_RejectsGroupUsedByUnit() {

        OptionGroup group =
                OptionGroup.create("Weapons", 0, 2);

        group.setId(1L);

        viewModel.selectGroup(group);

        when(repository.findUsageDescriptions(1L))
                .thenReturn(List.of("Unit: Tactical Squad"));

        assertThrows(
                IllegalStateException.class,
                () -> viewModel.deleteGroup()
        );

        verify(repository).findUsageDescriptions(1L);
        verify(repository, never()).delete(any());
    }

}
