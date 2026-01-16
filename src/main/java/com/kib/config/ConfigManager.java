package com.kib.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigManager {
	private static final Properties PROPS = new Properties();
	
	static 
	{
		try (InputStream is = ConfigManager.class.getClassLoader().getResourceAsStream("config.properties")) {
			if (is == null) {
				throw new IllegalStateException("config.properties not found in classpath");
			}
			PROPS.load(is);
		} catch (IOException e) {
			throw new RuntimeException("Failed to load config.properties", e);
		}
	}

	private ConfigManager() {}

	public static String get(String key) 
	{
		String val = PROPS.getProperty(key);
		if (val == null) {
			throw new IllegalArgumentException("Missing config property: " + key);
		}
		return val.trim();
	}

	public static String getOrDefault(String key, String defaultValue) 
	{
		String val = PROPS.getProperty(key);
		return val == null ? defaultValue : val.trim();
	}

	public static int getInt(String key, int defaultValue) 
	{
		String val = PROPS.getProperty(key);
		if (val == null || val.trim().isEmpty()) {
			return defaultValue;
		}
		return Integer.parseInt(val.trim());
	}
}
