package qoby.compass_hud.adapter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.common.NeoForge;
import qoby.compass_hud.GameAdapter;

import java.io.File;

/** 1.20.2 - 1.20.4, where NeoForge still replaced the vanilla HUD class. */
public final class Adapter implements GameAdapter {
	public Adapter() {
		NeoForge.EVENT_BUS.register(this);
	}

	@Override
	public File gameDirectory() {
		return Minecraft.getInstance().gameDirectory;
	}

	@Override
	public Object settingsScreen(Object parent) {
		return new SettingsScreen((Screen) parent);
	}

	@SubscribeEvent
	public void onRender(RenderGuiEvent.Post event) {
		Canvas.draw(event.getGuiGraphics(), event.getPartialTick());
	}
}
