package com.kib.api.models;

import java.util.Collections;
import java.util.Map;

public class ApiRequest 
{
	private final String method;
	private final String url;
	private final Map<String, String> headers;
	private final String body;

	public ApiRequest(String method, String url, Map<String, String> headers, String body) 
	{
		this.method = method;
		this.url = url;
		this.headers = headers == null ? Collections.emptyMap() : Collections.unmodifiableMap(headers);
		this.body = body;
	}

	public String getMethod() 
	{ 
		return method; 
	}
	public String getUrl() 
	{ 
		return url; 
	}
	public Map<String, String> getHeaders() 
	{ 
		return headers; 
	}
	public String getBody() 
	{ 
		return body; 
	}
}
