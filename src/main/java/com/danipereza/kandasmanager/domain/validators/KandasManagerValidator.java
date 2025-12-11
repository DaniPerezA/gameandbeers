package com.danipereza.kandasmanager.domain.validators;

import javax.servlet.http.HttpServletRequest;

import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Validator;

import com.danipereza.kandasmanager.domain.Equipo;
import com.danipereza.kandasmanager.domain.EquipoLogo;

public interface KandasManagerValidator extends Validator {
	
	public void validateOnCreation(Object entity, BindingResult bindingResult,
			HttpServletRequest httpServletRequest, Model uiModel);
	
	public void validateOnUpdate(Object entity, BindingResult bindingResult,
			HttpServletRequest httpServletRequest, Model uiModel);
	
	public void validateOnFileUpdate(Object entity, BindingResult bindingResult,
			HttpServletRequest httpServletRequest, Model uiModel);
	
	//Not all entities can change their passwords
	/*public void validatePasswordChange(Object entity, String newPassword,
			String newPasswordRepeat, BindingResult bindingResult);*/
}
