package qoby.compass_hud.mixin;

import net.minecraft.client.gui.components.BossHealthOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import qoby.compass_hud.CompassHud;

/** 26.1+. */
@Mixin(BossHealthOverlay.class)
abstract class BossBarMixin {
	/** Where the first bar goes. Not required, so that another mod that moves the bars is no reason to crash. */
	@ModifyConstant(method = "extractRenderState", constant = @Constant(intValue = 12), require = 0)
	private int compassHud$makeRoom(int top) {
		return top + CompassHud.bossBarShift();
	}
}
