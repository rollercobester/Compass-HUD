package qoby.compass_hud.settings;

import qoby.compass_hud.ConfigFile;
import qoby.compass_hud.KeyInput;
import qoby.compass_hud.ModKey;
import qoby.compass_hud.hud.Compass;
import qoby.compass_hud.hud.CompassConfig;
import qoby.compass_hud.hud.Marker;

import java.util.Collections;
import java.util.List;

/** Everything about the compass, with a preview of it. */
public final class SettingsMenu extends Menu {
	private static final int BACKDROP = 0xC0101010;
	private static final int FILLED = 0xFF4A5A6A;
	/** GUI pixels down from the middle, to leave room for the compass. */
	private static final int SHIFT = 12;
	/** Tighter than usual, to fit under the compass on the smallest screen. */
	private static final int GAP = 2;

	private final ConfigFile file;
	private final KeyInput input;
	private final double heading;
	private final List<Marker> markers;

	private CompassConfig config;
	private boolean changed;
	/** Waiting for what this key becomes, and for everything to be released before that. Null if not. */
	private ModKey choosing;
	private boolean released;

	/**
	 * @param heading what the preview faces
	 * @param markers the waypoints in the preview
	 */
	public SettingsMenu(ConfigFile file, KeyInput input, double heading, List<Marker> markers) {
		this.file = file;
		this.input = input;
		this.markers = markers;
		this.heading = heading;
	}

	@Override
	protected void draw() {
		config = file.get();
		if (choosing != null) {
			clicked = false;
			chooseKey();
		}
		if (!mouseDown && changed) {
			changed = false;
			file.save();
		}

		int height = canvas.height();
		canvas.fill(0, 0, canvas.width(), height, BACKDROP);

		int width = COLUMN * scale;
		int rowHeight = ROW * scale;
		int pitch = (ROW + GAP) * scale;
		int x = (canvas.width() - width) / 2;
		int y = (height - pitch * (Setting.SLIDERS.size() + ModKey.values().length + 2)) / 2 + SHIFT * scale;
		int half = (width - GAP * scale) / 2;
		for (int i = 0; i < Setting.TOGGLES.size(); i++) {
			Setting setting = Setting.TOGGLES.get(i);
			if (button(setting.label(config), i == 0 ? x : x + width - half, y, half, rowHeight)) {
				setting.flip(config);
				changed = true;
			}
		}
		y += pitch;
		for (Setting setting : Setting.SLIDERS) {
			if (drags(setting, x, y, width, rowHeight)) {
				setting.setPosition(config, mouseAlong(x, width));
				changed = true;
			}
			slider(setting, setting.label(config), setting.position(config), FILLED, x, y, width, rowHeight);
			y += pitch;
		}
		for (ModKey key : ModKey.values()) {
			String name = choosing == key ? "press a key" : KeyNames.pretty(key.in(config));
			if (button((key == ModKey.WAYPOINT ? "Waypoint key" : key.label) + ": " + name, x, y, width, rowHeight)) {
				choosing = key;
				released = false;
			}
			y += pitch;
		}
		if (button("Reset", x, y, half, rowHeight)) {
			file.reset();
			config = file.get();
		}
		if (button("Done", x + width - half, y, half, rowHeight)) {
			close();
		}
		Compass.render(canvas, heading, config, config.waypoints ? markers : Collections.emptyList());
	}

	/** Left click and Escape keep the old key; the game already closes the screen on Escape. */
	private void chooseKey() {
		String key = input.anyDown();
		if (key == null) {
			released = true;
		} else if (released) {
			if (!key.equals("key.mouse.left") && !key.equals("key.keyboard.escape")) {
				choosing.set(config, key);
				file.save();
			}
			choosing = null;
		}
	}
}
