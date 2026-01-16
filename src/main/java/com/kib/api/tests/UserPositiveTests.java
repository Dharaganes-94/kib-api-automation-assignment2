package com.kib.api.tests;

import com.kib.api.models.ApiResponse;
import com.kib.utils.RandomUtil;
import com.kib.utils.TestListener;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

@Listeners(TestListener.class)
public class UserPositiveTests extends BaseApiTest 
{

	@BeforeClass
	public void setupUser() 
	{
		TestUserManager.createFreshUser(client);
		String token = TestUserManager.loginAndGetToken(client, TestDataStore.email, TestDataStore.password);
		setAuthToken(token);
	}

	@Test(description = "Get profile - should succeed with valid token")
	public void getProfile() 
	{
		ApiResponse res = client.get("/users/profile");
		Assert.assertTrue(res.getStatusCode() == 200, "Expected 200. Status: " + res.getStatusCode() + " Body: " + res.getBody());
		assertBodyContains(res, "Profile");
	}

	@Test(description = "Update profile - should succeed")
	public void updateProfile() 
	{
		Map<String, String> payload = new HashMap<>();
		payload.put("name", RandomUtil.randomText("KIB Updated"));
		ApiResponse res = client.patchForm("/users/profile", payload);
		Assert.assertTrue(res.getStatusCode() == 200, "Expected 200. Status: " + res.getStatusCode() + " Body: " + res.getBody());
		assertBodyContains(res, "updated");
	}

	@Test(description = "Logout - should succeed", dependsOnMethods = "updateProfile")
	public void logout() 
	{
		ApiResponse res = client.delete("/users/logout");
		Assert.assertTrue(res.getStatusCode() == 200 || res.getStatusCode() == 204,
				"Expected 200/204. Status: " + res.getStatusCode() + " Body: " + res.getBody());
		clearAuthToken();
	}
}
