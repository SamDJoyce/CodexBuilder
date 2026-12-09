
package codexbuilder.viewmodel;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import codexbuilder.dao.RequirementDAO;
import codexbuilder.model.ModelDescription;
import codexbuilder.model.UnitType;
import codexbuilder.model.WargearDescription;
import codexbuilder.model.requirements.AbstractRequirement;

@ExtendWith(MockitoExtension.class)
class RequirementViewModelTest {

    @Mock
    private RequirementDAO reqRepo;

    private RequirementViewModel viewModel;

    @BeforeEach
    void setUp() {
        when(reqRepo.findAll()).thenReturn(List.of());
        viewModel = new RequirementViewModel(reqRepo);
    }


    // loadRequirements()

    @Test
    void loadRequirementsLoadsAllRequirements() {
        AbstractRequirement req1 = mock(AbstractRequirement.class);
        AbstractRequirement req2 = mock(AbstractRequirement.class);

        doReturn(List.of(req1, req2)).when(reqRepo).findAll();

        viewModel.loadRequirements();

        assertEquals(2, viewModel.getRequirements().size());
        assertTrue(viewModel.getRequirements().contains(req1));
        assertTrue(viewModel.getRequirements().contains(req2));
    }

    @Test
    void loadRequirementsReplacesExistingRequirements() {
        AbstractRequirement req1 = mock(AbstractRequirement.class);
        AbstractRequirement req2 = mock(AbstractRequirement.class);

        doReturn(List.of(req1), List.of(req2))
            .when(reqRepo).findAll();

        viewModel.loadRequirements();
        viewModel.loadRequirements();

        assertEquals(1, viewModel.getRequirements().size());
        assertSame(req2, viewModel.getRequirements().get(0));
    }


    // selectRequirement()

    @Test
    void selectRequirementPopulatesViewModelProperties() {
        AbstractRequirement req = mock(AbstractRequirement.class);

        WargearDescription blockingGear = mock(WargearDescription.class);
        WargearDescription requiredGear = mock(WargearDescription.class);
        ModelDescription model = mock(ModelDescription.class);
        UnitType requiredType = UnitType.values()[0];

        when(req.getName()).thenReturn("Test Requirement");
        when(req.getType()).thenReturn("must_have_type");

        when(req.getRate()).thenReturn(2);
        when(req.getMaxSelection()).thenReturn(3);
        when(req.getMaximum()).thenReturn(4);
        when(req.getMinimum()).thenReturn(1);
        when(req.getLimit()).thenReturn(5);

        when(req.getBlockingGear()).thenReturn(blockingGear);
        when(req.getRequiredGear()).thenReturn(requiredGear);
        when(req.getModel()).thenReturn(model);
        when(req.getRequiredType()).thenReturn(requiredType);

        viewModel.selectRequirement(req);

        assertSame(req, viewModel.getSelectedRequirement());

        assertEquals("Test Requirement", viewModel.nameProperty().get());
        assertEquals("must_have_type", viewModel.typeProperty().get());

        assertEquals(2, viewModel.rateProperty().get());
        assertEquals(3, viewModel.maxSelectionProperty().get());
        assertEquals(4, viewModel.maximumProperty().get());
        assertEquals(1, viewModel.minimumProperty().get());
        assertEquals(5, viewModel.limitProperty().get());

        assertSame(blockingGear, viewModel.blockingGearProperty().get());
        assertSame(requiredGear, viewModel.requiredGearProperty().get());
        assertSame(model, viewModel.modelProperty().get());
        assertSame(requiredType, viewModel.unitTypeProperty().get());
    }

    @Test
    void selectRequirementClearsFieldsWhenRequirementIsNull() {
        AbstractRequirement req = mock(AbstractRequirement.class);

        when(req.getName()).thenReturn("Test Requirement");

        viewModel.selectRequirement(req);
        viewModel.selectRequirement(null);

        assertNull(viewModel.getSelectedRequirement());

        assertEquals("", viewModel.nameProperty().get());
        assertNull(viewModel.typeProperty().get());

        assertEquals(0, viewModel.rateProperty().get());
        assertEquals(0, viewModel.maxSelectionProperty().get());
        assertEquals(0, viewModel.maximumProperty().get());
        assertEquals(0, viewModel.minimumProperty().get());
        assertEquals(0, viewModel.limitProperty().get());

        assertNull(viewModel.blockingGearProperty().get());
        assertNull(viewModel.requiredGearProperty().get());
        assertNull(viewModel.modelProperty().get());
        assertNull(viewModel.unitTypeProperty().get());
    }

    @Test
    void selectRequirementClearsValidationMessage() {
        viewModel.validationMessageProperty().set("Previous error");

        AbstractRequirement req = mock(AbstractRequirement.class);

        viewModel.selectRequirement(req);

        assertEquals("", viewModel.validationMessageProperty().get());
    }


    // newStatLine()

    @Test
    void newStatLineCreatesRequirement() {
        viewModel.newStatLine("must_have_type");

        assertNotNull(viewModel.getSelectedRequirement());
    }

