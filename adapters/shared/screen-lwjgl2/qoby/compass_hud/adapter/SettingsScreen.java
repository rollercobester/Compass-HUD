package qoby.compass_hud.adapter;

import net.minecraft.client.gui.GuiScreen;
import qoby.compass_hud.CompassHud;

/** Forge 1.7.10 - 1.11.2 makes this itself, so the class and constructor are public. */
public final class SettingsScreen extends MenuScreen {
	public SettingsScreen(GuiScreen parent) {
		super(parent, CompassHud.settings());
	}
}
