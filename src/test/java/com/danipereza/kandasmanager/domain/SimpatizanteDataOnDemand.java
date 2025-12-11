package com.danipereza.kandasmanager.domain;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.roo.addon.dod.RooDataOnDemand;

@RooDataOnDemand(entity = Simpatizante.class)
public class SimpatizanteDataOnDemand {

	@Autowired(required = true)
	private EquipoDataOnDemand equipoDataOnDemand;

	public Simpatizante getNewTransientSimpatizante(int index) {
		Simpatizante obj = new Simpatizante();
		setEmail(obj, index);
		setNombre(obj, index);
		setPassword(obj, index);
		setEquipo(obj, index);
		return obj;
	}

	public void setEquipo(Simpatizante obj, int index) {
		this.equipoDataOnDemand.init();
		obj.setEquipo(equipoDataOnDemand.getNewTransientEquipo(index));
	}
}
