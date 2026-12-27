package qoby.compass_hud;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KeyPressesTest {
	private static final Set<ModKey> NONE = EnumSet.noneOf(ModKey.class);

	@TempDir
	File directory;
	private ConfigFile file;
	private String held = "";
	private final KeyInput input = new KeyInput() {
		@Override
		public boolean isDown(String key) {
			return key.equals(held);
		}

		@Override
		public String anyDown() {
			return held;
		}
	};
	private final KeyPresses keys = new KeyPresses();

	@BeforeEach
	void open() {
		file = new ConfigFile(new File(directory, "compass-hud.json"));
	}

	@Test
	void holdingAKeyCountsOnce() {
		file.get().toggleCompassKey = "key.keyboard.h";
		held = "key.keyboard.h";
		assertEquals(EnumSet.of(ModKey.TOGGLE_COMPASS), keys.next(input, file));
		assertEquals(NONE, keys.next(input, file));
		held = "";
		assertEquals(NONE, keys.next(input, file));
		held = "key.keyboard.h";
		assertEquals(EnumSet.of(ModKey.TOGGLE_COMPASS), keys.next(input, file));
	}

	@Test
	void aQuickPressReachesEverythingOnTheSameKey() {
		file.get().toggleCompassKey = "key.keyboard.h";
		file.get().toggleWaypointsKey = "key.keyboard.h";
		keys.add("key.keyboard.h");
		assertEquals(EnumSet.of(ModKey.TOGGLE_COMPASS, ModKey.TOGGLE_WAYPOINTS), keys.next(input, file));
		assertEquals(NONE, keys.next(input, file));
	}

	@Test
	void keysThatAreNotSetDoNothing() {
		assertEquals(Controls.NOT_SET, file.get().toggleCompassKey);
		assertEquals(Controls.NOT_SET, file.get().toggleWaypointsKey);
		held = Controls.NOT_SET;
		keys.add(Controls.NOT_SET);
		assertEquals(NONE, keys.next(input, file));
	}
}
