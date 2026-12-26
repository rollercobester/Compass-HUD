package qoby.compass_hud.adapter;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import qoby.compass_hud.CompassHud;
import qoby.compass_hud.settings.SettingsMenu;

/** 26.1+: everything about the settings screen that its versions agree on. */
abstract class ClickScreen extends Screen {
	private static final int LEFT = leftButton();

	private final Screen parent;
	private final SettingsMenu menu = CompassHud.settings();
	private boolean mouseDown;
	private boolean mouseReleased;

	ClickScreen(Screen parent) {
		super(Component.nullToEmpty("Compass HUD"));
		this.parent = parent;
	}

	void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		Canvas.drawSettings(graphics, menu, mouseX, mouseY, mouseDown);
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
