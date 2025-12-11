package com.danipereza.kandasmanager.domain.utils;

import java.awt.image.BufferedImage;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Set;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.commons.CommonsMultipartFile;

import com.danipereza.kandasmanager.domain.Equipo;
import com.danipereza.kandasmanager.domain.EquipoLogo;
import com.danipereza.kandasmanager.domain.Jugador;
import com.danipereza.kandasmanager.domain.JugadorFoto;

public class JugadorUtils extends GenericUtils {
	
	@Autowired
    private FileUtils fileUtils;
	
	private static final Logger logger = Logger.getLogger(JugadorUtils.class);
	
	public boolean validJugadorEmail(JugadorFoto jugadorFoto) {
		//Check if there is another jugador with the same email in the team
		return Jugador.findLoggedJugador(jugadorFoto.getEmail(), jugadorFoto.getPassword())
				.size() > 0;
	}
	
	public boolean validJugadorMote(JugadorFoto jugadorFoto)	{
		return Jugador.findJugadoresByMoteAndPasswordEquals(jugadorFoto.getMote(), jugadorFoto.getPassword())
				.size() > 0;
	}
	
	//Will ever be called? Players can't change their passwords!
	public boolean validJugadorPassword(JugadorFoto jugadorFoto) {
		//Check if there is another team with the same password
		return Equipo.findEquiposByPasswordEquals(encodePassword(jugadorFoto.getPassword()))
				.getResultList().size() == 0;
	}
	
	public int jugadoresLeftInEquipo(Equipo equipo)	{
		return equipo.getJugadors().size();
	}
	
	/**
	 * Copies the field values from an JugadorFoto instance to a Jugador one
	 * (obviously, only inherited fields from parent class).
	 * 
	 * @param jugador
	 *            the target Jugador object
	 * @param jugadorFoto
	 *            the source JugadorFoto object
	 * @return the resulting jugador
	 */
	public void copyJugadorWithFotoToJugadorEntity(Jugador jugador,
			JugadorFoto jugadorFoto) {
		jugador.setId(jugadorFoto.getId());
		jugador.setEmail(jugadorFoto.getEmail());
		jugador.setNombre(jugadorFoto.getNombre());
		jugador.setPassword(jugadorFoto.getPassword());
		jugador.setApellidos(jugadorFoto.getApellidos());
		jugador.setAsisto(jugadorFoto.getAsisto());
		jugador.setDorsal(jugadorFoto.getDorsal());
		jugador.setFotoPath(jugadorFoto.getFotoPath());
		jugador.setHoja(jugadorFoto.getHoja());
		jugador.setLesionado(jugadorFoto.getLesionado());
		jugador.setMote(jugadorFoto.getMote());
		jugador.setPosicion(jugadorFoto.getPosicion());
		jugador.setSuperpoder(jugadorFoto.getSuperpoder());
		jugador.setDelegado(jugadorFoto.getDelegado());
		jugador.setEquipo(jugadorFoto.getEquipo());
	}
	
	
	/**
	 * Copies the field values from an Jugador instance to an JugadorFoto one
	 * (obviously, only inherited fields from parent class).
	 * 
	 * @param equipo
	 *            the source Jugador object
	 * @param jugadorFoto
	 *            the target JugadorFoto object
	 * @return the resulting jugadorFoto
	 */
	public void copyJugadorEntityToJugadorWithFoto(Jugador jugador,
			JugadorFoto jugadorFoto) {
		jugadorFoto.setId(jugador.getId());
		jugadorFoto.setEmail(jugador.getEmail());
		jugadorFoto.setNombre(jugador.getNombre());
		jugadorFoto.setPassword(jugador.getPassword());
		jugadorFoto.setApellidos(jugador.getApellidos());
		jugadorFoto.setAsisto(jugador.getAsisto());
		jugadorFoto.setDorsal(jugador.getDorsal());
		jugadorFoto.setFotoPath(jugador.getFotoPath());
		jugadorFoto.setHoja(jugador.getHoja());
		jugadorFoto.setLesionado(jugador.getLesionado());
		jugadorFoto.setMote(jugador.getMote());
		jugadorFoto.setPosicion(jugador.getPosicion());
		jugadorFoto.setSuperpoder(jugador.getSuperpoder());
		jugadorFoto.setDelegado(jugador.getDelegado());
	}
	
