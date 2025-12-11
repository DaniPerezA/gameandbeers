package com.danipereza.kandasmanager.domain.utils;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.danipereza.kandasmanager.domain.Jugador;
import com.danipereza.kandasmanager.domain.Partido;

public class PartidoUtils extends GenericUtils {
	
	private final Pattern pattern = Pattern.compile("(\\d{1,3})\\W{1,3}(\\d{1,3})\\s*");

	public void formatResultadoPartido(Partido partido) throws NumberFormatException {
		String resultadoLocal = "", resultadoVisitante = "", formattedResultado = "";
		Matcher matcher = pattern.matcher(partido.getResultado());
		
		if (matcher.groupCount() == 2)	{
			matcher.find();
			resultadoLocal += matcher.group(1);
			resultadoVisitante +=matcher.group(2);
		} else	{
			throw new NumberFormatException("Couldn't find two numbers on resultado for partido with id: " + partido.getId());
		}
		
		formattedResultado = resultadoLocal + " - " + resultadoVisitante;
		partido.setResultado(formattedResultado);
	}
	
	public Integer getTeamScore(Partido partido)	{
		String resultado = partido.getResultado();
		Integer score = new Integer(0);
		if (!"".equals(resultado) && resultado != null)	{
			if (partido.isEnCasa())	{
				score = Integer.valueOf(resultado.split("-")[0].trim());
			} else	{
				score = Integer.valueOf(resultado.split("-")[1].trim());
			}
		}
		
		return score;
	}
	
	public Integer getRivalScore(Partido partido)	{
		String resultado = partido.getResultado();
		Integer score = new Integer(0);
		if (!"".equals(resultado) && resultado != null)	{
			if (partido.isEnCasa())	{
				score = Integer.valueOf(resultado.split("-")[1].trim());
			} else	{
				score = Integer.valueOf(resultado.split("-")[0].trim());
			}
		}
		
		return score;
	}
	
}
