package com.danipereza.kandasmanager.domain.validators;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import com.danipereza.kandasmanager.domain.EquipoLogo;
import com.danipereza.kandasmanager.domain.Simpatizante;
import com.danipereza.kandasmanager.domain.utils.SimpatizanteUtils;

public class SimpatizanteValidator implements KandasManagerValidator {
	
	@Autowired private Validator validator;
	@Autowired private SimpatizanteUtils simpatizanteUtils;

	@Override
	public boolean supports(Class<?> clazz) {
		return Simpatizante.class.equals(clazz);
	}

	@Override
	public void validate(Object target, Errors errors) {
		validator.validate(target, errors);
	}

	@Override
	public void validateOnCreation(Object entity, BindingResult bindingResult,
			HttpServletRequest httpServletRequest, Model uiModel) {
		Simpatizante simpatizante = (Simpatizante)entity;
		//Currently using JSR-303 validation (@Valid annotation)
		//validate(simpatizante, bindingResult);
		
		//further validations
		String passwordRepeat = httpServletRequest.getParameter("passwordRepeat");
		//password is not JSR-303 validated
		if (simpatizante.getPassword().length() < 1 && simpatizante.getPassword().length() > 20)	{
			bindingResult.rejectValue("password","register_equipo_passwordOffLimits", "Password must have from 6 to 20 characters.");
		} else if (!passwordRepeat.equals(simpatizante.getPassword()))	{
			bindingResult.rejectValue("password", "register_equipo_notSamePassword", "Please repeat the same password.");
        }

	}

	@Override
	public void validateOnUpdate(Object entity, BindingResult bindingResult,
			HttpServletRequest httpServletRequest, Model uiModel) {
		
		Simpatizante simpatizante = (Simpatizante)entity;
		//Currently using JSR-303 validation (@Valid annotation)
		//validate(simpatizante, bindingResult);
		
		//further validations here

	}
	
	/*
	 * @Javadoc
	 * This method is useless for Simpatizante beans.
	 * It does nothing.
	 */
	@Override
	public void validateOnFileUpdate(Object entity,
			BindingResult bindingResult, HttpServletRequest httpServletRequest,
			Model uiModel) {
		return;
	}
	
public void validateSimpatizante(BindingResult bindingResult, Simpatizante simpatizante)	{
		
		if (simpatizante.getPassword().length() < 6 || simpatizante.getPassword().length() > 20)	{
        	bindingResult.rejectValue("password", "register_equipo_passwordOffLimits", "Password must be from 6 to 20 characters.");
        	        //There mustn't be a equipo with the same password    
        } else if (simpatizanteUtils.duplicatePassword(simpatizante.getPassword()))	{
        	bindingResult.rejectValue("password", "register_equipo_duplicatePassword", "Password not available. Please choose a different one.");
        	
        //There mustn't be a simpatizante with same email/password    
        } else if (simpatizanteUtils.existingSimpatizante(simpatizante))	{
        	bindingResult.reject("register_simpatizante_duplicate", new String[]{simpatizante.getEmail()}, "There is already a user with the same data.");
        	
        //Simpatizante can't be a player of the same team    
		} else if (simpatizanteUtils.isJugador(simpatizante))	{
        	bindingResult.reject("register_simpatizante_isPlayer", "Can't be player and fan of the same team");
		}
		
	}
	
	public void validatePasswordChange(Simpatizante simpatizante, String newPassword, String newPasswordRepeat, BindingResult bindingResult)	{
		String oldPassword = Simpatizante.findSimpatizante(simpatizante.getId()).getPassword();
		if (!oldPassword.equals(simpatizanteUtils.encodePassword(simpatizante.getPassword())))	{
			bindingResult.rejectValue("password", "equipo_wrong_old_password", "Old password is incorrect.");
		} else if(newPassword.equals(newPasswordRepeat))	{
			if (newPassword.length() < 6 || simpatizante.getPassword().length() > 20)	{
				bindingResult.rejectValue("password", "register_equipo_passwordOffLimits", "Password must have from 6 to 20 characters.");
			} else	{
				simpatizante.setPassword(newPassword);
			}
		} else	{
			bindingResult.reject("equipo_wrong_password_repeat", "You must repeat the same new password.");
		}
	}

}
