package com.pfla.pfla_mod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.util.text.TextComponentString;

@Mixin(GuiChat.class)
public class MixinGuiChat {
	private Minecraft minecraft = Minecraft.getMinecraft();

	@Inject(method = "sendChatMessage", at = @At("HEAD"), cancellable = true)
	private void onSendChatMessage(String message, CallbackInfo ci) {
		if (message.toLowerCase().startsWith("/yt")) {
			minecraft.player.sendMessage(new TextComponentString("hello"));
			ci.cancel();
		}
	}
}
