package com.shforegoer.sim.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * 国际化
 */
public class LangUtils {

	private static final ResourceBundle rb;
	
	static {
		String lang = ConfigUtils.getConfigValue("lang");
		Locale locale = Locale.US;
		if (!StringUtils.isEmpty(lang)) {
			if ("zh".equalsIgnoreCase(lang)) {
				locale = Locale.CHINA;
			}
		}
		rb = ResourceBundle.getBundle("bundles.BdkeBundle", locale);
	}

	/**
	 * @param key
	 * @return
	 */
	public static String getMsg(String key) {
		try {
			return getRb().getString(key);
		} catch(MissingResourceException ex) {
			return "UKM: " + key;
		}
	}
	
	/**
	 * @return the rb
	 */
	public static ResourceBundle getRb() {
		return rb;
	}
	
}
