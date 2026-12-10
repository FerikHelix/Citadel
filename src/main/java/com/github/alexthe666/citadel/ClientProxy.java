package com.github.alexthe666.citadel;

import com.github.alexthe666.citadel.animation.IAnimatedEntity;
import com.github.alexthe666.citadel.client.gui.GuiCitadelBook;
import com.github.alexthe666.citadel.client.render.CitadelLecternRenderer;
import com.github.alexthe666.citadel.client.render.FancyItemRenderer;
import com.github.alexthe666.citadel.client.render.item.FancyItemModel;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import com.github.alexthe666.citadel.client.render.pathfinding.WorldEventContext;
import com.github.alexthe666.citadel.client.tick.ClientTickRateTracker;
import com.github.alexthe666.citadel.server.entity.CitadelEntityData;
import com.github.alexthe666.citadel.server.entity.pathfinding.raycoms.Pathfinding;
import com.github.alexthe666.citadel.server.event.EventChangeEntityTickRate;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.client.core.registries.ClientRegistries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.common.NeoForge;

public class ClientProxy extends ServerProxy {

    public ClientProxy() {
        super();
    }

    public void onClientInit() {
    }

    // NeoForge 26.4.0.4-beta removed DeferredClientRegister. Plain
    // DeferredRegister against the vanilla client registry key registers
    // during the RegisterEvent phase, while the client registries are
    // temporarily unfrozen.
    public static final DeferredRegister<net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider<?, ?>> BLOCK_ENTITY_RENDERERS =
            DeferredRegister.create(ClientRegistries.BLOCK_ENTITY_RENDERER, "citadel");

    public static final DeferredRegister<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> SPECIAL_MODEL_RENDERERS =
            DeferredRegister.create(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, "citadel");
    public static final DeferredRegister<MapCodec<? extends ItemModel.Unbaked>> ITEM_MODELS =
            DeferredRegister.create(ClientRegistries.ITEM_MODEL_TYPE, "citadel");

    static {
        BLOCK_ENTITY_RENDERERS.register("lectern",
                () -> (net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider) CitadelLecternRenderer::new);
        SPECIAL_MODEL_RENDERERS.register("fancy_item", () -> FancyItemRenderer.Unbaked.MAP_CODEC);
        ITEM_MODELS.register("custom_render_display", () -> FancyItemModel.Unbaked.MAP_CODEC);
    }

    @SubscribeEvent
    public void renderWorldLastEvent(RenderLevelStageEvent.AfterOpaqueBlocks event) {
        if (Pathfinding.isDebug()) {
            WorldEventContext.INSTANCE.renderWorldLastEvent(event);
        }
    }

    @SubscribeEvent
    public void clientTick(net.neoforged.neoforge.client.event.ClientTickEvent.Pre event) {
        if (!isGamePaused() && Minecraft.getInstance().isRunning() && Minecraft.getInstance().level != null && Minecraft.getInstance().player != null) {
            ClientTickRateTracker.getForClient(Minecraft.getInstance()).masterTick();
        }
    }

    @Override
    public float getMouseOverProgress(ItemStack itemStack) {
        return 0.0F;
    }

    @Override
    public void handleAnimationPacket(int entityId, int index) {
        if (Minecraft.getInstance().level != null) {
            IAnimatedEntity entity = (IAnimatedEntity) Minecraft.getInstance().level.getEntity(entityId);
            if (entity != null) {
                if (index == -1) {
                    entity.setAnimation(IAnimatedEntity.NO_ANIMATION);
                } else {
                    entity.setAnimation(entity.getAnimations()[index]);
                }
                entity.setAnimationTick(0);
            }
        }
    }

    @Override
    public void handlePropertiesPacket(String propertyID, CompoundTag compound, int entityID) {
        if (compound == null || Minecraft.getInstance().level == null) {
            return;
        }
        Entity entity = Minecraft.getInstance().level.getEntity(entityID);
        if ((propertyID.equals("CitadelPatreonConfig") || propertyID.equals("CitadelTagUpdate")) && entity instanceof LivingEntity) {
            CitadelEntityData.setCitadelTag((LivingEntity) entity, compound);
        }
    }

    @Override
    public void handleClientTickRatePacket(CompoundTag compound) {
        ClientTickRateTracker.getForClient(Minecraft.getInstance()).syncFromServer(compound);
    }

    @Override
    public Object getISTERProperties() {
        return null;
    }

    @Override
    public void openBookGUI(ItemStack book) {
        Minecraft.getInstance().setScreenAndShow(new GuiCitadelBook(book));
    }

    public boolean isGamePaused() {
        return Minecraft.getInstance().isPaused();
    }

    public Player getClientSidePlayer() {
        return Minecraft.getInstance().player;
    }

    public boolean canEntityTickClient(Level level, Entity entity) {
        ClientTickRateTracker tracker = ClientTickRateTracker.getForClient(Minecraft.getInstance());
        if (tracker.isTickingHandled(entity)) {
            return false;
        } else if (!tracker.hasNormalTickRate(entity)) {
            EventChangeEntityTickRate event = new EventChangeEntityTickRate(entity, tracker.getEntityTickLengthModifier(entity));
            NeoForge.EVENT_BUS.post(event);
            if (event.isCanceled()) {
                return true;
            } else {
                tracker.addTickBlockedEntity(entity);
                return false;
            }
        }
        return true;
    }
}
