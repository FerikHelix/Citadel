package com.github.alexthe666.citadel.mixin;

import com.github.alexthe666.citadel.server.entity.CitadelEntityData;
import com.github.alexthe666.citadel.server.entity.ICitadelDataEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity implements ICitadelDataEntity {

    protected LivingEntityMixin(EntityType<? extends Entity> entityType, Level world) {
        super(entityType, world);
    }

    public CompoundTag getCitadelEntityData() {
        return getData(CitadelEntityData.CITADEL_DATA);
    }

    public void setCitadelEntityData(CompoundTag nbt) {
        setData(CitadelEntityData.CITADEL_DATA, nbt);
    }
}
