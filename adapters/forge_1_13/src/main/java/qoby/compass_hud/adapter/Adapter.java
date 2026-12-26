package qoby.compass_hud.adapter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import qoby.compass_hud.GameAdapter;

import java.io.File;

/** 1.13 - 1.15.2. Compiled for 1.14.4, using only names that 1.13.2 and 1.15.2 share. */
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
	public void onRender(RenderGameOverlayEvent.Post event) {
		if (event.getType() == RenderGameOverlayEvent.ElementType.ALL) {
			Canvas.draw(event.getPartialTicks());
		}
	}
}
