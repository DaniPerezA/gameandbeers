package com.danipereza.kandasmanager.web;

import com.danipereza.kandasmanager.domain.Equipo;
import com.danipereza.kandasmanager.domain.Jugador;
import com.danipereza.kandasmanager.domain.Simpatizante;
import com.danipereza.kandasmanager.domain.Usuario;
import com.danipereza.kandasmanager.domain.utils.Constants;
import com.danipereza.kandasmanager.domain.utils.SessionUtils;
import com.danipereza.kandasmanager.domain.utils.SimpatizanteUtils;
import com.danipereza.kandasmanager.domain.validators.SimpatizanteValidator;
import com.danipereza.kandasmanager.enums.TipoUsuario;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.roo.addon.web.mvc.controller.scaffold.RooWebScaffold;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping("/simpatizantes")
@Controller
@RooWebScaffold(path = "simpatizantes", formBackingObject = Simpatizante.class)
public class SimpatizanteController {

    @Autowired
    private SimpatizanteUtils simpatizanteUtils;

    @Autowired
    private SessionUtils sessionUtils;

    @Autowired
    private SimpatizanteValidator simpatizanteValidator;
    
    private static final Logger logger = Logger.getLogger(SimpatizanteController.class);
    
    @Value("${passwordChange.email.from}")
    private String EMAIL_PASSWORDCHANGE_FROM;
    

    @RequestMapping(method = RequestMethod.POST, produces = "text/html")
    public String create(@Valid Simpatizante simpatizante, BindingResult bindingResult, Model uiModel, HttpServletRequest httpServletRequest, @RequestParam(value = "passwordRepeat", required = true) String passwordRepeat) {
        
    	simpatizanteValidator.validateOnCreation(simpatizante, bindingResult, httpServletRequest, uiModel);
        if (bindingResult.hasErrors()) {
            populateEditForm(uiModel, simpatizante);
            return "simpatizantes/create";
        }
        uiModel.asMap().clear();
        //Now simpatizante is created within a team
        //Equipo equipo = simpatizante.getEquipo();
        Equipo equipo = sessionUtils.getEquipoInSession(httpServletRequest);
        simpatizante.setEquipo(equipo);
        
        simpatizante.setPassword(simpatizanteUtils.encodePassword(simpatizante.getPassword()));
        simpatizante.persist();
        
        //User is logged in. No need for this now
        /*
        if (sessionUtils.getUsuarioInSession(httpServletRequest) == null) {
            Usuario usuario = new Usuario(simpatizante.getEmail(), simpatizante.getPassword(), TipoUsuario.SIMPATIZANTE);
            sessionUtils.setUsuarioInSession(usuario, httpServletRequest);
        }
        if (!sessionUtils.getTipoUsuarioInSession(httpServletRequest).equals(TipoUsuario.ADMINISTRADOR)) {
            sessionUtils.setSimpatizanteInSession(simpatizante, httpServletRequest);
            sessionUtils.setEquipoInSession(equipo, httpServletRequest);
        }
        */
        //Now redirect to simpatizante listing
        //return "redirect:/equipos/" + encodeUrlPathSegment(equipo.getId().toString(), httpServletRequest);
        return "redirect:/simpatizantes";
    }

