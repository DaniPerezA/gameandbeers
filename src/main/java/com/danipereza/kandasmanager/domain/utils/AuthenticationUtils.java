package com.danipereza.kandasmanager.domain.utils;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.encoding.MessageDigestPasswordEncoder;

import com.danipereza.kandasmanager.domain.Jugador;
import com.danipereza.kandasmanager.domain.Simpatizante;
import com.danipereza.kandasmanager.domain.Usuario;
import com.danipereza.kandasmanager.enums.TipoUsuario;

public class AuthenticationUtils extends GenericUtils	{
	
	public void findRegisteredUser(Usuario user) {
		
		String encodedPwd = encodePassword(user.getPassword());
		List<Jugador> jugadorList = Jugador.findLoggedJugador(user.getEmail(),
				encodedPwd);
		
		//TODO: Manage more-than-one-result situations (shouldn't be!)
		if (jugadorList.size() == 0) {
			// User still can be a simpatizante
			List<Simpatizante> simpatizanteList = Simpatizante
					.findLoggedSimpatizante(user.getEmail(), encodedPwd);
			if (simpatizanteList.size() > 0) {
				//simpatizante = simpatizanteList.get(0);
				user.setTipoUsuario(TipoUsuario.SIMPATIZANTE);
			}
		} else {
			//jugador = jugadorList.get(0);
			user.setTipoUsuario(TipoUsuario.JUGADOR);
		}		
	}
	
	
}
