package com.kib.api.models;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class ApiResponse 
{
	private final int statusCode;
	private final String body;
	private final Map<String, List<String>> headers;
	private final long durationMs;

	public ApiResponse(int statusCode, String body, Map<String, List<String>> headers, long durationMs) 
	{
		this.statusCode = statusCode;
		this.body = body;
		this.headers = headers == null ? Collections.emptyMap() : Collections.unmodifiableMap(headers);
		this.durationMs = durationMs;
	}

	public int getStatusCode() 
	{ 
		return statusCode; 
	}
	public String getBody() 
	{ 
		return body; 
	}
	public Map<String, List<String>> getHeaders() 
	{ 
		return headers; 
	}
	public long getDurationMs() 
	{ 
		return durationMs; 
	}
}
