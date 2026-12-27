package qoby.compass_hud;

import java.util.EnumMap;
import java.util.Map;

/** Keeps the keys the same in Minecraft's Controls and in the mod's settings. */
final class ControlsSync {
	/** What each side had last time, so whichever changed since is the one to follow. */
	private final Map<ModKey, String> inControls = new EnumMap<>(ModKey.class);
	private final Map<ModKey, String> inConfig = new EnumMap<>(ModKey.class);

	void sync(Controls controls, ConfigFile file) {
		for (ModKey key : ModKey.values()) {
			String shown = controls.controlsKey(key);
			String saved = key.in(file.get());
			if (inControls.containsKey(key) && !shown.equals(inControls.get(key))) {
				key.set(file.get(), shown);
				file.save();
			} else if (!saved.equals(inConfig.get(key))) {
				controls.setControlsKey(key, saved);
			}
			inControls.put(key, controls.controlsKey(key));
			inConfig.put(key, key.in(file.get()));
		}
	}
}
