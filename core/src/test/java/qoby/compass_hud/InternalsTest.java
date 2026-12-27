package qoby.compass_hud;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Against stand-ins shaped like the game's classes. */
class InternalsTest {
	enum Type {KEYBOARD, MOUSE}

	/** Named like in the game, but found by its shape. */
	public static final class Id {
		final String text;

		private Id(String text) {
			this.text = text;
		}

		public static Id of(String space, String path) {
			return new Id(space + "." + path);
		}

		public static Id parse(String text) {
			return new Id(text);
		}
	}

	public static final class Category {
		static final List<Category> ORDER = new ArrayList<>();
		static final Category MISC = register("misc");
		final Id id;

		public Category(Id id) {
			this.id = id;
		}

		private static Category register(String id) {
			return register(Id.of("minecraft", id));
		}

		public static Category register(Id id) {
			Category category = new Category(id);
			ORDER.add(category);
			return category;
		}
	}

	static class Texts {
		private static final Map<String, String> OTHER = new HashMap<>();
	}

	static final class GameTexts extends Texts {
		private final Map<String, String> storage = Collections.unmodifiableMap(new HashMap<>(Collections.singletonMap("gui.done", "Done")));
	}

	/** Until 1.21.8. */
	public static final class TextKey {
		private static final Map<String, TextKey> ALL = new HashMap<>();
		private static final Map<Integer, TextKey> BY_BUTTON = new HashMap<>();
		/** 1.12+. */
		private static final Map<String, Integer> PLACES = new HashMap<>(Collections.singletonMap("key.categories.misc", 7));
		final String category;
		final int button;

		public TextKey(String name, int key, String category) {
			this(name, Type.KEYBOARD, key, category);
		}

		public TextKey(String name, Type type, int button, String category) {
			this.category = category;
			this.button = button;
			ALL.put(name, this);
			BY_BUTTON.put(button, this);
		}

		static void reset() {
			BY_BUTTON.clear();
			ALL.values().forEach(key -> BY_BUTTON.put(key.button, key));
		}
	}

	/** From 1.21.9. */
	public static final class ObjectKey {
		private static final Collection<ObjectKey> ALL = new ArrayList<>();
		final Category category;

		public ObjectKey(String name, Type type, int button, Category category) {
			this.category = category;
			ALL.add(this);
		}

		public ObjectKey(String name, Type type, int button, Category category, int order) {
			this(name, type, button, category);
		}
	}

	static final class Options {
		final TextKey pickBlock = new TextKey("pick", Type.MOUSE, 2, "gameplay");
		final TextKey[] hotbar = {new TextKey("1", 49, "inventory")};
		private final TextKey[] keys = {pickBlock, hotbar[0]};
	}

	@Test
	void keyIsListedWithoutTakingPickBlocksButton() {
		Options options = new Options();
		TextKey key = newKey(TextKey.class, ModKey.WAYPOINT);
		assertSame(key, TextKey.BY_BUTTON.get(2));
		Internals.addToControls(options, key);
		TextKey.reset();
		assertSame(options.pickBlock, TextKey.BY_BUTTON.get(2));
		assertFalse(TextKey.ALL.containsValue(key));
		assertArrayEquals(new TextKey[]{options.pickBlock, options.hotbar[0], key}, options.keys);
		assertEquals(1, options.hotbar.length);
		assertEquals("Compass HUD", key.category);
		assertEquals(8, TextKey.PLACES.get("Compass HUD"));

		TextKey toggle = newKey(TextKey.class, ModKey.TOGGLE_COMPASS);
		Internals.addToControls(options, toggle);
		assertEquals(-1, toggle.button);
		assertEquals(4, options.keys.length);
		assertEquals(8, TextKey.PLACES.get("Compass HUD"));
	}

	@Test
	void newerVersionsGetOneSectionForAllKeys() {
		Category section = newKey(ObjectKey.class, ModKey.WAYPOINT).category;
		assertEquals("compass_hud.keys", section.id.text);
		assertSame(section, newKey(ObjectKey.class, ModKey.TOGGLE_WAYPOINTS).category);
		assertEquals(Arrays.asList(Category.MISC, section), Category.ORDER);
	}

	@Test
	void theSectionIsTitledInEveryLanguage() {
		for (int reload = 0; reload < 2; reload++) {
			GameTexts texts = new GameTexts();
			Internals.titleSection(texts);
			assertEquals("Compass HUD", texts.storage.get("key.category.compass_hud.keys"));
			assertEquals("Done", texts.storage.get("gui.done"));
			assertTrue(Texts.OTHER.isEmpty());
		}
		// Something else entirely is left alone.
		Internals.titleSection("text");
	}

	private static <K> K newKey(Class<K> keyClass, ModKey key) {
		return Internals.newKey(keyClass, key, Type.MOUSE, Type.KEYBOARD, -1);
	}

	static final class Game {
		private final Id id = Id.parse("window");
		final String other = "other";
	}

	@Test
	void findsPrivateFieldsByType() {
		assertEquals("window", Internals.fieldOfType(new Game(), Id.class).text);
	}
}
