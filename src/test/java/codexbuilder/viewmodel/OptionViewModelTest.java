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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import codexbuilder.model.effects.ChangeModelNameEffect;
import codexbuilder.model.options.OptionChoice;
import codexbuilder.model.requirements.CharactersOnlyReq;
import codexbuilder.repository.OptionRepository;

class OptionViewModelTest {

    private OptionRepository repository;
    private OptionViewModel viewModel;

    @BeforeEach
    void setUp() {
        repository = mock(OptionRepository.class);
        viewModel = new OptionViewModel(repository);
    }

    // Loading tests

    @Test
    void loadOptions_LoadsAllOptions() {

        OptionChoice option1 =
                new OptionChoice("Veteran", 10);

        OptionChoice option2 =
                new OptionChoice("Champion", 15);

        when(repository.findAll())
                .thenReturn(List.of(option1, option2));

        viewModel.loadOptions();

        assertEquals(2, viewModel.getOptions().size());
        assertTrue(viewModel.getOptions().contains(option1));
        assertTrue(viewModel.getOptions().contains(option2));

        verify(repository).findAll();
    }

    @Test
    void loadOptions_LoadsEmptyList() {

        when(repository.findAll())
                .thenReturn(List.of());

        viewModel.loadOptions();

        assertTrue(viewModel.getOptions().isEmpty());

        verify(repository).findAll();
    }

    // Selection tests

    @Test
    void selectOption_LoadsOptionFields() {

        OptionChoice option =
                new OptionChoice("Veteran", 10);

        viewModel.selectOption(option);

        assertEquals(option, viewModel.getSelectedOption().get());
        assertEquals("Veteran", viewModel.getName().get());
        assertEquals(10, viewModel.getPoints().get());
    }

    @Test
    void selectOption_LoadsRequirementsAndEffects() {

        CharactersOnlyReq requirement =
                new CharactersOnlyReq("Characters only");

        ChangeModelNameEffect effect =
                new ChangeModelNameEffect(
                        "Rename model",
                        "Veteran");

        OptionChoice option =
                new OptionChoice("Veteran", 10);

        option.addRequirement(requirement);
        option.addEffect(effect);

        viewModel.selectOption(option);

        assertEquals(1, viewModel.getRequirements().size());
        assertTrue(viewModel.getRequirements().contains(requirement));

        assertEquals(1, viewModel.getEffects().size());
        assertTrue(viewModel.getEffects().contains(effect));
    }

    @Test
    void selectOption_ClearsPreviousCollections() {

        CharactersOnlyReq firstRequirement =
                new CharactersOnlyReq("First requirement");

        ChangeModelNameEffect firstEffect =
                new ChangeModelNameEffect("First effect");

        OptionChoice firstOption =
                new OptionChoice("First option", 5);

        firstOption.addRequirement(firstRequirement);
        firstOption.addEffect(firstEffect);

        OptionChoice secondOption =
                new OptionChoice("Second option", 10);

        viewModel.selectOption(firstOption);
        viewModel.selectOption(secondOption);

        assertTrue(viewModel.getRequirements().isEmpty());
        assertTrue(viewModel.getEffects().isEmpty());

        assertEquals("Second option", viewModel.getName().get());
        assertEquals(10, viewModel.getPoints().get());
    }

    @Test
    void selectOptionNull_ClearsFields() {

        OptionChoice option =
                new OptionChoice("Veteran", 10);

        viewModel.selectOption(option);
        viewModel.selectOption(null);

        assertNull(viewModel.getSelectedOption().get());
        assertEquals("", viewModel.getName().get());
        assertEquals(0, viewModel.getPoints().get());
        assertTrue(viewModel.getRequirements().isEmpty());
        assertTrue(viewModel.getEffects().isEmpty());
    }

    @Test
    void newOption_ClearsSelectionAndFields() {

        OptionChoice option =
                new OptionChoice("Veteran", 10);

        viewModel.selectOption(option);
        viewModel.newOption();

        assertNull(viewModel.getSelectedOption().get());
        assertEquals("", viewModel.getName().get());
        assertEquals(0, viewModel.getPoints().get());
        assertTrue(viewModel.getRequirements().isEmpty());
        assertTrue(viewModel.getEffects().isEmpty());
    }

    // Saving tests

    @Test
    void saveOption_CreatesNewOption() {

        when(repository.save(any(OptionChoice.class)))
                .thenAnswer(invocation -> {
                    OptionChoice option =
                            invocation.getArgument(0);

                    option.setId(1L);

                    return option;
                });

        viewModel.getName().set("Veteran");
        viewModel.getPoints().set(10);

        viewModel.saveOption();

        assertEquals(1, viewModel.getOptions().size());

        OptionChoice savedOption =
                viewModel.getOptions().get(0);

        assertEquals(1L, savedOption.getId());
        assertEquals("Veteran", savedOption.getName());
        assertEquals(10, savedOption.getPoints());

        assertEquals(savedOption, viewModel.getSelectedOption().get());

        verify(repository).save(any(OptionChoice.class));
    }

