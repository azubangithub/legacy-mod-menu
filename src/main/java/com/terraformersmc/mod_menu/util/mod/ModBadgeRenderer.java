package com.terraformersmc.mod_menu.util.mod;

import com.terraformersmc.mod_menu.util.DrawingUtil;
import net.minecraft.client.Minecraft;

public final class ModBadgeRenderer {
    private ModBadgeRenderer() {
    }

    public static void draw(int startX, int startY, int endX, Mod mod) {
        Minecraft client = Minecraft.getMinecraft();
        int badgeX = startX;
        for (ModBadge badge : mod.getBadges()) {
            String text = badge.getDisplayName();
            int width = client.fontRenderer.getStringWidth(text) + 6;
            if (badgeX + width < endX) {
                DrawingUtil.drawBadge(badgeX, startY, width, text, badge.getOutlineColor(), badge.getFillColor(), badge.getTextColor());
                badgeX += width + 3;
            }
        }
    }
}
