package com.github.alexthe666.citadel.mixin;

import com.github.alexthe666.citadel.CitadelConstants;
import com.github.alexthe666.citadel.server.item.CitadelRecipes;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(SmithingMenu.class)
public class SmithingMenuMixin {
    // 26.4: createResult uses RecipeManager#getRecipeFor (Optional) instead of
    // getRecipesFor (List). Fall back to Citadel's programmatic smithing
    // recipes only when vanilla found none, preserving the old precedence
    // (custom recipes were appended after the vanilla candidates).
    @ModifyExpressionValue(
            method = "createResult",
            remap = CitadelConstants.REMAPREFS, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;")
    )
    private Optional<RecipeHolder<SmithingRecipe>> citadel_getRecipeFor(Optional<RecipeHolder<SmithingRecipe>> original, @Local SmithingRecipeInput input, @Local ServerLevel level) {
        if (original.isPresent()) {
            return original;
        }
        if (input.size() >= 2 && !input.getItem(0).isEmpty() && !input.getItem(1).isEmpty()) {
            for (RecipeHolder<SmithingRecipe> holder : CitadelRecipes.getSmithingRecipes()) {
                if (holder.value().matches(input, level)) {
                    return Optional.of(holder);
                }
            }
        }
        return original;
    }
}
