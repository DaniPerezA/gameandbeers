package com.danipereza.kandasmanager.domain;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.roo.addon.dod.RooDataOnDemand;

@RooDataOnDemand(entity = Equipo.class)
public class EquipoDataOnDemand {

	@Autowired(required = true)
	private DeporteDataOnDemand deporteDataOnDemand;

	public Equipo getNewTransientEquipo(int index) {
		Equipo obj = new Equipo();
		setEmail(obj, index);
		setFb(obj, index);
		setLema(obj, index);
		setLocalidad(obj, index);
		setLogoPath(obj, index);
		setNombre(obj, index);
		setPassword(obj, index);
		setSede(obj, index);
		setSexo(obj, index);
		setTwitter(obj, index);
		setDeporte(obj, index);
		setId(obj, 1); // //Already present EQUIPO (for testing purposes)
		return obj;
	}

	public void setDeporte(Equipo obj, int index) {
		this.deporteDataOnDemand.init();
		obj.setDeporte(deporteDataOnDemand.getNewTransientDeporte(index));
	}

	public void setId(Equipo obj, int i) {
		obj.setId(i);
	}

}
