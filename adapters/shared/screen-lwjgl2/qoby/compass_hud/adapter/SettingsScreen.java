package qoby.compass_hud.adapter;

import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import qoby.compass_hud.CompassHud;
import qoby.compass_hud.settings.SettingsMenu;

/** 1.8 - 1.12.2. Forge 1.8 - 1.11.2 makes this itself, so the class and constructor are public. */
public final class SettingsScreen extends GuiScreen {
	private final GuiScreen parent;
	private final SettingsMenu menu = CompassHud.settings();

	public SettingsScreen(GuiScreen parent) {
		this.parent = parent;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		double guiScale = Math.round((double) mc.displayWidth / width);
		Canvas canvas = new Canvas(mc, guiScale);
		canvas.begin();
		menu.render(canvas, mc.displayHeight, (int) (mouseX * guiScale), (int) (mouseY * guiScale), Mouse.isButtonDown(0));
		canvas.end();
	}

	@Override
	protected void keyTyped(char typed, int key) {
		if (key == Keyboard.KEY_ESCAPE) {
			mc.displayGuiScreen(parent);
		}
	}

	@Override
	public void updateScreen() {
		if (menu.closed()) {
			mc.displayGuiScreen(parent);
		}
	}
}
