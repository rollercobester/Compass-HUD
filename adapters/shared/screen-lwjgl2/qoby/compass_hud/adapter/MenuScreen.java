package qoby.compass_hud.adapter;

import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import qoby.compass_hud.settings.Menu;

/** 1.7.10 - 1.12.2. */
class MenuScreen extends GuiScreen {
	private final GuiScreen parent;
	private final Menu menu;

	MenuScreen(GuiScreen parent, Menu menu) {
		this.parent = parent;
		this.menu = menu;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		double guiScale = Math.round((double) mc.displayWidth / width);
		Canvas canvas = new Canvas(mc, guiScale);
		canvas.begin();
		menu.render(canvas, (int) (mouseX * guiScale), (int) (mouseY * guiScale), Mouse.isButtonDown(0));
		canvas.end();
	}

	/** Makes held keys repeat, as the game does for its own text fields. */
	@Override
	public void initGui() {
		Keyboard.enableRepeatEvents(true);
	}

	@Override
	public void onGuiClosed() {
		Keyboard.enableRepeatEvents(false);
	}

	/** Backspace and Enter come as the characters Menu wants. */
	@Override
	protected void keyTyped(char typed, int key) {
		if (key == Keyboard.KEY_ESCAPE) {
			mc.displayGuiScreen(parent);
		} else {
			menu.typed(typed);
		}
	}

	@Override
	public void updateScreen() {
		if (menu.closed()) {
			mc.displayGuiScreen(parent);
		}
	}
}
