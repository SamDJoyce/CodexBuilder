
package codexbuilder.model.requirements;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;

import codexbuilder.model.ModelDescription;
import codexbuilder.model.UnitType;
import codexbuilder.model.WargearDescription;

class ReqFactoryTest {

    // --------------------------------------------------
    // create()
    // --------------------------------------------------

    @Test
    void create_ArmouryWeaponLimit_ReturnsCorrectRequirement() {
        AbstractRequirement requirement =
                ReqFactory.create("armoury_weapon_limit");

        assertInstanceOf(ArmouryWeaponLimitReq.class, requirement);
        assertEquals("armoury_weapon_limit", requirement.getType());
    }

    @Test
    void create_ArmouryPointsLimit_ReturnsCorrectRequirement() {
        AbstractRequirement requirement =
                ReqFactory.create("armoury_points_limit");

        assertInstanceOf(ArmouryPointsLimitReq.class, requirement);
        assertEquals("armoury_points_limit", requirement.getType());
    }

    @Test
    void create_CannotHaveGear_ReturnsCorrectRequirement() {
        AbstractRequirement requirement =
                ReqFactory.create("cannot_have_gear");

        assertInstanceOf(CannotHaveGearReq.class, requirement);
        assertEquals("cannot_have_gear", requirement.getType());
    }

    @Test
    void create_CharactersOnly_ReturnsCorrectRequirement() {
        AbstractRequirement requirement =
                ReqFactory.create("characters_only");

        assertInstanceOf(CharactersOnlyReq.class, requirement);
        assertEquals("characters_only", requirement.getType());
    }

    @Test
    void create_MaxPerModelCount_ReturnsCorrectRequirement() {
        AbstractRequirement requirement =
                ReqFactory.create("max_per_model_count");

        assertInstanceOf(MaxPerModelCountReq.class, requirement);
        assertEquals("max_per_model_count", requirement.getType());
    }

    @Test
    void create_MaxSelection_ReturnsCorrectRequirement() {
        AbstractRequirement requirement =
                ReqFactory.create("max_selection");

        assertInstanceOf(MaxSelectionReq.class, requirement);
        assertEquals("max_selection", requirement.getType());
    }

    @Test
    void create_ModelCount_ReturnsCorrectRequirement() {
        AbstractRequirement requirement =
                ReqFactory.create("model_count");

        assertInstanceOf(ModelCountReq.class, requirement);
        assertEquals("model_count", requirement.getType());
    }

    @Test
    void create_MustHaveGear_ReturnsCorrectRequirement() {
        AbstractRequirement requirement =
                ReqFactory.create("must_have_gear");

        assertInstanceOf(MustHaveGearReq.class, requirement);
        assertEquals("must_have_gear", requirement.getType());
    }

    @Test
    void create_MustHaveType_ReturnsCorrectRequirement() {
        AbstractRequirement requirement =
                ReqFactory.create("must_have_type");

        assertInstanceOf(MustHaveTypeReq.class, requirement);
        assertEquals("must_have_type", requirement.getType());
    }

    @Test
    void create_MustStartWithGear_ReturnsCorrectRequirement() {
        AbstractRequirement requirement =
                ReqFactory.create("must_start_with_gear");

        assertInstanceOf(MustStartWithGearReq.class, requirement);
        assertEquals("must_start_with_gear", requirement.getType());
    }

    @Test
    void create_UppercaseType_ReturnsCorrectRequirement() {
        AbstractRequirement requirement =
                ReqFactory.create("CHARACTERS_ONLY");

        assertInstanceOf(CharactersOnlyReq.class, requirement);
    }

