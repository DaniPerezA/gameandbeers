package com.danipereza.kandasmanager.domain;

import java.util.Set;
import javax.persistence.CascadeType;
import javax.persistence.FetchType;
import javax.persistence.OneToMany;
import org.springframework.roo.addon.dbre.RooDbManaged;
import org.springframework.roo.addon.javabean.RooJavaBean;
import org.springframework.roo.addon.jpa.activerecord.RooJpaActiveRecord;
import org.springframework.roo.addon.tostring.RooToString;

@RooJavaBean
@RooToString(excludeFields = { "equipoes" })
@RooJpaActiveRecord(versionField = "", table = "CATEGORIA")
@RooDbManaged(automaticallyDelete = true)
public class Categoria {

    @OneToMany(mappedBy = "categoria", cascade = { javax.persistence.CascadeType.PERSIST, javax.persistence.CascadeType.MERGE }, fetch = FetchType.LAZY)
    private Set<Equipo> equipoes;
}
