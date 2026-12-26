package qoby.compass_hud;

import java.io.File;

/**
 * What the mod needs from one era of Minecraft. Each folder in adapters/ has a class named
 * Adapter implementing this; its constructor hooks up HUD drawing if no mixin does.
 */
public interface GameAdapter {
	File gameDirectory();

	/**
	 * A screen showing a new CompassHud.settings(), which goes back to parent when closed.
	 * Both are the game's screen class, which core cannot name.
	 */
	Object settingsScreen(Object parent);
}
