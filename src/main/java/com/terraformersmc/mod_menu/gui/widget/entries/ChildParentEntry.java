package com.terraformersmc.mod_menu.gui.widget.entries;

import com.terraformersmc.mod_menu.ModMenu;
import com.terraformersmc.mod_menu.gui.widget.ModListWidget;
import com.terraformersmc.mod_menu.util.mod.Mod;
import net.minecraft.client.Minecraft;

import java.util.List;

public class ChildParentEntry extends ChildEntry {
    private final int shownChildren;
    private final int allChildren;

    public ChildParentEntry(Mod mod, ParentEntry parent, List<ModListEntry> parents, ModListWidget list, boolean bottomChild, int shownChildren, int allChildren) {
        super(mod, parent, parents, list, bottomChild);
        this.shownChildren = shownChildren;
        this.allChildren = allChildren;
    }

    @Override
    public void drawEntry(int slotIndex, int x, int y, int listWidth, int slotHeight, int mouseX, int mouseY, boolean isSelected, float partialTicks) {
        super.drawEntry(slotIndex, x, y, listWidth, slotHeight, mouseX, mouseY, isSelected, partialTicks);
        ParentEntry.drawChildrenOverlay(this, x + getXOffset(), y, mouseX, mouseY, shownChildren, allChildren);
    }

    @Override
    public boolean mousePressed(int slotIndex, int mouseX, int mouseY, int mouseEvent, int relativeX, int relativeY) {
        int iconSize = ModMenu.getConfig().compactList ? COMPACT_ICON_SIZE : FULL_ICON_SIZE;
        boolean quickConfigure = ModMenu.getConfig().quickConfigure;
        if (relativeX <= iconSize + getXOffset()) {
            this.toggleChildren();
            return true;
        } else if (!quickConfigure && Minecraft.getSystemTime() - this.sinceLastClick < 250) {
            this.toggleChildren();
            return true;
        } else {
            return super.mousePressed(slotIndex, mouseX, mouseY, mouseEvent, relativeX, relativeY);
        }
    }

    public void toggleChildren() {
        String id = getMod().getId();
        if (list.getParent().showModChildren.contains(id)) {
            list.getParent().showModChildren.remove(id);
        } else {
            list.getParent().showModChildren.add(id);
        }
        list.filter(list.getParent().getSearchInput(), false, false);
    }
}