    @RequestMapping(produces = "text/html")
    public String list(@RequestParam(value = "page", required = false) Integer page, @RequestParam(value = "size", required = false) Integer size, Model uiModel, HttpServletRequest httpServletRequest) {
        Equipo equipo = sessionUtils.getEquipoInSession(httpServletRequest);
        TipoUsuario tipoUsuario = sessionUtils.getTipoUsuarioInSession(httpServletRequest);
        if (page != null || size != null) {
            int sizeNo = size == null ? 10 : size.intValue();
            final int firstResult = page == null ? 0 : (page.intValue() - 1) * sizeNo;
            switch(tipoUsuario) {
                case ADMINISTRADOR:
                    uiModel.addAttribute("simpatizantes", Simpatizante.findSimpatizanteEntries(firstResult, sizeNo));
                    break;
                default:
                    uiModel.addAttribute("simpatizantes", Simpatizante.findSimpatizanteEntriesByEquipo(firstResult, sizeNo, equipo));
            }
            float nrOfPages = (float) Simpatizante.countSimpatizantes() / sizeNo;
            uiModel.addAttribute("maxPages", (int) ((nrOfPages > (int) nrOfPages || nrOfPages == 0.0) ? nrOfPages + 1 : nrOfPages));
        } else {
            switch(tipoUsuario) {
                case ADMINISTRADOR:
                    uiModel.addAttribute("simpatizantes", Simpatizante.findAllSimpatizantes());
                    break;
                default:
                    uiModel.addAttribute("simpatizantes", Simpatizante.findSimpatizantesByEquipo(equipo).getResultList());
            }
        }
        return "simpatizantes/list";
    }

    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE, produces = "text/html")
    public String delete(@PathVariable("id") Integer id, @RequestParam(value = "page", required = false) Integer page, @RequestParam(value = "size", required = false) Integer size, 
    					Model uiModel, HttpServletRequest request) {
    	Simpatizante simpatizante = Simpatizante.findSimpatizante(id);
    	Equipo equipo = simpatizante.getEquipo();
        simpatizante.remove();
        uiModel.asMap().clear();
        uiModel.addAttribute("page", (page == null) ? "1" : page.toString());
        uiModel.addAttribute("size", (size == null) ? "10" : size.toString());
        if (sessionUtils.getTipoUsuarioInSession(request).equals(TipoUsuario.SIMPATIZANTE))	{
        	return "redirect:/logout";
        } else	{
        	return "redirect:/equipos/" + encodeUrlPathSegment(equipo.getId().toString(), request);
        }
        
    }

    @RequestMapping(value = "/{id}", params = "form", produces = "text/html")
    public String updateForm(@PathVariable("id") Integer id, Model uiModel) {
        populateEditForm(uiModel, Simpatizante.findSimpatizante(id));
        return "simpatizantes/update";
    }

    @RequestMapping(method = RequestMethod.PUT, produces = "text/html")
    public String update(@Valid Simpatizante simpatizante, BindingResult bindingResult, @RequestParam(value = "newPassword", required = false) String newPassword, @RequestParam(value = "newPassword_repeat", required = false) String newPasswordRepeat, Model uiModel, HttpServletRequest httpServletRequest) {
        if (bindingResult.hasErrors()) {
            populateEditForm(uiModel, simpatizante);
            return "simpatizantes/update";
        }
        Simpatizante simpatizanteInSession = sessionUtils.getSimpatizanteInSession(httpServletRequest);
        boolean passwordChanged = simpatizanteUtils.hasPasswordChanged(simpatizante.getPassword(), newPassword, newPasswordRepeat);
        if (passwordChanged) {
            simpatizanteValidator.validatePasswordChange(simpatizante, newPassword, newPasswordRepeat, bindingResult);
            if (!bindingResult.hasErrors()) {
                simpatizante.setPassword(simpatizanteUtils.encodePassword(simpatizante.getPassword()));
            } else {
                populateEditForm(uiModel, simpatizante);
                return "simpatizantes/update";
            }
        } else {
            if (sessionUtils.getTipoUsuarioInSession(httpServletRequest).equals(TipoUsuario.ADMINISTRADOR)) {
                simpatizante.setPassword(Simpatizante.findSimpatizante(simpatizante.getId()).getPassword());
            } else {
                simpatizante.setPassword(simpatizanteInSession.getPassword());
            }
        }
        uiModel.asMap().clear();
        simpatizante.merge();
        
        if (passwordChanged){
        	passwordChangeNotification(simpatizante, newPassword);
        }
        return "redirect:/simpatizantes";
    }
    
    // Pushed in from AspectJ file because of roo continuos file edit
    // removing the last line of the method (weird)
	void populateEditForm(Model uiModel, Simpatizante simpatizante) {
        uiModel.addAttribute("simpatizante", simpatizante);
        uiModel.addAttribute("equipos", Equipo.findAllEquipos());
    }
	
	private void passwordChangeNotification(Simpatizante simpatizante, String newPassword) {
		SimpleMailMessage message = new SimpleMailMessage();
		String text = Constants.PASSWORD_CHANGE_ALERT_FIRSTLINE + "\n\n" +
				"Has cambiado la contraseña como simpatizante del equipo " + simpatizante.getEquipo().getNombre() + ".\n\n" +
				"Tu nueva contraseña es " + newPassword + ". Un saludo.\n\n\n\n" +
				"gameandbeers.com";
		message.setText(text);
		String subject = Constants.PASSWORD_CHANGE_ALERT_SUBJECT_FAN;
		message.setSubject(subject);
		String[] mailCc = null;
		simpatizanteUtils.sendMessage(message, EMAIL_PASSWORDCHANGE_FROM, simpatizante.getEmail(), mailCc);
		if (logger.isDebugEnabled()){
			logger.debug("Password change email sent to simpatizante " + simpatizante.getNombre());
		}
	}
	
}
