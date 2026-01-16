package com.kib.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

public class ExtentReportManager {

	private static ExtentReports extent;

	public synchronized static ExtentReports getReporter() {
		if (extent == null) 
		{
			String reportPath = System.getProperty("user.dir") + "/reports/ApiAutomationReport.html";
			
			ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
			
			spark.config().setDocumentTitle("KIB API Automation Report");
			spark.config().setReportName("Swagger-Notes API - Automated Execution Report");
			spark.config().setTheme(Theme.DARK);

			extent = new ExtentReports();
			
			extent.attachReporter(spark);
			extent.setSystemInfo("Project", "KIB Task 2 - API Automation");
			extent.setSystemInfo("Framework", "Core Java HttpURLConnection + TestNG");
			extent.setSystemInfo("API", "practice.expandtesting.com/notes");
		
		}
		return extent;
	}
}
