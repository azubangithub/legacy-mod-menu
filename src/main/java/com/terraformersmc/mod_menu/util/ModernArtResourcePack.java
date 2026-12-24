package com.terraformersmc.mod_menu.util;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.terraformersmc.mod_menu.ModMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreenResourcePacks;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.ResourcePackListEntry;
import net.minecraft.client.resources.ResourcePackListEntryDefault;
import net.minecraft.client.resources.ResourcePackListEntryFound;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.MetadataSerializer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.commons.io.IOUtils;

import javax.annotation.Nullable;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Built-in optional resource pack providing the "Modern Art" GUI textures from modern_art/ in the mod JAR.
 * Registered into ResourcePackRepository and GuiScreenResourcePacks so players can toggle it in-game.
 */
@SideOnly(Side.CLIENT)
public class ModernArtResourcePack implements IResourcePack {
    public static final String PACK_NAME = "Modern Art";
    private static final String RESOURCE_ROOT = "modern_art/";
    private static final Set<String> RESOURCE_DOMAINS = Collections.singleton(ModMenu.MOD_ID);

    private static final Field ALL_ENTRIES_FIELD = findField(ResourcePackRepository.class, "field_110619_e", "repositoryEntriesAll");
    private static final Field SELECTED_ENTRIES_FIELD = findField(ResourcePackRepository.class, "field_110617_f", "repositoryEntries");
    private static final Constructor<ResourcePackRepository.Entry> ENTRY_CONSTRUCTOR = findEntryConstructor();

    private static ResourcePackRepository.Entry registeredEntry;

    private static Field findField(Class<?> clazz, String... names) {
        for (String name : names) {
            try {
                Field field = clazz.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
            }
        }
        ModMenu.LOGGER.error("Failed to locate ResourcePackRepository field among {}", (Object) names);
        return null;
    }

    private static Constructor<ResourcePackRepository.Entry> findEntryConstructor() {
        try {
            Constructor<ResourcePackRepository.Entry> ctor =
                    ResourcePackRepository.Entry.class.getDeclaredConstructor(ResourcePackRepository.class, IResourcePack.class);
            ctor.setAccessible(true);
            return ctor;
        } catch (NoSuchMethodException e) {
            ModMenu.LOGGER.error("Failed to locate ResourcePackRepository.Entry constructor", e);
            return null;
        }
    }

