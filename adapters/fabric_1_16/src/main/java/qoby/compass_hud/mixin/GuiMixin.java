package qoby.compass_hud.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import qoby.compass_hud.adapter.Canvas;

@Mixin(Gui.class)
abstract class GuiMixin {
	@Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;F)V", at = @At("RETURN"))
	private void compassHud$draw(PoseStack pose, float partialTick, CallbackInfo ci) {
		Canvas.draw(pose, partialTick);
	}
}
