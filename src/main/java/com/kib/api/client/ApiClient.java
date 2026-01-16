package com.kib.api.client;

import com.kib.api.models.ApiContext;
import com.kib.api.models.ApiRequest;
import com.kib.api.models.ApiResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.ProtocolException;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ApiClient 
{
	private final String baseUrl;
	private final int timeoutSeconds;

	public ApiClient(String baseUrl, int timeoutSeconds) 
	{
		this.baseUrl = trimTrailingSlash(baseUrl);
		this.timeoutSeconds = timeoutSeconds;
	}

	public ApiResponse get(String path) 
	{
		return execute("GET", path, null, null);
	}

	public ApiResponse delete(String path) 
	{
		return execute("DELETE", path, null, null);
	}

	public ApiResponse postForm(String path, Map<String, String> formParams) 
	{
		return executeWithForm("POST", path, formParams);
	}

	public ApiResponse putForm(String path, Map<String, String> formParams) 
	{
		return executeWithForm("PUT", path, formParams);
	}

	public ApiResponse patchForm(String path, Map<String, String> formParams) 
	{
		return executeWithForm("PATCH", path, formParams);
	}

	private ApiResponse executeWithForm(String method, String path, Map<String, String> formParams) 
	{
		String body = FormEncoder.encode(formParams);
		Map<String, String> headers = new HashMap<>();
		headers.put("Content-Type", "application/x-www-form-urlencoded");
		headers.put("Accept", "application/json");
		return execute(method, path, headers, body);
	}

	private ApiResponse execute(String method, String path, Map<String, String> headers, String body) 
	{
		String urlStr = buildUrl(path);
		Map<String, String> finalHeaders = headers == null ? new HashMap<String, String>() : new HashMap<String, String>(headers);
		String token = ApiContext.getAuthToken();
		if (token != null && !token.trim().isEmpty()) 
		{
			finalHeaders.put("x-auth-token", token);
		}
		ApiContext.setLastRequest(new ApiRequest(method, urlStr, finalHeaders, body));

		long start = System.currentTimeMillis();
		HttpURLConnection conn = null;
		int status = -1;
		String responseBody = "";
		Map<String, List<String>> responseHeaders = null;

		try 
		{
			URL url = new URL(urlStr);
			conn = (HttpURLConnection) url.openConnection();
			conn.setConnectTimeout(timeoutSeconds * 1000);
			conn.setReadTimeout(timeoutSeconds * 1000);

			boolean patchedViaOverride = false;
			try 
			{
				conn.setRequestMethod(method);
			} catch (ProtocolException pe) 
			{
				if ("PATCH".equalsIgnoreCase(method)) {
					conn.setRequestMethod("POST");
					finalHeaders.put("X-HTTP-Method-Override", "PATCH");
					patchedViaOverride = true;
				} 
				else {
					throw pe;
				}
			}

			for (Map.Entry<String, String> e : finalHeaders.entrySet()) {
				conn.setRequestProperty(e.getKey(), e.getValue());
			}

			boolean hasBody = body != null && !body.isEmpty() && ("POST".equals(conn.getRequestMethod()) || "PUT".equals(conn.getRequestMethod()) || "DELETE".equals(conn.getRequestMethod()));
			if (hasBody) 
			{
				conn.setDoOutput(true);
				byte[] bytes = body.getBytes("UTF-8");
				conn.setRequestProperty("Content-Length", String.valueOf(bytes.length));
				try (OutputStream os = conn.getOutputStream()) 
				{
					os.write(bytes);
				}
			}

			status = conn.getResponseCode();
			responseHeaders = conn.getHeaderFields();
			InputStream is = (status >= 200 && status < 400) ? conn.getInputStream() : conn.getErrorStream();
			responseBody = readStream(is);

			if (patchedViaOverride) 
			{
				ApiContext.setLastRequest(new ApiRequest("POST (override PATCH)", urlStr, finalHeaders, body));
			}
		} 
		catch (Exception e) 
		{
			responseBody = "{\"clientError\":\"" + escapeJson(e.toString()) + "\"}";
		} 
		finally 
		{
			if (conn != null) {
				conn.disconnect();
			}
		}

		long duration = System.currentTimeMillis() - start;
		ApiResponse res = new ApiResponse(status, responseBody, responseHeaders, duration);
		ApiContext.setLastResponse(res);
		return res;
	}

	private String buildUrl(String path) 
	{
		if (path == null || path.trim().isEmpty()) 
		{
			return baseUrl;
		}
		if (!path.startsWith("/")) 
		{
			path = "/" + path;
		}
		return baseUrl + path;
	}

	private static String readStream(InputStream is) throws IOException 
	{
		if (is == null) return "";
		StringBuilder sb = new StringBuilder();
		try (BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"))) 
		{
			String line;
			while ((line = br.readLine()) != null) 
			{
				sb.append(line).append("\n");
			}
		}
		return sb.toString().trim();
	}

	private static String trimTrailingSlash(String url) 
	{
		if (url == null) return "";
		return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
	}

	private static String escapeJson(String s) 
	{
		return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
	}
}
