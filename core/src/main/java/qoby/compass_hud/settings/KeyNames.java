package qoby.compass_hud.settings;

import qoby.compass_hud.ControlsKey;

/** Turns a key's saved name into something to read: key.mouse.middle to Middle mouse. */
final class KeyNames {
	private static final String MOUSE = "key.mouse.";
	private static final String KEYBOARD = "key.keyboard.";

	private KeyNames() {
	}

	static String pretty(String key) {
		if (key.equals(ControlsKey.NOT_SET)) {
			return "Not set";
		}
		if (key.startsWith(MOUSE)) {
			String button = key.substring(MOUSE.length());
			return button.matches("\\d+") ? "Mouse " + button : capitalized(button) + " mouse";
		}
		return capitalized(key.startsWith(KEYBOARD) ? key.substring(KEYBOARD.length()) : key);
	}

	private static String capitalized(String name) {
		String words = name.replace('.', ' ');
		return words.isEmpty() ? words : Character.toUpperCase(words.charAt(0)) + words.substring(1);
	}
}
