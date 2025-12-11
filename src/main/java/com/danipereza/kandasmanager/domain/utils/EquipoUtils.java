package com.danipereza.kandasmanager.domain.utils;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.multipart.commons.CommonsMultipartFile;
import org.springframework.web.servlet.ModelAndView;

import com.danipereza.kandasmanager.domain.Equipo;
import com.danipereza.kandasmanager.domain.EquipoLogo;
import com.danipereza.kandasmanager.domain.Jugador;
import com.danipereza.kandasmanager.domain.Noticia;
import com.danipereza.kandasmanager.domain.Partido;
import com.danipereza.kandasmanager.domain.Simpatizante;
import com.danipereza.kandasmanager.domain.Torneo;

public class EquipoUtils extends GenericUtils	{
	
	@Autowired
    private FileUtils fileUtils;

	private static final Logger logger = Logger.getLogger(EquipoUtils.class);
	
	
	/**
	 * Copies the field values from an EquipoLogo instance to an Equipo one
	 * (obviously, only inherited fields from parent class).
	 * 
	 * @param equipo
	 *            the target Equipo object
	 * @param equipoLogo
	 *            the source EquipoLogo object
	 * @return the resulting equipo
	 */
	public void copyEquipoWithLogoToEquipoEntity(Equipo equipo,
			EquipoLogo equipoLogo) {
		equipo.setId(equipoLogo.getId());
		equipo.setEmail(equipoLogo.getEmail());
		equipo.setNombre(equipoLogo.getNombre());
		equipo.setPassword(equipoLogo.getPassword());
		equipo.setDeporte(equipoLogo.getDeporte());
		equipo.setSexo(equipoLogo.getSexo());
		equipo.setPais(equipoLogo.getPais());
		equipo.setLocalidad(equipoLogo.getLocalidad());
		equipo.setCategoria(equipoLogo.getCategoria());
		equipo.setSede(equipoLogo.getSede());
		equipo.setColor1(equipoLogo.getColor1());
		equipo.setColor2(equipoLogo.getColor2());
		equipo.setLogoPath(equipoLogo.getLogoPath());
		equipo.setLema(equipoLogo.getLema());
		equipo.setTwitter(equipoLogo.getTwitter());
		equipo.setFb(equipoLogo.getFb());
	}

	/**
	 * Copies the field values from an Equipo instance to an EquipoLogo one
	 * (obviously, only inherited fields from parent class).
	 * 
	 * @param equipo
	 *            the source Equipo object
	 * @param equipoLogo
	 *            the target EquipoLogo object
	 * @return the resulting equipoLogo
	 */
	public void copyEquipoEntityToEquipoWithLogo(Equipo equipo,
			EquipoLogo equipoLogo) {
		equipoLogo.setId(equipo.getId());
		equipoLogo.setEmail(equipo.getEmail());
		equipoLogo.setNombre(equipo.getNombre());
		equipoLogo.setPassword(equipo.getPassword());
		equipoLogo.setDeporte(equipo.getDeporte());
		equipoLogo.setSexo(equipo.getSexo());
		equipoLogo.setPais(equipo.getPais());
		equipoLogo.setLocalidad(equipo.getLocalidad());
		equipoLogo.setCategoria(equipo.getCategoria());
		equipoLogo.setSede(equipo.getSede());
		equipoLogo.setColor1(equipo.getColor1());
		equipoLogo.setColor2(equipo.getColor2());
		equipoLogo.setLogoPath(equipo.getLogoPath());
		equipoLogo.setLema(equipo.getLema());
		equipoLogo.setTwitter(equipo.getTwitter());
		equipoLogo.setFb(equipo.getFb());
	}

	/**
	 * Copies the field values from an Equipo instance to an EquipoLogo one
	 * (obviously, only inherited fields from parent class) AND sets the logo
	 * field with the provided file.
	 * 
	 * @param equipo
	 *            the source Equipo object
	 * @param equipoLogo
	 *            the target EquipoLogo object
	 * @param logo
	 *            the file to set in EquipoLogo
	 * @return the resulting equipoLogo
	 */
	public void copyEquipoEntityToEquipoWithLogo(Equipo equipo,
			EquipoLogo equipoLogo, CommonsMultipartFile logo) {
		equipoLogo.setId(equipo.getId());
		equipoLogo.setEmail(equipo.getEmail());
		equipoLogo.setNombre(equipo.getNombre());
		equipoLogo.setPassword(equipo.getPassword());
		equipoLogo.setDeporte(equipo.getDeporte());
		equipoLogo.setSexo(equipo.getSexo());
		equipoLogo.setPais(equipo.getPais());
		equipoLogo.setLocalidad(equipo.getLocalidad());
		equipoLogo.setCategoria(equipo.getCategoria());
		equipoLogo.setSede(equipo.getSede());
		equipoLogo.setColor1(equipo.getColor1());
		equipoLogo.setColor2(equipo.getColor2());
		equipoLogo.setLogoPath(equipo.getLogoPath());
		equipoLogo.setLema(equipo.getLema());
		equipoLogo.setTwitter(equipo.getTwitter());
		equipoLogo.setFb(equipo.getFb());
		equipoLogo.setLogo(logo);
	}

