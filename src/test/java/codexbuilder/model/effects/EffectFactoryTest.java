
package codexbuilder.model.effects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;

import codexbuilder.model.ModelDescription;
import codexbuilder.model.UnitType;
import codexbuilder.model.WargearDescription;

class EffectFactoryTest {

    // --------------------------------------------------
    // create()
    // --------------------------------------------------

    @Test
    void create_AddGearToSquad_ReturnsCorrectEffect() {
        AbstractEffect effect = EffectFactory.create("add_gear_to_squad");

        assertInstanceOf(AddGearToSquadEffect.class, effect);
        assertEquals("add_gear_to_squad", effect.getType());
    }

    @Test
    void create_AddModel_ReturnsCorrectEffect() {
        AbstractEffect effect = EffectFactory.create("add_model");

        assertInstanceOf(AddModelEffect.class, effect);
        assertEquals("add_model", effect.getType());
    }

    @Test
    void create_AddModelType_ReturnsCorrectEffect() {
        AbstractEffect effect = EffectFactory.create("add_model_type");

        assertInstanceOf(AddModelTypeEffect.class, effect);
        assertEquals("add_model_type", effect.getType());
    }

    @Test
    void create_AddWargear_ReturnsCorrectEffect() {
        AbstractEffect effect = EffectFactory.create("add_wargear");

        assertInstanceOf(AddWargearEffect.class, effect);
        assertEquals("add_wargear", effect.getType());
    }

    @Test
    void create_ChangeModelName_ReturnsCorrectEffect() {
        AbstractEffect effect = EffectFactory.create("change_model_name");

        assertInstanceOf(ChangeModelNameEffect.class, effect);
        assertEquals("change_model_name", effect.getType());
    }

    @Test
    void create_ModifyStat_ReturnsCorrectEffect() {
        AbstractEffect effect = EffectFactory.create("modify_stat");

        assertInstanceOf(ModifyStatEffect.class, effect);
        assertEquals("modify_stat", effect.getType());
    }

    @Test
    void create_RemoveWargear_ReturnsCorrectEffect() {
        AbstractEffect effect = EffectFactory.create("remove_wargear");

        assertInstanceOf(RemoveWargearEffect.class, effect);
        assertEquals("remove_wargear", effect.getType());
    }

    @Test
    void create_ReplaceModel_ReturnsCorrectEffect() {
        AbstractEffect effect = EffectFactory.create("replace_model");

        assertInstanceOf(ReplaceModelEffect.class, effect);
        assertEquals("replace_model", effect.getType());
    }

    @Test
    void create_ReplaceWargear_ReturnsCorrectEffect() {
        AbstractEffect effect = EffectFactory.create("replace_wargear");

        assertInstanceOf(ReplaceWargearEffect.class, effect);
        assertEquals("replace_wargear", effect.getType());
    }

    @Test
    void create_UppercaseType_ReturnsCorrectEffect() {
        AbstractEffect effect = EffectFactory.create("ADD_MODEL");

        assertInstanceOf(AddModelEffect.class, effect);
    }

