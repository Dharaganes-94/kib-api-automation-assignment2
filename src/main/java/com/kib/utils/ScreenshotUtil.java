package com.kib.utils;

import com.kib.api.models.ApiRequest;
import com.kib.api.models.ApiResponse;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ScreenshotUtil {

	private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS");

	public static String captureApiSnapshot(String testName, ApiRequest req, ApiResponse res) 
	{
		try 
		{
			String screenshotsDir = System.getProperty("user.dir") + "/screenshots";
			
			ensureDir(screenshotsDir);
			
			String fileName = sanitize(testName) + "_" + SDF.format(new Date()) + ".png";
			
			String filePath = screenshotsDir + "/" + fileName;

			BufferedImage img = new BufferedImage(1400, 900, BufferedImage.TYPE_INT_RGB);
			Graphics2D g = img.createGraphics();
			g.setColor(Color.WHITE);
			g.fillRect(0, 0, img.getWidth(), img.getHeight());

			g.setColor(Color.BLACK);
			g.setFont(new Font("Monospaced", Font.PLAIN, 14));

			int y = 30;
			y = drawLine(g, y, "TEST: " + testName);
			y = drawLine(g, y, "TIME: " + new Date());
			y = drawLine(g, y, "");

			y = drawLine(g, y, "--- REQUEST ---");
			if (req != null) 
			{
				y = drawLine(g, y, req.getMethod() + " " + req.getUrl());
				y = drawLine(g, y, "Headers:");
				for (String k : req.getHeaders().keySet()) 
				{
					y = drawWrapped(g, y, "  " + k + ": " + req.getHeaders().get(k));
				}
				y = drawLine(g, y, "Body:");
				y = drawWrapped(g, y, req.getBody() == null ? "" : req.getBody());
			}

			y = drawLine(g, y, "");
			y = drawLine(g, y, "--- RESPONSE ---");
			if (res != null) 
			{
				y = drawLine(g, y, "Status: " + res.getStatusCode() + "  (" + res.getDurationMs() + " ms)");
				y = drawLine(g, y, "Body:");
				y = drawWrapped(g, y, res.getBody() == null ? "" : res.getBody());
			}

			g.dispose();
			ImageIO.write(img, "png", new File(filePath));
			return filePath;
		} 
		catch (Exception e) 
		{
			return null;
		}
	}

	private static int drawLine(Graphics2D g, int y, String text) 
	{
		g.drawString(text, 20, y);
		return y + 18;
	}

	private static int drawWrapped(Graphics2D g, int y, String text) 
	{
		if (text == null) return y;
		int maxChars = 180;
		String cleaned = text.replace("\t", "    ");
		for (String line : cleaned.split("\r?\n")) {
			String remaining = line;
			while (remaining.length() > maxChars) {
				y = drawLine(g, y, remaining.substring(0, maxChars));
				remaining = remaining.substring(maxChars);
			}
			y = drawLine(g, y, remaining);
		}
		return y;
	}

	private static void ensureDir(String path) 
	{
		File f = new File(path);
		if (!f.exists()) {
			f.mkdirs();
		}
	}

	private static String sanitize(String name) 
	{
		return name == null ? "test" : name.replaceAll("[^a-zA-Z0-9._-]", "_");
	}
}
