package qoby.compass_hud;

/**
 * Keys and mouse buttons by the names Minecraft 1.13+ saves in options.txt, such as
 * key.mouse.middle and key.keyboard.b. The numbers behind them differ between versions.
 * Answers for this moment. Presses too short to be seen this way go to CompassHud.pressed as well.
 */
public interface KeyInput {
	/** False for names this version does not know. */
	boolean isDown(String key);

	/** Any key or button being held, or null. */
	String anyDown();
}
