package qoby.compass_hud.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** The game's own swaying from walking and getting hurt, which it adds to the projection. */
@Mixin(GameRenderer.class)
public interface BobInvoker {
	@Invoker("bobHurt")
	void compassHud$bobHurt(CameraRenderState camera, PoseStack pose);

	@Invoker("bobView")
	void compassHud$bobView(CameraRenderState camera, PoseStack pose);
}
