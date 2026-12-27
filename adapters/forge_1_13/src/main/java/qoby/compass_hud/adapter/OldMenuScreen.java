package qoby.compass_hud.adapter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.glfw.GLFW;
import qoby.compass_hud.settings.Menu;

/** MenuScreen and OverlayScreen for 1.13.2. The class they extend was replaced in 1.14, so later versions never load this. */
final class OldMenuScreen extends GuiScreen {
	private final Object parent;
	private final Menu menu;
	private final boolean overlay;

	private OldMenuScreen(Object parent, Menu menu, boolean overlay) {
		this.parent = parent;
		this.menu = menu;
		this.overlay = overlay;
	}

	static Object over(Object parent, Menu menu) {
		return new OldMenuScreen(parent, menu, false);
	}

	/** Opens a menu over the game, which goes on behind it. */
	static void open(Menu menu) {
		show(new OldMenuScreen(null, menu, true));
	}

	/** Passes a character on to the mod's own screen, if that is open. */
	static void typed(int character) {
		Object screen = Era.screen();
		if (screen instanceof OldMenuScreen) {
			((OldMenuScreen) screen).menu.typed(character);
		}
	}

	private static void show(Object screen) {
		try {
			Minecraft.class.getMethod("func_147108_a", GuiScreen.class).invoke(Minecraft.getInstance(), screen);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Unable to change the screen", e);
		}
	}

	@Override
	public void func_73863_a(int mouseX, int mouseY, float partialTick) {
		boolean mouseDown = GLFW.glfwGetMouseButton(GLFW.glfwGetCurrentContext(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
		Canvas.drawMenu(menu, mouseX, mouseY, mouseDown);
	}

	@Override
	public void func_73876_c() {
		if (menu.closed()) {
			func_195122_V_();
		}
	}

	@Override
	public void func_195122_V_() {
		show(parent);
	}

	@Override
	public boolean func_73868_f() {
		return !overlay;
	}
}
