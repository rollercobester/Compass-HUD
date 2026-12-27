package qoby.compass_hud.adapter;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** 1.16 - 1.21.5. */
final class Era {
	private Era() {
	}

	static Object dimension() {
		return Minecraft.getInstance().level.dimension();
	}

	static Vec3 cameraPosition() {
		return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
	}
}
