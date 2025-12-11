package com.danipereza.kandasmanager.services;

import java.util.HashMap;
import java.util.Map;

import javax.mail.internet.MimeMessage;

import org.apache.log4j.Logger;
import org.apache.velocity.app.VelocityEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.ui.velocity.VelocityEngineUtils;

import com.danipereza.kandasmanager.domain.Jugador;
import com.danipereza.kandasmanager.domain.Partido;
import com.danipereza.kandasmanager.domain.utils.Constants;
import com.danipereza.kandasmanager.domain.utils.GenericUtils;

public class MailSenderService {
	
	@Autowired
    private JavaMailSender mailSender;

    @Autowired
    private VelocityEngine velocityEngine;
    
    @Autowired
    private GenericUtils utils;
    
    @Value("${nextgame.email.from}")
    private String EMAIL_NEXTGAME_FROM;
	
	protected static Logger logger = Logger.getLogger(SchedulerService.class);
	
	public void sendGameReminderMail(final Jugador jugador, final Partido partido)	{
		MimeMessagePreparator preparator = new MimeMessagePreparator() {

            public void prepare(MimeMessage mimeMessage) throws Exception {
                MimeMessageHelper message = new MimeMessageHelper(mimeMessage);
                message.setFrom(EMAIL_NEXTGAME_FROM);
                message.setTo(jugador.getEmail());
                final String fechaPartido = utils.formatDate(partido.getFecha(), Constants.STYLE_DATE_ONLY_MEDIUM);
                message.setSubject(Constants.REMINDER_EMAIL_SUBJECT_SUBSTR + " " + fechaPartido);
                Map<String, Object> model = getReminderModel(jugador, partido);
                String text = VelocityEngineUtils.mergeTemplateIntoString(velocityEngine, "/velocity/nextGameReminder.vm", model);
                message.setText(text, true);
            }
        };
        this.mailSender.send(preparator);
	}
	
	private Map<String, Object> getReminderModel(Jugador jugador, Partido partido)	{
		Map<String, Object> model = new HashMap<String, Object>();
		
		String user = jugador.getMote();
		Boolean enCasa = partido.isEnCasa();
		String nombreEquipo = partido.getEquipo().getNombre();
		String nombreRival = partido.getRival();
		String fecha = utils.formatDate(partido.getFecha(), Constants.STYLE_DATE_ONLY_MEDIUM);
		String hora = utils.formatDate(partido.getHora(), Constants.STYLE_TIME_ONLY_SHORT);
		String lugar = partido.getLugar();
		Boolean lesionado = jugador.getLesionado();
		String torneo = partido.getTorneo().getNombre();
		
		
		model.put("user", user);
		model.put("enCasa", enCasa);
		model.put("nombreEquipo", nombreEquipo);
		model.put("nombreRival", nombreRival);
		model.put("fecha", fecha);
		model.put("hora", hora);
		model.put("lugar", lugar);
		model.put("lesionado", lesionado);
		model.put("torneo", torneo);
		
		return model;
	}

	@SuppressWarnings("unused")
	private void setVelocityEngine(VelocityEngine velocityEngine) {
		this.velocityEngine = velocityEngine;
	}
	
	
}
