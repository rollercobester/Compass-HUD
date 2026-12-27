package qoby.compass_hud;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.Map;

/** Reaches private parts of Minecraft by their types, because their names differ between versions and loaders. */
public final class Internals {
	/** Shown as it is: without Fabric API, Fabric does not load a mod's translations. */
	public static final String KEY_LABEL = "Compass HUD waypoint";
	/** Under Miscellaneous. */
	public static final String KEY_CATEGORY = "key.categories.misc";
	private static final int MIDDLE_BUTTON = 2;

	private Internals() {
	}

	/**
	 * 1.13+: a key set to the middle mouse button. Its category is text until 1.21.8 and an object later.
	 *
	 * @param mouse the game's constant for mouse buttons
	 */
	public static <K> K newKey(Class<K> keyClass, Object mouse) {
		try {
			for (Constructor<?> constructor : keyClass.getConstructors()) {
				Class<?>[] types = constructor.getParameterTypes();
				if (types.length == 4 && types[0] == String.class && types[1].isInstance(mouse) && types[2] == int.class) {
					Object category = types[3] == String.class ? KEY_CATEGORY : miscellaneous(types[3]);
					return keyClass.cast(constructor.newInstance(KEY_LABEL, mouse, MIDDLE_BUTTON, category));
				}
			}
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Unable to create the waypoint key", e);
		}
		throw new IllegalStateException("Unable to create the waypoint key");
	}

	private static Object miscellaneous(Class<?> categoryClass) throws IllegalAccessException {
		for (Field field : categoryClass.getDeclaredFields()) {
			if (field.getType() == categoryClass && Modifier.isStatic(field.getModifiers())) {
				field.setAccessible(true);
				Object category = field.get(null);
				if (String.valueOf(category).contains("misc")) {
					return category;
				}
			}
		}
		throw new IllegalStateException("Unable to find the Miscellaneous category");
	}

	/**
	 * Lists a new key in Controls only. Most versions give each button to a single key, so the game must
	 * not hand out presses for this one, or Pick Block would stop working. Have the game assign its keys
	 * again after this.
	 */
	public static void addToControls(Object options, Object key) {
		try {
			for (Field field : key.getClass().getDeclaredFields()) {
				if (Modifier.isStatic(field.getModifiers())) {
					field.setAccessible(true);
					Object value = field.get(null);
					if (value instanceof Map) {
						((Map<?, ?>) value).values().remove(key);
					} else if (value instanceof Collection) {
						((Collection<?>) value).remove(key);
					}
				}
			}
			// The others are just the hotbar and debug keys.
			Field all = null;
			for (Field field : options.getClass().getDeclaredFields()) {
				if (field.getType().getComponentType() == key.getClass()) {
					field.setAccessible(true);
					if (all == null || Array.getLength(field.get(options)) > Array.getLength(all.get(options))) {
						all = field;
					}
				}
			}
			if (all == null) {
				throw new IllegalStateException("Unable to find the list of keys");
			}
			Object old = all.get(options);
			int length = Array.getLength(old);
			Object extended = Array.newInstance(key.getClass(), length + 1);
			System.arraycopy(old, 0, extended, 0, length);
			Array.set(extended, length, key);
			all.set(options, extended);
		} catch (IllegalAccessException e) {
			throw new IllegalStateException("Unable to add the waypoint key to Controls", e);
		}
	}
}
