package qoby.compass_hud.adapter;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.world.entity.Entity;
import qoby.compass_hud.CompassHud;
import qoby.compass_hud.settings.SettingsMenu;

public final class Canvas extends LegacyCanvas {
	private final Font font;

	private Canvas(Font font, int width, double guiScale) {
		super(width, guiScale);
		this.font = font;
	}

	/** Draws the compass for this frame. */
	public static void draw(float partialTick) {
		Minecraft minecraft = Minecraft.getInstance();
		Entity camera = minecraft.getCameraEntity();
		if (camera == null || minecraft.options.hideGui) {
			return;
		}
		Window window = minecraft.window;
		Canvas canvas = new Canvas(minecraft.font, window.getWidth(), window.getGuiScale());
		canvas.begin();
		CompassHud.render(canvas, camera.getViewYRot(partialTick));
		canvas.end();
	}

	/** Draws the settings menu and tells it where the mouse is, given in GUI pixels. */
	static void drawSettings(SettingsMenu menu, int mouseX, int mouseY, boolean mouseDown) {
		Minecraft minecraft = Minecraft.getInstance();
		Window window = minecraft.window;
		double guiScale = window.getGuiScale();
		Canvas canvas = new Canvas(minecraft.font, window.getWidth(), guiScale);
		canvas.begin();
		menu.render(canvas, window.getHeight(), (int) (mouseX * guiScale), (int) (mouseY * guiScale), mouseDown);
		canvas.end();
	}

	@Override
	public int textWidth(String text) {
		return font.width(text);
	}

	@Override
	void drawText(String text, int color, boolean shadow) {
		if (shadow) {
			font.drawShadow(text, 0, 0, color);
		} else {
			font.draw(text, 0, 0, color);
		}
	}
}
