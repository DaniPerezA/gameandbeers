package com.danipereza.kandasmanager.domain.utils;

import java.util.Comparator;

import com.danipereza.kandasmanager.domain.Jugador;


public class JugadorComparator implements Comparator<Jugador> {
	
	@Override
	public int compare(Jugador o1, Jugador o2) {
		return o1.getMote().compareToIgnoreCase(o2.getMote());
	}

}
