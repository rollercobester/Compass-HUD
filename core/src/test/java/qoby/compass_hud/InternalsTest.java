package qoby.compass_hud;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

/** Against stand-ins shaped like the game's classes. */
class InternalsTest {
	enum Type {KEYBOARD, MOUSE}

	static final class Category {
		static final Category MOVEMENT = new Category("movement");
		static final Category MISC = new Category("misc");
		private final String id;

		Category(String id) {
			this.id = id;
		}

		@Override
		public String toString() {
			return "Category[id=minecraft:" + id + "]";
		}
	}

	/** Until 1.21.8. */
	public static final class TextKey {
		private static final Map<String, TextKey> ALL = new HashMap<>();
		private static final Map<Integer, TextKey> BY_BUTTON = new HashMap<>();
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
		TextKey key = Internals.newKey(TextKey.class, Type.MOUSE);
		assertSame(key, TextKey.BY_BUTTON.get(2));
		Internals.addToControls(options, key);
		TextKey.reset();
		assertSame(options.pickBlock, TextKey.BY_BUTTON.get(2));
		assertFalse(TextKey.ALL.containsValue(key));
		assertArrayEquals(new TextKey[]{options.pickBlock, options.hotbar[0], key}, options.keys);
		assertEquals(1, options.hotbar.length);
		assertEquals("key.categories.misc", key.category);
	}

	@Test
	void newerCategoriesAreFound() {
		assertSame(Category.MISC, Internals.newKey(ObjectKey.class, Type.MOUSE).category);
	}
}
