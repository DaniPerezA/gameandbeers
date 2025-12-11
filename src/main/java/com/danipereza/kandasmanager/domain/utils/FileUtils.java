package com.danipereza.kandasmanager.domain.utils;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

import javax.imageio.ImageIO;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;

import com.danipereza.kandasmanager.domain.JugadorFoto;
// static import
import static org.imgscalr.Scalr.*;

public class FileUtils {
	
	@Value("${file.upload.parent.path}")
	private String uploadParentPath;
	@Value("${default.equipo.logo.path}")
	private String defaultEquipoLogoPath;
	@Value("${default.jugador.foto.path}")
	private String defaultJugadorFotoPath;
	
	public static final Logger logger = Logger.getLogger(FileUtils.class);
	
	public byte[] convertFileToByteArray(String filePath) throws IOException {

		File file = new File(filePath);
		if (file.exists()) {
			return convertFileToByteArray(file);
		} else {
			if (logger.isDebugEnabled()) {
				logger.debug(filePath + " not found!");
			}
			// TODO: handle exception
			throw new IOException(filePath + " not found!");
		}

	}

	private byte[] convertFileToByteArray(File file) {
		if (logger.isDebugEnabled()) {
			logger.debug("Attempting to convert file " + file.getName()
					+ " to byte[]...");
		}

		byte[] bytes = null;

		FileInputStream fis = null;
		try {
			fis = new FileInputStream(file);
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			if (logger.isDebugEnabled()) {
				logger.debug("File " + file.getPath() + " not found!!!");
			}
			e.printStackTrace();
		}
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		byte[] buf = new byte[1024];
		try {
			for (int readNum; (readNum = fis.read(buf)) != -1;) {
				bos.write(buf, 0, readNum);
				// no doubt here is 0
				/*
				 * Writes len bytes from the specified byte array starting at
				 * offset off to this byte array output stream.
				 */
				// System.out.println("read " + readNum + " bytes,");
			}
			bytes = bos.toByteArray();
			bos.flush();
		} catch (IOException ex) {
			logger.debug(ex);
		} finally {
			try {
				fis.close();
				bos.close();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}

		return bytes;
	}

	public static BufferedImage resizeImage(BufferedImage img) {
		img = resize(img, Method.SPEED, Mode.FIT_EXACT, 200, 150, OP_ANTIALIAS, OP_BRIGHTER);
		return img;
		}

	public String getUploadParentPath() {
		return uploadParentPath;
	}

	public String getDefaultEquipoLogoPath() {
		return defaultEquipoLogoPath;
	}

	public String getDefaultJugadorFotoPath() {
		return defaultJugadorFotoPath;
	}
	
	
}
