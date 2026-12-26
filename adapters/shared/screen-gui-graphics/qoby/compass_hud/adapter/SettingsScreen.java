package qoby.compass_hud.adapter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import qoby.compass_hud.CompassHud;
import qoby.compass_hud.settings.SettingsMenu;

/**
 * 1.20 - 1.21.11. Asks GLFW for the mouse button, because the click methods changed in 1.21.9.
 */
final class SettingsScreen extends Screen {
	private final Screen parent;
	private final SettingsMenu menu = CompassHud.settings();

	SettingsScreen(Screen parent) {
		super(Component.nullToEmpty("Compass HUD"));
		this.parent = parent;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		boolean mouseDown = GLFW.glfwGetMouseButton(GLFW.glfwGetCurrentContext(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
		Canvas.drawSettings(graphics, menu, mouseX, mouseY, mouseDown);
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
