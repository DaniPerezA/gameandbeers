package com.danipereza.kandasmanager.web;

import java.io.File;
import java.io.IOException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import org.apache.log4j.Logger;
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
import com.danipereza.kandasmanager.domain.Jugador;
import com.danipereza.kandasmanager.domain.JugadorFoto;
import com.danipereza.kandasmanager.domain.utils.Constants;
import com.danipereza.kandasmanager.domain.utils.EquipoUtils;
import com.danipereza.kandasmanager.domain.utils.FileUtils;
import com.danipereza.kandasmanager.domain.utils.JugadorUtils;
import com.danipereza.kandasmanager.domain.utils.SessionUtils;
import com.danipereza.kandasmanager.domain.validators.JugadorFotoValidator;
import com.danipereza.kandasmanager.enums.TipoUsuario;

@RequestMapping("/jugadores")
@Controller
@RooWebScaffold(path = "jugadores", formBackingObject = Jugador.class)
public class JugadorController {

    @Autowired
    private JugadorUtils jugadorUtils;

    @Autowired
    private EquipoUtils equipoUtils;

    @Autowired
    private FileUtils fileUtils;

    @Autowired
    private SessionUtils sessionUtils;

    @Autowired
    private JugadorFotoValidator jugadorFotoValidator;

    private static final Logger logger = Logger.getLogger(JugadorController.class);

    @RequestMapping(params = "form", produces = "text/html")
    public String createForm(Model uiModel, HttpServletRequest httpServletRequest) {
        populateEditFotoForm(uiModel, new JugadorFoto());
        if (sessionUtils.getTipoUsuarioInSession(httpServletRequest).equals(TipoUsuario.ADMINISTRADOR)) {
            uiModel.addAttribute("equipos", Equipo.findAllEquipos());
        }
        return "jugadores/create";
    }

    @RequestMapping(method = RequestMethod.POST, produces = "text/html")
    public String create(JugadorFoto jugadorFoto, BindingResult bindingResult, Model uiModel, HttpServletRequest httpServletRequest) {
        jugadorFotoValidator.validateOnCreation(jugadorFoto, bindingResult, httpServletRequest, uiModel);
        if (bindingResult.hasErrors()) {
            populateEditFotoForm(uiModel, jugadorFoto);
            return "jugadores/create";
        }
        uiModel.asMap().clear();
        if (!jugadorFoto.getFoto().isEmpty()) {
            jugadorFoto.setFotoPath(jugadorUtils.calculateFullFotoPathInDisk(jugadorFoto));
            jugadorUtils.resizeFotoAndSaveInDisk(jugadorFoto);
        }
        Jugador jugador = new Jugador();
        jugadorUtils.copyJugadorWithFotoToJugadorEntity(jugador, jugadorFoto);
        jugador.setDelegado(new Boolean(false));
        jugador.persist();
        if (logger.isDebugEnabled()) {
            logger.debug("Saved JUGADOR " + jugadorFoto.getNombre() + "(ID=" + jugadorFoto.getId() + ")");
        }
        return "redirect:/equipos/" + encodeUrlPathSegment(jugadorFoto.getEquipo().getId().toString(), httpServletRequest);
    }

