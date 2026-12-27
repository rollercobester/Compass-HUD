package qoby.compass_hud.adapter;

import net.minecraft.client.Minecraft;
import qoby.compass_hud.settings.Menu;

/** A menu over the game, which goes on behind it. */
final class OverlayScreen extends MenuScreen {
	private OverlayScreen(Menu menu) {
		super(null, menu);
	}

	static void open(Menu menu) {
		Minecraft.getInstance().setScreen(new OverlayScreen(menu));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
