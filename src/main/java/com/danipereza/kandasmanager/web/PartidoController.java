package com.danipereza.kandasmanager.web;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.roo.addon.web.mvc.controller.scaffold.RooWebScaffold;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.danipereza.kandasmanager.domain.Equipo;
import com.danipereza.kandasmanager.domain.Partido;
import com.danipereza.kandasmanager.domain.Tipopartido;
import com.danipereza.kandasmanager.domain.Torneo;
import com.danipereza.kandasmanager.domain.utils.PartidoUtils;
import com.danipereza.kandasmanager.domain.utils.SessionUtils;
import com.danipereza.kandasmanager.domain.utils.TorneoUtils;
import com.danipereza.kandasmanager.domain.validators.EquipoLogoValidator;

@RequestMapping("/partidos")
@Controller
@RooWebScaffold(path = "partidos", formBackingObject = Partido.class)
public class PartidoController {
	
	@Autowired
    private SessionUtils sessionUtils;
	
	@Autowired
    private TorneoUtils torneoUtils;
	
	@Autowired
    private PartidoUtils partidoUtils;
	
	@Autowired
    private EquipoLogoValidator equipoLogoValidator;
	

	@RequestMapping(produces = "text/html")
    public String list(Model uiModel, HttpServletRequest httpServletRequest) {
		Equipo equipo = sessionUtils.getEquipoInSession(httpServletRequest);
		uiModel.addAttribute("teamLogoUri", getTeamLogoUri(httpServletRequest, equipo.getId()));
		uiModel.addAttribute("nextGame", Partido.findNextPartidoForEquipo(equipo));
        addDateTimeFormatPatterns(uiModel);
        
        List<Torneo> torneosList = Torneo.findTorneosByEquipo(equipo).getResultList();
        torneoUtils.sortGamesByDate(torneosList);
        uiModel.addAttribute("torneos", torneosList) ;
        // Get the aggregated score for each torneo
        //TODO: performance?
        for (Torneo torneo : torneosList){
        	torneoUtils.getAggregatedScoreForTorneo(torneo);
        }
        return "partidos/list";
    }

	@RequestMapping(params = "form", produces = "text/html")
    public String createForm(Model uiModel, HttpServletRequest httpServletRequest) {
		Equipo equipo = sessionUtils.getEquipoInSession(httpServletRequest);
        populateEditForm(uiModel, new Partido(), equipo);
        uiModel.addAttribute("teamLogoUri", getTeamLogoUri(httpServletRequest, equipo.getId()));
        if (torneoUtils.emptyTorneos(equipo))	{
        	uiModel.addAttribute("noTournaments", new Boolean(true));
        } else	{
        	uiModel.addAttribute("noTournaments", new Boolean(false));
        }
        addDateTimeFormatPatterns(uiModel);
        return "partidos/create";
    }
	
	private String getTeamLogoUri(HttpServletRequest request, int id) {
        return "http://" + request.getServerName() + ":" + request.getServerPort() + request.getContextPath() + "/equipos/logo/" + id;
    }
	
	@RequestMapping(method = RequestMethod.POST, produces = "text/html")
    public String create(@Valid Partido partido, BindingResult bindingResult, Model uiModel, HttpServletRequest httpServletRequest) {
		Equipo equipo = sessionUtils.getEquipoInSession(httpServletRequest);
		equipoLogoValidator.validateResultadoPartido(partido, bindingResult);
		if (bindingResult.hasErrors()) {
            populateEditForm(uiModel, partido, equipo);
            uiModel.addAttribute("teamLogoUri", getTeamLogoUri(httpServletRequest, equipo.getId()));
            return "partidos/create";
        }
        uiModel.asMap().clear();
        
        partido.setEquipo(equipo);
        if (!"".equals(partido.getResultado()) && partido.getResultado() != null)	{
            try {
            	// Save resultado with format XX - XX
				partidoUtils.formatResultadoPartido(partido);
				
			} catch (NumberFormatException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
        }
        
        partido.persist();
        return "redirect:/partidos";
    }

	void populateEditForm(Model uiModel, Partido partido, Equipo equipo) {
        uiModel.addAttribute("partido", partido);
        addDateTimeFormatPatterns(uiModel);
        uiModel.addAttribute("equipos", Equipo.findAllEquipos());
        uiModel.addAttribute("tipopartidos", Tipopartido.findAllTipopartidos());
        uiModel.addAttribute("torneos", Torneo.findTorneosByEquipo(equipo).getResultList());
    }

	@RequestMapping(method = RequestMethod.PUT, produces = "text/html")
    public String update(@Valid Partido partido, BindingResult bindingResult, Model uiModel, HttpServletRequest httpServletRequest) {
		Equipo equipo = sessionUtils.getEquipoInSession(httpServletRequest);
		equipoLogoValidator.validateResultadoPartido(partido, bindingResult);
		if (bindingResult.hasErrors()) {
            populateEditForm(uiModel, partido, equipo);
            uiModel.addAttribute("teamLogoUri", getTeamLogoUri(httpServletRequest, equipo.getId()));
            return "partidos/update";
        }
        uiModel.asMap().clear();
        partido.setEquipo(equipo);
        if (!"".equals(partido.getResultado()) && partido.getResultado() != null)	{
            try {
            	// Save resultado with format XX - XX
				partidoUtils.formatResultadoPartido(partido);
				
			} catch (NumberFormatException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
        }
        
        partido.merge();
        return "redirect:/partidos";
    }

	@RequestMapping(value = "/{id}", params = "form", produces = "text/html")
    public String updateForm(@PathVariable("id") Integer id, Model uiModel, HttpServletRequest httpServletRequest) {
		Equipo equipo = sessionUtils.getEquipoInSession(httpServletRequest);
        populateEditForm(uiModel, Partido.findPartido(id), equipo);
        uiModel.addAttribute("teamLogoUri", getTeamLogoUri(httpServletRequest, equipo.getId()));
        return "partidos/update";
    }

	@RequestMapping(value = "/{id}", produces = "text/html")
    public String show(@PathVariable("id") Integer id, Model uiModel, HttpServletRequest httpServletRequest) {
		Equipo equipo = sessionUtils.getEquipoInSession(httpServletRequest);
		addDateTimeFormatPatterns(uiModel);
		Partido partido = Partido.findPartido(id);
        if (partido == null)	{
        	return "redirect:/resourceNotFound";
        } else	{
        	uiModel.addAttribute("partido", partido);
        }
        uiModel.addAttribute("itemId", id);
        uiModel.addAttribute("teamLogoUri", getTeamLogoUri(httpServletRequest, equipo.getId()));
        return "partidos/show";
    }
}
