package com.danipereza.kandasmanager.web;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.mail.internet.MimeMessage;
import javax.servlet.http.HttpServletRequest;

import org.apache.velocity.app.VelocityEngine;
import org.joda.time.format.DateTimeFormat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.roo.addon.web.mvc.controller.json.RooWebJson;
import org.springframework.roo.addon.web.mvc.controller.scaffold.RooWebScaffold;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.velocity.VelocityEngineUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.danipereza.kandasmanager.domain.Deporte;
import com.danipereza.kandasmanager.domain.Equipo;
import com.danipereza.kandasmanager.domain.Reto;
import com.danipereza.kandasmanager.domain.utils.Constants;
import com.danipereza.kandasmanager.domain.utils.RetoUtils;
import com.danipereza.kandasmanager.domain.utils.SessionUtils;
import com.danipereza.kandasmanager.enums.Sexo;
import com.danipereza.kandasmanager.enums.TipoUsuario;

@RequestMapping("/retos")
@Controller
@RooWebScaffold(path = "retos", formBackingObject = Reto.class)
@RooWebJson(jsonObject = Equipo.class)
public class RetoController {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private VelocityEngine velocityEngine;

    @Autowired
    private SessionUtils sessionUtils;

    @Autowired
    private RetoUtils retoUtils;
    
    @Value("${reto.email.from}")
    private String EMAIL_RETO_FROM;

    @RequestMapping(value = "/email/{id}", produces = "text/html")
    public String proposeReto(@PathVariable("id") Integer id, Model uiModel, HttpServletRequest request) {
        final Equipo retador = sessionUtils.getEquipoInSession(request);
        final Equipo retado = Equipo.findEquipo(id);
        final String emailRetador = retador.getEmail();
        final String emailRetado = retado.getEmail();
        MimeMessagePreparator preparator = new MimeMessagePreparator() {

            public void prepare(MimeMessage mimeMessage) throws Exception {
                MimeMessageHelper message = new MimeMessageHelper(mimeMessage);
                message.setFrom(EMAIL_RETO_FROM);
                message.setTo(emailRetado);
                message.setReplyTo(emailRetador);
                message.setSubject(retado.getNombre() + " " + Constants.RETO_EMAIL_SUBJECT_SUBSTR + " " + retador.getNombre());
                Map<String, Object> model = retoUtils.fillRetoEmailModel(retador, retado);
                String text = VelocityEngineUtils.mergeTemplateIntoString(velocityEngine, "/velocity/reto.vm", model);
                message.setText(text, true);
            }
        };
        this.mailSender.send(preparator);
        Reto reto = new Reto();
        reto.setFecha(new Date());
        reto.setRetador(retador);
        reto.setRetado(retado);
        reto.persist();
        return "redirect:/retos?page=1&size=10";
    }

    @RequestMapping(produces = "text/html")
    public String list(@RequestParam(value = "page", required = false) Integer page, @RequestParam(value = "size", required = false) Integer size, Model uiModel, HttpServletRequest request) {
        Equipo equipo = sessionUtils.getEquipoInSession(request);
        TipoUsuario tipoUsuario = sessionUtils.getTipoUsuarioInSession(request);
        if (page != null || size != null) {
            int sizeNo = size == null ? 10 : size.intValue();
            final int firstResult = page == null ? 0 : (page.intValue() - 1) * sizeNo;
            switch(tipoUsuario) {
                case ADMINISTRADOR:
                    uiModel.addAttribute("retos", Reto.findRetoEntries(firstResult, sizeNo));
                    break;
                default:
                    uiModel.addAttribute("retos", Reto.findRetoEntriesByEquipo(firstResult, sizeNo, equipo));
            }
            float nrOfPages = (float) Reto.countRetos() / sizeNo;
            uiModel.addAttribute("maxPages", (int) ((nrOfPages > (int) nrOfPages || nrOfPages == 0.0) ? nrOfPages + 1 : nrOfPages));
        } else {
            switch(tipoUsuario) {
                case ADMINISTRADOR:
                    uiModel.addAttribute("retos", Reto.findAllRetos());
                    break;
                default:
                    uiModel.addAttribute("retos", Reto.findRetosByEquipo(equipo));
            }
        }
        if (!tipoUsuario.equals(TipoUsuario.ADMINISTRADOR)) {
            uiModel.addAttribute("retosCount", Reto.findRetosByEquipo(equipo).size());
        }
        addDateTimeFormatPatterns(uiModel);
        return "retos/list";
    }

