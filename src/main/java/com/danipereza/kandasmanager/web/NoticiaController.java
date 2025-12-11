package com.danipereza.kandasmanager.web;

import java.util.Date;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.roo.addon.web.mvc.controller.scaffold.RooWebScaffold;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.danipereza.kandasmanager.domain.Equipo;
import com.danipereza.kandasmanager.domain.Jugador;
import com.danipereza.kandasmanager.domain.Noticia;
import com.danipereza.kandasmanager.domain.utils.EquipoUtils;
import com.danipereza.kandasmanager.domain.utils.SessionUtils;
import com.danipereza.kandasmanager.domain.validators.EquipoLogoValidator;
import com.danipereza.kandasmanager.enums.TipoUsuario;

@RequestMapping("/noticias")
@Controller
@RooWebScaffold(path = "noticias", formBackingObject = Noticia.class)
public class NoticiaController	{
	
	@Autowired
    private SessionUtils sessionUtils;
	
	@Autowired
    private EquipoUtils equipoUtils;
	
	@Autowired
    private EquipoLogoValidator equipoLogoValidator;

	@RequestMapping(method = RequestMethod.POST, produces = "text/html")
    public String create(Noticia noticia, BindingResult bindingResult, Model uiModel, HttpServletRequest httpServletRequest) {
		
		Equipo equipo = sessionUtils.getEquipoInSession(httpServletRequest);
		equipoLogoValidator.validateNoticia(noticia, bindingResult);
		if (bindingResult.hasErrors()) {
            populateEditForm(uiModel, noticia);
            return "noticias/create";
        }
		//Validations passed
        noticia.setEquipo(equipo);
        Jugador creador = sessionUtils.getJugadorInSession(httpServletRequest);
        if (creador != null)	{
        	noticia.setCreador(creador);
        }
        noticia.setFecha(new Date());
        noticia.setHora(new Date());
        uiModel.asMap().clear();
        noticia.persist();
        return "redirect:/noticias";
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
            		uiModel.addAttribute("noticias", Noticia.findNoticiaEntries(firstResult, sizeNo));
            		break;
        		default:
        			uiModel.addAttribute("noticias", Noticia.findNoticiaEntriesByEquipo(firstResult, sizeNo, equipo));
            }
            float nrOfPages = (float) Noticia.countNoticias() / sizeNo;
            uiModel.addAttribute("maxPages", (int) ((nrOfPages > (int) nrOfPages || nrOfPages == 0.0) ? nrOfPages + 1 : nrOfPages));
        } else {
        	switch(tipoUsuario)	{
        		case ADMINISTRADOR:
        			uiModel.addAttribute("noticias", Noticia.findAllNoticias());
        			break;
        		default:
        			uiModel.addAttribute("noticias", Noticia.findNoticiasByEquipo(equipo).getResultList());
        	}
            
        }
		if (!tipoUsuario.equals(TipoUsuario.ADMINISTRADOR))	{
			uiModel.addAttribute("noticiasCount", Noticia.findNoticiasByEquipo(equipo).getResultList().size());
		}
		if (equipo != null)	{
			uiModel.addAttribute("equipoId", equipo.getId()); //needed for table.tagx
		}
        addDateTimeFormatPatterns(uiModel);
        return "noticias/list";
    }

	@RequestMapping(params = "form", produces = "text/html")
    public String createForm(Model uiModel, HttpServletRequest httpServletRequest) {
		Equipo equipo = sessionUtils.getEquipoInSession(httpServletRequest);
        populateEditForm(uiModel, new Noticia());
        return "noticias/create";
    }
	
	@RequestMapping(value = "/{id}", produces = "text/html")
    public String show(@PathVariable("id") Integer id, Model uiModel, HttpServletRequest httpServletRequest) {
		Equipo equipo = sessionUtils.getEquipoInSession(httpServletRequest);
        addDateTimeFormatPatterns(uiModel);
        Noticia noticia = Noticia.findNoticia(id);
        if (noticia == null)	{
        	return "redirect:/resourceNotFound";
        } else	{
        	uiModel.addAttribute("noticia", noticia);
        }
        uiModel.addAttribute("itemId", id);
        return "noticias/show";
    }
	
	
}
