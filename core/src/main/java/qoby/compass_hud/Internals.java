package qoby.compass_hud;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** Reaches private parts of Minecraft by their types, because their names differ between versions and loaders. */
public final class Internals {
	/** The mod's own section in Controls. Before 1.21.9 it is just this text, shown as it is. */
	public static final String SECTION = "Compass HUD";
	private static final String SECTION_ID = "keys";
	/** Where 1.21.9+ looks for the title. */
	private static final String SECTION_TITLE = "key.category." + CompassHud.MOD_ID + "." + SECTION_ID;
	private static final String KNOWN_SECTION = "key.categories.misc";
	private static final String KNOWN_TEXT = "gui.done";
	private static final int MIDDLE_BUTTON = 2;

	/** Shared by all of the mod's keys. */
	private static Object section;
	private static Object titledLanguage;

	private Internals() {
	}

	/** What the only field of this type holds. */
	public static <T> T fieldOfType(Object owner, Class<T> type) {
		try {
			for (Field field : owner.getClass().getDeclaredFields()) {
				if (field.getType() == type) {
					field.setAccessible(true);
					return type.cast(field.get(owner));
				}
			}
		} catch (IllegalAccessException e) {
			throw new IllegalStateException("Unable to read the " + type.getName(), e);
		}
		throw new IllegalStateException("Unable to find the " + type.getName());
	}

	/**
	 * 1.13+: one of the mod's keys, for addToControls.
	 *
	 * @param mouse the game's constant for mouse buttons
	 * @param keyboard the same for the keyboard
	 * @param notSet the number of no key
	 */
	public static <K> K newKey(Class<K> keyClass, ModKey key, Object mouse, Object keyboard, int notSet) {
		try {
			for (Constructor<?> constructor : keyClass.getConstructors()) {
				Class<?>[] types = constructor.getParameterTypes();
				if (types.length == 4 && types[0] == String.class && types[1].isInstance(mouse) && types[2] == int.class) {
					if (types[3] != String.class && !types[3].isInstance(section)) {
						section = newSection(types[3]);
					}
					return keyClass.cast(constructor.newInstance(key.label, key.middleMouse ? mouse : keyboard,
							key.middleMouse ? MIDDLE_BUTTON : notSet, types[3] == String.class ? SECTION : section));
				}
			}
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Unable to create the key to " + key.label, e);
		}
		throw new IllegalStateException("Unable to create the key to " + key.label);
	}

	/** 1.21.9+: registers a section, which is an object named by an id. */
	private static Object newSection(Class<?> sectionClass) throws ReflectiveOperationException {
		for (Method register : sectionClass.getDeclaredMethods()) {
			Class<?>[] types = register.getParameterTypes();
			if (isPublicStatic(register) && register.getReturnType() == sectionClass
					&& types.length == 1 && types[0] != String.class) {
				return register.invoke(null, newId(types[0]));
			}
		}
		throw new IllegalStateException("Unable to create a section in Controls");
	}

	private static Object newId(Class<?> idClass) throws ReflectiveOperationException {
		for (Method create : idClass.getDeclaredMethods()) {
			if (isPublicStatic(create) && create.getReturnType() == idClass
					&& Arrays.equals(create.getParameterTypes(), new Class<?>[]{String.class, String.class})) {
				return create.invoke(null, CompassHud.MOD_ID, SECTION_ID);
			}
		}
		throw new IllegalStateException("Unable to create an id");
	}

	private static boolean isPublicStatic(Method method) {
		return Modifier.isStatic(method.getModifiers()) && Modifier.isPublic(method.getModifiers());
	}

	/**
	 * Adds the section's title to the game's texts, for 1.21.9+. Without Fabric API, Fabric does not load
	 * a mod's own. Call it often: the game replaces its texts when resources or the language change.
	 */
	static void titleSection(Object language) {
		if (language == titledLanguage) {
			return;
		}
		titledLanguage = language;
		for (Class<?> type = language.getClass(); type != null; type = type.getSuperclass()) {
			for (Field field : type.getDeclaredFields()) {
				if (field.getType() != Map.class || Modifier.isStatic(field.getModifiers())) {
					continue;
				}
				try {
					field.setAccessible(true);
					Map<?, ?> texts = (Map<?, ?>) field.get(language);
					if (texts != null && texts.get(KNOWN_TEXT) instanceof String) {
						// The game's own map cannot be changed.
						Map<Object, Object> extended = new HashMap<>(texts);
						extended.put(SECTION_TITLE, SECTION);
						field.set(language, extended);
						return;
					}
				} catch (IllegalAccessException | RuntimeException e) {
					CompassHud.LOGGER.warn("Unable to title the section in Controls", e);
					return;
				}
			}
		}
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
						orderSection((Map<?, ?>) value);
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
			throw new IllegalStateException("Unable to add a key to Controls", e);
		}
	}

	/** 1.12 - 1.21.8 have a map with the place of each section, and crash on one that is not in it. */
	@SuppressWarnings("unchecked")
	private static void orderSection(Map<?, ?> map) {
		if (map.get(KNOWN_SECTION) instanceof Integer && !map.containsKey(SECTION)) {
			Map<String, Integer> places = (Map<String, Integer>) map;
			places.put(SECTION, Collections.max(places.values()) + 1);
		}
	}
}
