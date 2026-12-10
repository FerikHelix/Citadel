package com.github.alexthe666.citadel.server.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * @author Alexthe666
 * @since 1.7.0
 *
 * CitadelTag is a datasynced tag for LivingEntity provided by citadel to be used by various mods.
 *
 * On NeoForge 26.4 this is a syncable data attachment: 26.4 rejects synced-data
 * accessors added to foreign entity classes by mixins, so the tag (and its
 * persistence) now lives in an attachment instead of SynchedEntityData.
 */
public class CitadelEntityData {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, "citadel");

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<CompoundTag>> CITADEL_DATA =
            ATTACHMENT_TYPES.register("citadel_data", () -> AttachmentType.builder(() -> new CompoundTag())
                    .serialize(new IAttachmentSerializer<>() {
                        @Override
                        public CompoundTag read(IAttachmentHolder holder, ValueInput input) {
                            return input.read("CitadelData", CompoundTag.CODEC).orElseGet(CompoundTag::new);
                        }

                        @Override
                        public boolean write(CompoundTag attachment, ValueOutput output) {
                            if (attachment.isEmpty()) {
                                return false;
                            }
                            output.store("CitadelData", CompoundTag.CODEC, attachment);
                            return true;
                        }
                    })
                    .sync(ByteBufCodecs.COMPOUND_TAG)
                    .build());

    public static CompoundTag getOrCreateCitadelTag(LivingEntity entity) {
        CompoundTag tag = getCitadelTag(entity);
        return tag == null ? new CompoundTag() : tag;
    }

    public static CompoundTag getCitadelTag(LivingEntity entity) {
        return entity instanceof ICitadelDataEntity ? ((ICitadelDataEntity) entity).getCitadelEntityData() : new CompoundTag();
    }

    public static void setCitadelTag(LivingEntity entity, CompoundTag tag) {
        if(entity instanceof ICitadelDataEntity){
            ((ICitadelDataEntity) entity).setCitadelEntityData(tag);
        }
    }
}
