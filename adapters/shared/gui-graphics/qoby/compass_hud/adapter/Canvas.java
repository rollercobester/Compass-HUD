package qoby.compass_hud.adapter;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import qoby.compass_hud.CompassHud;
import qoby.compass_hud.hud.HudCanvas;
import qoby.compass_hud.settings.Menu;

/** 1.20 - 1.21.5: GuiGraphics around a PoseStack. */
public final class Canvas implements HudCanvas {
	private final GuiGraphics graphics;
	private final Font font;
	private final Window window;
	private final double guiScale;

	private Canvas(GuiGraphics graphics, Font font, Window window, double guiScale) {
		this.graphics = graphics;
		this.font = font;
		this.window = window;
		this.guiScale = guiScale;
	}

	/** Draws the compass for this frame. */
	public static void draw(GuiGraphics graphics, float partialTick) {
		Minecraft minecraft = Minecraft.getInstance();
		Entity camera = minecraft.getCameraEntity();
		if (camera == null || minecraft.options.hideGui) {
			return;
		}
		Window window = minecraft.getWindow();
		double guiScale = window.getGuiScale();
		float toScreenPixels = (float) (1 / guiScale);
		graphics.pose().pushPose();
		graphics.pose().scale(toScreenPixels, toScreenPixels, 1);
		CompassHud.render(new Canvas(graphics, minecraft.font, window, guiScale), camera.getViewYRot(partialTick), partialTick);
		graphics.pose().popPose();
	}

	/** Draws a menu and tells it where the mouse is, given in GUI pixels. */
	static void drawMenu(GuiGraphics graphics, Menu menu, int mouseX, int mouseY, boolean mouseDown) {
		Minecraft minecraft = Minecraft.getInstance();
		Window window = minecraft.getWindow();
		double guiScale = window.getGuiScale();
		float toScreenPixels = (float) (1 / guiScale);
		graphics.pose().pushPose();
		graphics.pose().scale(toScreenPixels, toScreenPixels, 1);
		menu.render(new Canvas(graphics, minecraft.font, window, guiScale),
				(int) (mouseX * guiScale), (int) (mouseY * guiScale), mouseDown);
		graphics.pose().popPose();
	}

	@Override
	public int width() {
		return window.getWidth();
	}

	@Override
	public int height() {
		return window.getHeight();
	}

	@Override
	public double guiScale() {
		return guiScale;
	}

	@Override
	public void fill(int left, int top, int right, int bottom, int color) {
		graphics.fill(left, top, right, bottom, color);
	}

	@Override
	public int textWidth(String text) {
		return font.width(text);
	}

	@Override
	public void text(String text, int x, int y, int scale, int color, boolean shadow) {
		graphics.pose().pushPose();
		graphics.pose().translate((float) x, (float) y, 0f);
		graphics.pose().scale(scale, scale, 1);
		graphics.drawString(font, text, 0, 0, color, shadow);
		graphics.pose().popPose();
	}
}
