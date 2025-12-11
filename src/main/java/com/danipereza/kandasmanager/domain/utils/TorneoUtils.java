package com.danipereza.kandasmanager.domain.utils;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import com.danipereza.kandasmanager.domain.Equipo;
import com.danipereza.kandasmanager.domain.Partido;
import com.danipereza.kandasmanager.domain.Torneo;

public class TorneoUtils {
	
	@Autowired
	private PartidoUtils partidoUtils;
	
	public void sortGamesByDate(List<Torneo> torneosList)	{
		for (Torneo torneo : torneosList)	{
        	Collections.sort(torneo.getPartidoes(), new PartidoComparator());
        }
	}
	
	public boolean emptyTorneos(Equipo equipo)	{
		return Torneo.findTorneosByEquipo(equipo).getResultList().size() == 0;
	}
	
	public String getAggregatedScoreForTorneo(Torneo torneo)	{
		Integer aggregatedTeamScore = new Integer(0);
		Integer aggregatedRivalScore = new Integer(0);
		if (torneo != null && torneo.getPartidoes().size() > 0)	{
			for (Partido partido : torneo.getPartidoes())	{
				aggregatedTeamScore += partidoUtils.getTeamScore(partido);
				aggregatedRivalScore += partidoUtils.getRivalScore(partido);
			}
			torneo.setTotalTeamScore(aggregatedTeamScore);
			torneo.setTotalRivalScore(aggregatedRivalScore);
		}
		
		return aggregatedTeamScore + " - " + aggregatedRivalScore;
	}
	
}
