package com.pfla.pfla_mod;

import com.mumfrey.liteloader.core.LiteLoader;
import com.pfla.pfla_mod.CommandYT;
import com.pfla.pfla_mod.LiteModPflaMod;

import net.minecraft.client.Minecraft;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

public class YouTubeChatPoller implements Runnable {
	private volatile boolean running = true;
	private LiteModPflaMod mod = LiteLoader.getInstance().getMod(LiteModPflaMod.class);
	private Minecraft minecraft = Minecraft.getMinecraft();

	@Override
	public void run() {
		while (running) {
			if (!mod.getShowYtMsg()) {
				sleep(1000);
				continue;
			}

			// todo get new chat messages
			String message = "hello";
			minecraft.addScheduledTask(() -> {
				if (minecraft.player != null) {
					minecraft.player.sendMessage(new TextComponentString(
							TextFormatting.RED + "[yt]" + TextFormatting.RESET + message));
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
