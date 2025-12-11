package com.danipereza.kandasmanager.domain.utils;

import java.util.Date;

import org.apache.log4j.Logger;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.authentication.encoding.MessageDigestPasswordEncoder;
import org.springframework.web.multipart.commons.CommonsMultipartFile;

public class GenericUtils {
	
	@Autowired 
	protected MessageDigestPasswordEncoder passwordEncoder;
	
	@Autowired
    public transient MailSender mailTemplate;
	
	private static final Logger logger = Logger.getLogger(GenericUtils.class);
			
	public String encodePassword(String password)	{
		//TODO: set random salt and save it in DB for each entity
		return passwordEncoder.encodePassword(password, null);
	}

	public boolean hasPasswordChanged(String password, String newPassword, String newPasswordRepeat) {
		boolean hasChanged = false;
		boolean passwordEmptyOrNull = password == null || "".equals(password);
		boolean newPasswordEmptyOrNull = newPassword == null || "".equals(newPassword);
		boolean newPasswordRepeatEmptyOrNull = newPasswordRepeat == null || "".equals(newPasswordRepeat);
		
		// Only consider change attempt when ANY of the 3 fields are non-blank values
		if (!passwordEmptyOrNull || !newPasswordEmptyOrNull || !newPasswordRepeatEmptyOrNull)	{
			hasChanged = true;
		} else {
			hasChanged = false;
		}
		
		return hasChanged;
	}
	
	
	
	public String getImageExtension(CommonsMultipartFile file)	{
		String[] strAr = file.getOriginalFilename().split("\\.");
		String extension = "";
		if (strAr.length > 1)	{
			extension = strAr[strAr.length - 1];
		}
		return extension;
	}
	
	public String formatDate(Date date, String style)	{
		DateTime dt = new DateTime(date);
        DateTimeFormatter fmt = DateTimeFormat.forStyle(style); //Styled used for dates all across the program
        return fmt.print(dt);
	}
	
	
	public void sendMessage(SimpleMailMessage circular, String mailFrom, String mailTo, String[] mailCc) {
        circular.setFrom(mailFrom);
        circular.setTo(mailTo);
        if (mailCc != null)	{
        	circular.setCc(mailCc);
        }
        mailTemplate.send(circular);
    }
		
}