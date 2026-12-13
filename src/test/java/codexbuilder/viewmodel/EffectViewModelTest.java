
package codexbuilder.viewmodel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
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
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import codexbuilder.dao.EffectDAO;
import codexbuilder.model.ModelDescription;
import codexbuilder.model.UnitType;
import codexbuilder.model.WargearDescription;
import codexbuilder.model.effects.AbstractEffect;
import codexbuilder.model.effects.AddModelEffect;

@ExtendWith(MockitoExtension.class)
class EffectViewModelTest {

    @Mock
    private EffectDAO effectRepo;
    
    @Mock
    private ModelDescription terminator;
    
    @Mock
    private ModelDescription marine;

    private EffectViewModel viewModel;

    @BeforeEach
    void setUp() {
        viewModel = new EffectViewModel(effectRepo);
    }


    // loadEffects()

    @Test
    void loadEffectsLoadsAllEffects() {
        AbstractEffect effect1 = mock(AbstractEffect.class);
        AbstractEffect effect2 = mock(AbstractEffect.class);

        when(effectRepo.findAll()).thenReturn(List.of(effect1, effect2));

        viewModel.loadEffects();

        assertEquals(2, viewModel.getEffects().size());
        assertTrue(viewModel.getEffects().contains(effect1));
        assertTrue(viewModel.getEffects().contains(effect2));
    }

    @Test
    void loadEffectsReturnsEmptyListWhenNoEffectsExist() {
        when(effectRepo.findAll()).thenReturn(List.of());

        viewModel.loadEffects();

        assertTrue(viewModel.getEffects().isEmpty());
    }

    @Test
    void loadEffectsReplacesExistingEffects() {
        AbstractEffect effect1 = mock(AbstractEffect.class);
        AbstractEffect effect2 = mock(AbstractEffect.class);

        when(effectRepo.findAll()).thenReturn(
            List.of(effect1),
            List.of(effect2)
        );

        viewModel.loadEffects();
        viewModel.loadEffects();

        assertEquals(1, viewModel.getEffects().size());
        assertSame(effect2, viewModel.getEffects().get(0));
    }


    // selectEffect()

    @Test
    void selectEffectPopulatesViewModelProperties() {
        AbstractEffect effect = mock(AbstractEffect.class);

        WargearDescription gear = mock(WargearDescription.class);
        WargearDescription add = mock(WargearDescription.class);
        WargearDescription remove = mock(WargearDescription.class);

        ModelDescription model = mock(ModelDescription.class);
        ModelDescription newModel = mock(ModelDescription.class);
        ModelDescription oldModel = mock(ModelDescription.class);

        UnitType unitType = UnitType.values()[0];

        when(effect.getName()).thenReturn("Test Effect");
        when(effect.getType()).thenReturn("add_wargear");
        when(effect.getNewName()).thenReturn("New Name");
        when(effect.getStat()).thenReturn("Strength");

        when(effect.getPointsPerModel()).thenReturn(5);
        when(effect.getModifier()).thenReturn(2);

        when(effect.getGear()).thenReturn(gear);
        when(effect.getAdd()).thenReturn(add);
        when(effect.getRemove()).thenReturn(remove);

        when(effect.getUnitType()).thenReturn(unitType);

        when(effect.getModel()).thenReturn(model);
        when(effect.getNewModel()).thenReturn(newModel);
        when(effect.getOldModel()).thenReturn(oldModel);

        viewModel.selectEffect(effect);

        assertSame(effect, viewModel.getSelectedEffect().get());

        assertEquals("Test Effect", viewModel.getName().get());
        assertEquals("add_wargear", viewModel.getType().get());
        assertEquals("New Name", viewModel.getNewName().get());
        assertEquals("Strength", viewModel.getStat().get());

        assertEquals(5, viewModel.getPointsPerModel().get());
        assertEquals(2, viewModel.getModifier().get());

        assertSame(gear, viewModel.getGear().get());
        assertSame(add, viewModel.getAdd().get());
        assertSame(remove, viewModel.getRemove().get());

        assertSame(unitType, viewModel.getUnitType().get());

        assertSame(model, viewModel.getModel().get());
        assertSame(newModel, viewModel.getNewModel().get());
        assertSame(oldModel, viewModel.getOldModel().get());
    }

