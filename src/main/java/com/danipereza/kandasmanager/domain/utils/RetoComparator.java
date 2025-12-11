package com.danipereza.kandasmanager.domain.utils;

import java.util.Comparator;

import com.danipereza.kandasmanager.domain.Reto;

public class RetoComparator implements Comparator<Reto> {

	@Override
	public int compare(Reto o1, Reto o2) {
		return o1.getFecha().compareTo(o2.getFecha());
	}

}
