package com.danipereza.kandasmanager.format;

import org.springframework.core.convert.converter.Converter;

/*
 * Currently NOT registered in ApplicationconversionServiceFactoryBean
 * due to problems in checkboxes' data binding.
 * TODO: Implement localized version that works both for displaying and data input.
 */
public class BooleanToStringConverter implements Converter<Boolean, String> {

	@Override
	public String convert(Boolean bool) {
		return bool ? "Sí" : "No";
	}

}
