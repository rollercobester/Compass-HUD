package qoby.compass_hud.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import qoby.compass_hud.adapter.Game;

@Mixin(KeyboardHandler.class)
abstract class KeyboardMixin {
	@Inject(method = "keyPress(JILnet/minecraft/client/input/KeyEvent;)V", at = @At("HEAD"))
	private void compassHud$onKey(long window, int action, KeyEvent event, CallbackInfo ci) {
		Game.onInput(InputConstants.getKey(event), action);
	}
}