    public static void register() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.getResourcePackRepository() == null) {
            return;
        }
        ResourcePackRepository repo = mc.getResourcePackRepository();
        ResourcePackRepository.Entry entry = getOrCreateEntry(repo);
        if (entry == null) {
            return;
        }

        addToRepositoryAll(repo, entry);

        List<String> configured = mc.gameSettings.resourcePacks;
        if (configured.contains(PACK_NAME)) {
            boolean added = addToSelectedEntries(repo, entry, configured);
            if (added) {
                mc.refreshResources();
            }
        }
    }

    public static void onInitResourcePacksGui(GuiScreenResourcePacks gui) {
        Minecraft mc = Minecraft.getMinecraft();
        ResourcePackRepository repo = mc.getResourcePackRepository();
        ResourcePackRepository.Entry entry = getOrCreateEntry(repo);
        if (entry == null) {
            return;
        }

        addToRepositoryAll(repo, entry);

        List<ResourcePackListEntry> available = gui.getAvailableResourcePacks();
        List<ResourcePackListEntry> selected = gui.getSelectedResourcePacks();
        if (available == null || selected == null) {
            return;
        }

        if (containsEntry(available, entry) || containsEntry(selected, entry)) {
            return;
        }

        List<ResourcePackRepository.Entry> repoSelected = repo.getRepositoryEntries();
        if (repoSelected.contains(entry)) {
            insertIntoSelectedGuiList(gui, selected, entry, repoSelected);
        } else {
            available.add(new ResourcePackListEntryFound(gui, entry));
        }
    }

    private static ResourcePackRepository.Entry getOrCreateEntry(ResourcePackRepository repo) {
        if (registeredEntry != null) {
            return registeredEntry;
        }
        if (ALL_ENTRIES_FIELD == null || SELECTED_ENTRIES_FIELD == null || ENTRY_CONSTRUCTOR == null) {
            return null;
        }
        try {
            ResourcePackRepository.Entry entry = ENTRY_CONSTRUCTOR.newInstance(repo, new ModernArtResourcePack());
            entry.updateResourcePack();
            registeredEntry = entry;
            return entry;
        } catch (Throwable t) {
            ModMenu.LOGGER.error("Failed to create Modern Art built-in resource pack entry", t);
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static void addToRepositoryAll(ResourcePackRepository repo, ResourcePackRepository.Entry entry) {
        try {
            List<ResourcePackRepository.Entry> all = (List<ResourcePackRepository.Entry>) ALL_ENTRIES_FIELD.get(repo);
            if (all != null && !all.contains(entry)) {
                all.add(entry);
            }
        } catch (IllegalAccessException e) {
            ModMenu.LOGGER.error("Failed to register Modern Art pack in repositoryEntriesAll", e);
        }
    }

    @SuppressWarnings("unchecked")
    private static boolean addToSelectedEntries(ResourcePackRepository repo, ResourcePackRepository.Entry entry, List<String> configured) {
        try {
            List<ResourcePackRepository.Entry> selected = (List<ResourcePackRepository.Entry>) SELECTED_ENTRIES_FIELD.get(repo);
            if (selected == null || selected.contains(entry)) {
                return false;
            }
            int targetIdx = configured.indexOf(PACK_NAME);
            int insertAt = selected.size();
            for (int i = 0; i < selected.size(); i++) {
                int existingIdx = configured.indexOf(selected.get(i).getResourcePackName());
                if (existingIdx > targetIdx) {
                    insertAt = i;
                    break;
                }
            }
            selected.add(insertAt, entry);
            return true;
        } catch (IllegalAccessException e) {
            ModMenu.LOGGER.error("Failed to restore Modern Art pack selection", e);
            return false;
        }
    }

    private static void insertIntoSelectedGuiList(GuiScreenResourcePacks gui,
                                                  List<ResourcePackListEntry> selected,
                                                  ResourcePackRepository.Entry entry,
                                                  List<ResourcePackRepository.Entry> repoSelected) {
        int targetIdx = repoSelected.indexOf(entry);
        int insertAt = selected.size();
        for (int i = 0; i < selected.size(); i++) {
            ResourcePackListEntry listEntry = selected.get(i);
            if (listEntry instanceof ResourcePackListEntryDefault) {
                insertAt = i;
                break;
            }
            if (listEntry instanceof ResourcePackListEntryFound) {
                ResourcePackRepository.Entry existing = ((ResourcePackListEntryFound) listEntry).getResourcePackEntry();
                int existingIdx = repoSelected.indexOf(existing);
                if (existingIdx >= 0 && existingIdx < targetIdx) {
                    insertAt = i;
                    break;
                }
            }
        }
        selected.add(insertAt, new ResourcePackListEntryFound(gui, entry));
    }

    private static boolean containsEntry(List<ResourcePackListEntry> list, ResourcePackRepository.Entry target) {
        for (ResourcePackListEntry item : list) {
            if (item instanceof ResourcePackListEntryFound &&
                    target.equals(((ResourcePackListEntryFound) item).getResourcePackEntry())) {
                return true;
            }
        }
        return false;
    }

    private static String locationToPath(ResourceLocation location) {
        return "assets/" + location.getNamespace() + "/" + location.getPath();
    }

    @Nullable
    private static InputStream openPackResource(String relativePath) {
        if (relativePath == null || relativePath.contains("..")) {
            return null;
        }
        return ModernArtResourcePack.class.getResourceAsStream("/" + RESOURCE_ROOT + relativePath);
    }

    @Override
    public InputStream getInputStream(ResourceLocation location) throws IOException {
        if (!ModMenu.MOD_ID.equals(location.getNamespace())) {
            throw new FileNotFoundException(location.toString());
        }
        InputStream stream = openPackResource(locationToPath(location));
        if (stream == null) {
            throw new FileNotFoundException(location.toString());
        }
        return stream;
    }

    @Override
    public boolean resourceExists(ResourceLocation location) {
        if (!ModMenu.MOD_ID.equals(location.getNamespace())) {
            return false;
        }
        InputStream stream = openPackResource(locationToPath(location));
        if (stream != null) {
            IOUtils.closeQuietly(stream);
            return true;
        }
        return false;
    }

    @Override
    public Set<String> getResourceDomains() {
        return RESOURCE_DOMAINS;
    }

    @Nullable
    @Override
    public <T extends IMetadataSection> T getPackMetadata(MetadataSerializer metadataSerializer, String metadataSectionName) throws IOException {
        InputStream stream = openPackResource("pack.mcmeta");
        if (stream == null) {
            throw new FileNotFoundException(RESOURCE_ROOT + "pack.mcmeta");
        }
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
            JsonObject json = new JsonParser().parse(reader).getAsJsonObject();
            return metadataSerializer.parseMetadataSection(metadataSectionName, json);
        } catch (RuntimeException e) {
            throw new JsonParseException(e);
        } finally {
            IOUtils.closeQuietly(reader);
        }
    }

    @Nullable
    @Override
    public BufferedImage getPackImage() throws IOException {
        InputStream stream = openPackResource("pack.png");
        if (stream == null) {
            return null;
        }
        try {
            return TextureUtil.readBufferedImage(stream);
        } finally {
            IOUtils.closeQuietly(stream);
        }
    }

    @Override
    public String getPackName() {
        return PACK_NAME;
    }
}
