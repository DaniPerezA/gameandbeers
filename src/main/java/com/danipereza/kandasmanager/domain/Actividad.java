package com.danipereza.kandasmanager.domain;

import org.springframework.roo.addon.dbre.RooDbManaged;
import org.springframework.roo.addon.javabean.RooJavaBean;
import org.springframework.roo.addon.jpa.activerecord.RooJpaActiveRecord;
import org.springframework.roo.addon.plural.RooPlural;
import org.springframework.roo.addon.tostring.RooToString;

@RooPlural("Actividades")
@RooJavaBean
@RooToString(excludeFields = { "equipo" })
@RooJpaActiveRecord(versionField = "", table = "ACTIVIDAD")
@RooDbManaged(automaticallyDelete = true)
public class Actividad {
}
