package com.danipereza.kandasmanager.domain;

import java.util.ArrayList;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.Transient;
import javax.persistence.TypedQuery;
import org.springframework.roo.addon.dbre.RooDbManaged;
import org.springframework.roo.addon.javabean.RooJavaBean;
import org.springframework.roo.addon.jpa.activerecord.RooJpaActiveRecord;
import org.springframework.roo.addon.json.RooJson;
import org.springframework.roo.addon.plural.RooPlural;
import org.springframework.roo.addon.tostring.RooToString;

@RooPlural("Retos")
@RooJavaBean
@RooToString(excludeFields = { "retador", "retado" })
@RooDbManaged(automaticallyDelete = true)
@RooJpaActiveRecord(versionField = "", table = "RETO", finders = { "findRetosByRetador", "findRetosByRetado" })
@RooJson
public class Reto {

    @Transient
    private int maxPages;

    public static List<com.danipereza.kandasmanager.domain.Reto> findRetosByEquipo(Equipo equipo) {
        if (equipo == null) throw new IllegalArgumentException("The equipo argument is required");
        EntityManager em = Reto.entityManager();
        TypedQuery<Reto> q = em.createQuery("SELECT o FROM Reto AS o WHERE o.retador = :retador OR o.retado = :retado ORDER BY o.fecha DESC", Reto.class);
        q.setParameter("retador", equipo);
        q.setParameter("retado", equipo);
        List<Reto> retosList = q.getResultList();
        if (retosList.size() > 0) {
            return retosList;
        } else {
            return new ArrayList<Reto>();
        }
    }

    public static List<com.danipereza.kandasmanager.domain.Reto> findRetoEntriesByEquipo(int firstResult, int maxResults, Equipo equipo) {
        TypedQuery<Reto> q = entityManager().createQuery("SELECT o FROM Reto AS o WHERE o.retador = :retador OR o.retado = :retado ORDER BY o.fecha DESC", Reto.class);
        q.setParameter("retador", equipo);
        q.setParameter("retado", equipo);
        return q.setFirstResult(firstResult).setMaxResults(maxResults).getResultList();
    }
}
