package qoby.compass_hud.adapter;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.world.entity.Entity;
import qoby.compass_hud.CompassHud;
import qoby.compass_hud.hud.HudCanvas;
import qoby.compass_hud.settings.Menu;

/** 1.16 - 1.19.4: drawing takes a PoseStack. */
public final class Canvas implements HudCanvas {
	private final PoseStack graphics;
	private final Font font;
	private final Window window;
	private final double guiScale;

	private Canvas(PoseStack graphics, Font font, Window window, double guiScale) {
		this.graphics = graphics;
		this.font = font;
		this.window = window;
		this.guiScale = guiScale;
	}

	/** Draws the compass for this frame. */
	public static void draw(PoseStack graphics, float partialTick) {
		Minecraft minecraft = Minecraft.getInstance();
		Entity camera = minecraft.getCameraEntity();
		if (camera == null || minecraft.options.hideGui) {
			return;
		}
		Window window = minecraft.getWindow();
		double guiScale = window.getGuiScale();
		float toScreenPixels = (float) (1 / guiScale);
		graphics.pushPose();
		graphics.scale(toScreenPixels, toScreenPixels, 1);
		CompassHud.render(new Canvas(graphics, minecraft.font, window, guiScale), camera.getViewYRot(partialTick), partialTick);
		graphics.popPose();
	}

	/** Draws a menu and tells it where the mouse is, given in GUI pixels. */
	static void drawMenu(PoseStack graphics, Menu menu, int mouseX, int mouseY, boolean mouseDown) {
		Minecraft minecraft = Minecraft.getInstance();
		Window window = minecraft.getWindow();
		double guiScale = window.getGuiScale();
		float toScreenPixels = (float) (1 / guiScale);
		graphics.pushPose();
		graphics.scale(toScreenPixels, toScreenPixels, 1);
		menu.render(new Canvas(graphics, minecraft.font, window, guiScale),
				(int) (mouseX * guiScale), (int) (mouseY * guiScale), mouseDown);
		graphics.popPose();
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
		GuiComponent.fill(graphics, left, top, right, bottom, color);
	}

	@Override
	public int textWidth(String text) {
		return font.width(text);
	}

	@Override
	public void text(String text, int x, int y, int scale, int color, boolean shadow) {
		graphics.pushPose();
		graphics.translate(x, y, 0);
		graphics.scale(scale, scale, 1);
		if (shadow) {
			font.drawShadow(graphics, text, 0, 0, color);
		} else {
			font.draw(graphics, text, 0, 0, color);
		}
		graphics.popPose();
	}
}