    @Test
    void create_UnsupportedType_ThrowsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> EffectFactory.create("unsupported_effect")
        );

        assertEquals(
                "Effect type unsupported by factory: unsupported_effect",
                exception.getMessage()
        );
    }

    // --------------------------------------------------
    // addModel()
    // --------------------------------------------------

    @Test
    void addModel_WithName_CreatesEffect() {
        AddModelEffect effect = EffectFactory.addModel("Add Marine");

        assertEquals("Add Marine", effect.getName());
        assertEquals("add_model", effect.getType());
    }

    @Test
    void addModel_WithNameAndModel_CreatesEffect() {
        ModelDescription model = mock(ModelDescription.class);

        AddModelEffect effect = EffectFactory.addModel("Add Marine", model);

        assertEquals("Add Marine", effect.getName());
        assertSame(model, effect.getModel());
    }

    // --------------------------------------------------
    // replaceModel()
    // --------------------------------------------------

    @Test
    void replaceModel_WithName_CreatesEffect() {
        ReplaceModelEffect effect = EffectFactory.replaceModel("Replace Marine");

        assertEquals("Replace Marine", effect.getName());
        assertEquals("replace_model", effect.getType());
    }

    @Test
    void replaceModel_WithModels_CreatesEffect() {
        ModelDescription newModel = mock(ModelDescription.class);
        ModelDescription oldModel = mock(ModelDescription.class);

        ReplaceModelEffect effect = EffectFactory.replaceModel(
                "Replace Marine",
                newModel,
                oldModel
        );

        assertEquals("Replace Marine", effect.getName());
        assertSame(newModel, effect.getNewModel());
        assertSame(oldModel, effect.getOldModel());
    }

    // --------------------------------------------------
    // addWargear()
    // --------------------------------------------------

    @Test
    void addWargear_WithName_CreatesEffect() {
        AddWargearEffect effect = EffectFactory.addWargear("Add Bolter");

        assertEquals("Add Bolter", effect.getName());
        assertEquals("add_wargear", effect.getType());
    }

    @Test
    void addWargear_WithNameAndGear_CreatesEffect() {
        WargearDescription gear = mock(WargearDescription.class);

        AddWargearEffect effect = EffectFactory.addWargear("Add Bolter", gear);

        assertEquals("Add Bolter", effect.getName());
        assertSame(gear, effect.getGear());
    }

    // --------------------------------------------------
    // removeWargear()
    // --------------------------------------------------

    @Test
    void removeWargear_WithName_CreatesEffect() {
        RemoveWargearEffect effect = EffectFactory.removeWargear("Remove Bolter");

        assertEquals("Remove Bolter", effect.getName());
        assertEquals("remove_wargear", effect.getType());
    }

    @Test
    void removeWargear_WithNameAndGear_CreatesEffect() {
        WargearDescription gear = mock(WargearDescription.class);

        RemoveWargearEffect effect = EffectFactory.removeWargear(
                "Remove Bolter",
                gear
        );

        assertEquals("Remove Bolter", effect.getName());
        assertSame(gear, effect.getRemove());
    }

    // --------------------------------------------------
    // replaceWargear()
    // --------------------------------------------------

    @Test
    void replaceWargear_WithName_CreatesEffect() {
        ReplaceWargearEffect effect = EffectFactory.replaceWargear("Replace Bolter");

        assertEquals("Replace Bolter", effect.getName());
        assertEquals("replace_wargear", effect.getType());
    }

    @Test
    void replaceWargear_WithGear_CreatesEffect() {
        WargearDescription remove = mock(WargearDescription.class);
        WargearDescription add = mock(WargearDescription.class);

        ReplaceWargearEffect effect = EffectFactory.replaceWargear(
                "Replace Bolter",
                remove,
                add
        );

        assertEquals("Replace Bolter", effect.getName());
        assertSame(remove, effect.getRemove());
        assertSame(add, effect.getAdd());
    }

    // --------------------------------------------------
    // addGearToSquad()
    // --------------------------------------------------

    @Test
    void addGearToSquad_WithName_CreatesEffect() {
        AddGearToSquadEffect effect = EffectFactory.addGearToSquad("Squad Bolters");

        assertEquals("Squad Bolters", effect.getName());
        assertEquals("add_gear_to_squad", effect.getType());
    }

    @Test
    void addGearToSquad_WithGearAndPoints_CreatesEffect() {
        WargearDescription gear = mock(WargearDescription.class);

        AddGearToSquadEffect effect = EffectFactory.addGearToSquad(
                "Squad Bolters",
                gear,
                5
        );

        assertEquals("Squad Bolters", effect.getName());
        assertSame(gear, effect.getGear());
        assertEquals(5, effect.getPointsPerModel());
    }

    // --------------------------------------------------
    // modifyStat()
    // --------------------------------------------------

    @Test
    void modifyStat_WithName_CreatesEffect() {
        ModifyStatEffect effect = EffectFactory.modifyStat("Improve Strength");

        assertEquals("Improve Strength", effect.getName());
        assertEquals("modify_stat", effect.getType());
    }

    @Test
    void modifyStat_WithStatAndModifier_CreatesEffect() {
        ModifyStatEffect effect = EffectFactory.modifyStat(
                "Improve Strength",
                "Strength",
                1
        );

        assertEquals("Improve Strength", effect.getName());
        assertEquals("Strength", effect.getStat());
        assertEquals(1, effect.getModifier());
    }

    // --------------------------------------------------
    // changeModelName()
    // --------------------------------------------------

    @Test
    void changeModelName_WithEffectName_CreatesEffect() {
        ChangeModelNameEffect effect = EffectFactory.changeModelName("Rename Marine");

        assertEquals("Rename Marine", effect.getName());
        assertEquals("change_model_name", effect.getType());
    }

    @Test
    void changeModelName_WithNewName_CreatesEffect() {
        ChangeModelNameEffect effect = EffectFactory.changeModelName(
                "Rename Marine",
                "Veteran Marine"
        );

        assertEquals("Rename Marine", effect.getName());
        assertEquals("Veteran Marine", effect.getNewName());
    }

    // --------------------------------------------------
    // addModelType()
    // --------------------------------------------------

    @Test
    void addModelType_WithNameAndType_CreatesEffect() {
        AddModelTypeEffect effect = EffectFactory.addModelType(
                "Add Infantry",
                UnitType.INFANTRY
        );

        assertEquals("Add Infantry", effect.getName());
        assertEquals(UnitType.INFANTRY, effect.getUnitType());
        assertEquals("add_model_type", effect.getType());
    }
}
