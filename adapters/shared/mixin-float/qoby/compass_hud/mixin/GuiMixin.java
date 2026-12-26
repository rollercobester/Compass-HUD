package qoby.compass_hud.mixin;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import qoby.compass_hud.adapter.Canvas;

@Mixin(Gui.class)
abstract class GuiMixin {
	@Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;F)V", at = @At("RETURN"))
	private void compassHud$draw(GuiGraphics graphics, float partialTick, CallbackInfo ci) {
		Canvas.draw(graphics, partialTick);
	}
}
