package com.kib.api.tests;

import com.kib.api.models.ApiResponse;
import com.kib.utils.TestListener;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

@Listeners(TestListener.class)
public class UserNegativeTests extends BaseApiTest 
{

	@BeforeClass
	public void setupUser() 
	{
		TestUserManager.createFreshUser(client);
		String token = TestUserManager.loginAndGetToken(client, TestDataStore.email, TestDataStore.password);
		setAuthToken(token);
	}

	@Test(description = "Register - missing password should fail")
	public void registerMissingPassword() 
	{
		Map<String, String> reg = new HashMap<>();
		reg.put("name", "KIB");
		reg.put("email", "missingpass@example.com");
		ApiResponse res = client.postForm("/users/register", reg);
		Assert.assertTrue(res.getStatusCode() >= 400, "Expected 4xx. Status: " + res.getStatusCode() + " Body: " + res.getBody());
	}

	@Test(description = "Register - duplicate email should fail")
	public void registerDuplicateEmail() 
	{
		Map<String, String> reg = new HashMap<>();
		reg.put("name", "KIB");
		reg.put("email", TestDataStore.email);
		reg.put("password", TestDataStore.password);
		ApiResponse res = client.postForm("/users/register", reg);
		Assert.assertTrue(res.getStatusCode() >= 400, "Expected 4xx. Status: " + res.getStatusCode() + " Body: " + res.getBody());
	}

	@Test(description = "Login - wrong password should fail")
	public void loginWrongPassword() 
	{
		Map<String, String> login = new HashMap<>();
		login.put("email", TestDataStore.email);
		login.put("password", "wrong_password");
		ApiResponse res = client.postForm("/users/login", login);
		Assert.assertTrue(res.getStatusCode() == 401 || res.getStatusCode() == 400,
				"Expected auth error. Status: " + res.getStatusCode() + " Body: " + res.getBody());
	}

	@Test(description = "Get profile - unauthorized should fail")
	public void profileUnauthorized() 
	{
		clearAuthToken();
		ApiResponse res = client.get("/users/profile");
		Assert.assertTrue(res.getStatusCode() == 401 || res.getStatusCode() == 403,
				"Expected unauthorized. Status: " + res.getStatusCode() + " Body: " + res.getBody());
		setAuthToken(TestUserManager.loginAndGetToken(client, TestDataStore.email, TestDataStore.password));
	}

	@Test(description = "Change password - unauthorized should fail")
	public void changePasswordUnauthorized() 
	{
		clearAuthToken();
		Map<String, String> payload = new HashMap<>();
		payload.put("old_password", TestDataStore.password);
		payload.put("new_password", TestDataStore.password + "_x");
		ApiResponse res = client.postForm("/users/change-password", payload);
		Assert.assertTrue(res.getStatusCode() == 401 || res.getStatusCode() == 403,
				"Expected unauthorized. Status: " + res.getStatusCode() + " Body: " + res.getBody());
		setAuthToken(TestUserManager.loginAndGetToken(client, TestDataStore.email, TestDataStore.password));
	}
}
