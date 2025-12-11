package com.danipereza.kandasmanager.domain;

import java.util.Set;

import org.springframework.roo.addon.javabean.RooJavaBean;
import org.springframework.web.multipart.commons.CommonsMultipartFile;

import com.danipereza.kandasmanager.enums.Sexo;

@RooJavaBean
public class EquipoLogo extends Equipo {

	/*
	 * TODO: refactor
	 *  - move this property to Equipo
	 *  - mark it with @Transient (see Torneo)
	 *  - refactor in controllers (HUGE!)
	 *  	- delete copyxxxToxxx methods
	 *  	- etc...
	 */
	private CommonsMultipartFile logo;


}
