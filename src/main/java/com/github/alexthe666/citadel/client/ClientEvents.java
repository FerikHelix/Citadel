package com.github.alexthe666.citadel.client;

import com.github.alexthe666.citadel.client.render.CitadelLecternRenderer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InitializeClientRegistriesEvent;

@EventBusSubscriber(value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void registerClientRegistries(final InitializeClientRegistriesEvent event) {
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, Identifier.parse("citadel:lectern"), (net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider) CitadelLecternRenderer::new);
    }
}
