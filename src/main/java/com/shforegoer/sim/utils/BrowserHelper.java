package com.shforegoer.sim.utils;

import com.teamdev.jxbrowser.chromium.*;
import org.apache.commons.io.FileUtils;

import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Browser Utils
 */
public class BrowserHelper {

	//Break the license constraint during development,
	//must false the option before deployment!!!!!!!!!!!!!!
	private static boolean crack = false;
	
	/**
	 * @return Browser
	 */
	public static Browser buildBrowser() {
		Browser browser;
		if (crack) {
			SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
			String d = sdf.format(new Date());
			changeDateBack();
			try {
				Thread.sleep(5000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			browser = new Browser();
			
			changeDateCurrent(d);
			crack = false;
		} else {
			browser = new Browser();
		}
		decorate(browser);
		return browser;
	}
	

	/**
	 * @param browser
	 * Reassure the browser is able to load html inside a jar
	 */
	public static void decorate(Browser browser) {
		BrowserContext browserContext = browser.getContext();
		ProtocolService protocolService = browserContext.getProtocolService();
		protocolService.setProtocolHandler("jar", new ProtocolHandler() {
			@Override
			public URLResponse onRequest(URLRequest request) {
				try {
					URLResponse response = new URLResponse();
					URL path = new URL(request.getURL());
					InputStream inputStream = path.openStream();
					DataInputStream stream = new DataInputStream(inputStream);
					byte[] data = new byte[stream.available()];
					stream.readFully(data);
					response.setData(data);
					String mimeType = getMimeType(path.toString());
					response.getHeaders().setHeader("Content-Type", mimeType);
					return response;
				} catch (Exception ignored) {
				}
				return null;
			}
		});
	}
	
	/**
	 * @param path
	 * @return mime type
	 */
	static String getMimeType(String path) {
	    if (path.endsWith(".html")) {
	        return "text/html";
	    }
	    if (path.endsWith(".css")) {
	        return "text/css";
	    }
	    if (path.endsWith(".js")) {
	        return "text/javascript";
	    }
	    return "text/html";
	}
	
	/**
	 * @param fileName
	 * @return
	 */
	private static File createBatFile(String fileName) {
		File bat = new File(System.getProperty("user.home") + File.separator + "temp" + File.separator + fileName);
		try {
			if (!bat.exists()) {
				FileUtils.forceMkdirParent(bat);
				bat.createNewFile();
			}
		} catch (IOException e) {
			e.printStackTrace();
			return null;
		}
		return bat;
	}

	/**
	 * @param d
	 */
	public static void changeDateCurrent(String d) {
		File f = createBatFile("cdc.bat");
		try {
			FileUtils.writeStringToFile(f, "sudo cmd /c date " + d, "UTF-8");
			Runtime.getRuntime().exec("cmd /c " + f.getAbsolutePath());
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * 
	 */
	public static void changeDateBack() {
		File f = createBatFile("cdb.bat");
		try {
			FileUtils.writeStringToFile(f, "sudo cmd /c date 02/01/2018", "UTF-8");
			Runtime.getRuntime().exec("cmd /c " + f.getAbsolutePath());
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
}
