package com.github.alexthe666.citadel.mixin;

import com.github.alexthe666.citadel.CitadelConstants;
import com.github.alexthe666.citadel.server.event.EventMergeStructureSpawns;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.util.TriState;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.ChunkGenerator;

@Mixin(ChunkGenerator.class)
public class ChunkGeneratorMixin {
    @ModifyReturnValue(at = @At("RETURN"), remap = CitadelConstants.REMAPREFS, method = "getMobsAt(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/entity/MobCategory;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/util/random/WeightedList;")
    private WeightedList<MobSpawnSettings.SpawnerData> citadel_getMobsAt(WeightedList<MobSpawnSettings.SpawnerData> original, Level level, StructureManager structureManager, MobCategory mobCategory, BlockPos pos) {
        Holder<Biome> biome = level.getBiome(pos);
        MobSpawnSettings spawnSettings = biome.value().getModifiedEnvironmentAttributes()
            .applyModifier(net.minecraft.world.attribute.EnvironmentAttributes.NATURAL_MOB_SPAWNS, MobSpawnSettings.EMPTY);
        WeightedList<MobSpawnSettings.SpawnerData> biomeSpawns = spawnSettings.getMobsToSpawn(mobCategory);
        if (biomeSpawns != original) {
            EventMergeStructureSpawns event = new EventMergeStructureSpawns(structureManager, pos, mobCategory, original, biomeSpawns);
            NeoForge.EVENT_BUS.post(event);
            if (event.getResult() == TriState.TRUE) {
                return event.getStructureSpawns();
            }
        }

        return original;
    }

}
