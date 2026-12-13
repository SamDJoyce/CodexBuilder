package codexbuilder.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;

public class UnitTypeTest {
	@Test
	void fromString_WithDisplayName_ReturnsCorrectType() {
	    assertEquals(UnitType.INFANTRY, UnitType.fromString("Infantry"));
	}

	@Test
	void fromString_IsCaseInsensitive() {
	    assertEquals(UnitType.VEHICLE, UnitType.fromString("vehicle"));
	}

	@Test
	void fromString_WithUnknownType_ReturnsInfantry() {
	    assertEquals(UnitType.INFANTRY, UnitType.fromString("Unknown"));
	}

	@Test
	void fromStrings_ConvertsMultipleTypes() {
	    Set<String> names = Set.of("Infantry", "Vehicle");

	    Set<UnitType> result = UnitType.fromStrings(names);

	    assertEquals(2, result.size());
	    assertTrue(result.contains(UnitType.INFANTRY));
	    assertTrue(result.contains(UnitType.VEHICLE));
	}
}
