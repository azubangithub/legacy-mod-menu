package com.terraformersmc.mod_menu.gui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

public class UpdateCheckerTexturedButtonWidget extends GuiButton {
    private final ResourceLocation texture;
    private final int u;
    private final int v;
    private final int hoveredVOffset;
    private final int texWidth;
    private final int texHeight;

    public UpdateCheckerTexturedButtonWidget(int buttonId, int x, int y, int width, int height,
                                            int u, int v, int hoveredVOffset,
                                            ResourceLocation texture, int texWidth, int texHeight) {
        super(buttonId, x, y, width, height, "");
        this.texture = texture;
        this.u = u;
        this.v = v;
        this.hoveredVOffset = hoveredVOffset;
        this.texWidth = texWidth;
        this.texHeight = texHeight;
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        if (!this.visible) return;
        this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;

        mc.getTextureManager().bindTexture(texture);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableBlend();

        int currentV = this.v;
        if (this.hovered) {
            currentV += this.hoveredVOffset;
        }

        drawModalRectWithCustomSizedTexture(this.x, this.y, this.u, currentV, this.width, this.height, this.texWidth, this.texHeight);
        GlStateManager.disableBlend();
    }
}
