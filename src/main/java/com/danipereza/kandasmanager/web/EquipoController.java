package com.danipereza.kandasmanager.web;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.roo.addon.web.mvc.controller.scaffold.RooWebScaffold;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.danipereza.kandasmanager.domain.Categoria;
import com.danipereza.kandasmanager.domain.Color;
import com.danipereza.kandasmanager.domain.Deporte;
import com.danipereza.kandasmanager.domain.Equipo;
import com.danipereza.kandasmanager.domain.EquipoLogo;
import com.danipereza.kandasmanager.domain.Jugador;
import com.danipereza.kandasmanager.domain.Pais;
import com.danipereza.kandasmanager.domain.Partido;
import com.danipereza.kandasmanager.domain.Usuario;
import com.danipereza.kandasmanager.domain.utils.Constants;
import com.danipereza.kandasmanager.domain.utils.EquipoUtils;
import com.danipereza.kandasmanager.domain.utils.FileUtils;
import com.danipereza.kandasmanager.domain.utils.SessionUtils;
import com.danipereza.kandasmanager.domain.validators.EquipoLogoValidator;
import com.danipereza.kandasmanager.enums.Sexo;
import com.danipereza.kandasmanager.enums.TipoUsuario;

@RequestMapping("/equipos")
@Controller
@RooWebScaffold(path = "equipos", formBackingObject = Equipo.class)
public class EquipoController {

    @Autowired
    private EquipoUtils equipoUtils;

    @Autowired
    private FileUtils fileUtils;

    @Autowired
    private SessionUtils sessionUtils;

    @Autowired
    private EquipoLogoValidator equipoLogoValidator;

    private static final Logger logger = Logger.getLogger(EquipoController.class);

    @Value("${passwordChange.email.from}")
    private String EMAIL_PASSWORDCHANGE_FROM;

    private String getTeamLogoUri(HttpServletRequest request, int id) {
        return "http://" + request.getServerName() + ":" + request.getServerPort() + request.getContextPath() + "/equipos/logo/" + id;
    }

