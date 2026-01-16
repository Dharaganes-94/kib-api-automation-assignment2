package com.kib.api.tests;

import com.kib.api.models.ApiResponse;
import com.kib.config.ConfigManager;
import com.kib.utils.RandomUtil;
import com.kib.utils.TestListener;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

@Listeners(TestListener.class)
public class NotesNegativeTests extends BaseApiTest 
{

	@BeforeClass
	public void setupUser() 
	{
		TestUserManager.createFreshUser(client);
		String token = TestUserManager.loginAndGetToken(client, TestDataStore.email, TestDataStore.password);
		setAuthToken(token);
	}

	@Test(description = "Get all notes - unauthorized should fail")
	public void getAllNotesUnauthorized() 
	{
		clearAuthToken();
		ApiResponse res = client.get("/notes");
		Assert.assertTrue(res.getStatusCode() == 401 || res.getStatusCode() == 403,
				"Expected unauthorized. Status: " + res.getStatusCode() + " Body: " + res.getBody());
		setAuthToken(TestUserManager.loginAndGetToken(client, TestDataStore.email, TestDataStore.password));
	}

	@Test(description = "Create note - unauthorized should fail")
	public void createNoteUnauthorized() 
	{
		clearAuthToken();
		Map<String, String> payload = new HashMap<>();
		payload.put("title", "Unauthorized Title");
		payload.put("description", "Unauthorized Desc");
		payload.put("category", ConfigManager.getOrDefault("defaultCategory", "Home"));
		ApiResponse res = client.postForm("/notes", payload);
		Assert.assertTrue(res.getStatusCode() == 401 || res.getStatusCode() == 403,
				"Expected unauthorized. Status: " + res.getStatusCode() + " Body: " + res.getBody());
		setAuthToken(TestUserManager.loginAndGetToken(client, TestDataStore.email, TestDataStore.password));
	}

	@Test(description = "Create note - missing title should fail")
	public void createNoteMissingTitle() 
	{
		Map<String, String> payload = new HashMap<>();
		payload.put("description", "No title");
		payload.put("category", ConfigManager.getOrDefault("defaultCategory", "Home"));
		ApiResponse res = client.postForm("/notes", payload);
		Assert.assertTrue(res.getStatusCode() >= 400,
				"Expected 4xx. Status: " + res.getStatusCode() + " Body: " + res.getBody());
	}

	@Test(description = "Update note - invalid id should return 404/400")
	public void updateNoteInvalidId() 
	{
		String invalidId = "invalid-" + System.currentTimeMillis();
		Map<String, String> payload = new HashMap<>();
		payload.put("title", RandomUtil.randomText("Updated"));
		payload.put("description", RandomUtil.randomText("UpdatedDesc"));
		payload.put("category", ConfigManager.getOrDefault("defaultCategory", "Home"));

		ApiResponse res = client.putForm("/notes/" + invalidId, payload);
		if (res.getStatusCode() == 405) {
			res = client.patchForm("/notes/" + invalidId, payload);
		}
		Assert.assertTrue(res.getStatusCode() == 404 || res.getStatusCode() == 400,
				"Expected not found/bad request. Status: " + res.getStatusCode() + " Body: " + res.getBody());
	}

	@Test(description = "Delete note - invalid id should return 404/400")
	public void deleteNoteInvalidId() 
	{
		String invalidId = "invalid-" + System.currentTimeMillis();
		ApiResponse res = client.delete("/notes/" + invalidId);
		Assert.assertTrue(res.getStatusCode() == 404 || res.getStatusCode() == 400,
				"Expected not found/bad request. Status: " + res.getStatusCode() + " Body: " + res.getBody());
	}
}
