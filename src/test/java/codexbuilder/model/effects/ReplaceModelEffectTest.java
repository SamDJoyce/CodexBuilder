package codexbuilder.model.effects;

import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import codexbuilder.model.ModelDescription;

public class ReplaceModelEffectTest {
	@Mock
	private ModelDescription marine;
	@Mock
	private ModelDescription terminator;
	@Mock
	private ModelDescription anotherModel;
	
	@Test
	void constructor_WithModels_InitializesBothModels() {
	    ReplaceModelEffect effect = new ReplaceModelEffect(
	            "Replace Marine",
	            terminator,
	            marine
	    );

	    assertSame(terminator, effect.getNewModel());
	    assertSame(marine, effect.getOldModel());
	}

	@Test
	void setNewModel_UpdatesOnlyNewModel() {
	    ReplaceModelEffect effect = new ReplaceModelEffect(
	            "Replace Marine",
	            terminator,
	            marine
	    );

	    ModelDescription replacement = anotherModel;

	    effect.setNewModel(replacement);

	    assertSame(replacement, effect.getNewModel());
	    assertSame(marine, effect.getOldModel());
	}

	@Test
	void setOldModel_UpdatesOnlyOldModel() {
	    ReplaceModelEffect effect = new ReplaceModelEffect(
	            "Replace Marine",
	            terminator,
	            marine
	    );

	    ModelDescription original = anotherModel;

	    effect.setOldModel(original);

	    assertSame(original, effect.getOldModel());
	    assertSame(terminator, effect.getNewModel());
	}
}
