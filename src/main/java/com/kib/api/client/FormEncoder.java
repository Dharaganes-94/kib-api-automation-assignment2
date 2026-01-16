package com.kib.api.client;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Map;

public final class FormEncoder 
{
	private FormEncoder() 
	{
		
	}

	public static String encode(Map<String, String> params) 
	{
		if (params == null || params.isEmpty()) 
		{
			return "";
		}
		StringBuilder sb = new StringBuilder();
		for (Map.Entry<String, String> e : params.entrySet()) 
		{
			if (sb.length() > 0) sb.append('&');
			sb.append(urlEncode(e.getKey()));
			sb.append('=');
			sb.append(urlEncode(e.getValue()));
		}
		return sb.toString();
	}

	private static String urlEncode(String val) 
	{
		try 
		{
			return URLEncoder.encode(val == null ? "" : val, "UTF-8");
		} catch (UnsupportedEncodingException e) 
		{
			return val;
		}
	}
}
