package com.github.alexthe666.citadel.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.sounds.SoundEvents;

public class BookPageButton extends Button {
    private final boolean isForward;
    private final boolean playTurnSound;
    private GuiBasicBook bookGUI;

    public BookPageButton(GuiBasicBook bookGUI, int x, int y, boolean isForward, OnPress onPress, boolean playTurnSound) {
        super(x, y, 23, 13, CommonComponents.EMPTY, onPress, DEFAULT_NARRATION);
        this.isForward = isForward;
        this.playTurnSound = playTurnSound;
        this.bookGUI = bookGUI;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics) {
        int u = 0;
        int v = 0;
        if (this.isHovered()) {
            u += 23;
        }
        if (!this.isForward) {
            v += 13;
        }
        drawNextArrow(graphics, this.getX(), this.getY(), u, v, 18, 12);
    }

    public void drawNextArrow(GuiGraphicsExtractor graphics, int x, int y, int u, int v, int width, int height) {
        if (this.isHovered()) {
            int color = bookGUI.getWidgetColor();
            int r = (color & 0xFF0000) >> 16;
            int g = (color & 0xFF00) >> 8;
            int b = (color & 0xFF);
            BookBlit.blitWithColor(graphics, bookGUI.getBookWidgetTexture(), x, y, 100, u, v, width, height, 256, 256, r, g, b, 255);
        } else {
            BookBlit.blitWithColor(graphics, bookGUI.getBookWidgetTexture(), x, y, 100, u, v, width, height, 256, 256, 255, 255, 255, 255);
        }
    }

    @Override
    public void playDownSound(SoundManager soundManager) {
        if (this.playTurnSound) {
            soundManager.play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F, 1.0F));
        }
    }
}
