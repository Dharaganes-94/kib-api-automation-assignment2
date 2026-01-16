package com.kib.api.tests;

import com.kib.api.client.ApiClient;
import com.kib.api.models.ApiContext;
import com.kib.api.models.ApiResponse;
import com.kib.config.ConfigManager;
import com.kib.utils.ExtentTestManager;
import com.kib.utils.JsonUtils;
import org.testng.Assert;

public abstract class BaseApiTest 
{
	protected final ApiClient client;

	protected BaseApiTest() 
	{
		String baseUrl = ConfigManager.get("baseUrl");
		int timeout = ConfigManager.getInt("requestTimeoutSeconds", 30);
		client = new ApiClient(baseUrl, timeout);
	}

	protected void setAuthToken(String token) 
	{
		TestDataStore.token = token;
		ApiContext.setAuthToken(token);
	}

	protected void clearAuthToken() 
	{
		TestDataStore.token = null;
		ApiContext.clearAuthToken();
	}

	protected void assertStatus(ApiResponse res, int expected) 
	{
		Assert.assertNotNull(res, "Response should not be null");
		Assert.assertEquals(res.getStatusCode(), expected,
				"Unexpected status. Body: " + res.getBody());
		if (ExtentTestManager.get() != null) 
		{
			ExtentTestManager.get().info("Status OK: " + expected);
			ExtentTestManager.get().info("Response Body:\n" + JsonUtils.pretty(res.getBody()));
		}
	}

	protected void assertBodyContains(ApiResponse res, String expectedSubstring) 
	{
		String body = res.getBody() == null ? "" : res.getBody();
		Assert.assertTrue(body.toLowerCase().contains(expectedSubstring.toLowerCase()),
				"Expected body to contain: " + expectedSubstring + "\nBody: " + body);
	}

	protected String extractToken(ApiResponse res) 
	{
		String token = JsonUtils.findFirstText(res.getBody(), "token");
		if (token == null) 
		{
			token = JsonUtils.findFirstText(res.getBody(), "x-auth-token");
		}
		Assert.assertNotNull(token, "Token should be present in login response. Body: " + res.getBody());
		return token;
	}

	protected String extractId(ApiResponse res) 
	{
		String id = JsonUtils.findFirstText(res.getBody(), "id");
		Assert.assertNotNull(id, "id should be present in response. Body: " + res.getBody());
		return id;
	}
}
