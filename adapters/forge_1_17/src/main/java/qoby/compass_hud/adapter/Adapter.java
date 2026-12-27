package qoby.compass_hud.adapter;

import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.gui.ForgeIngameGui;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import qoby.compass_hud.CompassHud;

/** 1.17 - 1.18.2. */
public final class Adapter extends Game {
	public Adapter() {
		MinecraftForge.EVENT_BUS.register(this);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, worldDrawnEvent(), event -> WorldView.capture());
	}

	@SubscribeEvent
	public void onRender(RenderGameOverlayEvent.Post event) {
		if (event.getType() == RenderGameOverlayEvent.ElementType.ALL) {
			Canvas.draw(event.getMatrixStack(), event.getPartialTicks());
		}
	}

	/** Boss bars make room for the compass. Runs last, when nothing can cancel them anymore. */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void beforeBossBars(RenderGameOverlayEvent.PreLayer event) {
		if (event.getOverlay() == ForgeIngameGui.BOSS_HEALTH_ELEMENT) {
			event.getMatrixStack().pushPose();
			event.getMatrixStack().translate(0, CompassHud.bossBarShift(), 0);
		}
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void afterBossBars(RenderGameOverlayEvent.PostLayer event) {
		if (event.getOverlay() == ForgeIngameGui.BOSS_HEALTH_ELEMENT) {
			event.getMatrixStack().popPose();
		}
	}

	@SubscribeEvent
	public void onTick(TickEvent.ClientTickEvent event) {
		CompassHud.tick();
	}

	/** RenderLevelLastEvent, which was called RenderWorldLastEvent in 1.17. */
	@SuppressWarnings("unchecked")
	private static Class<Event> worldDrawnEvent() {
		String name = "net.minecraftforge.client.event.Render%sLastEvent";
		try {
			return (Class<Event>) Class.forName(String.format(name, "Level"));
		} catch (ClassNotFoundException e) {
			try {
				return (Class<Event>) Class.forName(String.format(name, "World"));
			} catch (ClassNotFoundException e2) {
				throw new IllegalStateException("Unable to tell when the world is drawn", e2);
			}
		}
	}
}
