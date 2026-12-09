package com.github.alexthe666.citadel.server.generation;

import com.github.alexthe666.citadel.config.ServerConfig;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

public class SpawnProbabilityModifier implements BiomeModifier {

    @Override
    public void modify(RegistryAccess registryAccess, Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase == Phase.MODIFY) {
            EnvironmentAttributeMap.Entry<Float, ?> entry = builder.getAttributes().get(EnvironmentAttributes.CREATURE_WORLD_GEN_SPAWN_PROBABILITY);
            float original = entry != null
                ? entry.applyModifier(EnvironmentAttributes.CREATURE_WORLD_GEN_SPAWN_PROBABILITY.defaultValue())
                : MobSpawnSettings.DEFAULT_CREATURE_WORLD_GEN_SPAWN_PROBABILITY;
            float probability = (float) (ServerConfig.chunkGenSpawnModifierVal) * original;
            builder.getAttributes().set(EnvironmentAttributes.CREATURE_WORLD_GEN_SPAWN_PROBABILITY, Math.clamp(probability, 0F, 1F));
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return makeCodec();
    }

    public static MapCodec<SpawnProbabilityModifier> makeCodec() {
        return MapCodec.unit(SpawnProbabilityModifier::new);
    }
}
