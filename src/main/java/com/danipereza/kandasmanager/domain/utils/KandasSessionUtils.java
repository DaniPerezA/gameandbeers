package com.danipereza.kandasmanager.domain.utils;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.springframework.ui.Model;

import com.danipereza.kandasmanager.domain.Equipo;
import com.danipereza.kandasmanager.domain.Jugador;
import com.danipereza.kandasmanager.domain.Simpatizante;
import com.danipereza.kandasmanager.domain.Usuario;
import com.danipereza.kandasmanager.enums.TipoUsuario;

public class KandasSessionUtils implements SessionUtils {
	
	public Equipo getEquipoInSession(HttpServletRequest request)	{
		return (Equipo)request.getSession().getAttribute("equipoSession");
	}
	
	public void setEquipoInSession(Equipo equipo, HttpServletRequest request)	{
		request.getSession().setAttribute("equipoSession", equipo);
	}
	
	public void deleteEquipoInSession(HttpServletRequest request)	{
		request.getSession().removeAttribute("equipoSession");
	}
	
	public TipoUsuario getTipoUsuarioInSession(HttpServletRequest request)	{
		return ((Usuario)request.getSession().getAttribute("usuarioSession")).getTipoUsuario();
	}
	
	public void setUsuarioInSession(Usuario user, HttpServletRequest request)	{
		request.getSession().setAttribute("usuarioSession", user);
	}

	public Usuario getUsuarioInSession(HttpServletRequest request) {
		return (Usuario)request.getSession().getAttribute("usuarioSession");
	}
	
	public void deleteUsuarioInSession(HttpServletRequest request)	{
		request.getSession().removeAttribute("usuarioSession");
	}

	public Jugador getJugadorInSession(HttpServletRequest request) {
		return (Jugador)request.getSession().getAttribute("jugadorSession");
	}

	public void setJugadorInSession(Jugador jugador, HttpServletRequest request) {
		request.getSession().setAttribute("jugadorSession", jugador);
		
	}

	public void deleteJugadorInSession(HttpServletRequest request) {
		request.getSession().removeAttribute("jugadorSession");
		
	}

	public Simpatizante getSimpatizanteInSession(HttpServletRequest request) {
		return (Simpatizante)request.getSession().getAttribute("simpatizanteSession");
	}

	public void setSimpatizanteInSession(Simpatizante simpatizante,	HttpServletRequest request) {
		request.getSession().setAttribute("simpatizanteSession", simpatizante);
		
	}

	public void deleteSimpatizanteInSession(HttpServletRequest request) {
		request.getSession().removeAttribute("simpatizanteSession");
		
	}

	public void invalidateSession(HttpServletRequest request) {
		request.getSession().invalidate();
	}
	
}
