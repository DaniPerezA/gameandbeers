package com.danipereza.kandasmanager.domain.utils;

import java.util.Comparator;

import com.danipereza.kandasmanager.domain.Partido;

public class PartidoComparator implements Comparator<Partido> {

	@Override
	public int compare(Partido o1, Partido o2) {
		int fechaComparison = o1.getFecha().compareTo(o2.getFecha());
		if (fechaComparison == 0)	{
			return o1.getHora().compareTo(o2.getHora());
		} else	{
			return fechaComparison;
		}
	}

}
