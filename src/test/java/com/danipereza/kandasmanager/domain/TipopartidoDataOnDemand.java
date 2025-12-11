package com.danipereza.kandasmanager.domain;

import org.springframework.roo.addon.dod.RooDataOnDemand;

@RooDataOnDemand(entity = Tipopartido.class)
public class TipopartidoDataOnDemand {

	public Tipopartido getNewTransientTipopartido(int index) {
		Tipopartido obj = new Tipopartido();
		setNombre(obj, index);
		setId(obj, index);
		return obj;
	}

	public void setId(Tipopartido obj, int i) {
		obj.setId(i);
	}
}
