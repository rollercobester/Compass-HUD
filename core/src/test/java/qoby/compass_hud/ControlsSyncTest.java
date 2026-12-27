package qoby.compass_hud;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ControlsSyncTest {
	private static final class Controls implements ControlsKey {
		String key = "key.mouse.middle";

		@Override
		public String controlsKey() {
			return key;
		}

		@Override
		public void setControlsKey(String key) {
			if (!key.contains("nonsense")) {
				this.key = key;
			}
		}
	}

	@TempDir
	File directory;
	private final Controls controls = new Controls();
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
		controls.key = ControlsKey.NOT_SET;
		sync.sync(controls, file);
		assertEquals(ControlsKey.NOT_SET, file.get().waypointKey);
	}

	@Test
	void keysTheGameDoesNotKnowAreLeftAlone() {
		ConfigFile file = file("nonsense");
		sync.sync(controls, file);
		sync.sync(controls, file);
		assertEquals("key.mouse.middle", controls.key);
		assertEquals("nonsense", file.get().waypointKey);
	}
}
