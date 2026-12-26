package qoby.compass_hud.adapter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

/** 26.4+: the mouse position moved into the graphics object. */
final class SettingsScreen extends ClickScreen {
	SettingsScreen(Screen parent) {
		super(parent);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		draw(graphics, graphics.mouseX(), graphics.mouseY());
	}
}
