package com.danipereza.kandasmanager.domain.validators;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import com.danipereza.kandasmanager.domain.Equipo;
import com.danipereza.kandasmanager.domain.EquipoLogo;
import com.danipereza.kandasmanager.domain.JugadorFoto;
import com.danipereza.kandasmanager.domain.utils.JugadorUtils;
import com.danipereza.kandasmanager.domain.utils.SessionUtils;
import com.danipereza.kandasmanager.enums.TipoUsuario;

public class JugadorFotoValidator extends KandasEntityValidator {

	@Autowired private Validator validator;
	@Autowired private JugadorUtils jugadorUtils;
	@Autowired private SessionUtils sessionUtils;

	public boolean supports(Class<?> clazz) {
		return JugadorFoto.class.equals(clazz);
	}

	public void validate(Object target, Errors errors) {
		validator.validate(target, errors);
	}
	
	public void validateOnCreation(Object jugadorFotoEntity, BindingResult bindingResult,
			HttpServletRequest httpServletRequest, Model uiModel) {
		
		JugadorFoto jugadorFoto = (JugadorFoto)jugadorFotoEntity;
		
		if (jugadorFoto.getFoto() == null)	{
			checkPhotoSizeLimit(bindingResult, httpServletRequest);
		}
		if (!bindingResult.hasErrors())	{
			//No exception is thrown parsing multipart request
			//and data is binded normally
			validate(jugadorFoto, bindingResult);
		}
		if (!bindingResult.hasErrors())	{
			//Further validations
			Equipo equipo = new Equipo();
	        if (sessionUtils.getTipoUsuarioInSession(httpServletRequest).equals(TipoUsuario.ADMINISTRADOR))	{
	        	equipo = jugadorFoto.getEquipo();
	        } else	{
	        	equipo = sessionUtils.getEquipoInSession(httpServletRequest);
	        }
			jugadorFoto.setEquipo(equipo);
	        jugadorFoto.setPassword(equipo.getPassword()); //password is already hashed
	        
	        validateJugador(jugadorFoto, bindingResult, true, true);
		}
	}

	public void validateOnUpdate(Object jugadorFotoEntity,
			BindingResult bindingResult, HttpServletRequest httpServletRequest,
			Model uiModel) {
		
		JugadorFoto jugadorFoto = (JugadorFoto)jugadorFotoEntity;
		validate(jugadorFoto, bindingResult);
		
		//further validations here
		
	}

	public void validateOnFileUpdate(Object jugadorFotoEntity,
			BindingResult bindingResult, HttpServletRequest httpServletRequest,
			Model uiModel) {

		JugadorFoto jugadorFoto = (JugadorFoto)jugadorFotoEntity;
		checkEmptyFotoFile(bindingResult, httpServletRequest, jugadorFoto);
		if (!bindingResult.hasErrors())	{
			checkPhotoSizeLimit(bindingResult, httpServletRequest);
			if (!bindingResult.hasErrors())	{
				checkFileNameWithoutExtension(bindingResult, jugadorFoto.getFoto(), "foto");
			}
		}
		
	}

	
	public void checkPhotoSizeLimit(BindingResult bindingResult, 
			HttpServletRequest httpServletRequest)	{
		checkFileSizeLimit(bindingResult, httpServletRequest, "foto");
	}

	public void checkEmptyFotoFile(BindingResult bindingResult, 
			HttpServletRequest httpServletRequest, JugadorFoto jugadorFoto){
		checkEmptyUploadedFile(bindingResult, httpServletRequest, "foto", jugadorFoto.getFoto());
	}
	
	public void validateJugador(JugadorFoto jugadorFoto, BindingResult bindingResult,
			boolean moteChanged, boolean emailChanged)	{
		if (moteChanged && jugadorUtils.validJugadorMote(jugadorFoto))	{
			bindingResult.rejectValue("mote", "register_equipo_duplicateMote", new String[] {jugadorFoto.getMote()}, "Nickname not available for team " 
					+ jugadorFoto.getEquipo().getNombre() + ". Please choose a different one.");
			}
		if (emailChanged && jugadorUtils.validJugadorEmail(jugadorFoto))	{
			bindingResult.rejectValue("email", "register_equipo_duplicateEmail", new String[] {jugadorFoto.getEmail()}, "Email not available for team " 
					+ jugadorFoto.getEquipo().getNombre() + ". Please choose a different one.");
		}
	}

		
}
