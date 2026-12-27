package qoby.compass_hud;

import qoby.compass_hud.settings.Menu;
import qoby.compass_hud.waypoint.Target;

import java.io.File;

/**
 * What the mod needs from one era of Minecraft. Each folder in adapters/ has a class named
 * Adapter implementing this; its constructor hooks up HUD drawing if no mixin does.
 */
public interface GameAdapter extends KeyInput, Controls {
	File gameDirectory();

	/**
	 * A screen showing a new CompassHud.settings(), which goes back to parent when closed.
	 * Both are the game's screen class, which core cannot name.
	 */
	Object settingsScreen(Object parent);

	/** Shows a menu over the game, which goes on behind it. */
	void openMenu(Menu menu);

	/** True while any screen is open, chat included. */
	boolean isScreenOpen();

	/** True while the game is still starting or reloading, when it may read its options again. */
	default boolean isLoading() {
		return false;
	}

	/** The game's texts, for versions where the title of a section in Controls has to be one of them. */
	default Object language() {
		return null;
	}

	/** An object that is replaced whenever the player joins a world or server. */
	Object session();

	/** The save folder of the singleplayer world the player is in. Null on a server. */
	File worldFolder();

	/** As in the server list. Null if there is none. */
	String serverAddress();

	/** As in the server list. Only asked for if there is an address. */
	String serverName();

	/** Named by the methods in Dimension. */
	String dimension();

	/** Called before each time the HUD is drawn, for versions that do not call CompassHud.worldDrawn earlier. */
	default void captureView() {
	}

	/**
	 * Where the player's line of sight ends: on the side of the first block it touches, or in the
	 * air at the end of the render distance.
	 */
	Target lookingAt(float partialTick);

	/** One sound for placing a waypoint and another for clearing it, both only heard by the player. */
	void playWaypointSound(boolean placed);
}