    @Test
    void create_UnsupportedType_ThrowsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ReqFactory.create("unsupported_requirement")
        );

        assertEquals(
                "Requirement type unsupported by factory: unsupported_requirement",
                exception.getMessage()
        );
    }

    // --------------------------------------------------
    // charactersOnly()
    // --------------------------------------------------

    @Test
    void charactersOnly_CreatesRequirement() {
        CharactersOnlyReq requirement =
                ReqFactory.charactersOnly("Characters Only");

        assertEquals("Characters Only", requirement.getName());
        assertEquals("characters_only", requirement.getType());
    }

    // --------------------------------------------------
    // maxSelection()
    // --------------------------------------------------

    @Test
    void maxSelection_CreatesRequirementWithMaximum() {
        MaxSelectionReq requirement =
                ReqFactory.maxSelection("Maximum Selection", 3);

        assertEquals("Maximum Selection", requirement.getName());
        assertEquals(3, requirement.getMaxSelection());
        assertEquals("max_selection", requirement.getType());
    }

    // --------------------------------------------------
    // maxPerModelCount()
    // --------------------------------------------------

    @Test
    void maxPerModelCount_WithoutModel_CreatesRequirement() {
        MaxPerModelCountReq requirement =
                ReqFactory.maxPerModelCount("Maximum Per Model", 2);

        assertEquals("Maximum Per Model", requirement.getName());
        assertEquals(2, requirement.getRate());
        assertEquals("max_per_model_count", requirement.getType());
    }

    @Test
    void maxPerModelCount_WithModel_CreatesRequirement() {
        ModelDescription model = mock(ModelDescription.class);

        MaxPerModelCountReq requirement =
                ReqFactory.maxPerModelCount("Maximum Per Model", model, 4);

        assertEquals("Maximum Per Model", requirement.getName());
        assertSame(model, requirement.getModel());
        assertEquals(4, requirement.getRate());
    }

    // --------------------------------------------------
    // modelCount()
    // --------------------------------------------------

    @Test
    void modelCount_CreatesRequirementWithMinimumAndMaximum() {
        ModelCountReq requirement =
                ReqFactory.modelCount("Model Count", 5, 10);

        assertEquals("Model Count", requirement.getName());
        assertEquals(5, requirement.getMinimum());
        assertEquals(10, requirement.getMaximum());
        assertEquals("model_count", requirement.getType());
    }

    // --------------------------------------------------
    // mustHaveType()
    // --------------------------------------------------

    @Test
    void mustHaveType_CreatesRequirementWithUnitType() {
        MustHaveTypeReq requirement =
                ReqFactory.mustHaveType("Must Have Infantry", UnitType.INFANTRY);

        assertEquals("Must Have Infantry", requirement.getName());
        assertEquals(UnitType.INFANTRY, requirement.getRequiredType());
        assertEquals("must_have_type", requirement.getType());
    }

    // --------------------------------------------------
    // mustHaveGear()
    // --------------------------------------------------

    @Test
    void mustHaveGear_WithoutGear_CreatesRequirement() {
        MustHaveGearReq requirement =
                ReqFactory.mustHaveGear("Must Have Gear");

        assertEquals("Must Have Gear", requirement.getName());
        assertEquals("must_have_gear", requirement.getType());
    }

    @Test
    void mustHaveGear_WithGear_CreatesRequirement() {
        WargearDescription gear = mock(WargearDescription.class);

        MustHaveGearReq requirement =
                ReqFactory.mustHaveGear("Must Have Gear", gear);

        assertEquals("Must Have Gear", requirement.getName());
        assertSame(gear, requirement.getRequiredGear());
    }

    // --------------------------------------------------
    // mustStartWithGear()
    // --------------------------------------------------

    @Test
    void mustStartWithGear_WithoutGear_CreatesRequirement() {
        MustStartWithGearReq requirement =
                ReqFactory.mustStartWithGear("Starting Gear");

        assertEquals("Starting Gear", requirement.getName());
        assertEquals("must_start_with_gear", requirement.getType());
    }

    @Test
    void mustStartWithGear_WithGear_CreatesRequirement() {
        WargearDescription gear = mock(WargearDescription.class);

        MustStartWithGearReq requirement =
                ReqFactory.mustStartWithGear("Starting Gear", gear);

        assertEquals("Starting Gear", requirement.getName());
        assertSame(gear, requirement.getRequiredGear());
    }

    // --------------------------------------------------
    // cannotHaveGear()
    // --------------------------------------------------

    @Test
    void cannotHaveGear_WithoutGear_CreatesRequirement() {
        CannotHaveGearReq requirement =
                ReqFactory.cannotHaveGear("Cannot Have Gear");

        assertEquals("Cannot Have Gear", requirement.getName());
        assertEquals("cannot_have_gear", requirement.getType());
    }

    @Test
    void cannotHaveGear_WithGear_CreatesRequirement() {
        WargearDescription gear = mock(WargearDescription.class);

        CannotHaveGearReq requirement =
                ReqFactory.cannotHaveGear("Cannot Have Gear", gear);

        assertEquals("Cannot Have Gear", requirement.getName());
        assertSame(gear, requirement.getBlockingGear());
    }

    // --------------------------------------------------
    // armouryPointsLimit()
    // --------------------------------------------------

    @Test
    void armouryPointsLimit_CreatesRequirementWithLimit() {
        ArmouryPointsLimitReq requirement =
                ReqFactory.armouryPointsLimit("Armoury Points Limit", 100);

        assertEquals("Armoury Points Limit", requirement.getName());
        assertEquals(100, requirement.getLimit());
        assertEquals("armoury_points_limit", requirement.getType());
    }

    // --------------------------------------------------
    // armouryWeaponLimit()
    // --------------------------------------------------

    @Test
    void armouryWeaponLimit_CreatesRequirement() {
        ArmouryWeaponLimitReq requirement =
                ReqFactory.armouryWeaponLimit("Armoury Weapon Limit");

        assertEquals("Armoury Weapon Limit", requirement.getName());
        assertEquals("armoury_weapon_limit", requirement.getType());
    }
}
