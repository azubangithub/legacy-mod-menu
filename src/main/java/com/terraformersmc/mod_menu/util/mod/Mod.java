package com.terraformersmc.mod_menu.util.mod;

import com.terraformersmc.mod_menu.ModMenu;
import com.terraformersmc.mod_menu.config.ModMenuConfig;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.Tuple;
import net.minecraftforge.fml.common.ModContainer;

import java.awt.Dimension;
import java.util.*;
import java.util.regex.Pattern;

public interface Mod {

    String getId();

    String getName();

    default String getTranslatedName() {
        String translationKey = "modmenu.nameTranslation." + getId();
        if (!I18n.hasKey(translationKey)) {
            translationKey = "mod_menu.nameTranslation." + getId();
        }
        if (!I18n.hasKey(translationKey)) {
            translationKey = "modmenu.nameTranslation." + getId().replace("_", "-");
        }
        if ((getId().equals("minecraft") || getId().equals("java") || ModMenu.getConfig().translateNames) && I18n.hasKey(translationKey)) {
            return I18n.format(translationKey);
        }
        return getName();
    }

    Tuple<DynamicTexture, Dimension> getIcon(ModIconHandler iconHandler, int i, boolean isSmall);

    default String getSummary() {
        return getTranslatedSummary();
    }

    default String getTranslatedSummary() {
        String translationKey = "modmenu.summaryTranslation." + getId();
        if (!I18n.hasKey(translationKey)) {
            translationKey = "mod_menu.summaryTranslation." + getId();
        }
        if (!I18n.hasKey(translationKey)) {
            translationKey = "modmenu.summaryTranslation." + getId().replace("_", "-");
        }
        if ((getId().equals("minecraft") || getId().equals("java") || ModMenu.getConfig().translateDescriptions) && I18n.hasKey(translationKey)) {
            return I18n.format(translationKey);
        }
        return getTranslatedDescription();
    }

    String getDescription();

    default String getTranslatedDescription() {
        String translatableDescriptionKey = "modmenu.descriptionTranslation." + getId();
        if (!I18n.hasKey(translatableDescriptionKey)) {
            translatableDescriptionKey = "mod_menu.descriptionTranslation." + getId();
        }
        if (!I18n.hasKey(translatableDescriptionKey)) {
            translatableDescriptionKey = "modmenu.descriptionTranslation." + getId().replace("_", "-");
        }
        if ((getId().equals("minecraft") || getId().equals("java") || ModMenu.getConfig().translateDescriptions) && I18n.hasKey(translatableDescriptionKey)) {
            return I18n.format(translatableDescriptionKey).replace("\\r\\n", "\n").replace("\\n", "\n").replace("\\r", "\n");
        }
        String desc = getDescription();
        if (desc != null) {
            return desc.replace("\\r\\n", "\n").replace("\\n", "\n").replace("\\r", "\n");
        }
        return "";
    }

    default void reCalculateBadge() {
        ModMenuConfig config = ModMenu.getConfig();

        Set<String> defaultBadges = new LinkedHashSet<String>(getBadgeNames());

        if (config.disabledModBadges.containsKey(getId())) {
            defaultBadges.removeAll(config.disabledModBadges.get(getId()));
        }

        this.getBadges().clear();
        if (!config.disableDefaultBadgesAll && !config.disableDefaultBadges.contains(getId())) {
            this.getBadges().addAll(ModBadge.convert(defaultBadges, this.getId()));
        }
        Set<String> badgelist = config.modBadges.get(this.getId());
        if (badgelist != null) {
            this.getBadges().addAll(ModBadge.convert(badgelist, this.getId()));
        }
    }

    String getVersion();

    String getPrefixedVersion();

    List<String> getAuthors();

    SortedMap<String, Set<String>> getCredits();

    Set<ModBadge> getBadges();

    Set<String> getBadgeNames();

    String getWebsite();

    String getIssueTracker();

    String getSource();

    String getParent();

    Set<String> getLicense();

    Map<String, String> getLinks();

    default boolean isHidden() {
        String id = getId();
        for (Pattern pattern : ModMenu.getConfig().getHiddenModPatterns()) {
            if (pattern.matcher(id).matches()) {
                return true;
            }
        }
        return false;
    }

    ModMenuData getModMenuData();

    ModContainer getContainer();

    class ModMenuData {
        private final Set<ModBadge> badges = new LinkedHashSet<ModBadge>();
        private final String parent;

        public ModMenuData(String parent) {
            this.parent = parent;
            badges.add(ModBadge.FORGE);
        }

        public Set<ModBadge> getBadges() {
            return badges;
        }

        public String getParent() {
            return parent;
        }
    }
}
