package mtr.psdarrival.mixin;

import mtr.block.BlockPSDAPGDoorBase;
import mtr.psdarrival.ArrivalLightController;
import mtr.render.RenderPSDAPGDoor;
import mtr.render.RenderTrains;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;

@Mixin(RenderPSDAPGDoor.class)
public abstract class RenderPSDAPGDoorMixin {
	@Inject(method = "render", at = @At("HEAD"))
	private void mtrPsdArrival$begin(
		BlockPSDAPGDoorBase.TileEntityPSDAPGDoorBase entity,
		float tickDelta,
		MatrixStack matrices,
		VertexConsumerProvider vertexConsumers,
		int light,
		int overlay,
		CallbackInfo ci
	) {
		ArrivalLightController.beginDoorRender(entity);
	}

	@Inject(method = "render", at = @At("RETURN"))
	private void mtrPsdArrival$end(
		BlockPSDAPGDoorBase.TileEntityPSDAPGDoorBase entity,
		float tickDelta,
		MatrixStack matrices,
		VertexConsumerProvider vertexConsumers,
		int light,
		int overlay,
		CallbackInfo ci
	) {
		ArrivalLightController.endDoorRender();
	}

	@Redirect(
		method = "render",
		at = @At(
			value = "INVOKE",
			target = "Lmtr/render/RenderTrains;scheduleRender(Lnet/minecraft/util/Identifier;ZLmtr/render/RenderTrains$QueuedRenderLayer;Ljava/util/function/BiConsumer;)V"
		)
	)
	private void mtrPsdArrival$redirectLightRender(
		Identifier texture,
		boolean translucent,
		RenderTrains.QueuedRenderLayer layer,
		BiConsumer<?, ?> consumer
	) {
		if (ArrivalLightController.isDoorLightTexture(texture)) {
			final Identifier resolvedTexture = ArrivalLightController.resolveLightTexture(texture);
			final RenderTrains.QueuedRenderLayer resolvedLayer = ArrivalLightController.resolveLightLayer(texture);
			RenderTrains.scheduleRender(resolvedTexture, translucent, resolvedLayer, castConsumer(consumer));
			return;
		}
		RenderTrains.scheduleRender(texture, translucent, layer, castConsumer(consumer));
	}

	@SuppressWarnings("unchecked")
	private static BiConsumer<MatrixStack, net.minecraft.client.render.VertexConsumer> castConsumer(BiConsumer<?, ?> consumer) {
		return (BiConsumer<MatrixStack, net.minecraft.client.render.VertexConsumer>) consumer;
	}
}
