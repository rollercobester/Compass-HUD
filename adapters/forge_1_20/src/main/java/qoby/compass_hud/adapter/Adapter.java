package qoby.compass_hud.adapter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import qoby.compass_hud.GameAdapter;

import java.io.File;

/** 1.20 - 1.20.4. */
public final class Adapter implements GameAdapter {
	public Adapter() {
		MinecraftForge.EVENT_BUS.register(this);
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
