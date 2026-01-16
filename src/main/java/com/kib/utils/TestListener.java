package com.kib.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.kib.api.models.ApiContext;
import com.kib.api.models.ApiRequest;
import com.kib.api.models.ApiResponse;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestListener implements ITestListener 
{
	private static ExtentReports extent;

	@Override
	public void onStart(ITestContext context) 
	{
		extent = ExtentReportManager.getReporter();
	}

	@Override
	public void onTestStart(ITestResult result) 
	{
		ExtentTest test = extent.createTest(result.getMethod().getMethodName(), result.getMethod().getDescription());
		ExtentTestManager.set(test);
	}

	@Override
	public void onTestSuccess(ITestResult result) 
	{
		attachArtifacts("PASS");
		ExtentTestManager.get().pass("Test Passed");
		ExtentTestManager.clear();
		ApiContext.clearAll();
	}

	@Override
	public void onTestFailure(ITestResult result) 
	{
		attachArtifacts("FAIL");
		ExtentTestManager.get().fail(result.getThrowable());
		ExtentTestManager.clear();
		ApiContext.clearAll();
	}

	@Override
	public void onTestSkipped(ITestResult result) 
	{
		attachArtifacts("SKIP");
		ExtentTestManager.get().skip("Test Skipped: " + (result.getThrowable() == null ? "" : result.getThrowable().getMessage()));
		ExtentTestManager.clear();
		ApiContext.clearAll();
	}

	@Override
	public void onFinish(ITestContext context) 
	{
		if (extent != null) {
			extent.flush();
		}
	}

	private void attachArtifacts(String status) 
	{
		ExtentTest test = ExtentTestManager.get();
		if (test == null) return;

		ApiRequest req = ApiContext.getLastRequest();
		ApiResponse res = ApiContext.getLastResponse();

		ApiReportUtil.logRequestResponse(test, req, res);

		String snap = ScreenshotUtil.captureApiSnapshot(test.getModel().getName() + "_" + status, req, res);
		if (snap != null) {
			try {
				test.addScreenCaptureFromPath(snap, "API Snapshot");
			} catch (Exception ignored) {}
		}
	}
}
