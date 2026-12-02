package com.totemgorme.mixin;

import com.totemgorme.TotemCountStore;
import com.totemgorme.TotemCounter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.OptionalInt;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin {
    @Unique
    private static boolean totemGorme$reentrant = false;

    @Shadow
    protected abstract void renderLabelIfPresent(AbstractClientPlayerEntity player, Text text,
                                                 MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light);

    @Inject(method = "renderLabelIfPresent", at = @At("HEAD"), cancellable = true)
    private void totemGorme$appendTotemCount(AbstractClientPlayerEntity player, Text text,
                                             MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                                             int light, CallbackInfo ci) {
        if (totemGorme$reentrant || player == MinecraftClient.getInstance().player) {
            return;
        }
        OptionalInt totems = TotemCountStore.get(player.getUuid());
        if (totems.isEmpty()) {
            return;
        }
        totemGorme$reentrant = true;
        try {
            this.renderLabelIfPresent(player, TotemCounter.withTotemSuffix(text, totems.getAsInt()),
                    matrices, vertexConsumers, light);
        } finally {
            totemGorme$reentrant = false;
        }
        ci.cancel();
    }
}
