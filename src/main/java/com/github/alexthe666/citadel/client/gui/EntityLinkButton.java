package com.github.alexthe666.citadel.client.gui;

import com.github.alexthe666.citadel.client.gui.data.EntityLinkData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.HashMap;
import java.util.Map;


public class EntityLinkButton extends Button {

    private static final Map<EntityType<?>, Entity> renderedEntities = new HashMap<>();
    private static final Map<EntityType<?>, EntityRenderState> cachedRenderStates = new HashMap<>();
    private static final Map<EntityType<?>, Integer> cachedRenderTicks = new HashMap<>();
    private final EntityLinkData data;
    private final GuiBasicBook bookGUI;

    public EntityLinkButton(GuiBasicBook bookGUI, EntityLinkData linkData, int k, int l, Button.OnPress o) {
        super(k + linkData.x() - 12, l + linkData.y(), (int) (24 * linkData.scale()), (int) (24 * linkData.scale()), CommonComponents.EMPTY, o, DEFAULT_NARRATION);
        this.data = linkData;
        this.bookGUI = bookGUI;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor guiGraphics) {
        float f = (float) data.scale();
        int x = this.getX();
        int y = this.getY();
        int size = Math.round(24 * f);

        drawBtn(false, guiGraphics, x, y, 0, 30, size, size);

        Entity model = renderedEntities.get(data.entity());
        if (model == null) {
            Entity newEntity = data.entity().create(Minecraft.getInstance().level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
            if (newEntity != null) {
                renderedEntities.put(data.entity(), newEntity);
            }
            model = renderedEntities.get(data.entity());
        }

        if (model != null) {
            int tickCount = Minecraft.getInstance().player.tickCount;
            model.tickCount = tickCount;
            // Re-extracting render state for every icon every frame is the main
            // cost of the index page in 26.4's deferred renderer. Preview
            // animation advances on game ticks anyway, so cache per tickCount.
            EntityRenderState renderState = cachedRenderStates.get(data.entity());
            Integer cachedTick = cachedRenderTicks.get(data.entity());
            if (renderState == null || cachedTick == null || cachedTick != tickCount) {
                renderState = GuiBasicBook.createEntityRenderState(model);
                cachedRenderStates.put(data.entity(), renderState);
                cachedRenderTicks.put(data.entity(), tickCount);
            }
            int x0 = x + Math.round(f * 4);
            int y0 = y + Math.round(f * 4);
            int x1 = x + Math.round(f * 20);
            int y1 = y + Math.round(f * 20);
            guiGraphics.enableScissor(x0, y0, x1, y1);
            EntityPortraitWidget.extractEntityInInventoryFollowsMouse(
                guiGraphics, x0, y0, x1, y1, size * 0.45F, 0.0625F, 0.025F, renderState
            );
            guiGraphics.disableScissor();
        }

        boolean hovered = this.isHovered();
        if (hovered) {
            bookGUI.setEntityTooltip(this.data.hoverText());
        }
        drawBtn(!hovered, guiGraphics, x, y, 0, hovered ? 48 : 24, size, size);
    }

    public void drawBtn(boolean color, GuiGraphicsExtractor guiGraphics, int x, int y, int u, int v, int width, int height) {
        if (color) {
            int widgetColor = bookGUI.getWidgetColor();
            int r = (widgetColor & 0xFF0000) >> 16;
            int g = (widgetColor & 0xFF00) >> 8;
            int b = (widgetColor & 0xFF);
            BookBlit.blitWithColor(guiGraphics, bookGUI.getBookWidgetTexture(), x, y, 0, (float) u, (float) v, width, height, 256, 256, r, g, b, 255);
        } else {
            guiGraphics.blit(GuiPipeline.TEXTURED, bookGUI.getBookWidgetTexture(), x, y, u, v, width, height, 256, 256);
        }
    }

}
