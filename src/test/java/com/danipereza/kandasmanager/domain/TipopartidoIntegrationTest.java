package com.danipereza.kandasmanager.domain;

import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.roo.addon.test.RooIntegrationTest;

@RooIntegrationTest(entity = Tipopartido.class)
public class TipopartidoIntegrationTest {

	@Autowired
	private TipopartidoDataOnDemand dod;

	@Test
	public void testMarkerMethod() {
	}

	@Test
	public void testPersist() {
		Assert.assertNotNull(
				"Data on demand for 'Tipopartido' failed to initialize correctly",
				dod.getRandomTipopartido());
		Tipopartido obj = dod.getNewTransientTipopartido(Integer.MAX_VALUE);
		Assert.assertNotNull(
				"Data on demand for 'Tipopartido' failed to provide a new transient entity",
				obj);
		obj.setId(null); // Due to FK restrictions, one test JUGADOR with
							// identifier = 1 has bee inserted
		Assert.assertNull("Expected 'Tipopartido' identifier to be null",
				obj.getId());
		obj.persist();
		obj.flush();
		Assert.assertNotNull(
				"Expected 'Tipopartido' identifier to no longer be null",
				obj.getId());
	}
}
