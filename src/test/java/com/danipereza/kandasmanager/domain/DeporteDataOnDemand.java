package com.danipereza.kandasmanager.domain;

import org.springframework.roo.addon.dod.RooDataOnDemand;

@RooDataOnDemand(entity = Deporte.class)
public class DeporteDataOnDemand {

	public Deporte getNewTransientDeporte(int index) {
		Deporte obj = new Deporte();
		setNombre(obj, index);
		setId(obj, 1); // Already present DEPORTE
		return obj;
	}

	public void setId(Deporte obj, int i) {
		obj.setId(i);
	}

}