    @Test
    void saveOption_SavesRequirementsAndEffects() {

        CharactersOnlyReq requirement =
                new CharactersOnlyReq("Characters only");

        ChangeModelNameEffect effect =
                new ChangeModelNameEffect(
                        "Rename model",
                        "Veteran");

        when(repository.save(any(OptionChoice.class)))
                .thenAnswer(invocation -> {
                    OptionChoice option =
                            invocation.getArgument(0);

                    option.setId(1L);

                    return option;
                });

        viewModel.getName().set("Veteran");
        viewModel.getPoints().set(10);

        viewModel.getRequirements().add(requirement);
        viewModel.getEffects().add(effect);

        viewModel.saveOption();

        OptionChoice savedOption =
                viewModel.getOptions().get(0);

        assertTrue(savedOption.getRequirements().contains(requirement));
        assertTrue(savedOption.getEffects().contains(effect));

        assertEquals(1, savedOption.getRequirements().size());
        assertEquals(1, savedOption.getEffects().size());
    }

    @Test
    void saveOption_TrimsOptionName() {

        when(repository.save(any(OptionChoice.class)))
                .thenAnswer(invocation -> {
                    OptionChoice option =
                            invocation.getArgument(0);

                    option.setId(1L);

                    return option;
                });

        viewModel.getName().set("  Veteran  ");
        viewModel.getPoints().set(10);

        viewModel.saveOption();

        assertEquals(
                "Veteran",
                viewModel.getOptions().get(0).getName());
    }

    @Test
    void saveOption_UpdatesExistingOption() {

        OptionChoice option =
                new OptionChoice("Veteran", 10);

        option.setId(1L);

        viewModel.getOptions().add(option);
        viewModel.selectOption(option);

        when(repository.save(any(OptionChoice.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        viewModel.getName().set("Veteran Sergeant");
        viewModel.getPoints().set(15);

        viewModel.saveOption();

        assertEquals(1, viewModel.getOptions().size());

        assertEquals(
                "Veteran Sergeant",
                viewModel.getOptions().get(0).getName());

        assertEquals(
                15,
                viewModel.getOptions().get(0).getPoints());

        verify(repository).save(option);
    }

    @Test
    void saveOption_RejectsEmptyName() {

        viewModel.getName().set("");
        viewModel.getPoints().set(10);

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.saveOption());

        verify(repository, never()).save(any());
        assertFalse(viewModel.getValidationMessage().get().isBlank());
    }

    @Test
    void saveOption_RejectsWhitespaceName() {

        viewModel.getName().set("   ");
        viewModel.getPoints().set(10);

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.saveOption());

        verify(repository, never()).save(any());
    }

    @Test
    void saveOption_RejectsNegativePoints() {

        viewModel.getName().set("Veteran");
        viewModel.getPoints().set(-1);

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.saveOption());

        verify(repository, never()).save(any());
        assertFalse(viewModel.getValidationMessage().get().isBlank());
    }

    // Deletion tests

    @Test
    void deleteOption_RemovesSelectedOption() {

        OptionChoice option =
                new OptionChoice("Veteran", 10);

        option.setId(1L);

        viewModel.getOptions().add(option);
        viewModel.selectOption(option);

        boolean result = viewModel.deleteOption();

        assertTrue(result);
        assertTrue(viewModel.getOptions().isEmpty());
        assertNull(viewModel.getSelectedOption().get());
        assertEquals("", viewModel.getName().get());
        assertEquals(0, viewModel.getPoints().get());

        verify(repository).delete(option);
    }

    @Test
    void deleteOption_ReturnsFalseWhenNothingIsSelected() {

        boolean result = viewModel.deleteOption();

        assertFalse(result);

        verify(repository, never()).delete(any());
        assertTrue(viewModel.getOptions().isEmpty());
    }

    // Field clearing tests

    @Test
    void clearFields_ClearsAllProperties() {

        CharactersOnlyReq requirement =
                new CharactersOnlyReq("Characters only");

        ChangeModelNameEffect effect =
                new ChangeModelNameEffect("Rename model");

        viewModel.getName().set("Veteran");
        viewModel.getPoints().set(10);

        viewModel.getRequirements().add(requirement);
        viewModel.getEffects().add(effect);

        viewModel.clearFields();

        assertEquals("", viewModel.getName().get());
        assertEquals(0, viewModel.getPoints().get());
        assertTrue(viewModel.getRequirements().isEmpty());
        assertTrue(viewModel.getEffects().isEmpty());
    }

    // Applying fields tests

    @Test
    void applyFields_UpdatesAllOptionProperties() {

        OptionChoice option =
                new OptionChoice("Original", 5);

        CharactersOnlyReq requirement =
                new CharactersOnlyReq("Characters only");

        ChangeModelNameEffect effect =
                new ChangeModelNameEffect("Rename model");

        viewModel.getName().set("  Veteran  ");
        viewModel.getPoints().set(15);

        viewModel.getRequirements().add(requirement);
        viewModel.getEffects().add(effect);

        viewModel.applyFields(option);

        assertEquals("Veteran", option.getName());
        assertEquals(15, option.getPoints());

        assertTrue(option.getRequirements().contains(requirement));
        assertTrue(option.getEffects().contains(effect));
    }

    @Test
    void applyFields_RejectsNullOption() {

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.applyFields(null));
    }
}