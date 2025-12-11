package com.danipereza.kandasmanager.domain.validators;

import java.util.Date;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import com.danipereza.kandasmanager.domain.Equipo;
import com.danipereza.kandasmanager.domain.EquipoLogo;
import com.danipereza.kandasmanager.domain.Noticia;
import com.danipereza.kandasmanager.domain.Partido;
import com.danipereza.kandasmanager.domain.Torneo;
import com.danipereza.kandasmanager.domain.utils.EquipoUtils;

public class EquipoLogoValidator extends KandasEntityValidator {

	@Autowired private Validator validator;
	@Autowired private EquipoUtils equipoUtils;

	public boolean supports(Class<?> clazz) {
		return EquipoLogo.class.equals(clazz);
	}

	public void validate(Object target, Errors errors) {
		validator.validate(target, errors);
	}

	public void validateOnCreation(Object equipoLogoEntity, BindingResult bindingResult,
			HttpServletRequest httpServletRequest, Model uiModel) {
		
		EquipoLogo equipoLogo = (EquipoLogo)equipoLogoEntity;
		
		if (equipoLogo.getLogo() == null)	{
			checkLogoSizeLimit(bindingResult, httpServletRequest);
		}
		if (!bindingResult.hasErrors())	{
			//No exception is thrown parsing multipart request
			//and data is binded normally
			validate(equipoLogo, bindingResult);
			
			//Further validations
			String mote = httpServletRequest.getParameter("moteDelegado");
			if (mote != null && !"".equals(mote))	{
				if (mote.length() > 45)	{
					// Avoiding errors on top of the page ("mote" does not belong to equipoLogo bean)
					bindingResult.rejectValue("email", "Size.equipo.mote", "Delegate's nickname must be 1-45 characters.");
				}
				uiModel.addAttribute("mote", mote);
			} else	{
				// Avoiding errors on top of the page ("mote" does not belong to equipoLogo bean)
				bindingResult.rejectValue("email", "register_equipo_moteDelegado_notNull", "Delegate's nickname must not be null");
			}
			
			String passwordRepeat = httpServletRequest.getParameter("passwordRepeat");
			if (!passwordRepeat.equals(equipoLogo.getPassword()))	{
				bindingResult.rejectValue("password", "register_equipo_notSamePassword", "Please repeat the same password.");
			//password is not JSR-303 validated	
			} else if (equipoLogo.getPassword().length() < 6 || equipoLogo.getPassword().length() > 20)	{
				bindingResult.rejectValue("password","register_equipo_passwordOffLimits", "Password must have from 6 to 20 characters.");
			}
		}
		//All field validations passed. Checking DB validations.
		if (!bindingResult.hasErrors())	{
			searchForDuplicateEquipo(equipoLogo, bindingResult, true, true);
		}
		
	}

	public void validateOnUpdate(Object equipoLogoEntity,
			BindingResult bindingResult, HttpServletRequest httpServletRequest,
			Model uiModel) {
		
		EquipoLogo equipoLogo = (EquipoLogo)equipoLogoEntity;
		validate(equipoLogo, bindingResult);
		
		//further validations here
		
	}
	

	public void validateOnFileUpdate(Object equipoLogoEntity,
			BindingResult bindingResult, HttpServletRequest httpServletRequest,
			Model uiModel) {
		
		EquipoLogo equipoLogo = (EquipoLogo)equipoLogoEntity;
		checkEmptyLogoFile(bindingResult, httpServletRequest, equipoLogo);
		if (!bindingResult.hasErrors())	{
			checkLogoSizeLimit(bindingResult, httpServletRequest);
			if (!bindingResult.hasErrors())	{
				checkFileNameWithoutExtension(bindingResult, equipoLogo.getLogo(), "logo");
			}			
		}
		
	}
	
	
	public void validatePasswordChange(Object equipoLogoEntity, String newPassword, String newPasswordRepeat, BindingResult bindingResult)	{
		
		EquipoLogo equipoLogo = (EquipoLogo)equipoLogoEntity;
		
		String oldPassword = Equipo.findEquipo(equipoLogo.getId()).getPassword();
		if (!oldPassword.equals(equipoUtils.encodePassword(equipoLogo.getPassword())))	{
			bindingResult.rejectValue("password", "equipo_wrong_old_password", "Old password is incorrect.");
		} else if(newPassword.equals(newPasswordRepeat))	{
			if (newPassword.length() < 6 || newPassword.length() > 20)	{
				bindingResult.rejectValue("password","register_equipo_passwordOffLimits", "Password must have from 6 to 20 characters.");
			} else if (equipoUtils.validEquipoPassword(newPassword))	{
				equipoLogo.setPassword(newPassword);
			} else	{
				bindingResult.rejectValue("password", "register_equipo_duplicatePassword", "Password not available. Please choose another one.");
			}
		} else	{
			bindingResult.rejectValue("password", "equipo_wrong_password_repeat", "You must repeat the same new password.");
		}
	}
	
