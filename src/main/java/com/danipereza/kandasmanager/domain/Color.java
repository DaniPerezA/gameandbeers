package com.danipereza.kandasmanager.domain;

import java.util.Set;
import javax.persistence.CascadeType;
import javax.persistence.FetchType;
import javax.persistence.OneToMany;
import org.springframework.roo.addon.dbre.RooDbManaged;
import org.springframework.roo.addon.javabean.RooJavaBean;
import org.springframework.roo.addon.jpa.activerecord.RooJpaActiveRecord;
import org.springframework.roo.addon.plural.RooPlural;
import org.springframework.roo.addon.tostring.RooToString;

@RooPlural("Colores")
@RooJavaBean
@RooToString(excludeFields = { "equipoes", "equipoes1" })
@RooJpaActiveRecord(versionField = "", table = "COLOR")
@RooDbManaged(automaticallyDelete = true)
public class Color {

    @OneToMany(mappedBy = "color1", cascade = { javax.persistence.CascadeType.PERSIST, javax.persistence.CascadeType.MERGE }, fetch = FetchType.LAZY)
    private Set<Equipo> equipoes;

    @OneToMany(mappedBy = "color2", cascade = { javax.persistence.CascadeType.PERSIST, javax.persistence.CascadeType.MERGE }, fetch = FetchType.LAZY)
    private Set<Equipo> equipoes1;
}
