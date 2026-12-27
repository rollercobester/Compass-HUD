package qoby.compass_hud.adapter;

import qoby.compass_hud.settings.Menu;

/** A menu over the game, which goes on behind it. */
final class OverlayScreen extends MenuScreen {
	OverlayScreen(Menu menu) {
		super(null, menu);
	}

	@Override
	public boolean doesGuiPauseGame() {
		return false;
	}
}
