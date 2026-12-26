package qoby.compass_hud.adapter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;
import org.lwjgl.glfw.GLFW;
import qoby.compass_hud.CompassHud;
import qoby.compass_hud.settings.SettingsMenu;

/**
 * 1.14 - 1.15.2. Asks GLFW for the mouse button, because the click methods changed in 1.21.9.
 */
final class SettingsScreen extends Screen {
	private final Screen parent;
	private final SettingsMenu menu = CompassHud.settings();

	SettingsScreen(Screen parent) {
		super(new TextComponent("Compass HUD"));
		this.parent = parent;
	}

	@Override
	public void render(int mouseX, int mouseY, float partialTick) {
		boolean mouseDown = GLFW.glfwGetMouseButton(GLFW.glfwGetCurrentContext(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
		Canvas.drawSettings(menu, mouseX, mouseY, mouseDown);
	}

	@Override
	public void tick() {
		if (menu.closed()) {
			onClose();
		}
	}

	@Override
	public void onClose() {
		Minecraft.getInstance().setScreen(parent);
	}
}
