package qoby.compass_hud.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import qoby.compass_hud.adapter.Canvas;

@Mixin(Gui.class)
abstract class GuiMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V", at = @At("RETURN"))
	private void compassHud$draw(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
		if (!Minecraft.getInstance().options.hideGui) {
			Canvas.draw(graphics, delta.getGameTimeDeltaPartialTick(true));
		}
	}
}
