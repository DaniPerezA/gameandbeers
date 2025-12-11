package com.danipereza.kandasmanager.web;

import org.springframework.core.convert.converter.Converter;
import org.springframework.format.FormatterRegistry;
import org.springframework.format.support.FormattingConversionServiceFactoryBean;
import org.springframework.roo.addon.web.mvc.controller.converter.RooConversionService;

import com.danipereza.kandasmanager.domain.Equipo;
import com.danipereza.kandasmanager.domain.Jugador;
import com.danipereza.kandasmanager.domain.Torneo;
import com.danipereza.kandasmanager.format.BooleanToStringConverter;

/**
 * A central place to register application converters and formatters.
 */
@RooConversionService
public class ApplicationConversionServiceFactoryBean extends
		FormattingConversionServiceFactoryBean {

	@Override
	protected void installFormatters(FormatterRegistry registry) {
		super.installFormatters(registry);
		// Register application converters and formatters
		//registry.addConverter(new BooleanToStringConverter());
	}

	public Converter<Jugador, String> getJugadorToStringConverter() {
        return new org.springframework.core.convert.converter.Converter<com.danipereza.kandasmanager.domain.Jugador, java.lang.String>() {
            public String convert(Jugador jugador) {
                return new StringBuilder().append(jugador.getMote()).toString();
            }
        };
    }

	public Converter<Equipo, String> getEquipoToStringConverter() {
        return new org.springframework.core.convert.converter.Converter<com.danipereza.kandasmanager.domain.Equipo, java.lang.String>() {
            public String convert(Equipo equipo) {
                return new StringBuilder().append(equipo.getNombre()).toString();
            }
        };
    }

	public Converter<Torneo, String> getTorneoToStringConverter() {
        return new org.springframework.core.convert.converter.Converter<com.danipereza.kandasmanager.domain.Torneo, java.lang.String>() {
            public String convert(Torneo torneo) {
                return new StringBuilder().append(torneo.getNombre()).toString();
            }
        };
    }
}
