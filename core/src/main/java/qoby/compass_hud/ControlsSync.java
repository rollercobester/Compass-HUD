package qoby.compass_hud;

/** Keeps the waypoint key the same in Minecraft's Controls and in the mod's settings. */
final class ControlsSync {
	/** What each side had last time, so whichever changed since is the one to follow. */
	private String inControls;
	private String inConfig;

	void sync(ControlsKey controls, ConfigFile file) {
		String shown = controls.controlsKey();
		if (inControls != null && !shown.equals(inControls)) {
			file.get().waypointKey = shown;
			file.save();
		} else if (!file.get().waypointKey.equals(inConfig)) {
			controls.setControlsKey(file.get().waypointKey);
		}
		inControls = controls.controlsKey();
		inConfig = file.get().waypointKey;
	}
}
