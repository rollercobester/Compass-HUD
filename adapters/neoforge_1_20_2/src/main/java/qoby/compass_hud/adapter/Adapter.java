package qoby.compass_hud.adapter;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.gui.overlay.VanillaGuiOverlay;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TickEvent;
import qoby.compass_hud.CompassHud;

/** 1.20.2 - 1.20.4, where NeoForge still replaced the vanilla HUD class. */
public final class Adapter extends Game {
	public Adapter() {
		NeoForge.EVENT_BUS.register(this);
	}

	@SubscribeEvent
	public void onRender(RenderGuiEvent.Post event) {
		Canvas.draw(event.getGuiGraphics(), event.getPartialTick());
	}

	/** Boss bars make room for the compass. Runs last, when nothing can cancel them anymore. */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void beforeBossBars(RenderGuiOverlayEvent.Pre event) {
		if (event.getOverlay() == VanillaGuiOverlay.BOSS_EVENT_PROGRESS.type()) {
			event.getGuiGraphics().pose().pushPose();
			event.getGuiGraphics().pose().translate(0, CompassHud.bossBarShift(), 0);
		}
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void afterBossBars(RenderGuiOverlayEvent.Post event) {
		if (event.getOverlay() == VanillaGuiOverlay.BOSS_EVENT_PROGRESS.type()) {
			event.getGuiGraphics().pose().popPose();
		}
	}

	@SubscribeEvent
	public void onTick(TickEvent.ClientTickEvent event) {
		CompassHud.tick();
	}

	/** Comes several times a frame, always with the same camera. */
	@SubscribeEvent
	public void onWorldDrawn(RenderLevelStageEvent event) {
		WorldView.capture();
	}
}
