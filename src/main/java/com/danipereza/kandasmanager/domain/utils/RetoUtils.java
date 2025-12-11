package com.danipereza.kandasmanager.domain.utils;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;

import com.danipereza.kandasmanager.domain.Equipo;
import com.danipereza.kandasmanager.domain.Jugador;

public class RetoUtils {
	
	@Autowired
	private EquipoUtils equipoUtils;
	
	public Map<String, Object> fillRetoEmailModel(Equipo retador, Equipo retado)	{
		Map<String, Object> model = new HashMap<String, Object>();
		Jugador delegadoRetado = equipoUtils.getDelegadoFromTeam(retado);
		Jugador delegadoRetador = equipoUtils.getDelegadoFromTeam(retador);
		
		String user = delegadoRetado.getMote();
		String nombreRetador = retador.getNombre();
		String moteDelegado = delegadoRetador.getMote();
		String nombreDelegado = delegadoRetador.getNombre();
		String deporteRetador = retador.getDeporte().getNombre();
		String localidadRetador = retador.getLocalidad();
		String colorPpalRetador = retador.getColor1().getNombre();
		
		model.put("user", user);
		model.put("nombreRetador", nombreRetador);
		model.put("moteDelegado", moteDelegado);
		model.put("nombreDelegado", nombreDelegado);
		model.put("deporteRetador", deporteRetador);
		model.put("localidadRetador", localidadRetador);
		model.put("colorPpalRetador", colorPpalRetador);
		
		return model;
	}
}
