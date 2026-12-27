package qoby.compass_hud;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import qoby.compass_hud.hud.Compass;
import qoby.compass_hud.hud.CompassConfig;
import qoby.compass_hud.hud.HudCanvas;
import qoby.compass_hud.hud.Marker;
import qoby.compass_hud.platform.Platform;
import qoby.compass_hud.platform.Target;
import qoby.compass_hud.settings.SettingsMenu;
import qoby.compass_hud.waypoint.View;
import qoby.compass_hud.waypoint.Waypoint;
import qoby.compass_hud.waypoint.WaypointFile;
import qoby.compass_hud.waypoint.WaypointMenu;
import qoby.compass_hud.waypoint.Waypoints;

import java.io.File;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public final class CompassHud {
	public static final String MOD_ID = "compass_hud";
	public static final Logger LOGGER = LogManager.getLogger("Compass HUD");

	private static GameAdapter adapter;
	private static ConfigFile config;
	private static final Waypoints WAYPOINTS = new Waypoints();
	private static double heading;
	private static List<Marker> markers = Collections.emptyList();
	private static View view;
	private static final KeyPresses KEYS = new KeyPresses();
	private static final ControlsSync CONTROLS = new ControlsSync();
	private static int bossBarShift;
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
	 * @param partialTick how far this frame is between two game ticks
	 */
	public static void render(HudCanvas canvas, float yaw, float partialTick) {
		if (adapter == null) {
			return;
		}
		if (!drawn) {
			drawn = true;
			LOGGER.info("Drawing the compass");
		}
		heading = yaw + 180.0;
		CompassConfig config = config().get();
		Set<ModKey> pressed = KEYS.next(adapter, config());
		if (adapter.isScreenOpen()) {
			pressed.clear();
		}
		toggle(pressed, config);
		waypoints(canvas, config, partialTick, pressed.contains(ModKey.WAYPOINT));
		Compass.render(canvas, heading, config, markers);
		bossBarShift = Compass.bossBarShift(canvas, config);
	}

	/** How many GUI pixels further down the game has to draw its boss bars, to make room for the compass. */
	public static int bossBarShift() {
		return bossBarShift;
	}

	/** Called by the adapter every game tick, in menus too. */
	public static void tick() {
		if (adapter != null && !adapter.isLoading()) {
			CONTROLS.sync(adapter, config());
			Object language = adapter.language();
			if (language != null) {
				Internals.titleSection(language);
			}
		}
	}

	/** Called by the adapter once a frame, with what the game drew the world with. */
	public static void worldDrawn(View view) {
		CompassHud.view = view;
	}

	/** Called by the adapter for every key and button press, so quick ones between two frames count too. */
	public static void pressed(String key) {
		KEYS.add(key);
	}

	private static void toggle(Set<ModKey> pressed, CompassConfig config) {
		if (pressed.contains(ModKey.TOGGLE_COMPASS)) {
			config.enabled = !config.enabled;
			config().save();
		}
		if (pressed.contains(ModKey.TOGGLE_WAYPOINTS)) {
			config.waypoints = !config.waypoints;
			config().save();
		}
	}

	private static void waypoints(HudCanvas canvas, CompassConfig config, float partialTick, boolean keyPressed) {
		WAYPOINTS.enter(adapter.session(), CompassHud::waypointFile);
		if (!adapter.isScreenOpen()) {
			WAYPOINTS.saveEdits();
		}
		adapter.captureView();
		if (view == null || !config.waypoints) {
			markers = Collections.emptyList();
			return;
		}
		String dimension = adapter.dimension();
		if (keyPressed) {
			waypointKeyPressed(canvas, config, adapter.lookingAt(partialTick), dimension);
		}
		WAYPOINTS.render(canvas, view, dimension, config);
		markers = WAYPOINTS.markers(view, dimension);
	}

	/** Null on a server that has no address, like a recording being played back. */
	private static WaypointFile waypointFile() {
		File world = adapter.worldFolder();
		if (world != null) {
			return WaypointFile.ofWorld(world);
		}
		String address = adapter.serverAddress();
		return address == null ? null
				: WaypointFile.ofServer(adapter.gameDirectory(), address, adapter.serverName());
	}

	/** Places a waypoint, or opens the menu of the one the player is aiming at. */
	private static void waypointKeyPressed(HudCanvas canvas, CompassConfig config,
			qoby.compass_hud.waypoint.Target target, String dimension) {
		Waypoint aimed = WAYPOINTS.aimedAt(canvas, view, target, dimension, config);
		if (aimed == null) {
			WAYPOINTS.place(target, dimension);
			adapter.playWaypointSound(true);
		} else {
			adapter.openMenu(new WaypointMenu(aimed, WAYPOINTS::edited, () -> delete(aimed)));
		}
	}

	private static void delete(Waypoint waypoint) {
		WAYPOINTS.remove(waypoint);
		adapter.playWaypointSound(false);
	}

	/** The settings menu for a new screen. Its preview covers the real compass exactly. */
	public static SettingsMenu settings() {
		return new SettingsMenu(config(), adapter, heading, markers);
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
