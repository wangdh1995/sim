package com.shforegoer.sim.utils;

import org.apache.commons.lang3.StringUtils;

import java.io.*;
import java.util.Properties;
import java.util.Set;

/**
 * 配置文件管理
 */
public class ConfigUtils {

	private final static String CONFIGFILE = "avionics_sim.ini";
	public static Properties configs;
	
	/**
	 * @return system properties
	 * @throws IOException
	 */
	static void load() {
		if (configs == null) {
			configs = new Properties();
		}
		InputStream stream = null;
		try {
			String confPath = CONFIGFILE;
			if (StringUtils.isNotEmpty(ConfigUtils.getConfigValue("workPath"))) {
				confPath = ConfigUtils.getConfigValue("workPath") + CONFIGFILE;
			}
			stream = new FileInputStream(confPath);
			configs.load(stream);
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			try {
				if (stream != null) stream.close();
			} catch (IOException e) {
			}
		}
	}
	
	/**
	 * @return
	 */
	public static Set<String> getAllConfigKeys() {
		if (configs == null) load();
		return configs.stringPropertyNames();
	}
	
	/**
	 * @param key
	 * @return config value of specified key
	 */
	public static String getConfigValue(String key) {
		if (configs == null) load();
		String value = configs.getProperty(key);
		return value == null ? "" : value;
	}

	/**
	 * @param key
	 * @param defaultVal
	 * @return
	 */
	public static String getConfigValue(String key, String defaultVal) {
		if (configs == null) load();
		String value = configs.getProperty(key);
		return value == null ? defaultVal : value;
	}

	/**
	 * @param key
	 * @param value
	 */
	public static void setConfigValue(String key, String value) {
		if (configs == null) load();
		if (key != null && key.length() > 0) {
			if (key != null) configs.setProperty(key, value);
		}
	}
	
	/**
	 * @param key
	 */
	public static void removeConfig(String key) {
		if (configs == null) load();
		configs.remove(key);
	}
	
	/**
	 * 
	 */
	public static void clearConfig() {
		if (configs == null) load();
		configs.clear();
	}
	
	/**
	 * 
	 */
	public static void save() {
		if (configs == null) return;
		OutputStream os = null;
		try {
			os = new FileOutputStream(CONFIGFILE);
			configs.store(os, "High Speed Network Simulation Analysis System Configuration");
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			if (os != null)
				try {
					os.close();
				} catch (IOException e) {
			} 
		}
	}
	
	public static void main(String[] str) {
		for (String key : ConfigUtils.getAllConfigKeys()) {
			System.out.println(key);
		}
//		ConfigUtils.clearConfig();
//		ConfigUtils.save();
//		ConfigUtils.setConfigValue("version", "1.0.0");
//		ConfigUtils.save();
//		for (String key : ConfigUtils.getAllConfigKeys()) {
//			System.out.println(key);
//		}
	}
	
}
