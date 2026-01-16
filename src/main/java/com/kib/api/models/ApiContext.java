package com.kib.api.models;

public final class ApiContext 
{
	private static final ThreadLocal<String> AUTH_TOKEN = new ThreadLocal<>();
	private static final ThreadLocal<ApiRequest> LAST_REQUEST = new ThreadLocal<>();
	private static final ThreadLocal<ApiResponse> LAST_RESPONSE = new ThreadLocal<>();

	private ApiContext() {}

	public static void setAuthToken(String token) { AUTH_TOKEN.set(token); }
	public static String getAuthToken() { return AUTH_TOKEN.get(); }
	public static void clearAuthToken() { AUTH_TOKEN.remove(); }

	public static void setLastRequest(ApiRequest req) { LAST_REQUEST.set(req); }
	public static ApiRequest getLastRequest() { return LAST_REQUEST.get(); }
	public static void clearLastRequest() { LAST_REQUEST.remove(); }

	public static void setLastResponse(ApiResponse res) { LAST_RESPONSE.set(res); }
	public static ApiResponse getLastResponse() { return LAST_RESPONSE.get(); }
	public static void clearLastResponse() { LAST_RESPONSE.remove(); }

	public static void clearAll() 
	{
		clearAuthToken();
		clearLastRequest();
		clearLastResponse();
	}
}
