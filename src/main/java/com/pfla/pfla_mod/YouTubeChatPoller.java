package com.pfla.pfla_mod;

import java.util.List;
import java.net.Authenticator;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;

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
	private YouTubeChat ytChat;

	@Override
	public void run() {
		this.ytChat = new YouTubeChat();
		if (this.ytChat.authenticate() == 0) {
			minecraft.player.sendMessage(
					new TextComponentString(TextFormatting.GREEN + "yt chat started successfully"));
		}
		while (running) {
			if (!mod.getShowYtMsg()) {
				sleep(1000);
				continue;
			}

			// todo get new chat messages
			// String responseString =
			// "{\"pollingIntervalMillis\":1500,\"nextPageToken\":\"ABC123\",\"items\":[{\"snippet\":{\"publishedAt\":\"2025-12-07T12:44:00.123Z\",\"displayMessage\":\"HelloChat!\"},\"authorDetails\":{\"displayName\":\"User123\"}}]}";

			// LiveChatResponse response = gson.fromJson(responseString,
			// LiveChatResponse.class);
			LiveChatResponse response = this.ytChat.getNextMessages();
			OffsetDateTime now = OffsetDateTime.now();

			for (LiveChatItem item : response.items) {
				OffsetDateTime messageTime = OffsetDateTime.parse(item.snippet.publishedAt);
				if (Duration.between(messageTime, now).getSeconds() < 50) {

					String message = TextFormatting.RED + "[yt]" + TextFormatting.RESET + "<"
							+ item.authorDetails.displayName + "> "
							+ item.snippet.displayMessage;
					minecraft.addScheduledTask(() -> {
						if (minecraft.player != null) {
							minecraft.player.sendMessage(new TextComponentString(message));
						}
					});

					sleep(500);
				}
			}
			sleep(response.pollingIntervalMillis + 1000);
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
