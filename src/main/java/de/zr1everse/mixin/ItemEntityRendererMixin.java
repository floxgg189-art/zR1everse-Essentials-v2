package de.zr1everse.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.zr1everse.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Groesse und Darstellung von Items am Boden. */
@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin {
    private static final String SUBMIT = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;"
            + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;"
            + "Lnet/minecraft/client/renderer/state/CameraRenderState;)V";

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;"
            + "Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V", at = @At("TAIL"), require = 0)
    private void zr1$stopSpin(CallbackInfo ci, @Local(argsOnly = true) ItemEntityRenderState state) {
        if (Config.get.enabled && Config.get.lootMode != 0) {
            // Drehung = ageInTicks / 20 + bobOffset, so wird sie zu 0
            state.ageInTicks = -state.bobOffset * 20.0F;
        }
    }

    @Inject(method = SUBMIT, at = @At("HEAD"), require = 0)
    private void zr1$push(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        pose.pushPose();
        if (!Config.get.enabled) return;

        float size = Config.get.itemSize / 100.0F;
        pose.scale(size, size, size);

        var player = Minecraft.getInstance().player;
        int mode = Config.get.lootMode;
        if ((mode == 1 || mode == 2) && player != null) {
            pose.mulPose(Axis.YP.rotationDegrees(-player.getViewYRot(1.0F)));
            if (mode == 1) pose.scale(1.0F, 1.0F, 0.02F);
        } else if (mode == 3) {
            pose.translate(0.0F, 0.03F, -0.25F);
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        }
    }

    @Inject(method = SUBMIT, at = @At("RETURN"), require = 0)
    private void zr1$pop(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        pose.popPose();
    }
}
