package qoby.compass_hud.adapter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import qoby.compass_hud.settings.Menu;

/** A menu over the game, which goes on behind it. */
final class OverlayScreen extends MenuScreen {
	private OverlayScreen(Menu menu) {
		super(null, menu);
	}

	static void open(Menu menu) {
		Minecraft.getInstance().setScreen(new OverlayScreen(menu));
	}

	/** From 1.21.6 the game blurs and darkens what is behind a screen by itself. */
	public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
