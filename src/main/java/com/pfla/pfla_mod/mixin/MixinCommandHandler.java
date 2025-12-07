package com.pfla.pfla_mod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.command.CommandHandler;

import com.mumfrey.liteloader.core.LiteLoader;
import com.pfla.pfla_mod.CommandYT;

@Mixin(CommandHandler.class)
public class MixinCommandHandler {

	@Inject(method = "<init>", at = @At("RETURN"))
	public void onInit(CallbackInfo ci) {
		((CommandHandler) (Object) this).registerCommand(new CommandYT());
	}
}
