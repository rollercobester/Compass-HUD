package qoby.compass_hud.adapter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

final class Canvas extends LegacyCanvas {
	private final FontRenderer font;

	Canvas(Minecraft minecraft, double guiScale) {
		super(minecraft.displayWidth, minecraft.displayHeight, guiScale);
		font = minecraft.fontRendererObj;
	}

	@Override
	public int textWidth(String text) {
		return font.getStringWidth(text);
	}

	@Override
	void drawText(String text, int color, boolean shadow) {
		font.drawString(text, 0, 0, color, shadow);
	}
}
