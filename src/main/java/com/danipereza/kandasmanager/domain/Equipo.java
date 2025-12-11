package com.danipereza.kandasmanager.domain;

import com.danipereza.kandasmanager.enums.Sexo;
import java.util.List;
import java.util.Set;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.EntityManager;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.TypedQuery;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import org.springframework.roo.addon.dbre.RooDbManaged;
import org.springframework.roo.addon.javabean.RooJavaBean;
import org.springframework.roo.addon.jpa.activerecord.RooJpaActiveRecord;
import org.springframework.roo.addon.json.RooJson;
import org.springframework.roo.addon.plural.RooPlural;
import org.springframework.roo.addon.tostring.RooToString;

@RooPlural("Equipos")
@RooJavaBean
@RooToString(excludeFields = { "jugadors", "simpatizantes", "calendarios", "calendarios1", "actividads", "noticias", "retoes", "retoes1" })
@RooDbManaged(automaticallyDelete = true)
@RooJpaActiveRecord(versionField = "", table = "EQUIPO", finders = { "findEquiposByPasswordEquals", "findEquiposByNombreEquals", "findEquiposByDeporte" })
@RooJson
public class Equipo {

    @NotNull
    @Size(min = 1, max = 45)
    @Pattern(regexp = "^([0-9a-zA-Z]([-.\\w]*[0-9a-zA-Z])*@([0-9a-zA-Z][-\\w]*[0-9a-zA-Z]\\.)+[a-zA-Z]{2,5})")
    private String email;

    @Column(name = "nombre", length = 45, unique = true)
    @Size(min = 1, max = 45)
    @NotNull
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(name = "sexo", length = 10)
    private Sexo sexo;

    @Column(name = "sede", length = 45)
    @Size(max = 45)
    private String sede;

    @Column(name = "localidad", length = 20)
    @Size(max = 20)
    private String localidad;

    @Column(name = "lema", length = 45)
    @Size(max = 45)
    private String lema;

    @Column(name = "twitter", length = 20)
    @Size(max = 20)
    private String twitter;

    @Column(name = "fb", length = 20)
    @Size(max = 20)
    private String fb;

    @OneToMany(mappedBy = "equipo", cascade = CascadeType.ALL)
    @OrderBy("mote ASC")
    private Set<Jugador> jugadors;

    @OneToMany(mappedBy = "equipo", cascade = CascadeType.ALL)
    @OrderBy("nombre ASC")
    private Set<Simpatizante> simpatizantes;

    public static List<com.danipereza.kandasmanager.domain.Equipo> findEquiposBySearchParams(com.danipereza.kandasmanager.domain.Equipo equipo) {
        if (equipo == null) throw new IllegalArgumentException("The equipo with search params argument is required");
        EntityManager em = Equipo.entityManager();
        String queryStr = constructHibernateQueryForCriteria(equipo);
        TypedQuery<Equipo> q = em.createQuery(queryStr, Equipo.class);
        addNeededParams(q, equipo);
        return q.getResultList();
    }

    private static String constructHibernateQueryForCriteria(com.danipereza.kandasmanager.domain.Equipo equipo) {
        StringBuffer sb = new StringBuffer("SELECT o FROM Equipo AS o WHERE o.deporte = :deporte");
        if (equipo.getNombre() != null && !"".equals(equipo.getNombre())) {
            sb.append(" AND o.nombre like :nombre");
        }
        if (equipo.getLocalidad() != null && !"".equals(equipo.getLocalidad())) {
            sb.append(" AND o.localidad like :localidad");
        }
        if (equipo.getSexo() != null) {
            sb.append(" AND o.sexo = :sexo");
        }
        sb.append(" AND o != :equipo");
        sb.append(" ORDER BY o.nombre");
        return sb.toString();
    }

    private static TypedQuery<com.danipereza.kandasmanager.domain.Equipo> addNeededParams(TypedQuery<com.danipereza.kandasmanager.domain.Equipo> q, com.danipereza.kandasmanager.domain.Equipo equipo) {
        q.setParameter("deporte", equipo.getDeporte());
        if (equipo.getNombre() != null && !"".equals(equipo.getNombre())) {
            q.setParameter("nombre", "%" + equipo.getNombre() + "%");
        }
        if (equipo.getLocalidad() != null && !"".equals(equipo.getLocalidad())) {
            q.setParameter("localidad", "%" + equipo.getLocalidad() + "%");
        }
        if (equipo.getSexo() != null) {
            q.setParameter("sexo", equipo.getSexo());
        }
        q.setParameter("equipo", equipo);
        return q;
    }

    public static TypedQuery<com.danipereza.kandasmanager.domain.Equipo> findEquiposByDeporte(Deporte deporte) {
        if (deporte == null) throw new IllegalArgumentException("The deporte argument is required");
        EntityManager em = Equipo.entityManager();
        TypedQuery<Equipo> q = em.createQuery("SELECT o FROM Equipo AS o WHERE o.deporte = :deporte ORDER BY o.nombre", Equipo.class);
        q.setParameter("deporte", deporte);
        return q;
    }

    public static List<com.danipereza.kandasmanager.domain.Equipo> findEquipoEntriesBySearchParams(int firstResult, int maxResults, com.danipereza.kandasmanager.domain.Equipo equipo) {
        String query = constructHibernateQueryForCriteria(equipo);
        TypedQuery<Equipo> q = entityManager().createQuery(query, Equipo.class);
        addNeededParams(q, equipo);
        return q.setFirstResult(firstResult).setMaxResults(maxResults).getResultList();
    }
}
