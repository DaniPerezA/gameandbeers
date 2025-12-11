package com.danipereza.kandasmanager.domain;

import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.roo.addon.test.RooIntegrationTest;

@RooIntegrationTest(entity = Deporte.class)
public class DeporteIntegrationTest {

	@Autowired
	private DeporteDataOnDemand dod;

	@Test
	public void testMarkerMethod() {
	}

	@Test
	public void testPersist() {
		Assert.assertNotNull(
				"Data on demand for 'Deporte' failed to initialize correctly",
				dod.getRandomDeporte());
		Deporte obj = dod.getNewTransientDeporte(Integer.MAX_VALUE);
		Assert.assertNotNull(
				"Data on demand for 'Deporte' failed to provide a new transient entity",
				obj);
		obj.setId(null); // Due to FK restrictions, one DEPORTE with identifier
							// = 1 has been inserted
		Assert.assertNull("Expected 'Deporte' identifier to be null",
				obj.getId());
		obj.persist();
		obj.flush();
		Assert.assertNotNull(
				"Expected 'Deporte' identifier to no longer be null",
				obj.getId());
	}
}
