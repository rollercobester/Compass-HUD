package qoby.compass_hud;

/** The waypoint key as Minecraft's own Controls screen has it. Named like in KeyInput. */
public interface ControlsKey {
	/** What Minecraft and KeyInput call a key that is not set. */
	String NOT_SET = "key.keyboard.unknown";

	/** Puts the key in Controls the first time. */
	String controlsKey();

	/** Does nothing for names this version does not know. */
	void setControlsKey(String key);
}
