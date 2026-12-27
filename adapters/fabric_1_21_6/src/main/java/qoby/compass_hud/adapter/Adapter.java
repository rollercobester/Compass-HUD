package qoby.compass_hud.adapter;

import net.minecraft.locale.Language;

/** Drawing is hooked up by GuiMixin. */
public final class Adapter extends Game {
	@Override
	public Object language() {
		return Language.getInstance();
	}
}
