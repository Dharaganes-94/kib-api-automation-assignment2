package com.kib.utils;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.kib.api.models.ApiRequest;
import com.kib.api.models.ApiResponse;

public final class ApiReportUtil {

    private ApiReportUtil() 
    {
    	
    }

    public static void logRequestResponse(ExtentTest test, ApiRequest req, ApiResponse res) 
    {
        if (test == null) return;

        String method = (req == null || req.getMethod() == null) ? "N/A" : req.getMethod();
        String url = (req == null || req.getUrl() == null) ? "N/A" : req.getUrl();
        String requestBody = (req == null) ? null : req.getBody();
        String responseBody = (res == null) ? null : res.getBody();
        
        int statusCode = (res == null) ? -1 : res.getStatusCode();

        StringBuilder sb = new StringBuilder();
        sb.append("HTTP Method : ").append(method).append("\n");
        sb.append("URL         : ").append(url).append("\n\n");

        sb.append("REQUEST HEADERS\n");
        
        sb.append("----------------------------------\n");
        sb.append(req == null || req.getHeaders() == null ? "EMPTY" : req.getHeaders()).append("\n\n");

        sb.append("REQUEST BODY\n");
        
        sb.append("----------------------------------\n");
        sb.append(requestBody == null || requestBody.trim().isEmpty() ? "EMPTY" : JsonUtils.pretty(requestBody)).append("\n\n");

        sb.append("STATUS CODE : ").append(statusCode).append("\n\n");

        sb.append("RESPONSE HEADERS\n");
        
        sb.append("----------------------------------\n");
        sb.append(res == null || res.getHeaders() == null ? "EMPTY" : res.getHeaders()).append("\n\n");

        sb.append("RESPONSE BODY\n");
        
        sb.append("----------------------------------\n");
        sb.append(responseBody == null || responseBody.trim().isEmpty() ? "EMPTY" : JsonUtils.pretty(responseBody));


        test.info(MarkupHelper.createCodeBlock(sb.toString()));
    }
}
