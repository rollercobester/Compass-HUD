package qoby.compass_hud.adapter;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import qoby.compass_hud.settings.Menu;

/** 26.1+: everything about menu screens that its versions agree on. */
abstract class ClickScreen extends Screen {
	private static final int LEFT = leftButton();

	private final Screen parent;
	private final Menu menu;
	private boolean mouseDown;
	private boolean mouseReleased;

	ClickScreen(Screen parent, Menu menu) {
		super(Component.nullToEmpty("Compass HUD"));
		this.parent = parent;
		this.menu = menu;
	}

	void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		Canvas.drawMenu(graphics, menu, mouseX, mouseY, mouseDown);
		// Applied only now, so a click shorter than a frame still counts.
		mouseDown &= !mouseReleased;
		mouseReleased = false;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (isLeft(event)) {
			mouseDown = true;
			mouseReleased = false;
		}
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		mouseReleased |= isLeft(event);
		return true;
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		menu.typed(event.codepoint());
		return true;
	}

	/** Also called for repeats. */
	@Override
	public boolean keyPressed(KeyEvent event) {
		String key = InputConstants.getKey(event).getName();
		if (key.equals("key.keyboard.backspace")) {
			menu.typed(Menu.BACKSPACE);
		} else if (key.equals("key.keyboard.enter") || key.equals("key.keyboard.keypad.enter")) {
			menu.typed(Menu.ENTER);
		} else {
			return super.keyPressed(event);
		}
		return true;
	}

	/** The event is a record, which code compiled for Java 8 cannot call directly. */
	private static boolean isLeft(Object event) {
		return ((InputWithModifiers) event).input() == LEFT;
	}

	/** 0 until 26.2 and 1 from 26.3. Read while running, since the compiler would copy in one version's number. */
	private static int leftButton() {
		try {
			return InputConstants.class.getField("MOUSE_BUTTON_LEFT").getInt(null);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Unable to find the left mouse button", e);
		}
	}

	@Override
	public void tick() {
		if (menu.closed()) {
			onClose();
		}
	}

	@Override
	public void onClose() {
		Adapter.open(parent);
	}
}
