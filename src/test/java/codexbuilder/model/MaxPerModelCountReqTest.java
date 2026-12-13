package codexbuilder.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import codexbuilder.model.requirements.MaxPerModelCountReq;

public class MaxPerModelCountReqTest {

	@Mock
	private ModelDescription terminator;
	
	@Test
	void constructor_WithModelAndRate_InitializesFields() {
	    MaxPerModelCountReq req = new MaxPerModelCountReq(
	            "Maximum Terminators",
	            terminator,
	            2
	    );

	    assertEquals("Maximum Terminators", req.getName());
	    assertSame(terminator, req.getModel());
	    assertEquals(2, req.getRate());
	}

	@Test
	void setModel_UpdatesModel() {
	    MaxPerModelCountReq req = new MaxPerModelCountReq();

	    req.setModel(terminator);

	    assertSame(terminator, req.getModel());
	}

	@Test
	void setModel_WithNull_ClearsModel() {
	    MaxPerModelCountReq req = new MaxPerModelCountReq(
	            "Maximum Terminators",
	            terminator,
	            2
	    );

	    req.setModel(null);

	    assertNull(req.getModel());
	}

	@Test
	void setRate_UpdatesRate() {
	    MaxPerModelCountReq req = new MaxPerModelCountReq();

	    req.setRate(3);

	    assertEquals(3, req.getRate());
	}
}
