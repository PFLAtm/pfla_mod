package com.pfla.pfla_mod;

import com.mumfrey.liteloader.Configurable;
import com.mumfrey.liteloader.client.gui.GuiCheckbox;
import com.mumfrey.liteloader.modconfig.AbstractConfigPanel;
import com.mumfrey.liteloader.modconfig.ConfigPanelHost;
import com.mumfrey.liteloader.util.log.LiteLoaderLogger;
import net.minecraft.client.resources.I18n;
import com.mumfrey.liteloader.core.LiteLoader;

/**
 * This is a simple example of adding a config panel to a mod. Your LiteMod
 * class should implement {@link Configurable} and return this class in order to
 * support the settings functionality of the mod panel.
 * 
 * @author Adam Mummery-Smith
 */
public class PflaModConfigPanel extends AbstractConfigPanel {
	// Preserve references to the text field handles so we can read the values
	private ConfigTextField invFullString;
	private ConfigTextField ytChannelId;
	private ConfigTextField selfhostedYggdrasilKeyPath;

	/*
	 * (non-Javadoc)
	 * 
	 * @see com.mumfrey.liteloader.modconfig.ConfigPanel#getPanelTitle()
	 */

	private static LiteModPflaMod mod;

	@Override
	public String getPanelTitle() {
		return I18n.format("pflamod.config.title");
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see com.mumfrey.liteloader.modconfig.AbstractConfigPanel#addOptions(
	 * com.mumfrey.liteloader.modconfig.ConfigPanelHost)
	 */
	@Override
	protected void addOptions(ConfigPanelHost host) {
		this.mod = host.<LiteModPflaMod>getMod();
		this.addLabel(0, 0, 0, 200, 10, 0xFFFFFF, I18n.format("pflamod.config.text_description"));
		this.invFullString = this.addTextField(1, 0, 15, 200, 20).setMaxLength(255);
		// this.addLabel(1, 0, 0, 200, 32, 0xFFFF55,
		// I18n.format("pflamod.config.checkbox_description"));
		// TODO make box for bold and red
		this.addControl(new GuiCheckbox(2, 0, 40, I18n.format("pflamod.config.send.option")),
				new ConfigOptionListener<GuiCheckbox>() {
					@Override
					public void actionPerformed(GuiCheckbox control) {
						control.checked = !control.checked;
						PflaModConfigPanel.mod.setSendBool(control.checked);
					}
				}).checked = PflaModConfigPanel.mod.getSendBool();

		this.addControl(new GuiCheckbox(3, 0, 55, I18n.format("pflamod.config.striking.option")),
				new ConfigOptionListener<GuiCheckbox>() {
					@Override
					public void actionPerformed(GuiCheckbox control) {
						control.checked = !control.checked;
						PflaModConfigPanel.mod.setStriking(control.checked);
					}
				}).checked = PflaModConfigPanel.mod.getStriking();

		this.addLabel(4, 0, 80, 200, 10, 0xFFFFFF, I18n.format("pflamod.config.yt_description"));
		this.ytChannelId = this.addTextField(5, 0, 95, 200, 20).setMaxLength(255);
		this.addLabel(6, 0, 125, 200, 10, 0xFFFFFF,
				I18n.format("pflamod.config.selfhostedYggdrasil_description"));
		this.addControl(new GuiCheckbox(7, 0, 140, I18n.format("pflamod.config.yggdrasil.option")),
				new ConfigOptionListener<GuiCheckbox>() {
					@Override
					public void actionPerformed(GuiCheckbox control) {
						control.checked = !control.checked;
						PflaModConfigPanel.mod.setSelfhostedYggdrasil(control.checked);
					}
				}).checked = PflaModConfigPanel.mod.getSelfhostedYggdrasil();
		this.selfhostedYggdrasilKeyPath = this.addTextField(8, 0, 155, 200, 20).setMaxLength(255);

		this.invFullString.setText(PflaModConfigPanel.mod.getMessage());
		this.ytChannelId.setText("YouTube Channel ID");
		this.selfhostedYggdrasilKeyPath.setText("Path to Yggdrasil Key");
	}

	@Override
	public void onPanelHidden() {
		// This example applies the changes immediately, however you may wish to
		// only save changes when the user clicks "save and close". In which
		// case you should apply your changes here
		String text = this.invFullString.getText();
		// System.out.println(text);
		if (text == null || text.trim().isEmpty()) {
			PflaModConfigPanel.mod.setDefaultMessage();
		} else {
			PflaModConfigPanel.mod.setMessage(this.invFullString.getText());
		}

		String yt_stream_id = this.ytChannelId.getText();

		if (yt_stream_id != null && yt_stream_id != "YouTube Channel ID" && !yt_stream_id.trim().isEmpty()) {

			PflaModConfigPanel.mod.setYtChannelID(this.ytChannelId.getText());
		}

		String yggdrasilKeyPath = this.selfhostedYggdrasilKeyPath.getText();

		if (yggdrasilKeyPath != null && yggdrasilKeyPath != "Path to Yggdrasil Key"
				&& !yggdrasilKeyPath.trim().isEmpty()) {
			PflaModConfigPanel.mod.setSelfhostedYggdrasilKeyPath(this.selfhostedYggdrasilKeyPath.getText());
		}

		LiteLoader.getInstance().writeConfig(PflaModConfigPanel.mod);

		// Code below shows how to read and handle the values out of the text
		// fields, what you do with the values is up to you.

		// LiteLoaderLogger.info("Text field value was %s", this.txtString.getText());

		// if (this.txtNumeric.isValid())
		// {
		// // Prefix 0 on the value since an empty string is valid, this saves
		// // us having to special-case the string being empty. Alternatively
		// // we could disallow empty strings in the validation regex.
		// int intValue = Integer.parseInt("0" + this.txtNumeric.getText());
		// LiteLoaderLogger.info("Numeric field value was %d", intValue);
		// }
		// else
		// {
		// LiteLoaderLogger.info("Numeric field value was not valid!");
		// }
	}
}
