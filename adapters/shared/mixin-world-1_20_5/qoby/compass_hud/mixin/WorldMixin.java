package qoby.compass_hud.mixin;

import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import qoby.compass_hud.adapter.WorldView;

/** Only looks at the matrices. The parameters around them changed often, so this goes by their order. */
@Mixin(LevelRenderer.class)
abstract class WorldMixin {
	@ModifyVariable(method = "renderLevel", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private Matrix4f compassHud$seeModelView(Matrix4f matrix) {
		WorldView.modelView(matrix);
		return matrix;
	}

	@ModifyVariable(method = "renderLevel", at = @At("HEAD"), argsOnly = true, ordinal = 1)
	private Matrix4f compassHud$seeProjection(Matrix4f matrix) {
		WorldView.projection(matrix);
		return matrix;
	}
}
