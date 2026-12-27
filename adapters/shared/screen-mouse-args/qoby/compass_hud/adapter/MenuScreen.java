package qoby.compass_hud.adapter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import qoby.compass_hud.settings.Menu;

/** 26.1 - 26.3. */
class MenuScreen extends ClickScreen {
	MenuScreen(Screen parent, Menu menu) {
		super(parent, menu);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		draw(graphics, mouseX, mouseY);
	}
}
