package com.danipereza.kandasmanager.domain;

import org.springframework.roo.addon.dbre.RooDbManaged;
import org.springframework.roo.addon.javabean.RooJavaBean;
import org.springframework.roo.addon.jpa.activerecord.RooJpaActiveRecord;
import org.springframework.roo.addon.plural.RooPlural;
import org.springframework.roo.addon.tostring.RooToString;

@RooPlural("Tipopartidos")
@RooJavaBean
@RooToString
@RooJpaActiveRecord(versionField = "", table = "TIPOPARTIDO")
@RooDbManaged(automaticallyDelete = true)
public class Tipopartido {
}
