package qoby.compass_hud;

/** The mod's keys as Minecraft's own Controls screen has them. Named like in KeyInput. */
public interface Controls {
	/** What Minecraft and KeyInput call a key that is not set. */
	String NOT_SET = "key.keyboard.unknown";

	/** Puts the mod's keys in Controls the first time. */
	String controlsKey(ModKey key);

	/** Does nothing for names this version does not know. */
	void setControlsKey(ModKey key, String name);
}
