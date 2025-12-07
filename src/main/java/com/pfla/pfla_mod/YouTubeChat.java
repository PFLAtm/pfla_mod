package com.pfla.pfla_mod;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.lwjgl.Sys;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mumfrey.liteloader.core.LiteLoader;

public class YouTubeChat {

	String api_key;
	String streamID;
	String liveChatId;

	public void authenticate() {
		File configFolder = new File(LiteLoader.getInstance().getConfigFolder(), "pfla_mod");
		if (!configFolder.exists()) {
			configFolder.mkdirs();
		}

		File apiKeyConfig = new File(configFolder, "api_key.config");
		if (!apiKeyConfig.exists()) {
			try {
				apiKeyConfig.createNewFile();
				Files.write(apiKeyConfig.toPath(), "APIKEY HERE".getBytes(StandardCharsets.UTF_8));
			} catch (IOException e) {
				e.printStackTrace();
			}
		}

		this.api_key = "";
		try {
			List<String> lines = Files.readAllLines(apiKeyConfig.toPath(), StandardCharsets.UTF_8);
			if (!lines.isEmpty()) {
				this.api_key = lines.get(0).trim();
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		this.getLiveChatID();
	}

	public void setStreamId(String new_id) {
		this.streamID = new_id;
	}

	public void getLiveChatID() {
		URL url;
		HttpURLConnection con;
		Map<String, String> parameters = new HashMap<>();
		StringBuffer content;
		parameters.put("part", "liveStreamingDetails");
		parameters.put("id", this.streamID);
		parameters.put("key", this.api_key);
		try {
			url = new URL("https://www.googleapis.com/youtube/v3/videos?");
			con = (HttpURLConnection) url.openConnection();
			con.setRequestMethod("GET");

			con.setDoOutput(true);
			DataOutputStream out = new DataOutputStream(con.getOutputStream());
			out.writeBytes(Utilities.getStringParams(parameters));
			out.flush();
			out.close();

			int status = con.getResponseCode();
			System.out.println("status:" + status);

			BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
			String inputLine;
			content = new StringBuffer();
			while ((inputLine = in.readLine()) != null) {
				content.append(inputLine);
			}
			in.close();

		} catch (IOException e) {
			e.printStackTrace();
			return;

		}
		Gson gson = new Gson();
		JsonObject liveChatIdObj = gson.fromJson(content.toString(), JsonObject.class);
		JsonArray items = liveChatIdObj.getAsJsonArray("items");
		if (items.size() == 0) {
			System.out.println("no streams found");
			return;
		}

		this.liveChatId = items.get(0).getAsJsonObject().getAsJsonObject("liveStreamingDetails")
				.get("activeLiveChatId").getAsString();

	}

}
