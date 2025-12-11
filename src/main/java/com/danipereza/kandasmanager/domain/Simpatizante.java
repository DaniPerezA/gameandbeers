package com.danipereza.kandasmanager.domain;

import java.util.List;
import javax.persistence.Column;
import javax.persistence.TypedQuery;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import org.springframework.roo.addon.dbre.RooDbManaged;
import org.springframework.roo.addon.javabean.RooJavaBean;
import org.springframework.roo.addon.jpa.activerecord.RooJpaActiveRecord;
import org.springframework.roo.addon.tostring.RooToString;

@RooJavaBean
@RooToString(excludeFields = { "equipo" })
@RooDbManaged(automaticallyDelete = true)
@RooJpaActiveRecord(versionField = "", table = "SIMPATIZANTE", finders = { "findSimpatizantesByEquipo" })
public class Simpatizante {

    @Column(name = "email", length = 45)
    @Size(min = 1, max = 45)
    @NotNull
    @Pattern(regexp = "^([0-9a-zA-Z]([-.\\w]*[0-9a-zA-Z])*@([0-9a-zA-Z][-\\w]*[0-9a-zA-Z]\\.)+[a-zA-Z]{2,5})")
    private String email;

    @Column(name = "nombre", length = 20)
    @Size(min = 1, max = 20)
    @NotNull
    private String nombre;

    public static List<com.danipereza.kandasmanager.domain.Simpatizante> findLoggedSimpatizante(String email, String password) {
        if (email == null || email.length() == 0) throw new IllegalArgumentException("The email argument is required");
        TypedQuery<Simpatizante> q = entityManager().createQuery("SELECT o FROM Simpatizante AS o WHERE o.email = :email AND o.password = :password", Simpatizante.class);
        q.setParameter("email", email);
        q.setParameter("password", password);
        return q.getResultList();
    }

    public static List<com.danipereza.kandasmanager.domain.Simpatizante> findSimpatizanteEntriesByEquipo(int firstResult, int maxResults, Equipo equipo) {
        TypedQuery<Simpatizante> q = entityManager().createQuery("SELECT o FROM Simpatizante o WHERE o.equipo = :id", Simpatizante.class);
        q.setParameter("id", equipo);
        return q.setFirstResult(firstResult).setMaxResults(maxResults).getResultList();
    }
}
