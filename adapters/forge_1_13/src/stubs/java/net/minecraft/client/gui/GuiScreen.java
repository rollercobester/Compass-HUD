package net.minecraft.client.gui;

/** What OldMenuScreen uses of 1.13.2's screens, under the names they have at runtime. */
public abstract class GuiScreen {
	/** Draws a frame. */
	public void func_73863_a(int mouseX, int mouseY, float partialTick) {
	}

	/** Runs every tick. */
	public void func_73876_c() {
	}

	/** Closes the screen, also on Escape. */
	public void func_195122_V_() {
	}

	/** True if the game pauses behind it. */
	public boolean func_73868_f() {
		return true;
	}
}
