package com.danipereza.kandasmanager.domain.workers;

import java.util.List;

import org.apache.log4j.Logger;
import org.hibernate.Hibernate;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.springframework.beans.factory.annotation.Autowired;

import com.danipereza.kandasmanager.domain.Equipo;
import com.danipereza.kandasmanager.domain.Jugador;
import com.danipereza.kandasmanager.domain.Partido;
import com.danipereza.kandasmanager.services.MailSenderService;

public class NextGameReminderWorker implements Worker {
	
	@Autowired
	private MailSenderService mailSenderService;
	
	protected static Logger logger = Logger.getLogger(NextGameReminderWorker.class);

	/**
	 * Worker.work() is marked as @Async, so
	 * this method will be wrapped in a proxy so that the method is
	 * actually invoked by a TaskExecutor instance
	 */
	public void work() {
		List<Equipo> equiposList = Equipo.findAllEquipos();
		for (Equipo equipo : equiposList)	{
			Partido partido = Partido.findNextPartidoForEquipo(equipo);
			DateTime start = new DateTime();
			DateTime end = new DateTime(partido.getFecha().getTime());
			int daysLeft = Days.daysBetween(start, end).getDays();
			if (daysLeft <= 1 || daysLeft == 4)	{
				if (logger.isDebugEnabled())	{
					logger.debug("Enviando un email al equipo " + equipo.getNombre() + ".\nTiene partido el " + end.toString("dd/MM/yyyy") + " contra " + partido.getRival());
				}
				//get team players as a query to avoid LazyInitializationException
				List<Jugador> jugadoresList = Jugador.findJugadoresByEquipo(equipo).getResultList(); 
				for (Jugador jugador : jugadoresList)	{
					mailSenderService.sendGameReminderMail(jugador, partido);
					if (logger.isDebugEnabled())	{
						logger.debug("Enviado un email al jugador " + jugador.getMote());
					}
				}
			}
		}
	}
	
}