    @RequestMapping(value = "/foto/{id}", produces = "image/jpg")
    public void getPhoto(@PathVariable("id") Integer id, Model uiModel, HttpServletResponse response) {
        Jugador jugador = Jugador.findJugador(id);
        String photoPath = jugador.getFotoPath();
        if (logger.isDebugEnabled()) {
            logger.debug("Retrieving photo for player " + jugador.getNombre() + ": " + photoPath);
        }
        response.setContentType("image/jpg");
        try {
            if (!"".equals(photoPath) && photoPath != null) {
                response.getOutputStream().write(fileUtils.convertFileToByteArray(photoPath));
            } else {
                response.getOutputStream().write(fileUtils.convertFileToByteArray(fileUtils.getDefaultJugadorFotoPath()));
            }
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                response.getOutputStream().flush();
                response.getOutputStream().close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private String getPlayerPhotoUri(HttpServletRequest request, int id) {
        return "http://" + request.getServerName() + ":" + request.getServerPort() + request.getContextPath() + "/jugadores/foto/" + id;
    }

    private void populateEditFotoForm(Model uiModel, Jugador jugador) {
        uiModel.addAttribute("jugadorFoto", jugador);
    }

    @RequestMapping(value = "/{id}", produces = "text/html")
    public String show(@PathVariable("id") Integer id, Model uiModel, HttpServletRequest request) {
        Jugador jugador = Jugador.findJugador(id);
        if (jugador == null)	{
        	return "redirect:/resourceNotFound";
        }
        populateEditFotoForm(uiModel, jugador);
        uiModel.addAttribute("itemId", id);
        uiModel.addAttribute("playerPhotoUri", getPlayerPhotoUri(request, id));
        uiModel.addAttribute("teamLogoUri", getTeamLogoUri(request, sessionUtils.getEquipoInSession(request).getId()));
        return "jugadores/show";
    }

    @RequestMapping(value = "/fotoUpdate/{id}", method = RequestMethod.POST, produces = "text/html")
    public String updateFoto(@PathVariable("id") Integer id, JugadorFoto jugadorFoto, BindingResult bindingResult, Model uiModel, HttpServletRequest httpServletRequest) {
        uiModel.addAttribute("playerPhotoUri", getPlayerPhotoUri(httpServletRequest, id));
        jugadorFotoValidator.validateOnFileUpdate(jugadorFoto, bindingResult, httpServletRequest, uiModel);
        Jugador jugador = Jugador.findJugador(id);
        if (bindingResult.hasErrors()) {
            jugadorUtils.copyJugadorEntityToJugadorWithFoto(jugador, jugadorFoto);
            populateEditFotoForm(uiModel, jugadorFoto);
            return "jugadores/update";
        }
        jugadorFoto.setMote(jugador.getMote());
        String fotoPath = jugador.getFotoPath();
        if (!"".equals(fotoPath) && fotoPath != null) {
            boolean fileExtensionChanged = !jugador.getFotoPath().equalsIgnoreCase(jugadorUtils.calculateFullFotoPathInDisk(jugadorFoto));
            if (fileExtensionChanged) {
                new File(jugador.getFotoPath()).delete();
                jugador.setFotoPath(jugadorUtils.calculateFullFotoPathInDisk(jugadorFoto));
            }
        } else {
            jugador.setFotoPath(jugadorUtils.calculateFullFotoPathInDisk(jugadorFoto));
        }
        jugadorUtils.copyJugadorEntityToJugadorWithFoto(jugador, jugadorFoto);
        jugadorUtils.resizeFotoAndSaveInDisk(jugadorFoto);
        populateEditFotoForm(uiModel, jugadorFoto);
        jugador.merge();
        return "jugadores/update";
    }

    @Deprecated
    @RequestMapping(value = "/foto/update/{id}", params = "form", produces = "text/html")
    public String updateFotoForm(@PathVariable("id") Integer id, Model uiModel, HttpServletRequest request) {
        uiModel.addAttribute("playerPhotoUri", getPlayerPhotoUri(request, id));
        uiModel.addAttribute("idJugador", id.toString());
        Jugador jugador = Jugador.findJugador(id);
        JugadorFoto jugadorFoto = new JugadorFoto();
        jugadorUtils.copyJugadorEntityToJugadorWithFoto(jugador, jugadorFoto);
        populateEditFotoForm(uiModel, jugadorFoto);
        return "jugadores/updateFoto";
    }

    @RequestMapping(value = "/{id}", params = "form", produces = "text/html")
    public String updateForm(@PathVariable("id") Integer id, Model uiModel, HttpServletRequest request) {
        Jugador jugador = Jugador.findJugador(id);
        JugadorFoto jugadorFoto = new JugadorFoto();
        jugadorUtils.copyJugadorEntityToJugadorWithFoto(jugador, jugadorFoto);
        populateEditFotoForm(uiModel, jugadorFoto);
        uiModel.addAttribute("playerPhotoUri", getPlayerPhotoUri(request, id));
        return "jugadores/update";
    }

    @RequestMapping(method = RequestMethod.PUT, produces = "text/html")
    public String update(@Valid JugadorFoto jugadorFoto, BindingResult bindingResult, Model uiModel, HttpServletRequest httpServletRequest) {
        uiModel.addAttribute("playerPhotoUri", getPlayerPhotoUri(httpServletRequest, jugadorFoto.getId()));
        if (bindingResult.hasErrors()) {
            populateEditFotoForm(uiModel, jugadorFoto);
            return "jugadores/update";
        }
        Jugador jugadorStored = Jugador.findJugador(jugadorFoto.getId());
        boolean moteChanged = false;
        boolean emailChanged = false;
        boolean isNewDelegado = false;
        if (jugadorStored != null) {
            moteChanged = !jugadorStored.getMote().equals(jugadorFoto.getMote());
            emailChanged = !jugadorStored.getEmail().equals(jugadorFoto.getEmail());
            isNewDelegado = !jugadorStored.getDelegado() && jugadorFoto.getDelegado();
            jugadorFoto.setPassword(jugadorStored.getPassword());
            jugadorFotoValidator.validateJugador(jugadorFoto, bindingResult, moteChanged, emailChanged);
            if (bindingResult.hasErrors()) {
                populateEditFotoForm(uiModel, jugadorFoto);
                return "jugadores/update";
            }
        }
        Jugador jugador = Jugador.findJugador(jugadorFoto.getId());
        jugadorFoto.setEquipo(jugador.getEquipo());
        if (!moteChanged) {
            jugadorFoto.setFotoPath(jugador.getFotoPath());
        } else if (moteChanged && jugadorStored.getFotoPath() != null && !"".equals(jugadorStored.getFotoPath())) {
            String oldFotoPath = jugadorStored.getFotoPath();
            jugadorFoto.setFotoPath(oldFotoPath);
            String newFotoPath = jugadorUtils.calculateFullFotoPathInDisk(jugadorFoto);
            new File(oldFotoPath).renameTo(new File(newFotoPath));
            jugadorFoto.setFotoPath(newFotoPath);
        }
        if (isNewDelegado) {
            jugadorUtils.removePreviousDelegado(jugadorFoto);
        }
        if (emailChanged && jugadorFoto.getDelegado()) {
            jugador.getEquipo().setEmail(jugadorFoto.getEmail());
        }
        jugadorUtils.copyJugadorWithFotoToJugadorEntity(jugador, jugadorFoto);
        uiModel.asMap().clear();
        jugador.merge();
        sessionUtils.setJugadorInSession(jugador, httpServletRequest);
        return "redirect:/jugadores/" + encodeUrlPathSegment(jugador.getId().toString(), httpServletRequest);
    }

    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE, produces = "text/html")
    public String delete(@PathVariable("id") Integer id, @RequestParam(value = "page", required = false) Integer page, @RequestParam(value = "size", required = false) Integer size
    		, Model uiModel, HttpServletRequest request) {
    	
        Jugador jugador = Jugador.findJugador(id);
        Equipo equipo = Equipo.findEquipo(jugador.getEquipo().getId());
        jugador.remove();
      
        if (jugador.getFotoPath() != null) {
            File foto = new File(jugador.getFotoPath());
            if (foto.exists()) {
                foto.delete();
            }
        }
        int playersNumber = jugadorUtils.jugadoresLeftInEquipo(equipo);
        boolean jugadoresLeft = playersNumber >= 1;
        if (jugadoresLeft) {
        	if (playersNumber == 1)	{
	            for (Jugador onlyJugadorLeft : equipo.getJugadors()) {
	                if (!onlyJugadorLeft.getDelegado() && onlyJugadorLeft.getId() != id.intValue()) {
	                    onlyJugadorLeft.setDelegado(new Boolean(true));
	                    equipo.setEmail(onlyJugadorLeft.getEmail());
	                    equipoUtils.addPrimerJugador(onlyJugadorLeft, equipo);
	                    break;
	                }
	            }
        	} else	if (jugador.getDelegado())	{
        		//set a new delegate form the team
        		equipo.getJugadors().iterator().next().setDelegado(new Boolean(true));
        	}
            equipo.merge();
        }
        uiModel.asMap().clear();
        uiModel.addAttribute("page", (page == null) ? "1" : page.toString());
        uiModel.addAttribute("size", (size == null) ? "10" : size.toString());
        
        //Redirect to list if not deleting oneself
        Jugador jugadorSession = sessionUtils.getJugadorInSession(request);
        if (jugadorSession != null && jugador.getId().equals(jugadorSession.getId()))	{
        	return "redirect:/logout";
        } else	{
        	return "redirect:/jugadores";
        }
        
    }
    
    
    private String getTeamLogoUri(HttpServletRequest request, int id) {
        return "http://" + request.getServerName() + ":" + request.getServerPort() + request.getContextPath() + "/equipos/logo/" + id;
    }

	@RequestMapping(produces = "text/html")
    public String list(Model uiModel, HttpServletRequest request) {
		
        Equipo equipo = Equipo.findEquipo(((Equipo)sessionUtils.getEquipoInSession(request)).getId());
        if (equipo != null)	{
        	//uiModel.addAttribute("nextGame", Partido.findNextPartidoForEquipo(equipo));
        	//uiModel.addAttribute("attendanceList", equipoUtils.attendanceListForNextPartido(equipo));
        	uiModel.addAttribute("equipo", equipo);
        	uiModel.addAttribute("equipoId", equipo.getId()); //needed for table.tagx
        }
        
        
        return "jugadores/list";
    }
	
	@RequestMapping(value = "/attendance", produces = "text/html")
    public String changeAttendance(HttpServletRequest request) {
		
		Jugador jugador = sessionUtils.getJugadorInSession(request);
		Equipo equipo = jugador.getEquipo();
		//change assistance for next game
		jugador.setAsisto(!jugador.getAsisto());
		jugador.merge();
		
		return "redirect:/equipos/" + encodeUrlPathSegment(equipo.getId().toString(), request);
	}
}
