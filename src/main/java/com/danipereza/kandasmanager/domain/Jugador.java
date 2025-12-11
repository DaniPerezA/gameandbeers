package com.danipereza.kandasmanager.domain;

import java.util.List;
import javax.persistence.Column;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import org.springframework.format.annotation.NumberFormat;
import org.springframework.roo.addon.dbre.RooDbManaged;
import org.springframework.roo.addon.javabean.RooJavaBean;
import org.springframework.roo.addon.jpa.activerecord.RooJpaActiveRecord;
import org.springframework.roo.addon.plural.RooPlural;
import org.springframework.roo.addon.tostring.RooToString;

@RooPlural("Jugadores")
@RooJavaBean
@RooToString(excludeFields = { "actividads", "noticias", "equipo" })
@RooDbManaged(automaticallyDelete = true)
@RooJpaActiveRecord(versionField = "", table = "JUGADOR", finders = { "findJugadoresByEmailEquals", "findJugadoresByMoteEquals", "findJugadoresByEquipo" })
public class Jugador {

    @NotNull
    @Size(min = 1, max = 45)
    @Pattern(regexp = "^([0-9a-zA-Z]([-.\\w]*[0-9a-zA-Z])*@([0-9a-zA-Z][-\\w]*[0-9a-zA-Z]\\.)+[a-zA-Z]{2,5})")
    private String email;

    @Column(name = "mote", length = 45)
    @Size(min = 1, max = 30)
    @NotNull
    private String mote;

    @Column(name = "apellidos", length = 30)
    @Size(max = 30)
    private String apellidos;

    @Column(name = "nombre", length = 20)
    @Size(max = 30)
    private String nombre;

    @Column(name = "dorsal")
    @Min(0)
    @Max(99)
    private Short dorsal;

    @Column(name = "posicion", length = 20)
    @Size(max = 20)
    private String posicion;

    @Column(name = "superpoder", length = 45)
    @Size(max = 45)
    private String superpoder;

    public static List<com.danipereza.kandasmanager.domain.Jugador> findLoggedJugador(String email, String password) {
        if (email == null || email.length() == 0) throw new IllegalArgumentException("The email argument is required");
        TypedQuery<Jugador> q = entityManager().createQuery("SELECT o FROM Jugador AS o WHERE o.email = :email AND o.password = :password", Jugador.class);
        q.setParameter("email", email);
        q.setParameter("password", password);
        return q.getResultList();
    }

    public static List<com.danipereza.kandasmanager.domain.Jugador> findJugadoresByMoteAndPasswordEquals(String mote, String password) {
        if (mote == null || mote.length() == 0) throw new IllegalArgumentException("The email argument is required");
        TypedQuery<Jugador> q = entityManager().createQuery("SELECT o FROM Jugador AS o WHERE o.mote = :mote AND o.password = :password", Jugador.class);
        q.setParameter("mote", mote);
        q.setParameter("password", password);
        return q.getResultList();
    }
}
