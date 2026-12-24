package com.terraformersmc.mod_menu.util.mod.parent;

import com.terraformersmc.mod_menu.util.mod.Mod;
import com.terraformersmc.mod_menu.util.mod.ModBadge;
import com.terraformersmc.mod_menu.util.mod.ModIconHandler;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.Tuple;
import net.minecraftforge.fml.common.ModContainer;

import java.awt.Dimension;
import java.util.*;

public class DummyParentMod implements Mod {
    private final String id;
    private final Mod host;
    private final Set<String> badgeNames = new LinkedHashSet<String>();
    private final Set<ModBadge> badges = new LinkedHashSet<ModBadge>();

    public DummyParentMod(Mod host, String id) {
        this.host = host;
        this.id = id;
        reCalculateBadge();
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getName() {
        return id;
    }

    @Override
    public Tuple<DynamicTexture, Dimension> getIcon(ModIconHandler iconHandler, int i, boolean isSmall) {
        return iconHandler.createIcon(host != null ? host.getContainer() : null, "assets/mod_menu/textures/gui/parent_mod.png");
    }

    @Override
    public String getDescription() {
        return "";
    }

    @Override
    public String getVersion() {
        return "";
    }

    @Override
    public String getPrefixedVersion() {
        return "";
    }

    @Override
    public List<String> getAuthors() {
        return Collections.emptyList();
    }

    @Override
    public SortedMap<String, Set<String>> getCredits() {
        return new TreeMap<String, Set<String>>();
    }

    @Override
    public Set<ModBadge> getBadges() {
        return badges;
    }

    @Override
    public Set<String> getBadgeNames() {
        return badgeNames;
    }

    @Override
    public String getWebsite() {
        return null;
    }

    @Override
    public String getIssueTracker() {
        return null;
    }

    @Override
    public String getSource() {
        return null;
    }

    @Override
    public String getParent() {
        return null;
    }

    @Override
    public Set<String> getLicense() {
        return Collections.emptySet();
    }

    @Override
    public Map<String, String> getLinks() {
        return Collections.emptyMap();
    }

    @Override
    public ModMenuData getModMenuData() {
        return host != null ? host.getModMenuData() : null;
    }

    @Override
    public ModContainer getContainer() {
        return null;
    }
}
