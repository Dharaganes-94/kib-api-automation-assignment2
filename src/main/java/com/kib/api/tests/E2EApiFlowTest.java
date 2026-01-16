package com.kib.api.tests;

import com.kib.api.models.ApiResponse;
import com.kib.config.ConfigManager;
import com.kib.utils.RandomUtil;
import com.kib.utils.TestListener;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

@Listeners(TestListener.class)
public class E2EApiFlowTest extends BaseApiTest 
{

	@Test(description = "Register a new user and verify it’s created")
	public void registerNewUser() 
	{
		String name = ConfigManager.getOrDefault("defaultName", "KIB API Tester");
		String email = RandomUtil.randomEmail("kib");
		String password = ConfigManager.getOrDefault("defaultPassword", "P@ssw0rd!123");

		TestDataStore.email = email;
		TestDataStore.password = password;

		Map<String, String> payload = new HashMap<>();
		payload.put("name", name);
		payload.put("email", email);
		payload.put("password", password);

		ApiResponse res = client.postForm("/users/register", payload);
		// Some implementations return 201 for created, some return 200
		Assert.assertTrue(res.getStatusCode() == 201 || res.getStatusCode() == 200,
				"Unexpected status: " + res.getStatusCode() + " Body: " + res.getBody());
		assertBodyContains(res, "created");
	}

	@Test(description = "Login with the registered user to obtain x-auth-token", dependsOnMethods = "registerNewUser")
	public void loginUser() 
	{
		Map<String, String> payload = new HashMap<>();
		payload.put("email", TestDataStore.email);
		payload.put("password", TestDataStore.password);

		ApiResponse res = client.postForm("/users/login", payload);
		assertStatus(res, 200);
		String token = extractToken(res);
		setAuthToken(token);
	}

	@Test(description = "Change the password and verify it’s updated successfully", dependsOnMethods = "loginUser")
	public void changePassword() 
	{
		String newPassword = TestDataStore.password + "_New1";
		TestDataStore.newPassword = newPassword;

		Map<String, String> payload = new HashMap<>();
		payload.put("old_password", TestDataStore.password);
		payload.put("new_password", newPassword);

		ApiResponse res = client.postForm("/users/change-password", payload);
		assertStatus(res, 200);

		clearAuthToken();
		Map<String, String> login = new HashMap<>();
		login.put("email", TestDataStore.email);
		login.put("password", newPassword);
		ApiResponse loginRes = client.postForm("/users/login", login);
		assertStatus(loginRes, 200);
		String token = extractToken(loginRes);
		setAuthToken(token);
	}

	@Test(description = "Create a note and verify it’s created", dependsOnMethods = "changePassword")
	public void createNote() 
	{
		String title = RandomUtil.randomText("Title");
		String desc = RandomUtil.randomText("Description");
		String category = ConfigManager.getOrDefault("defaultCategory", "Home");

		TestDataStore.lastNoteTitle = title;
		TestDataStore.lastNoteDesc = desc;

		Map<String, String> payload = new HashMap<>();
		payload.put("title", title);
		payload.put("description", desc);
		payload.put("category", category);

		ApiResponse res = client.postForm("/notes", payload);
		Assert.assertTrue(res.getStatusCode() == 201 || res.getStatusCode() == 200,
				"Unexpected status: " + res.getStatusCode() + " Body: " + res.getBody());

		String id = extractId(res);
		TestDataStore.noteId = id;
		Assert.assertNotNull(TestDataStore.noteId, "Note id should not be null");
	}

	@Test(description = "Update a note and verify it’s updated successfully", dependsOnMethods = "createNote")
	public void updateNote() 
	{
		String newTitle = TestDataStore.lastNoteTitle + " - Updated";
		String newDesc = TestDataStore.lastNoteDesc + " - Updated";

		Map<String, String> payload = new HashMap<>();
		payload.put("title", newTitle);
		payload.put("description", newDesc);
		payload.put("category", ConfigManager.getOrDefault("defaultCategory", "Home"));

		ApiResponse updateRes = client.putForm("/notes/" + TestDataStore.noteId, payload);
		if (updateRes.getStatusCode() == 405 || updateRes.getStatusCode() == 404) {
			updateRes = client.patchForm("/notes/" + TestDataStore.noteId, payload);
		}
		Assert.assertTrue(updateRes.getStatusCode() == 200,
				"Unexpected status: " + updateRes.getStatusCode() + " Body: " + updateRes.getBody());

		ApiResponse getRes = client.get("/notes/" + TestDataStore.noteId);
		if (getRes.getStatusCode() == 404) {
			ApiResponse listRes = client.get("/notes");
			Assert.assertTrue(listRes.getStatusCode() == 200,
					"Expected notes list. Status: " + listRes.getStatusCode() + " Body: " + listRes.getBody());
			Assert.assertTrue(listRes.getBody().contains(TestDataStore.noteId),
					"Expected updated note id in list. Body: " + listRes.getBody());
			Assert.assertTrue(listRes.getBody().contains("Updated"),
					"Expected updated fields in list. Body: " + listRes.getBody());
		} else {
			Assert.assertTrue(getRes.getStatusCode() == 200,
					"Expected 200 when fetching note. Status: " + getRes.getStatusCode() + " Body: " + getRes.getBody());
			Assert.assertTrue(getRes.getBody().contains("Updated"),
					"Expected updated fields. Body: " + getRes.getBody());
		}
	}

	@Test(description = "Delete a note and verify it’s deleted successfully", dependsOnMethods = "updateNote")
	public void deleteNote() 
	{
		ApiResponse delRes = client.delete("/notes/" + TestDataStore.noteId);
		Assert.assertTrue(delRes.getStatusCode() == 200 || delRes.getStatusCode() == 204,
				"Unexpected status: " + delRes.getStatusCode() + " Body: " + delRes.getBody());

		ApiResponse getRes = client.get("/notes/" + TestDataStore.noteId);
		Assert.assertTrue(getRes.getStatusCode() == 404 || getRes.getStatusCode() == 400,
				"Expected not found after delete. Status: " + getRes.getStatusCode() + " Body: " + getRes.getBody());
	}
}
