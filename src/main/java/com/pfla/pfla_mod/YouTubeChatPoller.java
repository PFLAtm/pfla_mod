package com.pfla.pfla_mod;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mumfrey.liteloader.core.LiteLoader;
import com.pfla.pfla_mod.CommandYT;
import com.pfla.pfla_mod.LiteModPflaMod;

import net.minecraft.client.Minecraft;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

public class YouTubeChatPoller implements Runnable {
	private volatile boolean running = true;
	private LiteModPflaMod mod = LiteModPflaMod.getInstance();
	private Minecraft minecraft = Minecraft.getMinecraft();
	private Gson gson = new Gson();

	@Override
	public void run() {
		while (running) {
			if (!mod.getShowYtMsg()) {
				sleep(1000);
				continue;
			}

			// todo get new chat messages
			String response = "{\"pollingIntervalMillis\":1500,\"nextPageToken\":\"ABC123\",\"items\":[{\"snippet\":{\"publishedAt\":\"2025-12-07T12:44:00.123Z\",\"displayMessage\":\"HelloChat!\"},\"authorDetails\":{\"displayName\":\"User123\"}}]}";
			JsonObject responseObj = gson.fromJson(response, JsonObject.class);
			JsonArray msgArray = gson.fromJson(responseObj.get("items").getAsString(), JsonArray.class);

			String name = msgArray.get(0).getAsJsonObject().getAsJsonObject("snippet")
					.getAsJsonObject("authorDetails").get("displayName").getAsString();
			String content = msgArray.get(0).getAsJsonObject().getAsJsonObject("snippet")
					.get("displayMesssage").getAsString();
			String message = TextFormatting.RED + "[yt]" + TextFormatting.RESET + "<" + name + "> "
					+ content;
			minecraft.addScheduledTask(() -> {
				if (minecraft.player != null) {
					minecraft.player.sendMessage(new TextComponentString(message));
				}
			});
			sleep(2000);
		}
	}

	public void stop() {
		running = false;
	}

	private void sleep(long millis) {
		try {
			Thread.sleep(millis);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}
}
