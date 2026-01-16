package com.kib.utils;

import java.util.UUID;

public final class RandomUtil {
	private RandomUtil() {}

	public static String randomEmail(String prefix) 
	{
		String id = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
		return prefix + "+" + id + "@example.com";
	}

	public static String randomText(String prefix) 
	{
		String id = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
		return prefix + " " + id;
	}
}