    @RequestMapping(params = "form", produces = "text/html")
    public String createForm(Model uiModel, HttpServletRequest request) {
        Equipo equipo = sessionUtils.getEquipoInSession(request);
        List<Equipo> equiposList = Equipo.findEquiposByDeporte(equipo.getDeporte()).getResultList();
        equiposList.remove(Equipo.findEquipo(equipo.getId()));
        uiModel.addAttribute("resultsCount", equiposList.size());
        float nrOfPages = (float) equiposList.size() / 5;
        int maxPages = (int) ((nrOfPages > (int) nrOfPages || nrOfPages == 0.0) ? nrOfPages + 1 : nrOfPages);
        uiModel.addAttribute("maxPages", maxPages);
        uiModel.addAttribute("page", 1);
        //Show the first five results (following searches will be attended by listJson() )
        int endIndex = equiposList.size() < 5 ? equiposList.size() : 5;
        uiModel.addAttribute("equipos", equiposList.subList(0, endIndex));
        uiModel.addAttribute("equipo", equipo);
        uiModel.addAttribute("sexoes", Arrays.asList(Sexo.values()));
        
        //Dummy code
        TipoUsuario tipoUsuario = sessionUtils.getTipoUsuarioInSession(request);
        if (!tipoUsuario.equals(TipoUsuario.ADMINISTRADOR)) {
        }
        
        return "retos/create";
    }

	@RequestMapping(headers = "Accept=application/json")
    @ResponseBody
    public ResponseEntity<String> listJson(@RequestParam(value="nombre", required=false) String nombre,
    		@RequestParam(value="localidad", required=false) String localidad, @RequestParam(value="equipoId", required=true) Integer id,
    		@RequestParam(value="sexo", required=true) String sexoStr, @RequestParam(value = "page", required = false) Integer page, 
    		@RequestParam(value = "size", required = false) Integer size, Model uiModel) {
        
		HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json; charset=utf-8");
        
        //construct search criteria
        Equipo equipo = new Equipo();
        equipo.setId(id);
        equipo.setNombre(nombre);
        Deporte deporte = Equipo.findEquipo(id).getDeporte();
        equipo.setDeporte(deporte);
        equipo.setLocalidad(localidad);
        Sexo sexo = null;
        if (!"".equals(sexoStr))	{
        	sexo = Sexo.valueOf(sexoStr);
        }
        equipo.setSexo(sexo);
        
        //Pagination
        List<Equipo> result = new ArrayList<Equipo>();
        if (page != null || size != null) {
        	int sizeNo = size == null ? 5 : size.intValue();
            final int firstResult = page == null ? 0 : (page.intValue() - 1) * sizeNo;
            result = Equipo.findEquipoEntriesBySearchParams(firstResult, sizeNo, equipo);
        } else	{
        	result = Equipo.findEquiposBySearchParams(equipo);
        }
        //get max pages
        int totalSize = Equipo.findEquiposBySearchParams(equipo).size();
        int sizeNo = size == null ? 5 : size.intValue();
        float nrOfPages = (float) totalSize / sizeNo;
        int maxPages = (int) ((nrOfPages > (int) nrOfPages || nrOfPages == 0.0) ? nrOfPages + 1 : nrOfPages);
        
        //create json data
        StringBuffer jsonData = new StringBuffer("{\"equipos\":" + Equipo.toJsonArray(result));
        jsonData.append(",\"totalPages\":"+maxPages+"}");
        
        return new ResponseEntity<String>(jsonData.toString(), headers, HttpStatus.OK);
    }
	
		
	void addDateTimeFormatPatterns(Model uiModel) {
        uiModel.addAttribute("reto_fecha_date_format", DateTimeFormat.patternForStyle("M-", LocaleContextHolder.getLocale()));
    }
	
    
    void populateEditForm(Model uiModel, Reto reto) {
        uiModel.addAttribute("reto", reto);
        addDateTimeFormatPatterns(uiModel);
        uiModel.addAttribute("equipos", Equipo.findAllEquipos());
    }
}
