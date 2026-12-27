package qoby.compass_hud.adapter;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.locale.Language;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import qoby.compass_hud.CompassHud;
import qoby.compass_hud.GameAdapter;
import qoby.compass_hud.Internals;
import qoby.compass_hud.ModKey;
import qoby.compass_hud.mixin.BobInvoker;
import qoby.compass_hud.settings.Menu;
import qoby.compass_hud.waypoint.Dimension;
import qoby.compass_hud.waypoint.Target;
import qoby.compass_hud.waypoint.View;

import java.io.File;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * 26.1+: everything these versions agree on. They read the keyboard through different libraries,
 * so the input mixins keep track of what is held instead.
 */
public abstract class Game implements GameAdapter {
	private static final Set<String> HELD = new LinkedHashSet<>();

	private final Map<ModKey, KeyMapping> keys = new EnumMap<>(ModKey.class);

	abstract GameRenderState state();

	abstract SoundInstance sound(SoundEvent sound, float pitch);

	/** Called for every key and button event, repeats included. */
	public static void onInput(InputConstants.Key key, int action) {
		if (action == InputConstants.PRESS) {
			HELD.add(key.getName());
			CompassHud.pressed(key.getName());
		} else if (action == InputConstants.RELEASE) {
			HELD.remove(key.getName());
		}
	}

	@Override
	public String controlsKey(ModKey key) {
		if (keys.isEmpty()) {
			for (ModKey each : ModKey.values()) {
				keys.put(each, Internals.newKey(KeyMapping.class, each,
						InputConstants.Type.MOUSE, InputConstants.UNKNOWN.getType(), InputConstants.UNKNOWN.getValue()));
				Internals.addToControls(Minecraft.getInstance().options, keys.get(each));
			}
			KeyMapping.resetMapping();
		}
		return keys.get(key).saveString();
	}

	@Override
	public void setControlsKey(ModKey key, String name) {
		try {
			keys.get(key).setKey(InputConstants.getKey(name));
		} catch (IllegalArgumentException e) {
			// Not a key on this version.
		}
	}

	@Override
	public boolean isDown(String key) {
		return HELD.contains(key);
	}

	@Override
	public String anyDown() {
		return HELD.isEmpty() ? null : HELD.iterator().next();
	}

	@Override
	public File gameDirectory() {
		return Minecraft.getInstance().gameDirectory;
	}

	@Override
	public Object settingsScreen(Object parent) {
		return new MenuScreen((Screen) parent, CompassHud.settings());
	}

	@Override
	public void openMenu(Menu menu) {
		Adapter.open(new OverlayScreen(menu));
	}

	@Override
	public Object language() {
		return Language.getInstance();
	}

	@Override
	public Object session() {
		return Minecraft.getInstance().getConnection();
	}

	@Override
	public File worldFolder() {
		MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
		return server == null ? null : server.getWorldPath(LevelResource.ROOT).toFile();
	}

	@Override
	public String serverAddress() {
		ServerData server = Minecraft.getInstance().getCurrentServer();
		if (server == null) {
			return null;
		}
		// A realm can have another address each time.
		return server.isRealm() ? "realm " + server.name : server.ip;
	}

	@Override
	public String serverName() {
		return Minecraft.getInstance().getCurrentServer().name;
	}

	@Override
	public String dimension() {
		return Dimension.of(Minecraft.getInstance().level.dimension());
	}

	/**
	 * The HUD is prepared after the camera but before the world is drawn, so this puts the matrices
	 * together the way GameRenderer.renderLevel is about to.
	 */
	@Override
	public void captureView() {
		Minecraft minecraft = Minecraft.getInstance();
		CameraRenderState camera = state().levelRenderState.cameraRenderState;
		PoseStack sway = new PoseStack();
		BobInvoker bob = (BobInvoker) minecraft.gameRenderer;
		bob.compassHud$bobHurt(camera, sway);
		if (minecraft.options.bobView().get()) {
			bob.compassHud$bobView(camera, sway);
		}
		Matrix4f projection = new Matrix4f(camera.projectionMatrix).mul(sway.last().pose());
		CompassHud.worldDrawn(new View(camera.pos.x, camera.pos.y, camera.pos.z,
				projection.get(new float[16]), camera.viewRotationMatrix.get(new float[16])));
	}

	@Override
	public Target lookingAt(float partialTick) {
		Minecraft minecraft = Minecraft.getInstance();
		int distance = minecraft.options.getEffectiveRenderDistance() * 16;
		HitResult hit = minecraft.getCameraEntity().pick(distance, partialTick, false);
		Vec3 end = hit.getLocation();
		return hit.getType() == HitResult.Type.BLOCK
				? Target.side(end.x, end.y, end.z, ((BlockHitResult) hit).getDirection().ordinal())
				: Target.air(end.x, end.y, end.z);
	}

	@Override
	public void playWaypointSound(boolean placed) {
		Minecraft.getInstance().getSoundManager().play(placed
				? sound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1)
				: sound(SoundEvents.ITEM_PICKUP, 0.6f));
	}
}
