package qoby.compass_hud.adapter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import qoby.compass_hud.settings.Menu;

/** 26.4+: the mouse position moved into the graphics object. */
class MenuScreen extends ClickScreen {
	MenuScreen(Screen parent, Menu menu) {
		super(parent, menu);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		draw(graphics, graphics.mouseX(), graphics.mouseY());
	}
}
