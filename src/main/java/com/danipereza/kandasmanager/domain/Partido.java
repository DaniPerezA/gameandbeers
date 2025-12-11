package com.danipereza.kandasmanager.domain;

import com.danipereza.kandasmanager.domain.utils.PartidoComparator;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import javax.persistence.Column;
import javax.persistence.EntityManager;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.TypedQuery;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.roo.addon.dbre.RooDbManaged;
import org.springframework.roo.addon.javabean.RooJavaBean;
import org.springframework.roo.addon.jpa.activerecord.RooJpaActiveRecord;
import org.springframework.roo.addon.plural.RooPlural;
import org.springframework.roo.addon.tostring.RooToString;

@RooPlural("Partidos")
@RooJavaBean
@RooToString(excludeFields = { "equipo" })
@RooDbManaged(automaticallyDelete = true)
@RooJpaActiveRecord(versionField = "", table = "PARTIDO")
public class Partido {

    @Column(name = "hora")
    @NotNull
    @Temporal(TemporalType.TIME)
    @DateTimeFormat(pattern = "HH:mm")
    private Date hora;

    @Column(name = "resultado", length = 9)
    @Size(max = 9)
    @Pattern(regexp = "\\s*(\\d{1,3})\\W{1,3}(\\d{1,3})\\s*")
    private String resultado;

    @Column(name = "lugar", length = 45)
    @NotNull
    @Size(max = 45)
    private String lugar;

    @Column(name = "rival", length = 45)
    @NotNull
    @Size(max = 45)
    private String rival;

    public void setResultado(String resultado) {
        if ("".equals(resultado)) {
            this.resultado = null;
        } else {
            this.resultado = resultado.trim();
        }
    }

    public static com.danipereza.kandasmanager.domain.Partido findNextPartidoForEquipo(Equipo equipo) {
        if (equipo == null) throw new IllegalArgumentException("The equipo argument is required");
        EntityManager em = Partido.entityManager();
        TypedQuery<Partido> q = em.createQuery("SELECT o FROM Partido AS o WHERE (o.fecha > :fecha AND o.equipo = :equipo)" + "OR (o.fecha = :fecha AND o.hora > :hora AND o.equipo = :equipo)", Partido.class);
        q.setParameter("fecha", new Date());
        q.setParameter("equipo", equipo);
        q.setParameter("hora", new Date());
        List<Partido> partidosList = q.getResultList();
        if (partidosList.size() > 0) {
            Collections.sort(partidosList, new PartidoComparator());
            return partidosList.get(0);
        } else {
            return null;
        }
    }
}
