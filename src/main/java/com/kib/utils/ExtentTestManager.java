package com.kib.utils;

import com.aventstack.extentreports.ExtentTest;

public final class ExtentTestManager {
	private static final ThreadLocal<ExtentTest> EXTENT_TEST = new ThreadLocal<>();

	private ExtentTestManager() 
	{
		
	}

	public static void set(ExtentTest test) 
	{
		EXTENT_TEST.set(test);
	}

	public static ExtentTest get() 
	{
		return EXTENT_TEST.get();
	}

	public static void clear() 
	{
		EXTENT_TEST.remove();
	}
}
