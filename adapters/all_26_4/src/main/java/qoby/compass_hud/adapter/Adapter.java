package qoby.compass_hud.adapter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;

/** Drawing is hooked up by HudMixin. */
public final class Adapter extends Game {
	static void open(Screen screen) {
		Minecraft.getInstance().gui.setScreen(screen);
	}

	@Override
	public boolean isScreenOpen() {
		return Minecraft.getInstance().gui.screen() != null;
	}

	@Override
	public boolean isLoading() {
		return Minecraft.getInstance().gui.overlay() != null;
	}

	@Override
	GameRenderState state() {
		return Minecraft.getInstance().gameRenderer.gameRenderState();
	}

	@Override
	SoundInstance sound(SoundEvent sound, float pitch) {
		return SimpleSoundInstance.forUI(Holder.direct(sound), pitch, 0.25f);
	}
}