    @RequestMapping(value = "/logo/{id}", produces = "image/jpg")
    public void getLogo(@PathVariable("id") Integer id, Model uiModel, HttpServletResponse response) {
        Equipo equipo = Equipo.findEquipo(id);
        String logoPath = equipo.getLogoPath();
        if (logger.isDebugEnabled()) {
            logger.debug("Retrieving logo for team " + equipo.getNombre() + ": " + logoPath);
        }
        response.setContentType("image/jpg");
        try {
            if (!"".equals(logoPath) && logoPath != null) {
                response.getOutputStream().write(fileUtils.convertFileToByteArray(logoPath));
            } else {
                response.getOutputStream().write(fileUtils.convertFileToByteArray(fileUtils.getDefaultEquipoLogoPath()));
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

    @RequestMapping(value = "/{id}", produces = "text/html")
    public String show(@PathVariable("id") Integer id, Model uiModel, HttpServletRequest request) {
        Equipo equipo = Equipo.findEquipo(id);
        if (equipo == null)	{
        	return "redirect:/resourceNotFound";
        }
        populateEditLogoForm(uiModel, equipo);
        uiModel.addAttribute("itemId", id);
        uiModel.addAttribute("teamLogoUri", getTeamLogoUri(request, id));
        uiModel.addAttribute("equipoId", id); //needed for table.tagx
        
        if (sessionUtils.getTipoUsuarioInSession(request).equals(TipoUsuario.ADMINISTRADOR) || sessionUtils.getEquipoInSession(request).getId() == id.intValue()) {
            sessionUtils.setEquipoInSession(equipo, request);
        }
        if (equipo != null)	{
        	uiModel.addAttribute("nextGame", Partido.findNextPartidoForEquipo(equipo));
        	uiModel.addAttribute("attendanceList", equipoUtils.attendanceListForNextPartido(equipo));
        }
        
        return "equipos/show";
    }

    @RequestMapping(value = "/{id}", params = "form", produces = "text/html")
    public String updateForm(@PathVariable("id") Integer id, Model uiModel, HttpServletRequest request) {
        Equipo equipo = Equipo.findEquipo(id);
        EquipoLogo equipoLogo = new EquipoLogo();
        equipoUtils.copyEquipoEntityToEquipoWithLogo(equipo, equipoLogo);
        populateEditLogoForm(uiModel, equipoLogo);
        uiModel.addAttribute("teamLogoUri", getTeamLogoUri(request, id));
        return "equipos/update";
    }

    @RequestMapping(method = RequestMethod.POST, produces = "text/html")
    public String create(EquipoLogo equipoLogo, BindingResult bindingResult, Model uiModel, @RequestParam(value = "moteDelegado", required = false) String mote, @RequestParam(value = "passwordRepeat", required = false) String passwordRepeat, HttpServletRequest httpServletRequest) {
        equipoLogoValidator.validateOnCreation(equipoLogo, bindingResult, httpServletRequest, uiModel);
        if (bindingResult.hasErrors()) {
            populateEditLogoForm(uiModel, equipoLogo);
            return "equipos/create";
        }
        uiModel.asMap().clear();
        if (!equipoLogo.getLogo().isEmpty()) {
            equipoLogo.setLogoPath(equipoUtils.calculateFullLogoPathInDisk(equipoLogo));
            equipoUtils.resizeLogoAndSaveInDisk(equipoLogo);
        }
        Equipo equipo = new Equipo();
        equipoUtils.copyEquipoWithLogoToEquipoEntity(equipo, equipoLogo);
        Jugador jugador = new Jugador();
        jugador.setMote(mote);
        equipo.setPassword(equipoUtils.encodePassword(equipo.getPassword()));
        equipoUtils.addPrimerJugador(jugador, equipo);
        equipo.persist();
        if (logger.isDebugEnabled()) {
            logger.debug("Saved EQUIPO " + equipo.getNombre() + "(ID=" + equipo.getId() + "), with " + mote + " as first JUGADOR");
        }
        if (sessionUtils.getUsuarioInSession(httpServletRequest) == null) {
            Usuario usuario = new Usuario(equipoLogo.getEmail(), equipoLogo.getPassword(), TipoUsuario.JUGADOR);
            sessionUtils.setUsuarioInSession(usuario, httpServletRequest);
        }
        if (!sessionUtils.getTipoUsuarioInSession(httpServletRequest).equals(TipoUsuario.ADMINISTRADOR)) {
            sessionUtils.setJugadorInSession(jugador, httpServletRequest);
            sessionUtils.setEquipoInSession(equipo, httpServletRequest);
        }
        return "redirect:/equipos/" + encodeUrlPathSegment(equipo.getId().toString(), httpServletRequest);
    }

    @RequestMapping(method = RequestMethod.PUT, produces = "text/html")
    public String update(@Valid EquipoLogo equipoLogo, BindingResult bindingResult, Model uiModel, @RequestParam(value = "newPassword", required = false) String newPassword, @RequestParam(value = "newPassword_repeat", required = false) String newPasswordRepeat, HttpServletRequest httpServletRequest) {
        uiModel.addAttribute("teamLogoUri", getTeamLogoUri(httpServletRequest, equipoLogo.getId()));
        if (bindingResult.hasErrors()) {
            populateEditLogoForm(uiModel, equipoLogo);
            return "equipos/update";
        }
        Equipo equipoInSession = null;
        if (sessionUtils.getTipoUsuarioInSession(httpServletRequest).equals(TipoUsuario.ADMINISTRADOR)) {
            equipoInSession = Equipo.findEquipo(equipoLogo.getId());
        } else {
            equipoInSession = sessionUtils.getEquipoInSession(httpServletRequest);
        }
        boolean nameChanged = false;
        boolean passwordChanged = false;
        if (equipoInSession != null) {
            nameChanged = !equipoInSession.getNombre().equalsIgnoreCase(equipoLogo.getNombre());
            passwordChanged = equipoUtils.hasPasswordChanged(equipoLogo.getPassword(), newPassword, newPasswordRepeat);
        }
        if (passwordChanged) {
            equipoLogoValidator.validatePasswordChange(equipoLogo, newPassword, newPasswordRepeat, bindingResult);
        } else {
            if (sessionUtils.getTipoUsuarioInSession(httpServletRequest).equals(TipoUsuario.ADMINISTRADOR)) {
                equipoLogo.setPassword(Equipo.findEquipo(equipoLogo.getId()).getPassword());
            } else {
                equipoLogo.setPassword(equipoInSession.getPassword());
            }
        }
        if (nameChanged) {
            equipoLogoValidator.validateNameChange(equipoLogo, bindingResult);
            if (!bindingResult.hasErrors() && equipoInSession.getLogoPath() != null && !"".equals(equipoInSession.getLogoPath())) {
                String oldLogoPath = equipoInSession.getLogoPath();
                equipoLogo.setLogoPath(oldLogoPath);
                String newLogoPath = equipoUtils.calculateFullLogoPathInDisk(equipoLogo);
                new File(oldLogoPath).renameTo(new File(newLogoPath));
                equipoLogo.setLogoPath(newLogoPath);
            }
        }
        if (bindingResult.hasErrors()) {
            populateEditLogoForm(uiModel, equipoLogo);
            return "equipos/update";
        }
        Equipo equipo = Equipo.findEquipo(equipoLogo.getId());
        if (!nameChanged) {
            equipoLogo.setLogoPath(equipo.getLogoPath());
        }
        if (passwordChanged) {
        	//using equipo for lazy loading players
        	equipo.setPassword(newPassword);
        	equipoUtils.updatePlayersPassword(equipo);
            equipoLogo.setPassword(equipoUtils.encodePassword(equipoLogo.getPassword()));
            //TODO: alert players!!
            passwordChangeNotification(equipo, newPassword, sessionUtils.getJugadorInSession(httpServletRequest));
        }
        uiModel.asMap().clear();
        equipoUtils.copyEquipoWithLogoToEquipoEntity(equipo, equipoLogo);
        equipo.merge();
        return "redirect:/equipos/" + encodeUrlPathSegment(equipoLogo.getId().toString(), httpServletRequest);
    }


	@RequestMapping(value = "/logoUpdate/{id}", method = RequestMethod.POST, produces = "text/html")
    public String updateLogo(@PathVariable("id") Integer id, EquipoLogo equipoLogo, BindingResult bindingResult, Model uiModel, HttpServletRequest httpServletRequest) {
        uiModel.addAttribute("teamLogoUri", getTeamLogoUri(httpServletRequest, id));
        equipoLogoValidator.validateOnFileUpdate(equipoLogo, bindingResult, httpServletRequest, uiModel);
        Equipo equipo = Equipo.findEquipo(id);
        if (bindingResult.hasErrors()) {
            equipoUtils.copyEquipoEntityToEquipoWithLogo(equipo, equipoLogo);
            populateEditLogoForm(uiModel, equipoLogo);
            return "equipos/update";
        }
        equipoLogo.setNombre(equipo.getNombre());
        String logoPath = equipo.getLogoPath();
        if (!"".equals(logoPath) && logoPath != null) {
            boolean fileExtensionChanged = !equipo.getLogoPath().equalsIgnoreCase(equipoUtils.calculateFullLogoPathInDisk(equipoLogo));
            if (fileExtensionChanged) {
                new File(equipo.getLogoPath()).delete();
                equipo.setLogoPath(equipoUtils.calculateFullLogoPathInDisk(equipoLogo));
            }
        } else {
            equipo.setLogoPath(equipoUtils.calculateFullLogoPathInDisk(equipoLogo));
        }
        equipoUtils.copyEquipoEntityToEquipoWithLogo(equipo, equipoLogo);
        equipoUtils.resizeLogoAndSaveInDisk(equipoLogo);
        populateEditLogoForm(uiModel, equipoLogo);
        equipo.merge();
        return "equipos/update";
    }

    @RequestMapping(params = "form", produces = "text/html")
    public String createForm(Model uiModel, HttpServletRequest httpServletRequest) {
        sessionUtils.deleteEquipoInSession(httpServletRequest);
        populateEditLogoForm(uiModel, new EquipoLogo());
        return "equipos/create";
    }

    @Deprecated
    @RequestMapping(value = "/logo/update/{id}", params = "form", produces = "text/html")
    public String updateLogoForm(@PathVariable("id") Integer id, Model uiModel, HttpServletRequest request) {
        uiModel.addAttribute("teamLogoUri", getTeamLogoUri(request, id));
        uiModel.addAttribute("idEquipo", id.toString());
        Equipo equipo = Equipo.findEquipo(id);
        EquipoLogo equipoLogo = new EquipoLogo();
        equipoUtils.copyEquipoEntityToEquipoWithLogo(equipo, equipoLogo);
        populateEditLogoForm(uiModel, equipoLogo);
        return "equipos/updateLogo";
    }

    void populateEditLogoForm(Model uiModel, Equipo equipo) {
        uiModel.addAttribute("equipoLogo", equipo);
        uiModel.addAttribute("categorias", Categoria.findAllCategorias());
        uiModel.addAttribute("colores", Color.findAllColores());
        uiModel.addAttribute("deportes", Deporte.findAllDeportes());
        uiModel.addAttribute("paises", Pais.findAllPaises());
        uiModel.addAttribute("sexoes", Arrays.asList(Sexo.values()));
    }

    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE, produces = "text/html")
    public String delete(@PathVariable("id") Integer id, @RequestParam(value = "page", required = false) Integer page, @RequestParam(value = "size", required = false) Integer size, Model uiModel) {
        Equipo equipo = Equipo.findEquipo(id);
        equipo.remove();
        if (equipo.getLogoPath() != null) {
            File logo = new File(equipo.getLogoPath());
            if (logo.exists()) {
                logo.delete();
            }
        }
        uiModel.asMap().clear();
        uiModel.addAttribute("page", (page == null) ? "1" : page.toString());
        uiModel.addAttribute("size", (size == null) ? "10" : size.toString());
        return "redirect:/logout";
    }
    
    @RequestMapping(value = "/{id}/circular", params = "form", produces = "text/html")
    public String sendCircularForm(@PathVariable("id") Integer id, Model uiModel, HttpServletRequest httpServletRequest) {
        uiModel.addAttribute("circular", new SimpleMailMessage());
        return "equipos/circular";
    }

    @RequestMapping(value = "/{id}/circular", method = RequestMethod.POST, produces = "text/html")
    public String sendCircular(@ModelAttribute("circular") SimpleMailMessage circular, BindingResult bindingResult, 
    		Model uiModel, HttpServletRequest httpServletRequest, @PathVariable("id") Integer id, 
    		@RequestParam(value = "tipoCircular", required = true) String tipoCircular) {
    	
        equipoLogoValidator.validateCircular(circular, bindingResult);
        if (bindingResult.hasErrors()) {
            uiModel.addAttribute("circular", circular);
            uiModel.addAttribute("teamLogoUri", getTeamLogoUri(httpServletRequest, id));
            return "equipos/circular";
        }
        Equipo equipo = Equipo.findEquipo(id);
        Jugador jugadorSession = sessionUtils.getJugadorInSession(httpServletRequest);
        String mailFrom = jugadorSession != null ? jugadorSession.getEmail() : equipo.getEmail();
        String mailTo = equipo.getEmail();
        String[] mailCc = null;
        StringBuffer sb = new StringBuffer("");
        if (tipoCircular.equals("interna"))	{
        	mailCc = equipoUtils.getEquipoEmailCc(equipo);
        	//Add first line
            sb.append(Constants.CIRCULAR_FIRSTLINE_TEAM + " " + equipo.getNombre() + "\n\n");
        } else	{
        	mailCc = equipoUtils.getEquipoAndFansEmailCc(equipo);
        	//Add first line
        	sb.append(Constants.CIRCULAR_FIRSTLINE_ALL + " " + equipo.getNombre() + "\n\n");
        }
        sb.append(circular.getText());
        circular.setText(sb.toString());
        
        equipoUtils.sendMessage(circular, mailFrom, mailTo, mailCc);
        return "redirect:/equipos/" + encodeUrlPathSegment(id.toString(), httpServletRequest);
    }
    
    private void passwordChangeNotification(Equipo equipoLogo, String newPassword, Jugador jugador) {
		SimpleMailMessage message = new SimpleMailMessage();
		String text = Constants.PASSWORD_CHANGE_ALERT_FIRSTLINE + "\n\n" +
				jugador.getMote() + " ha cambiado la contraseña.\n\n" +
				"Vuestra nueva contraseña es " + newPassword + ". Un saludo.\n\n\n\n" +
				"gameandbeers.com";
		message.setText(text);
		String subject = Constants.PASSWORD_CHANGE_ALERT_SUBJECT_TEAM + " " + equipoLogo.getNombre();
		message.setSubject(subject);
		String[] mailCc = equipoUtils.getEquipoEmailCc(equipoLogo);
		equipoUtils.sendMessage(message, EMAIL_PASSWORDCHANGE_FROM, equipoLogo.getEmail(), mailCc);
		if (logger.isDebugEnabled()){
			logger.debug("Password change email sent to team " + equipoLogo.getNombre());
		}
	}
    
}
