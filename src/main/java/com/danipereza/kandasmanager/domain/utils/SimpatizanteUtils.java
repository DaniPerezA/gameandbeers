package com.danipereza.kandasmanager.domain.utils;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.validation.BindingResult;

import com.danipereza.kandasmanager.domain.Equipo;
import com.danipereza.kandasmanager.domain.Jugador;
import com.danipereza.kandasmanager.domain.Simpatizante;

public class SimpatizanteUtils extends GenericUtils {
	
	private static final Logger logger = Logger.getLogger(SimpatizanteUtils.class);
	
	public boolean duplicatePassword(String pwd) {
		return Equipo.findEquiposByPasswordEquals(pwd).getResultList().size() > 0;
	}

	public boolean existingSimpatizante(Simpatizante simpatizante){
		return Simpatizante.findLoggedSimpatizante(simpatizante.getEmail(), encodePassword(simpatizante.getPassword())).size() > 0;
	}
	
	public boolean isJugador(Simpatizante simpatizante) {
		boolean existing = false;
		List<Jugador> jugadoresList = Jugador.findJugadoresByEmailEquals(simpatizante.getEmail()).getResultList();
		for (Jugador jugador : jugadoresList)	{
			if (jugador.getEquipo().getId() == simpatizante.getEquipo().getId())	{
				existing = true;
				
				if (logger.isDebugEnabled())	{
					logger.debug("Fan " + simpatizante.getNombre() 
							+ "is already a player from team " + simpatizante.getEquipo().getNombre()
							+ ", it can't be both.");
				}
				
				break;
			}
		}
		
		return existing;
	}
	

}
