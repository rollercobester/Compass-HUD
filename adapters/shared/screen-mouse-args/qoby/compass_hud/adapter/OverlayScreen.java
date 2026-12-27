package qoby.compass_hud.adapter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import qoby.compass_hud.settings.Menu;

/** A menu over the game, which goes on behind it. */
final class OverlayScreen extends MenuScreen {
	OverlayScreen(Menu menu) {
		super(null, menu);
	}

	/** Only these screens ask for it: the game does not report typed characters otherwise. */
	@Override
	protected void init() {
		minecraft.onTextInputFocusChange(this, true);
	}

	@Override
	public void removed() {
		minecraft.onTextInputFocusChange(this, false);
	}

	/** The game would blur and darken what is behind the menu. */
	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
