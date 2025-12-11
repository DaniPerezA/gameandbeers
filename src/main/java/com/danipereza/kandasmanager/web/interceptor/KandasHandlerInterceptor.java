package com.danipereza.kandasmanager.web.interceptor;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import com.danipereza.kandasmanager.domain.Equipo;
import com.danipereza.kandasmanager.domain.utils.Constants;
import com.danipereza.kandasmanager.domain.utils.EquipoUtils;
import com.danipereza.kandasmanager.domain.utils.SessionUtils;
import com.danipereza.kandasmanager.enums.TipoUsuario;

public class KandasHandlerInterceptor implements HandlerInterceptor {
	private static final Logger logger = Logger.getLogger(KandasHandlerInterceptor.class);
	@Autowired
    private SessionUtils sessionUtils;
	@Autowired
    private EquipoUtils equipoUtils;
	
	private final Pattern pattern = Pattern.compile(Constants.EXCLUDED_URL_SESSION_CHECKING_URL_PATTERN);

	private boolean isSessionExpired(HttpServletRequest request)	{
		boolean sessionExpired = false;
		if (request.getSession().getAttribute("usuarioSession") == null 
				&& !request.getHeader("Accept").contains("application/json"))	{
			
			sessionExpired = true;
			String queryURL = request.getRequestURL().toString();
			String queryString = request.getQueryString();
			
			Matcher matcher = pattern.matcher(queryURL);
			
			// Exclude session checking when creating 
			// a simpatizante or equipo from login page
			if (matcher.find())	{
				if (queryString != null && queryString.contains("form")
						&& request.getMethod().equals(HttpMethod.GET.toString()))	{
					sessionExpired = false;
				}
				if (queryString == null	&& request.getMethod().equals(HttpMethod.POST.toString()))	{
					sessionExpired = false;
				}
			}
		}
		if (sessionExpired && logger.isDebugEnabled())	{
			logger.debug("Session has expired!");
		}
		
		return sessionExpired;
	}
	
	@Override
	public boolean preHandle(HttpServletRequest request,
			HttpServletResponse response, Object handler) throws Exception {
		if (isSessionExpired(request))	{
			request.getSession().setAttribute("timeout", true);
			response.sendRedirect(request.getContextPath() + "/");
			return false;
		} else	{
			request.getSession().removeAttribute("timeout");
			return true;
		}
	}

	@Override
	public void postHandle(HttpServletRequest request,
			HttpServletResponse response, Object handler,
			ModelAndView modelAndView) throws Exception {
		//TODO: Prevent URL hacking. Check team in session with requested?.
		
	}

	@Override
	public void afterCompletion(HttpServletRequest request,
			HttpServletResponse response, Object handler, Exception ex)
			throws Exception {
		// TODO Auto-generated method stub

	}

}
