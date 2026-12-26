package qoby.compass_hud.adapter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import qoby.compass_hud.GameAdapter;

import java.io.File;

/** Drawing is hooked up by HudMixin. */
public final class Adapter implements GameAdapter {
	@Override
	public File gameDirectory() {
		return Minecraft.getInstance().gameDirectory;
	}

	@Override
	public Object settingsScreen(Object parent) {
		return new SettingsScreen((Screen) parent);
	}

	static void open(Screen screen) {
		Minecraft.getInstance().gui.setScreen(screen);
	}
}
