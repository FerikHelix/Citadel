package com.github.alexthe666.citadel.mixin.client;

import com.github.alexthe666.citadel.CitadelConstants;
import com.github.alexthe666.citadel.client.event.EventPosePlayerHand;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {

    @Inject(at = @At("TAIL"), remap = CitadelConstants.REMAPREFS, method = "setupAnim")
    private void citadel_poseHands(HumanoidRenderState state, CallbackInfo ci) {
        LivingEntity entity = Minecraft.getInstance().player;
        if (entity == null) {
            return;
        }
        HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;
        NeoForge.EVENT_BUS.post(new EventPosePlayerHand(entity, model, false));
        NeoForge.EVENT_BUS.post(new EventPosePlayerHand(entity, model, true));
    }
}
