package qoby.compass_hud.adapter;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import qoby.compass_hud.settings.Menu;

/**
 * 1.16 - 1.19.4. Asks GLFW for the mouse button, because the click methods changed in 1.21.9.
 */
class MenuScreen extends Screen {
	private final Screen parent;
	final Menu menu;

	/** The title is made from JSON because Forge 1.16.1 has the shorter ways under other names. */
	MenuScreen(Screen parent, Menu menu) {
		super(Component.Serializer.fromJson("\"Compass HUD\""));
		this.parent = parent;
		this.menu = menu;
	}

	@Override
	public void render(PoseStack graphics, int mouseX, int mouseY, float partialTick) {
		boolean mouseDown = GLFW.glfwGetMouseButton(GLFW.glfwGetCurrentContext(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
		Canvas.drawMenu(graphics, menu, mouseX, mouseY, mouseDown);
	}

	/** What Forge 1.19.3 and 1.19.4 call render. */
	public void m_86412_(PoseStack graphics, int mouseX, int mouseY, float partialTick) {
		render(graphics, mouseX, mouseY, partialTick);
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