	/**
	 * Given EquipoLogo instance, transforms and gets the full path of the logo
	 * file (puts a prefix, replaces white spaces and double quotes by
	 * underscores and trims).
	 * 
	 * @param equipo
	 *            the EquipoLogo instance
	 * @return the transformed full path of the logo in file system
	 */
	public String calculateFullLogoPathInDisk(EquipoLogo equipo) {

		if (logger.isDebugEnabled()) {
			logger.debug("Calculating logo's path in disk for team: "
					+ equipo.getNombre());
		}

		CommonsMultipartFile logo = equipo.getLogo();

		String extension = "";
		if (logo != null) {
			if (logo.getOriginalFilename().contains(".")) {
				String[] nombreAr = logo.getOriginalFilename().split("\\.");
				// get last group (in case logo file name has ".")
				extension = nombreAr[nombreAr.length - 1].toLowerCase();
			}
		} else {
			String logoPath = "";
			if (equipo.getLogoPath() != null && !"".equals(equipo.getLogoPath())) {
				// bean populated from not-multipart update.jspx form
				logoPath = equipo.getLogoPath();
			} else	{
				// default logo (or other unknown situations)
				logoPath = fileUtils.getDefaultEquipoLogoPath();
			}
			String[] nombreAr = logoPath.split("\\.");
			extension = nombreAr[nombreAr.length - 1].toLowerCase();

		}

		String nombreEquipo = equipo.getNombre();
		// Replace and trim white spaces and double quotes with underscore (just
		// in case;))
		if (nombreEquipo == null) {
			if (logger.isDebugEnabled()) {
				logger.debug("Team's name not found!!");
			}
		}

		if (nombreEquipo.contains(" ")) { // TODO: check "." in team name.
											// Validate with regex!!!
			nombreEquipo = nombreEquipo.replaceAll("[ \"]", "_");
			nombreEquipo = nombreEquipo.replaceAll("_{2,}", "_");
			// check first and last char
			if (nombreEquipo.startsWith("_")) {
				nombreEquipo = nombreEquipo.replaceFirst("_", "");
			}
			if (nombreEquipo.endsWith("_")) {
				nombreEquipo = nombreEquipo.substring(0,
						nombreEquipo.length() - 1);
			}
		}

		String transformedName = fileUtils.getUploadParentPath()
				+ "/logo_equipo_" + nombreEquipo + "." + extension;

		if (logger.isDebugEnabled()) {
			logger.debug("Calculated logo's path for team "
					+ equipo.getNombre() + ": " + transformedName);
		}

		return transformedName;
	}