    @Test
    void selectEffectClearsFieldsWhenEffectIsNull() {
        AbstractEffect effect = mock(AbstractEffect.class);

        when(effect.getName()).thenReturn("Test Effect");

        viewModel.selectEffect(effect);
        viewModel.selectEffect(null);

        assertNull(viewModel.getSelectedEffect().get());

        assertEquals("", viewModel.getName().get());
        assertEquals("", viewModel.getType().get());
        assertEquals("", viewModel.getNewName().get());
        assertEquals("", viewModel.getStat().get());

        assertEquals(0, viewModel.getPointsPerModel().get());
        assertEquals(0, viewModel.getModifier().get());

        assertNull(viewModel.getGear().get());
        assertNull(viewModel.getAdd().get());
        assertNull(viewModel.getRemove().get());

        assertNull(viewModel.getUnitType().get());

        assertNull(viewModel.getModel().get());
        assertNull(viewModel.getNewModel().get());
        assertNull(viewModel.getOldModel().get());
    }


    // newEffect()

    @Test
    void newEffectCreatesEffect() {
        viewModel.newEffect("add_wargear");

        assertNotNull(viewModel.getSelectedEffect().get());
    }

    @Test
    void newEffectThrowsExceptionWhenTypeIsNull() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> viewModel.newEffect(null)
        );

        assertEquals(
            "Effect type cannot be null",
            exception.getMessage()
        );
    }

    @Test
    void newEffectThrowsExceptionForUnsupportedType() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> viewModel.newEffect("unsupported_type")
        );

        assertEquals(
            "Unsupported Effect type: unsupported_type",
            exception.getMessage()
        );
    }


    // saveEffect()

    @Test
    void saveEffectReturnsFalseWhenNoEffectIsSelected() {
        boolean result = viewModel.saveEffect();

        assertFalse(result);

        assertEquals(
            "Select or create an Effect first",
            viewModel.getValidationMessage().get()
        );

        verify(effectRepo, never()).save(any());
    }

    @Test
    void saveEffectReturnsFalseWhenNameIsNull() {
        AbstractEffect effect = mock(AbstractEffect.class);

        viewModel.selectEffect(effect);
        viewModel.getName().set(null);

        boolean result = viewModel.saveEffect();

        assertFalse(result);

        assertEquals(
            "An Effect name is required",
            viewModel.getValidationMessage().get()
        );

        verify(effectRepo, never()).save(any());
    }

    @Test
    void saveEffectReturnsFalseWhenNameIsBlank() {
        AbstractEffect effect = mock(AbstractEffect.class);

        viewModel.selectEffect(effect);
        viewModel.getName().set("   ");

        boolean result = viewModel.saveEffect();

        assertFalse(result);

        assertEquals(
            "An Effect name is required",
            viewModel.getValidationMessage().get()
        );

        verify(effectRepo, never()).save(any());
    }

    @Test
    void saveEffectSavesAndAddsNewEffect() {
        AbstractEffect effect = mock(AbstractEffect.class);
        AbstractEffect savedEffect = mock(AbstractEffect.class);

        WargearDescription gear = mock(WargearDescription.class);
        WargearDescription add = mock(WargearDescription.class);
        WargearDescription remove = mock(WargearDescription.class);

        ModelDescription model = mock(ModelDescription.class);
        ModelDescription newModel = mock(ModelDescription.class);
        ModelDescription oldModel = mock(ModelDescription.class);

        UnitType unitType = UnitType.values()[0];

        viewModel.selectEffect(effect);

        viewModel.getName().set("Test Effect");
        viewModel.getNewName().set("New Name");
        viewModel.getStat().set("Strength");

        viewModel.getPointsPerModel().set(5);
        viewModel.getModifier().set(2);

        viewModel.getGear().set(gear);
        viewModel.getAdd().set(add);
        viewModel.getRemove().set(remove);

        viewModel.getUnitType().set(unitType);

        viewModel.getModel().set(model);
        viewModel.getNewModel().set(newModel);
        viewModel.getOldModel().set(oldModel);

        when(effectRepo.save(effect)).thenReturn(savedEffect);

        boolean result = viewModel.saveEffect();

        assertTrue(result);

        verify(effectRepo).save(effect);

        verify(effect).setName("Test Effect");
        verify(effect).setNewName("New Name");
        verify(effect).setStat("Strength");

        verify(effect).setPointsPerModel(5);
        verify(effect).setModifier(2);

        verify(effect).setGear(gear);
        verify(effect).setAdd(add);
        verify(effect).setRemove(remove);

        verify(effect).setUnitType(unitType);

        verify(effect).setModel(model);
        verify(effect).setNewModel(newModel);
        verify(effect).setOldModel(oldModel);

        assertSame(savedEffect, viewModel.getSelectedEffect().get());

        assertEquals(1, viewModel.getEffects().size());
        assertSame(savedEffect, viewModel.getEffects().get(0));
    }

    @Test
    void saveEffectUpdatesExistingEffect() {
        Long id = 1L;

        AbstractEffect existingEffect = mock(AbstractEffect.class);
        AbstractEffect savedEffect = mock(AbstractEffect.class);

        when(existingEffect.getId()).thenReturn(id);
        when(savedEffect.getId()).thenReturn(id);

        // Add an existing Effect directly to the observable list.
        viewModel.getEffects().add(existingEffect);

        viewModel.selectEffect(existingEffect);
        viewModel.getName().set("Updated Effect");

        when(effectRepo.save(existingEffect)).thenReturn(savedEffect);

        boolean result = viewModel.saveEffect();

        assertTrue(result);

        verify(effectRepo).save(existingEffect);

        assertEquals(1, viewModel.getEffects().size());
        assertSame(savedEffect, viewModel.getEffects().get(0));
    }


    // deleteEffect()

    @Test
    void deleteEffectRemovesSelectedEffect() {
        Long id = 1L;

        AbstractEffect effect = mock(AbstractEffect.class);

        when(effect.getId()).thenReturn(id);

        // Add an existing Effect directly to the observable list.
        viewModel.getEffects().add(effect);

        viewModel.selectEffect(effect);
        viewModel.deleteEffect();

        verify(effectRepo).delete(effect);

        assertTrue(viewModel.getEffects().isEmpty());
        assertNull(viewModel.getSelectedEffect().get());
    }

    @Test
    void deleteEffectDoesNothingWhenNothingIsSelected() {
        viewModel.deleteEffect();

        verify(effectRepo, never()).delete(any());

        assertTrue(viewModel.getEffects().isEmpty());
        assertNull(viewModel.getSelectedEffect().get());
    }
    
    @Test
    void saveEffect_AddModelEffectWithoutModel_ReturnsFalse() {

        // Arrange
        viewModel.newEffect("add_model");
        viewModel.getName().set("Add Terminator");
        viewModel.getModel().set(null);

        // Act
        boolean result = viewModel.saveEffect();

        // Assert
        assertFalse(result);
        assertEquals(
                "Select a Model for the Add Model Effect.",
                viewModel.getValidationMessage().get()
        );

        verify(effectRepo, never()).save(any());
    }
    
    @Test
    void saveEffect_AddModelEffectWithModel_SavesSelectedModel() {

        // Arrange
        viewModel.newEffect("add_model");
        viewModel.getName().set("Add Terminator");
        viewModel.getModel().set(terminator);

        when(effectRepo.save(any(AbstractEffect.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        boolean result = viewModel.saveEffect();

        // Assert
        assertTrue(result);

        ArgumentCaptor<AbstractEffect> captor =
                ArgumentCaptor.forClass(AbstractEffect.class);

        verify(effectRepo).save(captor.capture());

        AddModelEffect savedEffect =
                (AddModelEffect) captor.getValue();

        assertSame(terminator, savedEffect.getModel());
    }
    @Test
    void saveEffect_ReplaceModelWithoutOldModel_ReturnsFalse() {

        // Arrange
        viewModel.newEffect("replace_model");
        viewModel.getName().set("Replace Marine");
        viewModel.getOldModel().set(null);
        viewModel.getNewModel().set(terminator);

        // Act
        boolean result = viewModel.saveEffect();

        // Assert
        assertFalse(result);

        assertEquals(
                "Select the Model that will be replaced.",
                viewModel.getValidationMessage().get()
        );

        verify(effectRepo, never()).save(any());
    }
    
    @Test
    void saveEffect_ReplaceModelWithoutNewModel_ReturnsFalse() {

        // Arrange
        viewModel.newEffect("replace_model");
        viewModel.getName().set("Replace Marine");
        viewModel.getOldModel().set(marine);
        viewModel.getNewModel().set(null);

        // Act
        boolean result = viewModel.saveEffect();

        // Assert
        assertFalse(result);

        assertEquals(
                "Select the replacement Model.",
                viewModel.getValidationMessage().get()
        );

        verify(effectRepo, never()).save(any());
    }
    
    @Test
    void saveEffect_ReplaceModelWithSameModel_ReturnsFalse() {

        // Arrange
        viewModel.newEffect("replace_model");
        viewModel.getName().set("Replace Marine");
        viewModel.getOldModel().set(marine);
        viewModel.getNewModel().set(marine);

        // Act
        boolean result = viewModel.saveEffect();

        // Assert
        assertFalse(result);

        assertEquals(
                "The replacement Model must be different "
                + "from the Model being replaced.",
                viewModel.getValidationMessage().get()
        );

        verify(effectRepo, never()).save(any());
    }
}
