package qoby.compass_hud.adapter;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import qoby.compass_hud.CompassHud;
import qoby.compass_hud.ControlsKey;

import java.util.Locale;

/** 1.7.10 - 1.12.2, where keys have no saved names of their own. Mouse buttons are named like later versions do. */
final class Keys {
	private static final String KEYBOARD = "key.keyboard.";
	private static final String MOUSE = "key.mouse.";

	/** The game's own numbers for mouse buttons start here. */
	private static final int FIRST_BUTTON = -100;
	static final int MIDDLE_BUTTON = FIRST_BUTTON + 2;

	private Keys() {
	}

	/** Takes the number the game keeps for a key or button. */
	static String name(int code) {
		if (code < 0) {
			return buttonName(code - FIRST_BUTTON);
		}
		String name = code == Keyboard.KEY_NONE || code >= Keyboard.KEYBOARD_SIZE ? null : Keyboard.getKeyName(code);
		return name == null ? ControlsKey.NOT_SET : keyName(name);
	}

	/** The other way round. Not set if this version has no such key. */
	static int code(String key) {
		if (key.startsWith(KEYBOARD)) {
			return Keyboard.getKeyIndex(key.substring(KEYBOARD.length()).toUpperCase(Locale.ROOT));
		}
		for (int button = 0; button < Mouse.getButtonCount(); button++) {
			if (key.equals(buttonName(button))) {
				return button + FIRST_BUTTON;
			}
		}
		return Keyboard.KEY_NONE;
	}

	static boolean isDown(String key) {
		if (key.startsWith(KEYBOARD)) {
			int code = code(key);
			return code != Keyboard.KEY_NONE && Keyboard.isKeyDown(code);
		}
		for (int button = 0; button < Mouse.getButtonCount(); button++) {
			if (key.equals(buttonName(button))) {
				return Mouse.isButtonDown(button);
			}
		}
		return false;
	}

	static String anyDown() {
		for (int button = 0; button < Mouse.getButtonCount(); button++) {
			if (Mouse.isButtonDown(button)) {
				return buttonName(button);
			}
		}
		for (int code = 1; code < Keyboard.KEYBOARD_SIZE; code++) {
			String name = Keyboard.getKeyName(code);
			if (name != null && Keyboard.isKeyDown(code)) {
				return keyName(name);
			}
		}
		return null;
	}

	/** Call while the game goes through its mouse events. */
	static void onMouseEvent() {
		int button = Mouse.getEventButton();
		if (button >= 0 && Mouse.getEventButtonState()) {
			CompassHud.pressed(buttonName(button));
		}
	}

	/** Call while the game goes through its keyboard events. */
	static void onKeyboardEvent() {
		String name = Keyboard.getKeyName(Keyboard.getEventKey());
		if (name != null && Keyboard.getEventKeyState() && !Keyboard.isRepeatEvent()) {
			CompassHud.pressed(keyName(name));
		}
	}

	private static String keyName(String name) {
		return KEYBOARD + name.toLowerCase(Locale.ROOT);
	}

	private static String buttonName(int button) {
		return MOUSE + (button == 0 ? "left" : button == 1 ? "right" : button == 2 ? "middle" : String.valueOf(button + 1));
	}
}
