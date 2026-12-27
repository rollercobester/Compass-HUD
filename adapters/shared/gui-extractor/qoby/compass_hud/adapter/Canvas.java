package qoby.compass_hud.adapter;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.Entity;
import qoby.compass_hud.CompassHud;
import qoby.compass_hud.hud.HudCanvas;
import qoby.compass_hud.settings.Menu;

/** 26.1+: GuiGraphics became GuiGraphicsExtractor. Each target's mixin checks whether the HUD is hidden. */
public final class Canvas implements HudCanvas {
	private final GuiGraphicsExtractor graphics;
	private final Font font;
	private final Window window;
	private final double guiScale;

	private Canvas(GuiGraphicsExtractor graphics, Font font, Window window, double guiScale) {
		this.graphics = graphics;
		this.font = font;
		this.window = window;
		this.guiScale = guiScale;
	}

	/** Draws the compass for this frame. */
	public static void draw(GuiGraphicsExtractor graphics, float partialTick) {
		Minecraft minecraft = Minecraft.getInstance();
		Entity camera = minecraft.getCameraEntity();
		if (camera == null) {
			return;
		}
		Window window = minecraft.getWindow();
		double guiScale = window.getGuiScale();
		float toScreenPixels = (float) (1 / guiScale);
		graphics.pose().pushMatrix();
		graphics.pose().scale(toScreenPixels, toScreenPixels);
		CompassHud.render(new Canvas(graphics, minecraft.font, window, guiScale), camera.getViewYRot(partialTick), partialTick);
		graphics.pose().popMatrix();
	}

	/** Draws a menu and tells it where the mouse is, given in GUI pixels. */
	static void drawMenu(GuiGraphicsExtractor graphics, Menu menu, int mouseX, int mouseY, boolean mouseDown) {
		Minecraft minecraft = Minecraft.getInstance();
		Window window = minecraft.getWindow();
		double guiScale = window.getGuiScale();
		float toScreenPixels = (float) (1 / guiScale);
		graphics.pose().pushMatrix();
		graphics.pose().scale(toScreenPixels, toScreenPixels);
		menu.render(new Canvas(graphics, minecraft.font, window, guiScale),
				(int) (mouseX * guiScale), (int) (mouseY * guiScale), mouseDown);
		graphics.pose().popMatrix();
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
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(scale, scale);
		graphics.text(font, text, 0, 0, color, shadow);
		graphics.pose().popMatrix();
	}
}
