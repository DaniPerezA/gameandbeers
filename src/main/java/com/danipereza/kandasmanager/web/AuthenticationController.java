package com.danipereza.kandasmanager.web;

import java.io.UnsupportedEncodingException;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.util.UriUtils;
import org.springframework.web.util.WebUtils;

import com.danipereza.kandasmanager.domain.Equipo;
import com.danipereza.kandasmanager.domain.Jugador;
import com.danipereza.kandasmanager.domain.Simpatizante;
import com.danipereza.kandasmanager.domain.Usuario;
import com.danipereza.kandasmanager.domain.utils.AuthenticationUtils;
import com.danipereza.kandasmanager.domain.utils.SessionUtils;
import com.danipereza.kandasmanager.enums.TipoUsuario;

@RequestMapping("/")
@Controller
public class AuthenticationController {
	
	@Value("${admin.email}")
	private String ADMIN_MAIL;
	@Value("${admin.password}")
	private String ADMIN_PASSWORD;
	
	private static final Logger logger = Logger
			.getLogger(AuthenticationController.class);	
	
	@Autowired private AuthenticationUtils authenticationUtils;	
	@Autowired private SessionUtils sessionUtils;
	
	@RequestMapping(value = "/authenticate", method = RequestMethod.POST, produces = "text/html")
    public String login(@Valid Usuario usuario, BindingResult bindingResult, Model uiModel, HttpServletRequest httpServletRequest) {
        if (bindingResult.hasErrors()) {
            populateEditForm(uiModel, usuario);
            return "index"; // view name
        }
        
        Equipo equipo = null;
        Jugador jugador = null;
        Simpatizante simpatizante = null;
        
        if (usuario.getEmail().equals(ADMIN_MAIL) && usuario.getPassword().equals(ADMIN_PASSWORD))	{
        	usuario.setTipoUsuario(TipoUsuario.ADMINISTRADOR);
        } else	{
        	//TODO: manage more-than-one-result situations (shouldn't be!)
            authenticationUtils.findRegisteredUser(usuario);
        }
    	if (usuario.getTipoUsuario() != null)	{
    		uiModel.asMap().clear();
    		switch (usuario.getTipoUsuario())	{
	        	case JUGADOR : 
	        		jugador = Jugador.findJugadoresByEmailEquals(usuario.getEmail()).getResultList().get(0);
	        		equipo = jugador.getEquipo();
				    if (logger.isDebugEnabled())	{
		         		logger.debug(usuario.getEmail() + " is a JUGADOR from EQUIPO " + equipo.getNombre() + "(ID=" + equipo.getId() + ")");
				    }
				    if (jugador != null)	{
			        	sessionUtils.setJugadorInSession(jugador, httpServletRequest);
			        }
				    break;
	        	
	        	case SIMPATIZANTE : 
	        		simpatizante = Simpatizante.findLoggedSimpatizante(usuario.getEmail(), 
	        				authenticationUtils.encodePassword(usuario.getPassword())).get(0);
					equipo = simpatizante.getEquipo();
					if (logger.isDebugEnabled())	{
						logger.debug(usuario.getEmail() + " is a SIMPATIZANTE.");
		        	}
					if (simpatizante != null){
			        	sessionUtils.setSimpatizanteInSession(simpatizante, httpServletRequest);
			        }
					break;
	        	case ADMINISTRADOR : 
	        		if (logger.isDebugEnabled())	{
	        			logger.debug(usuario.getEmail() + " is the ADMINISTRADOR");
                		logger.debug("Entering administration zone...");
					}
	        }
    	} else	{
    		bindingResult.reject("login_userNotFound", "User not found in the system.");
			populateEditForm(uiModel, usuario);
			httpServletRequest.getSession().setAttribute("timeout", false); //remove if present
			if (logger.isDebugEnabled())	{
        		logger.debug("User with email " + usuario.getEmail() + " not found.");
		    }
			return "index"; // view name
    	}
    	
    	sessionUtils.setUsuarioInSession(usuario, httpServletRequest);
        
    	if (usuario.getTipoUsuario().equals(TipoUsuario.ADMINISTRADOR))	{
    		return "administration"; // view name
    	} else	{
    		sessionUtils.setEquipoInSession(equipo, httpServletRequest);
    		return "redirect:/equipos/" + encodeUrlPathSegment(equipo.getId().toString(), httpServletRequest);
    	}
        
    }
	
	@RequestMapping(value = "/authenticate", params = "theme", method = RequestMethod.GET, produces = "text/html")
    public String changeTheme(Model uiModel, HttpServletRequest httpServletRequest) {
        return "administration";
    }
	
	
	@RequestMapping(produces = "text/html")
	public String createForm(Model uiModel) {
		populateEditForm(uiModel, new Usuario());
		return "index";
	}
	
	@RequestMapping(value="/logout", produces = "text/html")
	public String logout(Model uiModel, HttpServletRequest httpServletRequest) {
		sessionUtils.invalidateSession(httpServletRequest);
		return "redirect:/";
	}
	
	private String encodeUrlPathSegment(String pathSegment, HttpServletRequest httpServletRequest) {
        String enc = httpServletRequest.getCharacterEncoding();
        if (enc == null) {
            enc = WebUtils.DEFAULT_CHARACTER_ENCODING;
        }
        try {
            pathSegment = UriUtils.encodePathSegment(pathSegment, enc);
        } catch (UnsupportedEncodingException uee) {}
        return pathSegment;
    }

	private void populateEditForm(Model uiModel, Usuario usuario) {
        uiModel.addAttribute("usuario", usuario);
    }
	
	
}
