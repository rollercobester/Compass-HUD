package qoby.compass_hud.mixin;

import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import qoby.compass_hud.adapter.Era;

@Mixin(GameRenderer.class)
abstract class WorldMixin {
	/** The world is done and its matrices are still in place. */
	@Inject(method = "renderItemInHand", at = @At("HEAD"))
	private void compassHud$captureView(CallbackInfo ci) {
		Era.capture();
	}
}
