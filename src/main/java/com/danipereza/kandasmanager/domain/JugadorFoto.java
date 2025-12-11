package com.danipereza.kandasmanager.domain;

import org.springframework.roo.addon.javabean.RooJavaBean;
import org.springframework.web.multipart.commons.CommonsMultipartFile;

@RooJavaBean
public class JugadorFoto extends Jugador {
	
	/*
	 * TODO: refactor
	 *  - move this property to Equipo
	 *  - mark it with @Transient (see Torneo)
	 *  - refactor in controllers (HUGE!)
	 *  	- delete copyxxxToxxx methods
	 *  	- etc...
	 */
	private CommonsMultipartFile foto;
	
}
