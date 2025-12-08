package com.pfla.pfla_mod;

import java.awt.TextComponent;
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

import net.minecraft.client.Minecraft;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

public class YouTubeChat {

	String api_key;
	String channelID;
	String streamID;
	String liveChatID;
	String nextPageToken;
	Gson gson;
	LiteModPflaMod mod;
	Minecraft minecraft = Minecraft.getMinecraft();

	public YouTubeChat() {
		this.nextPageToken = null;
		this.gson = new Gson();
		this.mod = LiteModPflaMod.getInstance();
	}

	public int authenticate() {
		System.out.println("OOOOOOOOOOOOOOOOOOOOOOOOOOOOOO:" + this.channelID);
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
				minecraft.player.sendMessage(new TextComponentString(TextFormatting.RED
						+ "yt thread crashed in auth phase\n" + TextFormatting.RED
						+ "check logs lazy ass"));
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
			minecraft.player.sendMessage(new TextComponentString(TextFormatting.RED
					+ "yt thread crashed in auth phase\n" + TextFormatting.RED
					+ "check logs lazy ass"));
			return 1;
		}
		this.channelID = mod.getYtChannelID();
		return this.getStreamID() + this.getLiveChatID();
	}

	public int getStreamID() {
		URL url;
		HttpURLConnection con;
		StringBuffer content;

		try {
			url = new URL("https://www.googleapis.com/youtube/v3/search?part=snippet&channelId="
					+ this.channelID + "&type=video&eventType=live&key=" + this.api_key);
			con = (HttpURLConnection) url.openConnection();
			con.setRequestMethod("GET");
			con.setRequestProperty("User-Agent",
					"Mozilla/5.0 (X11; Linux x86_64; rv:118.0) Gecko/20100101 Firefox/118.0");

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
			minecraft.player.sendMessage(new TextComponentString(TextFormatting.RED
					+ "yt thread crashed in getStreamId phase\n" + TextFormatting.RED
					+ "check logs lazy ass"));
			mod.setActiveYtThread(false);
			return 1;

		}
		JsonObject searchObject = this.gson.fromJson(content.toString(), JsonObject.class);
		JsonArray itemArray = searchObject.getAsJsonArray("items");
		if (itemArray.size() == 0) {
			System.out.println("no Streams active");

			return 0;
		}
		this.streamID = itemArray.get(0).getAsJsonObject().getAsJsonObject("id").get("videoId").getAsString();
		return 0;
	}

	public int getLiveChatID() {
		URL url;
		HttpURLConnection con;
		StringBuffer content;

		try {
			// url = new URL("https://www.googleapis.com/youtube/v3/videos");
			url = new URL("https://www.googleapis.com/youtube/v3/videos?part=liveStreamingDetails&id="
					+ this.streamID + "&key="
					+ this.api_key);
			con = (HttpURLConnection) url.openConnection();
			con.setRequestMethod("GET");
			con.setRequestProperty("User-Agent",
					"Mozilla/5.0 (X11; Linux x86_64; rv:118.0) Gecko/20100101 Firefox/118.0");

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
			minecraft.player.sendMessage(new TextComponentString(TextFormatting.RED
					+ "yt thread crashed in getLiveChatId phase (prob wrong channel id)\n"
					+ TextFormatting.RED
					+ "check logs lazy ass"));
			mod.setActiveYtThread(false);
			return 1;

		}
		JsonObject liveChatIdObj = this.gson.fromJson(content.toString(), JsonObject.class);
		JsonArray items = liveChatIdObj.getAsJsonArray("items");
		if (items.size() == 0) {
			System.out.println("no streams found");

			return 0;
		}

		this.liveChatID = items.get(0).getAsJsonObject().getAsJsonObject("liveStreamingDetails")
				.get("activeLiveChatId").getAsString();
		return 0;

	}

	public LiveChatResponse getNextMessages() {
		URL url;
		HttpURLConnection con;
		StringBuffer content;
		try {
			url = new URL("https://www.googleapis.com/youtube/v3/liveChat/messages?liveChatId="
					+ this.liveChatID + "&part=snippet,authorDetails&key=" + this.api_key
					+ (this.nextPageToken != null ? ("&pageToken=" + this.nextPageToken) : ""));
			con = (HttpURLConnection) url.openConnection();
			con.setRequestMethod("GET");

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
			mod.setActiveYtThread(false);
			minecraft.player.sendMessage(new TextComponentString(TextFormatting.RED
					+ "yt thread crashed in getNextMessage phase\n" + TextFormatting.RED
					+ "check logs lazy ass"));
			return null;

		}
		LiveChatResponse response = this.gson.fromJson(content.toString(), LiveChatResponse.class);
		this.nextPageToken = response.nextPageToken;
		return response;

	}

}
