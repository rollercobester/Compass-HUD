package qoby.compass_hud.adapter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.opengl.GL11;
import qoby.compass_hud.CompassHud;
import qoby.compass_hud.settings.Menu;
import qoby.compass_hud.waypoint.Target;

/** 1.13 - 1.15.2. Compiled for 1.14.4, using only names that 1.13.2 and 1.15.2 share. */
public final class Adapter extends Game {
	public Adapter() {
		MinecraftForge.EVENT_BUS.register(this);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, Era.tickEvent(), event -> CompassHud.tick());
	}

	@SubscribeEvent
	public void onRender(RenderGameOverlayEvent.Post event) {
		if (event.getType() == RenderGameOverlayEvent.ElementType.ALL) {
			Canvas.draw(event.getPartialTicks());
		}
	}

	@SubscribeEvent
	public void onWorldDrawn(RenderWorldLastEvent event) {
		Era.capture(event.getPartialTicks());
	}

	/** Boss bars make room for the compass. Runs last, when nothing can cancel them anymore. */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void beforeBossBars(RenderGameOverlayEvent.Pre event) {
		if (event.getType() == RenderGameOverlayEvent.ElementType.BOSSHEALTH) {
			GL11.glPushMatrix();
			GL11.glTranslatef(0, CompassHud.bossBarShift(), 0);
		}
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void afterBossBars(RenderGameOverlayEvent.Post event) {
		if (event.getType() == RenderGameOverlayEvent.ElementType.BOSSHEALTH) {
			GL11.glPopMatrix();
		}
	}

	@Override
	public boolean isScreenOpen() {
		return Era.screen() != null;
	}

	/** The loading screen that goes on behind the game's back is new in 1.14. */
	@Override
	public boolean isLoading() {
		return !Era.BEFORE_1_14 && super.isLoading();
	}

	@Override
	public Object session() {
		return Era.connection();
	}

	@Override
	public Object settingsScreen(Object parent) {
		return Era.BEFORE_1_14 ? OldMenuScreen.over(parent, CompassHud.settings()) : super.settingsScreen(parent);
	}

	@Override
	public void openMenu(Menu menu) {
		if (Era.BEFORE_1_14) {
			OldMenuScreen.open(menu);
		} else {
			super.openMenu(menu);
		}
	}

	@Override
	void typed(int character) {
		if (Era.BEFORE_1_14) {
			OldMenuScreen.typed(character);
		} else {
			super.typed(character);
		}
	}

	/** By id, because the class listing the sounds moved in 1.14. */
	@Override
	public void playWaypointSound(boolean placed) {
		SoundEvent sound = new SoundEvent(new ResourceLocation(placed ? "entity.experience_orb.pickup" : "entity.item.pickup"));
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, placed ? 1 : 0.6f));
	}

	@Override
	public Target lookingAt(float partialTick) {
		Target end = Era.lookingAt(partialTick);
		return end != null ? end : super.lookingAt(partialTick);
	}
}
