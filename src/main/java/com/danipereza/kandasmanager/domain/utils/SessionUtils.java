package com.danipereza.kandasmanager.domain.utils;

import javax.servlet.http.HttpServletRequest;

import org.springframework.ui.Model;

import com.danipereza.kandasmanager.domain.Equipo;
import com.danipereza.kandasmanager.domain.Jugador;
import com.danipereza.kandasmanager.domain.Simpatizante;
import com.danipereza.kandasmanager.domain.Usuario;
import com.danipereza.kandasmanager.enums.TipoUsuario;

public interface SessionUtils {
	//Usuario-related
	public Usuario getUsuarioInSession(HttpServletRequest request);
	public TipoUsuario getTipoUsuarioInSession(HttpServletRequest request);
	public void setUsuarioInSession(Usuario user, HttpServletRequest request);
	public void deleteUsuarioInSession(HttpServletRequest request);
	//Equipo-related
	public Equipo getEquipoInSession(HttpServletRequest request);
	public void setEquipoInSession(Equipo equipo, HttpServletRequest request);
	public void deleteEquipoInSession(HttpServletRequest request);
	//Jugador-related
	public Jugador getJugadorInSession(HttpServletRequest request);
	public void setJugadorInSession(Jugador jugador, HttpServletRequest request);
	public void deleteJugadorInSession(HttpServletRequest request);
	//Simpatizante-related
	public Simpatizante getSimpatizanteInSession(HttpServletRequest request);
	public void setSimpatizanteInSession(Simpatizante simpatizante, HttpServletRequest request);
	public void deleteSimpatizanteInSession(HttpServletRequest request);
	
	public void invalidateSession(HttpServletRequest request);
}