	/**
	 * Given EquipoLogo instance, saves the logo file in disk and sets the
	 * proper path in database.
	 * 
	 * @param equipo
	 *            the EquipoLogo instance
	 */
	public void resizeLogoAndSaveInDisk(EquipoLogo equipo) {
		
		String logoPath = equipo.getLogoPath();
		if (logoPath == null)	{
			logoPath = calculateFullLogoPathInDisk(equipo); 
		}		
		try {
			BufferedImage img = ImageIO.read(equipo.getLogo().getInputStream());
			img = FileUtils.resizeImage(img);
			
			if (logger.isDebugEnabled()) {
				logger.debug("Logo resized for team " + equipo.getNombre() + ".");
			}
			
			String formatName = getImageExtension(equipo.getLogo());
			if ("".equals(formatName) || formatName == null)	{
				//set a default format name (will fail if other underlying format)
				//no "no-extension" files should have been let at creation/update time
				formatName = "jpg";
			}			
			ImageIO.write(img, formatName, new File(logoPath));
			
			if (logger.isDebugEnabled()) {
				logger.debug("Team logo saved in " + logoPath + ".");
			}
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}
	
	public synchronized void addPrimerJugador(Jugador jugador, Equipo equipo) {
		jugador.setEmail(equipo.getEmail());
		jugador.setPassword(equipo.getPassword());
		jugador.setEquipo(equipo);
		jugador.setDelegado(new Boolean(true));
		jugador.setAsisto(new Boolean(false));
		Set<Jugador> jugadores = new TreeSet<Jugador>(new JugadorComparator());
		jugadores.add(jugador);
		equipo.setJugadors(jugadores);
	}
	
	
	
	public boolean validEquipoName(EquipoLogo equipoLogo) {
		//Check if there is another team with the same name
		return Equipo.findEquiposByNombreEquals(equipoLogo.getNombre()).getResultList().size() == 0;
	}
	
	public boolean validEquipoPassword(EquipoLogo equipoLogo) {
		//Check if there is another team with the same password
		return Equipo.findEquiposByPasswordEquals(encodePassword(equipoLogo.getPassword())).getResultList().size() == 0;
	}
	
	public boolean validEquipoPassword(String password) {
		//Check if there is another team with the same password
		return Equipo.findEquiposByPasswordEquals(encodePassword(password)).getResultList().size() == 0;
	}

	public void updatePlayersPassword(Equipo equipo) {
		Set<Jugador> jugadoresList = equipo.getJugadors();
		for (Jugador jugador : jugadoresList)	{
			jugador.setPassword(encodePassword(equipo.getPassword()));
		}		
	}
	
	public String[] getEquipoEmailCc(Equipo equipo)	{
		List<String> toCcAr = new ArrayList<String>();
		String[] toCc = null;
		for (Jugador jugador : equipo.getJugadors())	{
			//delegate is the recipient so it's not included here
			if (!jugador.getDelegado())	{
				toCcAr.add(jugador.getEmail());
			}
		}
		
		if (toCcAr.size() > 0)	{
			int i = 0;
			toCc = new String[toCcAr.size()];
			for (String ccEmail : toCcAr)	{
				toCc[i] = ccEmail;
				i++;
			}
		}
		
		return toCc;
	}
	
	public String[] getEquipoAndFansEmailCc(Equipo equipo)	{
		List<String> toCcAr = new ArrayList<String>();
		String[] toCc = null;
		List<Simpatizante> simpatizantesList = Simpatizante.findSimpatizantesByEquipo(equipo).getResultList();
		for (Simpatizante simpatizante : simpatizantesList)	{
			toCcAr.add(simpatizante.getEmail());
		}
		if (toCcAr.size() > 0)	{
			int i = 0;
			toCc = new String[toCcAr.size() + getEquipoEmailCc(equipo).length];
			//add players email
			for (String email : getEquipoEmailCc(equipo))	{
				toCc[i] = email;
				i++;
			}	
			
			for (String ccEmail : toCcAr)	{
				toCc[i] = ccEmail;
				i++;
			}
		}
		return toCc;
	}
	
	/**
	 * Gets the equipo that page to be rendered belongs to.
	 * It inspects all possible modelAttribute objects that
	 * can be rendered	 * 
	 * @param modelAndVie
	 *            the modelandView to be rendered
	 * @return the Equipo which information is to be rendered
	 * 
	 * WATCH OUT FOR modelAttribute CHANGES (name change or new ones)!!
	 */
	public Equipo extractEquipoFromModelAndView(ModelAndView modelAndView)	{
		Equipo equipo = null;
		if (!modelAndView.getModel().isEmpty())	{
			
			// get data from the model
			equipo = (Equipo)modelAndView.getModel().get("equipoLogo");
			if (equipo == null)	{
				Jugador jugador = (Jugador)modelAndView.getModel().get("jugadorFoto");
				if (jugador != null)	{
					equipo = jugador.getEquipo();
				}
				
				Simpatizante simpatizante = (Simpatizante)modelAndView.getModel().get("simpatizante");
				if (simpatizante != null)	{
					equipo = simpatizante.getEquipo();
				}
				
				Noticia noticia = (Noticia)modelAndView.getModel().get("noticia");
				if (noticia != null)	{
					equipo = noticia.getEquipo();
				}
				
				Torneo torneo = (Torneo)modelAndView.getModel().get("torneo");
				if (torneo != null)	{
					equipo = torneo.getEquipo();
				}
				
				Partido partido = (Partido)modelAndView.getModel().get("partido");
				if (partido != null)	{
					equipo = partido.getEquipo();
				}
				
			}
			
			// special cases where there is no modelAttribute populated (createForm methods)
			// or there's no linking to equipo (circular), get the team from their logo uri
			if (equipo == null)	{
				String teamLogoUri = (String)modelAndView.getModel().get("teamLogoUri");
				if (teamLogoUri != null)	{
					Integer equipoId = Integer.valueOf(teamLogoUri.substring(teamLogoUri.lastIndexOf("/") + 1));
					equipo = Equipo.findEquipo(equipoId);
				}
			}
		
		}
		
		
		return equipo;
		
	}
	
	
	public Jugador getDelegadoFromTeam(Equipo equipo)	{
		Jugador delegado = new Jugador();
		for (Jugador jugador : equipo.getJugadors())	{
			if (jugador.getDelegado())	{
				delegado = jugador;
				break;
			}
		}
		
		return delegado;
	}
	
	
	public List<Jugador> attendanceListForNextPartido(Equipo equipo)	{
		List<Jugador> jugadorList = new ArrayList<Jugador>();
		for (Jugador jugador : equipo.getJugadors())	{
			if (jugador != null)	{
				if (jugador.getAsisto() == null)	{
					jugador.setAsisto(new Boolean(false));
				}
				if (jugador.getAsisto())	{
					jugadorList.add(jugador);
				}
			}
		}
		
		return jugadorList;
	}
	
	public String getTeamLogoUri(HttpServletRequest request, int id) {
        return "http://" + request.getServerName() + ":" + request.getServerPort() + request.getContextPath() + "/equipos/logo/" + id;
    }
	
	public String getTeamHomeUrl(HttpServletRequest request, int id) {
        return "http://" + request.getServerName() + ":" + request.getServerPort() + request.getContextPath() + "/equipos/" + id;
    }

	
}
