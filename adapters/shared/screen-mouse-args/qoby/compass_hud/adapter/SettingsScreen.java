package qoby.compass_hud.adapter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

/** 26.1 - 26.3. */
final class SettingsScreen extends ClickScreen {
	SettingsScreen(Screen parent) {
		super(parent);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		draw(graphics, mouseX, mouseY);
	}
}
