package com.danipereza.kandasmanager.domain;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.roo.addon.dod.RooDataOnDemand;

@RooDataOnDemand(entity = Reto.class)
public class RetoDataOnDemand {

	@Autowired(required = true)
	private EquipoDataOnDemand equipoDataOnDemand;

	public Reto getNewTransientReto(int index) {
		Reto obj = new Reto();
		setFecha(obj, index);
		setEquipoRetadorRetado(obj, 1); // Already present EQUIPO for test
										// purposes
		return obj;
	}

	public void setEquipoRetadorRetado(Reto obj, int i) {
		this.equipoDataOnDemand.init();
		Equipo equipo = equipoDataOnDemand.getNewTransientEquipo(i);
		// Set the same equipo for retador and retado
		// TODO: Avoid this somehow
		obj.setRetado(equipo);
		obj.setRetador(equipo);
	}
}
