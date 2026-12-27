package qoby.compass_hud;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ControlsSyncTest {
	private static final class Screen implements Controls {
		String key = "key.mouse.middle";
		final Map<ModKey, String> toggles = new EnumMap<>(ModKey.class);

		@Override
		public String controlsKey(ModKey key) {
			return key == ModKey.WAYPOINT ? this.key : toggles.getOrDefault(key, NOT_SET);
		}

		@Override
		public void setControlsKey(ModKey key, String name) {
			if (key != ModKey.WAYPOINT) {
				toggles.put(key, name);
			} else if (!name.contains("nonsense")) {
				this.key = name;
			}
		}
	}

	@TempDir
	File directory;
	private final Screen controls = new Screen();
	private final ControlsSync sync = new ControlsSync();

	private ConfigFile file(String key) {
		ConfigFile file = new ConfigFile(new File(directory, "compass-hud.json"));
		file.get().waypointKey = key;
		file.save();
		return file;
	}

	@Test
	void savedKeyWinsAtTheStart() {
		ConfigFile file = file("key.keyboard.b");
		sync.sync(controls, file);
		assertEquals("key.keyboard.b", controls.key);
		assertEquals("key.keyboard.b", file.get().waypointKey);
	}

	@Test
	void followsWhicheverSideChanged() {
		ConfigFile file = file("key.mouse.middle");
		sync.sync(controls, file);
		controls.key = "key.keyboard.g";
		sync.sync(controls, file);
		assertEquals("key.keyboard.g", file.get().waypointKey);
		assertEquals("key.keyboard.g", new ConfigFile(new File(directory, "compass-hud.json")).get().waypointKey);
		file.get().waypointKey = "key.mouse.4";
		sync.sync(controls, file);
		assertEquals("key.mouse.4", controls.key);
		controls.key = Controls.NOT_SET;
		sync.sync(controls, file);
		assertEquals(Controls.NOT_SET, file.get().waypointKey);
	}

	@Test
	void keysTheGameDoesNotKnowAreLeftAlone() {
		ConfigFile file = file("nonsense");
		sync.sync(controls, file);
		sync.sync(controls, file);
		assertEquals("key.mouse.middle", controls.key);
		assertEquals("nonsense", file.get().waypointKey);
	}

	@Test
	void eachKeyIsKeptOnItsOwn() {
		ConfigFile file = file("key.mouse.middle");
		sync.sync(controls, file);
		assertEquals(Controls.NOT_SET, controls.controlsKey(ModKey.TOGGLE_COMPASS));
		controls.toggles.put(ModKey.TOGGLE_WAYPOINTS, "key.keyboard.j");
		file.get().toggleCompassKey = "key.keyboard.h";
		sync.sync(controls, file);
		assertEquals("key.keyboard.j", file.get().toggleWaypointsKey);
		assertEquals("key.keyboard.h", controls.controlsKey(ModKey.TOGGLE_COMPASS));
		assertEquals("key.mouse.middle", controls.key);
	}
}
