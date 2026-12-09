package com.github.alexthe666.citadel.mixin.client;

import com.github.alexthe666.citadel.CitadelConstants;
import com.github.alexthe666.citadel.client.event.EventGetOutlineColor;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.util.TriState;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {

    @ModifyExpressionValue(
        method = "extractRenderState",
        remap = CitadelConstants.REMAPREFS,
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getTeamColor()I")
    )
    private int citadel_getTeamColor(int original, @Local(argsOnly = true) Entity entity) {
        EventGetOutlineColor event = new EventGetOutlineColor(entity, original);
        NeoForge.EVENT_BUS.post(event);
        if (event.getResult() == TriState.TRUE) {
            return event.getColor();
        }
        return original;
    }
}
