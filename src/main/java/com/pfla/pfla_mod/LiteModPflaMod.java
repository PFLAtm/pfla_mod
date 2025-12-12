package com.pfla.pfla_mod;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.mumfrey.liteloader.Configurable;
import com.mumfrey.liteloader.Tickable;
import com.mumfrey.liteloader.core.LiteLoader;
import com.mumfrey.liteloader.modconfig.ConfigPanel;
import com.mumfrey.liteloader.modconfig.ConfigStrategy;
import com.mumfrey.liteloader.modconfig.ExposableOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.chat.IChatListener;
import net.minecraft.command.CommandHandler;
import net.minecraft.util.text.TextComponentString;
import com.mumfrey.liteloader.LiteMod;

import net.minecraft.util.text.ChatType;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextFormatting;
import java.io.File;
import com.pfla.pfla_mod.YouTubeChatPoller;

@ExposableOptions(strategy = ConfigStrategy.Versioned, filename = "pflamod.json")

public class LiteModPflaMod implements Tickable, Configurable {
	/**
	 * This is our instance of Clock which we will draw every tick
	 */
	// private Clock clock = new Clock(10, 10);
	private static LiteModPflaMod instance;
	private Minecraft minecraft = Minecraft.getMinecraft();

	private boolean msg_send = false;

	/**
	 * This is a keybinding that we will register with the game and use to
	 * toggle the clock
	 * 
	 * Notice that we specify the key name as an *unlocalised* string. The
	 * localisation is provided from the included resource file.
	 */

	@Expose
	@SerializedName("send inventory full message")
	private boolean send_inv_msg = true;

	@Expose
	@SerializedName("striking display")
	private boolean striking_display = true;

	@Expose
	@SerializedName("Message")
	private String message = "";

	@Expose
	@SerializedName("YT Channel ID")
	private String yt_channel_id = "";

	YouTubeChat ytChat = new YouTubeChat();

	private String default_message = "inventory full";

	boolean getSendBool() {
		return this.send_inv_msg;
	}

	void setSendBool(boolean status) {
		this.send_inv_msg = status;
	}

	void setMessage(String newMessage) {
		this.message = newMessage;
	}

	void setDefaultMessage() {
		this.message = this.default_message;
	}

	String getMessage() {
		return this.message;
	}

	boolean getStriking() {
		return this.striking_display;
	}

	void setStriking(boolean status) {
		this.striking_display = status;
	}

	void setYtChannelID(String channelID) {
		this.yt_channel_id = channelID;
	}

	String getYtChannelID() {
		return this.yt_channel_id;
	}

	public static LiteModPflaMod getInstance() {
		return instance;
	}

	// ytChatStuff
	@Expose
	@SerializedName("show YT chat messages")
	private boolean showYtMsg = false;

	private boolean activeYtThread = false;

	void setShowYtMsg(boolean b) {
		this.showYtMsg = b;
		LiteLoader.getInstance().writeConfig(getInstance());
	}

	boolean getShowYtMsg() {
		return this.showYtMsg;
	}

	private YouTubeChatPoller ytPoller;
	private Thread ytThread;

	void setActiveYtThread(boolean b) {
		this.activeYtThread = b;
		if (this.activeYtThread) {
			if (this.ytPoller == null) {
				this.ytPoller = new YouTubeChatPoller();
				this.ytThread = new Thread(this.ytPoller, "yt chat poller");
				this.ytThread.start();
			}
		} else {
			if (this.ytPoller != null) {
				this.ytPoller.stop();
				this.ytPoller = null;
				this.ytThread = null;
			}
		}
	}

	boolean getActiveYtThread() {
		if (this.ytThread == null) {
			this.activeYtThread = false;
		} else {
			this.activeYtThread = true;
		}
		return this.activeYtThread;
	}

	// selfhosted Yggdrasil stuff
	@Expose
	@SerializedName("selfhosted Yggdrasil enabled")
	private boolean selfhostedYggdrasil = false;

	@Expose
	@SerializedName("selfhosted Yggdrasil key path")
	private String selfhostedYggdrasilKeyPath = "";

	public void setSelfhostedYggdrasil(boolean b) {
		this.selfhostedYggdrasil = b;
	}

	public boolean getSelfhostedYggdrasil() {
		return this.selfhostedYggdrasil;
	}

	public void setSelfhostedYggdrasilKeyPath(String s) {
		this.selfhostedYggdrasilKeyPath = s;
	}

	public String getSelfhostedYggdrasilKeyPath() {
		return this.selfhostedYggdrasilKeyPath;
	}

	/**
	 * Default constructor. All LiteMods must have a default constructor. In
	 * general you should do very little in the mod constructor EXCEPT for
	 * initialising any non-game-interfacing components or performing sanity
	 * checking prior to initialisation
	 */
	public LiteModPflaMod() {
		instance = this;
	}

	/**
	 * getName() should be used to return the display name of your mod and MUST
	 * NOT return null
	 * 
	 * @see com.mumfrey.liteloader.LiteMod#getName()
	 */
	@Override
	public String getName() {
		return "pfla mod";
	}

	/**
	 * getVersion() should return the same version string present in the mod
	 * metadata, although this is not a strict requirement.
	 * 
	 * @see com.mumfrey.liteloader.LiteMod#getVersion()
	 */
	@Override
	public String getVersion() {
		return "0.0.0";
	}

	@Override
	public Class<? extends ConfigPanel> getConfigPanelClass() {
		return PflaModConfigPanel.class;
	}

	/**
	 * init() is called very early in the initialisation cycle, before the game
	 * is fully initialised, this means that it is important that your mod does
	 * not interact with the game in any way at this point.
	 * 
	 * @see com.mumfrey.liteloader.LiteMod#init(java.io.File)
	 */
	@Override
	public void init(File configPath) {
		// The key binding declared above won't do anything unless we register
		// it, LiteLoader's Input manager provides a convenience method for this
		// LiteLoader.getInput().registerKeyBinding(LiteModPflaMod.clockKeyBinding);
	}

	/**
	 * upgradeSettings is used to notify a mod that its version-specific
	 * settings are being migrated
	 * 
	 * @see com.mumfrey.liteloader.LiteMod#upgradeSettings(java.lang.String,
	 *      java.io.File, java.io.File)
	 */
	@Override
	public void upgradeSettings(String version, File configPath, File oldConfigPath) {
	}

	@Override
	public void onTick(Minecraft minecraft, float partialTicks, boolean inGame, boolean clock) {
		// The three checks here are critical to ensure that we only draw the
		// clock as part of the "HUD" and don't draw it over active GUI's or
		// other elements
		if (inGame && minecraft.player != null) {
			if (send_inv_msg && minecraft.player.inventory.getFirstEmptyStack() == -1 && !this.msg_send) {
				TextComponentString message = new TextComponentString(this.message);
				if (this.striking_display) {
					message.setStyle(new Style().setColor(TextFormatting.RED).setBold(true));
				}
				minecraft.player.sendMessage(message);
				this.msg_send = true;

				// Our @Expose annotations control what properties get saved,
				// this tells liteloader to actually write properties to disk
				// LiteLoader.getInstance().writeConfig(this);
			} else if (minecraft.player.inventory.getFirstEmptyStack() != -1) {
				this.msg_send = false;
			}
		}
		// Render the clock
		// this.clock.render(minecraft);
	}

}