    @Test
    void newStatLineAcceptsUppercaseRequirementType() {
        assertDoesNotThrow(
            () -> viewModel.newStatLine("MUST_HAVE_TYPE")
        );

        assertNotNull(viewModel.getSelectedRequirement());
    }

    @Test
    void newStatLineThrowsExceptionWhenTypeIsNull() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> viewModel.newStatLine(null)
        );

        assertEquals(
            "Requirement type cannot be null.",
            exception.getMessage()
        );
    }

    @Test
    void newStatLineThrowsExceptionForUnsupportedType() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> viewModel.newStatLine("unsupported_type")
        );

        assertEquals(
            "Unsupported Requirement type: unsupported_type",
            exception.getMessage()
        );
    }


    // saveRequirement()

    @Test
    void saveRequirementReturnsFalseWhenNoRequirementIsSelected() {
        boolean result = viewModel.saveRequirement();

        assertFalse(result);

        assertEquals(
            "Select or create a Requirement first.",
            viewModel.validationMessageProperty().get()
        );

        verify(reqRepo, never()).save(any());
    }

    @Test
    void saveRequirementReturnsFalseWhenNameIsNull() {
        AbstractRequirement req = mock(AbstractRequirement.class);

        viewModel.selectRequirement(req);
        viewModel.nameProperty().set(null);

        boolean result = viewModel.saveRequirement();

        assertFalse(result);

        assertEquals(
            "A Requirement name is required.",
            viewModel.validationMessageProperty().get()
        );

        verify(reqRepo, never()).save(any());
    }

    @Test
    void saveRequirementReturnsFalseWhenNameIsBlank() {
        AbstractRequirement req = mock(AbstractRequirement.class);

        viewModel.selectRequirement(req);
        viewModel.nameProperty().set("   ");

        boolean result = viewModel.saveRequirement();

        assertFalse(result);

        assertEquals(
            "A Requirement name is required.",
            viewModel.validationMessageProperty().get()
        );

        verify(reqRepo, never()).save(any());
    }

    @Test
    void saveRequirementSavesAndAddsNewRequirement() {
        AbstractRequirement req = mock(AbstractRequirement.class);
        AbstractRequirement savedReq = mock(AbstractRequirement.class);

        viewModel.selectRequirement(req);

        viewModel.nameProperty().set("Test Requirement");
        viewModel.rateProperty().set(2);
        viewModel.maxSelectionProperty().set(3);
        viewModel.maximumProperty().set(4);
        viewModel.minimumProperty().set(1);
        viewModel.limitProperty().set(5);

        when(reqRepo.save(req)).thenReturn(savedReq);

        boolean result = viewModel.saveRequirement();

        assertTrue(result);

        verify(reqRepo).save(req);

        verify(req).setName("Test Requirement");
        verify(req).setRate(2);
        verify(req).setMaxSelection(3);
        verify(req).setMaximum(4);
        verify(req).setMinimum(1);
        verify(req).setLimit(5);

        assertSame(savedReq, viewModel.getSelectedRequirement());
        assertEquals(1, viewModel.getRequirements().size());
        assertSame(savedReq, viewModel.getRequirements().get(0));
    }

    @Test
    void saveRequirementUpdatesExistingRequirement() {
        Long id = 1L;

        AbstractRequirement existingReq = mock(AbstractRequirement.class);
        AbstractRequirement savedReq = mock(AbstractRequirement.class);

        when(existingReq.getId()).thenReturn(id);
        when(savedReq.getId()).thenReturn(id);

        // Add an existing Requirement directly to the observable list.
        viewModel.getRequirements().add(existingReq);

        viewModel.selectRequirement(existingReq);
        viewModel.nameProperty().set("Updated Requirement");

        when(reqRepo.save(existingReq)).thenReturn(savedReq);

        boolean result = viewModel.saveRequirement();

        assertTrue(result);

        verify(reqRepo).save(existingReq);

        assertEquals(1, viewModel.getRequirements().size());
        assertSame(savedReq, viewModel.getRequirements().get(0));
    }


    // deleteRequirement()

    @Test
    void deleteRequirementRemovesSelectedRequirement() {
        Long id = 1L;

        AbstractRequirement req = mock(AbstractRequirement.class);

        when(req.getId()).thenReturn(id);

        // Add an existing Requirement directly to the observable list.
        viewModel.getRequirements().add(req);

        viewModel.selectRequirement(req);
        viewModel.deleteRequirement();

        verify(reqRepo).delete(req);

        assertTrue(viewModel.getRequirements().isEmpty());
        assertNull(viewModel.getSelectedRequirement());
    }

    @Test
    void deleteRequirementDoesNothingWhenNothingIsSelected() {
        viewModel.deleteRequirement();

        verify(reqRepo, never()).delete(any());

        assertTrue(viewModel.getRequirements().isEmpty());
        assertNull(viewModel.getSelectedRequirement());
    }
}
