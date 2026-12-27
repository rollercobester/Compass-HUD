package qoby.compass_hud.adapter;

import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import qoby.compass_hud.CompassHud;

/** 1.20 - 1.20.4. */
public final class Adapter extends Game {
	public Adapter() {
		MinecraftForge.EVENT_BUS.register(this);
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
