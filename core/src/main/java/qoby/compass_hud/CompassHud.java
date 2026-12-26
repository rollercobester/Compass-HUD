package qoby.compass_hud;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import qoby.compass_hud.hud.Compass;
import qoby.compass_hud.hud.HudCanvas;
import qoby.compass_hud.platform.Platform;
import qoby.compass_hud.platform.Target;
import qoby.compass_hud.settings.SettingsMenu;

import java.io.File;

public final class CompassHud {
	public static final String MOD_ID = "compass_hud";
	public static final Logger LOGGER = LogManager.getLogger("Compass HUD");

	private static GameAdapter adapter;
	private static ConfigFile config;
	private static double heading;
	private static boolean drawn;

	private CompassHud() {
	}

	/** Called once by the running loader's entrypoint. False if there is nothing to do here. */
	public static boolean start() {
		Platform platform = Platform.current();
		if (!platform.isClient()) {
			return false;
		}
		Target target = Target.current();
		if (target == null) {
			LOGGER.error("No adapter for Minecraft {} on {}", platform.minecraftVersion(), platform.id);
			return false;
		}
		try {
			adapter = (GameAdapter) Class.forName("qoby.compass_hud.adapter." + target.id + ".Adapter")
					.getConstructor().newInstance();
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Unable to start the " + target.id + " adapter", e);
		}
		LOGGER.info("Using the {} adapter for Minecraft {} on {}", target.id, platform.minecraftVersion(), platform.id);
		return true;
	}

	/**
	 * Called by the adapter every frame the HUD is visible.
	 *
	 * @param yaw Minecraft's yaw, where 0 is south and 90 is west
	 */
	public static void render(HudCanvas canvas, float yaw) {
		if (adapter == null) {
			return;
		}
		if (!drawn) {
			drawn = true;
			LOGGER.info("Drawing the compass");
		}
		heading = yaw + 180.0;
		Compass.render(canvas, heading, config().get());
	}

	/** The settings menu for a new screen. Its preview covers the real compass exactly. */
	public static SettingsMenu settings() {
		return new SettingsMenu(config(), heading);
	}

	/** Called by the loader's mod list. Takes and returns the game's screen class. */
	public static Object settingsScreen(Object parent) {
		return adapter == null ? parent : adapter.settingsScreen(parent);
	}

	private static ConfigFile config() {
		if (config == null) {
			config = new ConfigFile(new File(adapter.gameDirectory(), "config/compass-hud.json"));
		}
		return config;
	}
}