	public void validateNameChange(EquipoLogo equipoLogo, BindingResult bindingResult)	{
		if (!equipoUtils.validEquipoName(equipoLogo))	{
			bindingResult.rejectValue("nombre", "register_equipo_duplicateName", new String[]{equipoLogo.getNombre()}, "There is already a team with that name.");
		}
	}
	
	
	public void checkLogoSizeLimit(BindingResult bindingResult, 
			HttpServletRequest httpServletRequest)	{
		checkFileSizeLimit(bindingResult, httpServletRequest, "logo");
	}
	
	public void checkEmptyLogoFile(BindingResult bindingResult, 
			HttpServletRequest httpServletRequest, EquipoLogo equipoLogo){
		checkEmptyUploadedFile(bindingResult, httpServletRequest, "logo", equipoLogo.getLogo());
	}
	
	
	public void searchForDuplicateEquipo(EquipoLogo equipoLogo, BindingResult bindingResult,
			boolean nameChanged, boolean passwordChanged) {
		if (nameChanged && !equipoUtils.validEquipoName(equipoLogo))	{
			bindingResult.rejectValue("nombre", "register_equipo_duplicateName", new String[]{equipoLogo.getNombre()}, "There is already a team with this name. Please choose a different one.");
		} 
		if (passwordChanged && !equipoUtils.validEquipoPassword(equipoLogo))	{
			bindingResult.rejectValue("password", "register_equipo_duplicatePassword", "Password not available. Please choose a different one.");
		}
	}

	public void validateCircular(SimpleMailMessage circular, BindingResult bindingResult) {
		String subject = circular.getSubject();
		if ("".equals(subject) || subject == null)	{
			bindingResult.rejectValue("subject", "circular_emptySubject", "Subject is mandatory.");
		} else if (subject.length() > 80)	{
			bindingResult.rejectValue("subject", "circular_maxLength", "Subject must be shorter than 80 chars.");
		}
		
		String message = circular.getText();
		if ("".equals(message) || message == null)	{
			bindingResult.rejectValue("text", "circular_emptyMessage", "Message text is mandatory.");
		}
	}
	
	public void validateNoticia(Noticia noticia, BindingResult bindingResult)	{
		String titulo = noticia.getTitulo();
		if ("".equals(titulo) || titulo == null)	{
			bindingResult.rejectValue("titulo", "noticia_titulo_empty", "Title is mandatory.");
		} else if (titulo.length() > 40)	{
			bindingResult.rejectValue("titulo", "noticia_titulo_maxLength", "Title must be shorter than 40 chars.");
		}
		
		String cuerpo = noticia.getCuerpo();
		if ("".equals(cuerpo) || cuerpo == null)	{
			bindingResult.rejectValue("cuerpo", "noticia_cuerpo_empty", "Body text is mandatory.");
		} else if (cuerpo.length() > 140)	{
			bindingResult.rejectValue("cuerpo", "noticia_cuerpo_maxLength", "Body text must be shorter than 40 chars.");
		}
	}

	public void validateTorneo(Torneo torneo, BindingResult bindingResult) {
		String nombre = torneo.getNombre();
		if ("".equals(nombre) || nombre == null)	{
			bindingResult.rejectValue("nombre", "torneo_nombre_empty", "Name is mandatory.");
		} else if (nombre.length() > 20)	{
			bindingResult.rejectValue("nombre", "torneo_nombre_maxLength", "Name must be shorter than 20 chars.");
		}
		
	}
	
	public void validateResultadoPartido(Partido partido, BindingResult bindingResult)	{
		String resultado = partido.getResultado();
		if (!"".equals(resultado) && resultado != null)	{
			if (partido.getFecha().after(new Date()))	{
				bindingResult.rejectValue("resultado", "partido_resultado_too_soon", "You can't set the score before the match has been played!");
			}
		}
	}

}
