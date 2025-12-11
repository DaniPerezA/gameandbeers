package com.danipereza.kandasmanager.domain;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.roo.addon.dod.RooDataOnDemand;

@RooDataOnDemand(entity = Jugador.class)
public class JugadorDataOnDemand {

	@Autowired(required = true)
	private EquipoDataOnDemand equipoDataOnDemand;

	public Jugador getNewTransientJugador(int index) {
		Jugador obj = new Jugador();
		setApellidos(obj, index);
		setAsisto(obj, index);
		setDelegado(obj, index);
		setDorsal(obj, index);
		setEmail(obj, index);
		setFotoPath(obj, index);
		setHoja(obj, index);
		setLesionado(obj, index);
		setMote(obj, index);
		setNombre(obj, index);
		setPassword(obj, index);
		setPosicion(obj, index);
		setSuperpoder(obj, index);
		setEquipo(obj, index);
		setId(obj, 1); // Already present JUGADOR for testing purposes
		return obj;
	}

	public void setEquipo(Jugador obj, int i) {
		this.equipoDataOnDemand.init();
		obj.setEquipo(equipoDataOnDemand.getNewTransientEquipo(i));
	}

	public void setId(Jugador obj, int i) {
		obj.setId(i);
	}

}
