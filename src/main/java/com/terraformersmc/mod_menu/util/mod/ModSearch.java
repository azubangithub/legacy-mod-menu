package com.terraformersmc.mod_menu.util.mod;

import com.terraformersmc.mod_menu.ModMenu;
import com.terraformersmc.mod_menu.gui.ModsScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.Tuple;

import java.util.*;

public class ModSearch {

    private static final class SearchTerms {
        final String library = term("modmenu.searchTerms.library", "library");
        final String modpack = term("modmenu.searchTerms.modpack", "modpack");
        final String deprecated = term("modmenu.searchTerms.deprecated", "deprecated");
        final String clientside = term("modmenu.searchTerms.clientside", "client");
        final String forge = term("modmenu.searchTerms.forge", "forge");
        final String liteloader = term("modmenu.searchTerms.liteloader", "liteloader");
        final String cleanroom = term("modmenu.searchTerms.cleanroom", "cleanroom");
        final String configurable = term("modmenu.searchTerms.configurable", "config");
        final boolean showLibraries = ModMenu.getConfig().showLibraries;

        private static String term(String key, String fallback) {
            return (I18n.hasKey(key) ? I18n.format(key) : fallback).toLowerCase(Locale.ROOT);
        }
    }

    public static boolean validSearchQuery(String query) {
        return query != null && !query.trim().isEmpty();
    }

    public static List<Mod> search(ModsScreen screen, String query, List<Mod> candidates) {
        boolean showLibraries = ModMenu.getConfig().showLibraries;
        if (!validSearchQuery(query)) {
            List<Mod> result = new ArrayList<Mod>(candidates.size());
            for (Mod child : candidates) {
                if (!child.isHidden() && (showLibraries || !child.getBadges().contains(ModBadge.LIBRARY))) {
                    result.add(child);
                }
            }
            return result;
        }

        final String cleanQuery = query.toLowerCase(Locale.ROOT).trim();
        final SearchTerms terms = new SearchTerms();
        List<Tuple<Mod, Integer>> matches = new ArrayList<Tuple<Mod, Integer>>();

        for (Mod candidate : candidates) {
            int score = passesFilters(screen, candidate, cleanQuery, terms);
            if (score > 0) {
                matches.add(new Tuple<Mod, Integer>(candidate, score));
            }
        }

        matches.sort(new Comparator<Tuple<Mod, Integer>>() {
            @Override
            public int compare(Tuple<Mod, Integer> a, Tuple<Mod, Integer> b) {
                return b.getSecond() - a.getSecond();
            }
        });

        List<Mod> sortedMods = new ArrayList<Mod>(matches.size());
        for (Tuple<Mod, Integer> tuple : matches) {
            sortedMods.add(tuple.getFirst());
        }
        return sortedMods;
    }

    public static int countMatches(ModsScreen screen, String query, List<Mod> candidates) {
        boolean showLibraries = ModMenu.getConfig().showLibraries;
        int count = 0;
        if (!validSearchQuery(query)) {
            for (Mod child : candidates) {
                if (!child.isHidden() && (showLibraries || !child.getBadges().contains(ModBadge.LIBRARY))) {
                    count++;
                }
            }
            return count;
        }

        final String cleanQuery = query.toLowerCase(Locale.ROOT).trim();
        final SearchTerms terms = new SearchTerms();
        for (Mod candidate : candidates) {
            if (passesFilters(screen, candidate, cleanQuery, terms) > 0) {
                count++;
            }
        }
        return count;
    }

    private static int passesFilters(ModsScreen screen, Mod mod, String query, SearchTerms terms) {
        // Check hidden status and library visibility before touching strings
        if (mod.isHidden() || (!terms.showLibraries && mod.getBadges().contains(ModBadge.LIBRARY))) {
            return 0;
        }

        String modId = mod.getId();
        String modName = mod.getName();
        String modTranslatedName = mod.getTranslatedName();

        if (modName.toLowerCase(Locale.ROOT).contains(query)
                || modTranslatedName.toLowerCase(Locale.ROOT).contains(query)
                || modId.toLowerCase(Locale.ROOT).contains(query)) {
            return query.length() >= 3 ? 2 : 1;
        }

        Set<ModBadge> badges = mod.getBadges();
        boolean hasCustomBadge = false;
        for (Map.Entry<String, ModBadge> badgeEntry : ModBadge.CUSTOM_BADGES.entrySet()) {
            if (!badges.contains(badgeEntry.getValue())) {
                continue;
            }
            String termKey = "modmenu.searchTerms." + badgeEntry.getKey();
            String searchTerms = I18n.hasKey(termKey) ? I18n.format(termKey) : badgeEntry.getValue().getDisplayName();
            if (searchTerms.toLowerCase(Locale.ROOT).contains(query)) {
                hasCustomBadge = true;
                break;
            }
        }

        String modDescription = mod.getDescription();
        String modSummary = mod.getSummary();

        if (modDescription.toLowerCase(Locale.ROOT).contains(query)
                || modSummary.toLowerCase(Locale.ROOT).contains(query)
                || authorMatches(mod, query)
                || (terms.library.contains(query) && badges.contains(ModBadge.LIBRARY))
                || (terms.forge.contains(query) && badges.contains(ModBadge.FORGE))
                || (terms.liteloader.contains(query) && badges.contains(ModBadge.LITELOADER))
                || (terms.cleanroom.contains(query) && badges.contains(ModBadge.CLEANROOM))
                || (terms.modpack.contains(query) && badges.contains(ModBadge.MODPACK))
                || (terms.deprecated.contains(query) && badges.contains(ModBadge.DEPRECATED))
                || (terms.clientside.contains(query) && badges.contains(ModBadge.CLIENT))
                || hasCustomBadge
                || (terms.configurable.contains(query) && screen.getModHasConfigScreen(mod.getContainer()))
        ) {
            return 1;
        }

        // Allow parent to pass filter if a child passes
        if (ModMenu.PARENT_MAP.containsKey(mod)) {
            for (Mod child : ModMenu.PARENT_MAP.get(mod)) {
                int result = passesFilters(screen, child, query, terms);
                if (result > 0) {
                    return result;
                }
            }
        }
        return 0;
    }

    private static boolean authorMatches(Mod mod, String query) {
        for (String author : mod.getAuthors()) {
            if (author.toLowerCase(Locale.ROOT).contains(query)) {
                return true;
            }
        }
        return false;
    }
}
