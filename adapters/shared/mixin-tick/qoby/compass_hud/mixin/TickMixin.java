package qoby.compass_hud.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import qoby.compass_hud.CompassHud;

@Mixin(Minecraft.class)
abstract class TickMixin {
	@Inject(method = "tick()V", at = @At("HEAD"))
	private void compassHud$tick(CallbackInfo ci) {
		CompassHud.tick();
	}
}
