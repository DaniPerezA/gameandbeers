package com.danipereza.kandasmanager.domain;

import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.roo.addon.test.RooIntegrationTest;

@RooIntegrationTest(entity = Equipo.class)
public class EquipoIntegrationTest {

	@Autowired
	private EquipoDataOnDemand dod;

	@Test
	public void testMarkerMethod() {
	}

	@Test
	public void testPersist() {
		Assert.assertNotNull(
				"Data on demand for 'Equipo' failed to initialize correctly",
				dod.getRandomEquipo());
		Equipo obj = dod.getNewTransientEquipo(Integer.MAX_VALUE);
		Assert.assertNotNull(
				"Data on demand for 'Equipo' failed to provide a new transient entity",
				obj);
		obj.setId(null); // Due to FK restrictions, one test EQUIPO with
							// identifier = 1 has been inserted
		Assert.assertNull("Expected 'Equipo' identifier to be null",
				obj.getId());
		obj.persist();
		obj.flush();
		Assert.assertNotNull(
				"Expected 'Equipo' identifier to no longer be null",
				obj.getId());
	}
}
