package com.danipereza.kandasmanager.domain.validators;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.fileupload.FileUploadBase;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Errors;
import org.springframework.web.multipart.commons.CommonsMultipartFile;

import com.danipereza.kandasmanager.domain.utils.Constants;
import com.danipereza.kandasmanager.domain.utils.GenericUtils;

public abstract class KandasEntityValidator implements KandasManagerValidator {
	
	private static final Logger logger = Logger.getLogger(KandasEntityValidator.class);
	
	@Autowired private GenericUtils utils;
	
	protected void checkFileSizeLimit(BindingResult bindingResult, HttpServletRequest httpServletRequest, String field)	{
		Object exception = httpServletRequest.getAttribute(Constants.MAX_FILE_SIZE_EXCEEDED_KEY);
	    if (exception != null && FileUploadBase.SizeLimitExceededException.class.equals(exception.getClass())) {
	    	bindingResult.rejectValue(field, "error_sizelimitexceededexception_description");
	        if (logger.isDebugEnabled())	{
	    	    logger.debug(exception);
	        }
	    }
	    
	}
	
	protected void checkEmptyUploadedFile(BindingResult bindingResult, HttpServletRequest httpServletRequest, 
			String field, CommonsMultipartFile file)	{
		//file is null if uploaded file is bigger than max (thus is not binded)
		if (file != null)	{
		    if (file.isEmpty())	{
		    	bindingResult.rejectValue(field, "error_emptyuploadedfile_description");
		    	if (logger.isDebugEnabled())	{
		    	    logger.debug("Attempted to upload an empty file.");
		        }
		    }
		}
	}
	
	public void checkFileNameWithoutExtension(BindingResult bindingResult,
			CommonsMultipartFile file, String field) {
		
		String extension = utils.getImageExtension(file);
		if (extension == null || "".equals(extension))	{
			bindingResult.rejectValue(field, "error_file_noextension_description", "File has no extension.");
		}
		
	}
	
	
	/*
	 * ABSTRACT METHODS
	 */
	@Override
	public abstract boolean supports(Class<?> clazz);

	@Override
	public abstract void validate(Object target, Errors errors);

	@Override
	public abstract void validateOnCreation(Object entity, BindingResult bindingResult,
			HttpServletRequest httpServletRequest, Model uiModel);

	@Override
	public abstract void validateOnUpdate(Object entity, BindingResult bindingResult,
			HttpServletRequest httpServletRequest, Model uiModel);
	
	@Override
	public abstract void validateOnFileUpdate(Object entity,
			BindingResult bindingResult, HttpServletRequest httpServletRequest,
			Model uiModel);

}