	/**
	 * Copies the field values from a Jugador instance to an JugadorFoto one
	 * (obviously, only inherited fields from parent class) AND sets the foto
	 * field with the provided file.
	 * 
	 * @param jugador
	 *            the source Jugador object
	 * @param jugadorFoto
	 *            the target JugadorFoto object
	 * @param foto
	 *            the file to set in JugadorFoto
	 * @return the resulting jugadorFoto
	 */
	public void copyJugadorEntityToJugadorWithFoto(Jugador jugador,
			JugadorFoto jugadorFoto, CommonsMultipartFile foto) {
		jugadorFoto.setId(jugador.getId());
		jugadorFoto.setEmail(jugador.getEmail());
		jugadorFoto.setNombre(jugador.getNombre());
		jugadorFoto.setPassword(jugador.getPassword());
		jugadorFoto.setApellidos(jugador.getApellidos());
		jugadorFoto.setAsisto(jugador.getAsisto());
		jugadorFoto.setDorsal(jugador.getDorsal());
		jugadorFoto.setFotoPath(jugador.getFotoPath());
		jugadorFoto.setHoja(jugador.getHoja());
		jugadorFoto.setLesionado(jugador.getLesionado());
		jugadorFoto.setMote(jugador.getMote());
		jugadorFoto.setPosicion(jugador.getPosicion());
		jugadorFoto.setSuperpoder(jugador.getSuperpoder());
		jugadorFoto.setDelegado(jugador.getDelegado());
		jugadorFoto.setFoto(foto);
	}
	
	
	/**
	 * Given JugadorFoto instance, transforms and gets the full path of the foto
	 * file (puts a prefix, replaces white spaces and double quotes by
	 * underscores and trims).
	 * 
	 * @param equipo
	 *            the JugadorFoto instance
	 * @return the transformed full path of the foto in file system
	 */
	public String calculateFullFotoPathInDisk(JugadorFoto jugador) {

		if (logger.isDebugEnabled()) {
			logger.debug("Calculating picture's path in disk for player: "
					+ jugador.getMote());
		}

		CommonsMultipartFile foto = jugador.getFoto();

		String extension = "";
		if (foto != null) {
			if (foto.getOriginalFilename().contains(".")) {
				String[] nombreAr = foto.getOriginalFilename().split("\\.");
				// get last group (in case foto file name has ".")
				extension = nombreAr[nombreAr.length - 1].toLowerCase();
			}
		} else {
			String fotoPath = "";
			if (jugador.getFotoPath() != null) {
				// bean populated from not-multipart update.jspx form
				fotoPath = jugador.getFotoPath();
			} else	{
				// default foto (or other unknown situations)
				fotoPath = fileUtils.getDefaultJugadorFotoPath();
			}
			String[] nombreAr = fotoPath.split("\\.");
			extension = nombreAr[nombreAr.length - 1].toLowerCase();
		}

		String moteJugador = jugador.getMote();
		// Replace and trim white spaces and double quotes with underscore (just
		// in case;))
		if (moteJugador == null) {
			if (logger.isDebugEnabled()) {
				logger.debug("Player's nickname not found!!");
			}
		}

		if (moteJugador.contains(" ")) { // TODO: check "." in team name.
											// Validate with regex!!!
			moteJugador = moteJugador.replaceAll("[ \"]", "_");
			moteJugador = moteJugador.replaceAll("_{2,}", "_");
			// check first and last char
			if (moteJugador.startsWith("_")) {
				moteJugador = moteJugador.replaceFirst("_", "");
			}
			if (moteJugador.endsWith("_")) {
				moteJugador = moteJugador.substring(0,
						moteJugador.length() - 1);
			}
		}

		String transformedName = fileUtils.getUploadParentPath()
				+ "/foto_jugador_" + moteJugador + "." + extension;

		if (logger.isDebugEnabled()) {
			logger.debug("Calculated foto's path for player "
					+ jugador.getNombre() + ": " + transformedName);
		}

		return transformedName;
	}
	
	
	/**
	 * Given JugadorFoto instance, saves the foto file in disk and sets the
	 * proper path in database.
	 * 
	 * @param jugador
	 *            the JugadorFoto instance
	 */
	public void resizeFotoAndSaveInDisk(JugadorFoto jugador) {
		
		String fotoPath = jugador.getFotoPath();
		if (fotoPath == null)	{
			fotoPath = calculateFullFotoPathInDisk(jugador); 
		}		
		try {
			BufferedImage img = ImageIO.read(jugador.getFoto().getInputStream());
			img = FileUtils.resizeImage(img);
			
			if (logger.isDebugEnabled()) {
				logger.debug("Photo resized for player " + jugador.getMote() + ".");
			}
			
			String formatName = getImageExtension(jugador.getFoto());
			if ("".equals(formatName) || formatName == null)	{
				//set a default format name (will fail if other underlying format)
				formatName = "jpg";
			}
			ImageIO.write(img, formatName, new File(fotoPath));
			
			if (logger.isDebugEnabled()) {
				logger.debug("Player photo saved in " + fotoPath + ".");
			}
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}

	public void removePreviousDelegado(JugadorFoto jugadorFoto) {
		
		Set<Jugador> jugadores = jugadorFoto.getEquipo().getJugadors();
		for (Jugador jugador : jugadores)	{
			if (jugador.getDelegado() && jugador.getId() != jugadorFoto.getId())	{
				jugador.setDelegado(new Boolean(false));
				// Should be just one, but jut in case ;)
				//break; 
			}
		}
		
		jugadorFoto.getEquipo().setEmail(jugadorFoto.getEmail());
		
	}
	
	
}
