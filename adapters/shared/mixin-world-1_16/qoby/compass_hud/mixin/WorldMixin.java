package qoby.compass_hud.mixin;

import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import qoby.compass_hud.adapter.WorldView;

@Mixin(LevelRenderer.class)
abstract class WorldMixin {
	@Inject(method = "renderLevel", at = @At("HEAD"))
	private void compassHud$captureView(CallbackInfo ci) {
		WorldView.capture();
	}
}
