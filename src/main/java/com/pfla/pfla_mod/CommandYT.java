package com.pfla.pfla_mod;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import javax.annotation.Nullable;

import com.mumfrey.liteloader.LiteMod;
import com.mumfrey.liteloader.core.LiteLoader;

import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

import com.pfla.pfla_mod.LiteModPflaMod;

public class CommandYT implements ICommand {
	private LiteModPflaMod mod = LiteModPflaMod.getInstance();
	private final List<String> aliases = new ArrayList<>();
	private String commandName = "yt";

	public CommandYT() {
		aliases.add(commandName);
	}

	@Override
	public String getName() {
		return commandName;
	}

	@Override
	public String getUsage(ICommandSender sender) {
		return "/" + commandName + "<on|off|show>";
	}

	@Override
	public List<String> getAliases() {
		return aliases;
	}

	@Override
	public void execute(MinecraftServer server, ICommandSender sender, String[] args) {
		if (args.length == 0) {
			String message = "yt live chat integration\n\n- on: start polling thread\n- off: stop polling thread\n- show: toggle message visibility\n\nThread is currently: "
					+ (mod.getActiveYtThread()
							? TextFormatting.GREEN + "active"
							: TextFormatting.RED + "inactive")
					+ "\nmessages are currently: " + TextFormatting.YELLOW
					+ (mod.getShowYtMsg() ? "visible"
							: "hidden");
			sender.sendMessage(new TextComponentString(message));
			return;
		}

		String action = args[0].toLowerCase();

		switch (action) {
			case "on":
				mod.setActiveYtThread(true);
				sender.sendMessage(new TextComponentString("yt live Chat enabled"));
				break;
			case "off":
				mod.setActiveYtThread(false);
				sender.sendMessage(new TextComponentString("yt live Chat disabled"));
				break;
			case "show":
				mod.setShowYtMsg(!mod.getShowYtMsg());
				sender.sendMessage(new TextComponentString(
						"yt live Chat is " + (mod.getShowYtMsg() ? "no longer hidden"
								: "hidden")));
				break;
			default:
				sender.sendMessage(new TextComponentString("unknown action"));
				return;
		}

	}

	@Override
	public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
		return true;
	}

	@Override
	public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
			@Nullable BlockPos pos) {
		if (args.length == 1) {
			List<String> list = new ArrayList<>();
			list.add("on");
			list.add("off");
			list.add("show");
			return list;
		}
		return Collections.emptyList();
	}

	@Override
	public boolean isUsernameIndex(String[] args, int index) {
		return false;
	}

	@Override
	public int compareTo(ICommand other) {
		return this.getName().compareTo(other.getName());
	}

}
