package com.danipereza.kandasmanager.domain;

import java.util.List;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.OneToMany;
import javax.persistence.Transient;
import javax.persistence.TypedQuery;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import org.springframework.roo.addon.dbre.RooDbManaged;
import org.springframework.roo.addon.javabean.RooJavaBean;
import org.springframework.roo.addon.jpa.activerecord.RooJpaActiveRecord;
import org.springframework.roo.addon.plural.RooPlural;
import org.springframework.roo.addon.tostring.RooToString;

@RooPlural("Torneos")
@RooJavaBean
@RooToString(excludeFields = { "equipo", "partidoes" })
@RooDbManaged(automaticallyDelete = true)
@RooJpaActiveRecord(versionField = "", table = "TORNEO", finders = { "findTorneosByEquipo" })
public class Torneo {

    @Column(name = "nombre", length = 20)
    @NotNull
    @Size(max = 45)
    private String nombre;

    @OneToMany(mappedBy = "torneo", cascade = CascadeType.ALL)
    private List<Partido> partidoes;

    @Transient
    private Integer totalTeamScore = new Integer(0);

    @Transient
    private Integer totalRivalScore = new Integer(0);

    public static Object findTorneoEntriesByEquipo(int firstResult, int maxResults, Equipo equipo) {
        TypedQuery<Torneo> q = entityManager().createQuery("SELECT o FROM Torneo o WHERE o.equipo = :id", Torneo.class);
        q.setParameter("id", equipo);
        return q.setFirstResult(firstResult).setMaxResults(maxResults).getResultList();
    }
}
