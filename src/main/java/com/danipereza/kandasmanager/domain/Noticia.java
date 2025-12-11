package com.danipereza.kandasmanager.domain;

import java.util.Date;
import java.util.List;
import javax.persistence.Column;
import javax.persistence.EntityManager;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.TypedQuery;
import javax.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.roo.addon.dbre.RooDbManaged;
import org.springframework.roo.addon.javabean.RooJavaBean;
import org.springframework.roo.addon.jpa.activerecord.RooJpaActiveRecord;
import org.springframework.roo.addon.tostring.RooToString;

@RooJavaBean
@RooToString(excludeFields = { "equipo", "creador" })
@RooDbManaged(automaticallyDelete = true)
@RooJpaActiveRecord(versionField = "", table = "NOTICIA", finders = { "findNoticiasByEquipo" })
public class Noticia {

    @Column(name = "hora")
    @NotNull
    @Temporal(TemporalType.TIME)
    @DateTimeFormat(style = "-S")
    private Date hora;

    public static List<com.danipereza.kandasmanager.domain.Noticia> findNoticiaEntriesByEquipo(int firstResult, int maxResults, Equipo equipo) {
        TypedQuery<Noticia> q = entityManager().createQuery("SELECT o FROM Noticia o WHERE o.equipo = :equipo ORDER BY o.fecha DESC, o.hora DESC", Noticia.class);
        q.setParameter("equipo", equipo);
        return q.setFirstResult(firstResult).setMaxResults(maxResults).getResultList();
    }

    public static TypedQuery<com.danipereza.kandasmanager.domain.Noticia> findNoticiasByEquipo(Equipo equipo) {
        if (equipo == null) throw new IllegalArgumentException("The equipo argument is required");
        EntityManager em = Noticia.entityManager();
        TypedQuery<Noticia> q = em.createQuery("SELECT o FROM Noticia AS o WHERE o.equipo = :equipo ORDER BY o.fecha DESC, o.hora DESC", Noticia.class);
        q.setParameter("equipo", equipo);
        return q;
    }
}
