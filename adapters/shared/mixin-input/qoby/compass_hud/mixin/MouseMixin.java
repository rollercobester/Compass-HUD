package qoby.compass_hud.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import qoby.compass_hud.adapter.Game;

@Mixin(MouseHandler.class)
abstract class MouseMixin {
	@Inject(method = "onButton(JLnet/minecraft/client/input/MouseButtonInfo;I)V", at = @At("HEAD"))
	private void compassHud$onButton(long window, MouseButtonInfo info, int action, CallbackInfo ci) {
		// A record, which code compiled for Java 8 cannot call directly.
		int button = ((InputWithModifiers) (Object) info).input();
		Game.onInput(InputConstants.Type.MOUSE.getOrCreate(button), action);
	}
}
