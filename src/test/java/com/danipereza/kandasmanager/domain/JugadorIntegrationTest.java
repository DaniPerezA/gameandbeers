package com.danipereza.kandasmanager.domain;

import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.roo.addon.test.RooIntegrationTest;

@RooIntegrationTest(entity = Jugador.class)
public class JugadorIntegrationTest {

	@Autowired
	private JugadorDataOnDemand dod;

	@Test
	public void testMarkerMethod() {
	}

	@Test
	public void testPersist() {
		Assert.assertNotNull(
				"Data on demand for 'Jugador' failed to initialize correctly",
				dod.getRandomJugador());
		Jugador obj = dod.getNewTransientJugador(Integer.MAX_VALUE);
		Assert.assertNotNull(
				"Data on demand for 'Jugador' failed to provide a new transient entity",
				obj);
		obj.setId(null); // Due to FK restrictions, one test JUGADOR with
							// identifier = 1 has been inserted
		Assert.assertNull("Expected 'Jugador' identifier to be null",
				obj.getId());
		obj.persist();
		obj.flush();
		Assert.assertNotNull(
				"Expected 'Jugador' identifier to no longer be null",
				obj.getId());
	}
}
