package com.kib.api.tests;

import com.kib.api.client.ApiClient;
import com.kib.api.models.ApiResponse;
import com.kib.config.ConfigManager;
import com.kib.utils.JsonUtils;
import com.kib.utils.RandomUtil;

import java.util.HashMap;
import java.util.Map;

public final class TestUserManager 
{
	private TestUserManager() {}

	public static void createFreshUser(ApiClient client) 
	{
		String name = ConfigManager.getOrDefault("defaultName", "KIB API Tester");
		String email = RandomUtil.randomEmail("kib");
		String password = ConfigManager.getOrDefault("defaultPassword", "P@ssw0rd!123");

		TestDataStore.email = email;
		TestDataStore.password = password;

		Map<String, String> reg = new HashMap<>();
		reg.put("name", name);
		reg.put("email", email);
		reg.put("password", password);
		ApiResponse regRes = client.postForm("/users/register", reg);
		if (!(regRes.getStatusCode() == 201 || regRes.getStatusCode() == 200)) 
		{
			throw new RuntimeException("User registration failed. Status=" + regRes.getStatusCode() + " Body=" + regRes.getBody());
		}
	}

	public static String loginAndGetToken(ApiClient client, String email, String password) 
	{
		Map<String, String> login = new HashMap<>();
		login.put("email", email);
		login.put("password", password);
		ApiResponse loginRes = client.postForm("/users/login", login);
		if (loginRes.getStatusCode() != 200) 
		{
			throw new RuntimeException("Login failed. Status=" + loginRes.getStatusCode() + " Body=" + loginRes.getBody());
		}
		String token = JsonUtils.findFirstText(loginRes.getBody(), "token");
		if (token == null) 
		{
			throw new RuntimeException("Token missing in login response. Body=" + loginRes.getBody());
		}
		return token;
	}
}
