package qoby.compass_hud;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Which of the mod's keys went down since the last frame. */
final class KeyPresses {
	private final RecentPresses recent = new RecentPresses();
	private final Set<ModKey> down = EnumSet.noneOf(ModKey.class);

	/** Called for every press, so quick ones between two frames count too. */
	void add(String name) {
		recent.add(name);
	}

	Set<ModKey> next(KeyInput input, ConfigFile file) {
		Set<ModKey> pressed = EnumSet.noneOf(ModKey.class);
		// Asked once for each name, so one key can do two things.
		Map<String, Boolean> held = new HashMap<>();
		for (ModKey key : ModKey.values()) {
			String name = key.in(file.get());
			boolean isDown = !name.equals(Controls.NOT_SET)
					&& held.computeIfAbsent(name, n -> recent.take(n) | input.isDown(n));
			if (!isDown) {
				down.remove(key);
			} else if (down.add(key)) {
				pressed.add(key);
			}
		}
		return pressed;
	}
}
