package qoby.compass_hud.adapter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.Entity;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import qoby.compass_hud.CompassHud;
import qoby.compass_hud.GameAdapter;

import java.io.File;

/** 1.9 - 1.12.2. */
public final class Adapter implements GameAdapter {
	public Adapter() {
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public File gameDirectory() {
		return Minecraft.getMinecraft().gameDir;
	}

	@Override
	public Object settingsScreen(Object parent) {
		return new SettingsScreen((GuiScreen) parent);
	}

	@SubscribeEvent
	public void onRender(RenderGameOverlayEvent.Post event) {
		Minecraft minecraft = Minecraft.getMinecraft();
		Entity camera = minecraft.getRenderViewEntity();
		if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || camera == null || minecraft.gameSettings.hideGUI) {
			return;
		}
		float yaw = camera.prevRotationYaw + (camera.rotationYaw - camera.prevRotationYaw) * event.getPartialTicks();
		Canvas canvas = new Canvas(minecraft, event.getResolution().getScaleFactor());
		canvas.begin();
		CompassHud.render(canvas, yaw);
		canvas.end();
	}
}
