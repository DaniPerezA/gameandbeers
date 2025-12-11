package com.danipereza.kandasmanager.web;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.roo.addon.web.mvc.controller.scaffold.RooWebScaffold;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.danipereza.kandasmanager.domain.Equipo;
import com.danipereza.kandasmanager.domain.Noticia;
import com.danipereza.kandasmanager.domain.Torneo;
import com.danipereza.kandasmanager.domain.utils.SessionUtils;
import com.danipereza.kandasmanager.domain.validators.EquipoLogoValidator;
import com.danipereza.kandasmanager.enums.TipoUsuario;

@RequestMapping("/torneos")
@Controller
@RooWebScaffold(path = "torneos", formBackingObject = Torneo.class)
public class TorneoController {
	
	@Autowired
    private SessionUtils sessionUtils;
	
	@Autowired
    private EquipoLogoValidator equipoLogoValidator;

	@RequestMapping(produces = "text/html")
    public String list(@RequestParam(value = "page", required = false) Integer page, @RequestParam(value = "size", required = false) Integer size, 
    		Model uiModel, HttpServletRequest httpServletRequest) {
		Equipo equipo = sessionUtils.getEquipoInSession(httpServletRequest);
        TipoUsuario tipoUsuario = sessionUtils.getTipoUsuarioInSession(httpServletRequest);
        if (page != null || size != null) {
            int sizeNo = size == null ? 10 : size.intValue();
            final int firstResult = page == null ? 0 : (page.intValue() - 1) * sizeNo;
            switch(tipoUsuario) {
	        	case ADMINISTRADOR:
	        		uiModel.addAttribute("torneos", Torneo.findTorneoEntries(firstResult, sizeNo));
	        		break;
	    		default:
	    			uiModel.addAttribute("torneos", Torneo.findTorneoEntriesByEquipo(firstResult, sizeNo, equipo));
	        }
            
            float nrOfPages = (float) Torneo.countTorneos() / sizeNo;
            uiModel.addAttribute("maxPages", (int) ((nrOfPages > (int) nrOfPages || nrOfPages == 0.0) ? nrOfPages + 1 : nrOfPages));
        } else {
        	switch(tipoUsuario)	{
	    		case ADMINISTRADOR:
	    			uiModel.addAttribute("torneos", Torneo.findAllTorneos());
	    			break;
	    		default:
	    			uiModel.addAttribute("torneos", Torneo.findTorneosByEquipo(equipo).getResultList());
        	}
            
        }
        if (!tipoUsuario.equals(TipoUsuario.ADMINISTRADOR))	{
			uiModel.addAttribute("teamLogoUri", getTeamLogoUri(httpServletRequest, equipo.getId()));
		}
        return "torneos/list";
    }
	
	private String getTeamLogoUri(HttpServletRequest request, int id) {
        return "http://" + request.getServerName() + ":" + request.getServerPort() + request.getContextPath() + "/equipos/logo/" + id;
    }

	@RequestMapping(params = "form", produces = "text/html")
    public String createForm(Model uiModel, HttpServletRequest httpServletRequest) {
		Equipo equipo = sessionUtils.getEquipoInSession(httpServletRequest);
        populateEditForm(uiModel, new Torneo());
        uiModel.addAttribute("teamLogoUri", getTeamLogoUri(httpServletRequest, equipo.getId()));
        return "torneos/create";
    }

	@RequestMapping(method = RequestMethod.POST, produces = "text/html")
    public String create(Torneo torneo, BindingResult bindingResult, Model uiModel, HttpServletRequest httpServletRequest) {
		
		Equipo equipo = sessionUtils.getEquipoInSession(httpServletRequest);
		equipoLogoValidator.validateTorneo(torneo, bindingResult);
        if (bindingResult.hasErrors()) {
            populateEditForm(uiModel, torneo);
            uiModel.addAttribute("teamLogoUri", getTeamLogoUri(httpServletRequest, equipo.getId()));
            return "torneos/create";
        }
        
        //Validations passed
        torneo.setEquipo(equipo);
        uiModel.asMap().clear();
        torneo.persist();
        return "redirect:torneos/";
    }
}
