package com.euruseve.startreroll.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class TextureButton extends Button {

    private final Identifier texture;
    private final int texW, texH;

    public TextureButton(int x, int y, int size, Identifier texture, int texW, int texH, OnPress onPress) {
        super(x, y, size, size, Component.empty(), onPress, DEFAULT_NARRATION);
        this.texture = texture;
        this.texW = texW;
        this.texH = texH;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        this.extractDefaultSprite(graphics); // фон кнопки

        int imgX = getX() + (getWidth() - texW) / 2;
        int imgY = getY() + (getHeight() - texH) / 2;
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, imgX, imgY, 0, 0, texW, texH, texW, texH);
    }
}