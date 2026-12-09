package com.github.alexthe666.citadel.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class BookBlit {

    public static void blitWithColor(GuiGraphicsExtractor guiGraphics, Identifier texture, int x, int y, int u, int v, int width, int height, int textureWidth, int textureHeight, int r, int g, int b, int a) {
        blitWithColor(guiGraphics, texture, x, y, 0, (float) u, (float) v, width, height, textureWidth, textureHeight, r, g, b, a);
    }

    public static void blitWithColor(GuiGraphicsExtractor guiGraphics, Identifier texture, int x, int y, int zLevel, int u, int v, int width, int height, int r, int g, int b, int a) {
        blitWithColor(guiGraphics, texture, x, y, 0, (float) u, (float) v, width, height, 256, 256, r, g, b, a);
    }

    public static void blitWithColor(GuiGraphicsExtractor guiGraphics, Identifier texture, int x, int y, int zLevel, float u, float v, int width, int height, int textureWidth, int textureHeight, int r, int g, int b, int a) {
        blitWithColor(guiGraphics, texture, x, y, x + width, y + height, zLevel, width, height, u, v, textureWidth, textureHeight, r, g, b, a);
    }

    public static void blitWithColor(GuiGraphicsExtractor guiGraphics, Identifier texture, int x, int y, int zLevel, int u, int v, int width, int height, int srcWidth, int srcHeight, int textureWidth, int textureHeight, int r, int g, int b, int a) {
        blitWithColor(guiGraphics, texture, x, y, x + width, y + height, zLevel, srcWidth, srcHeight, u, v, textureWidth, textureHeight, r, g, b, a);
    }

    private static void blitWithColor(GuiGraphicsExtractor guiGraphics, Identifier texture, int startX, int startY, int endX, int endY, int zLevel, int srcWidth, int srcHeight, float u, float v, int textureWidth, int textureHeight, int r, int g, int b, int a) {
        int color = ARGB.color(a, r, g, b);
        guiGraphics.blit(GuiPipeline.TEXTURED, texture, startX, startY, u, v, endX - startX, endY - startY, srcWidth, srcHeight, textureWidth, textureHeight, color);
    }
}
