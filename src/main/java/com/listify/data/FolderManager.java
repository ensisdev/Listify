package com.listify.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.listify.ListifyMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Dünya ve sunucu klasörlerini ayrı JSON dosyalarında yönetir.
 * config/listify/worlds.json  — singleplayer
 * config/listify/servers.json — multiplayer
 */
public class FolderManager {

    private static final FolderManager INSTANCE = new FolderManager();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String CONFIG_DIR = "listify";

    private final List<ListifyFolder> worldFolders  = new ArrayList<>();
    private final List<ListifyFolder> serverFolders = new ArrayList<>();

    private Path worldsPath;
    private Path serversPath;

    private FolderManager() {}

    public static FolderManager getInstance() { return INSTANCE; }

    public void init() {
        Path base = FabricLoader.getInstance().getConfigDir().resolve(CONFIG_DIR);
        worldsPath  = base.resolve("worlds.json");
        serversPath = base.resolve("servers.json");
        loadAll();
    }

    public Path getConfigBase() {
        return FabricLoader.getInstance().getConfigDir().resolve(CONFIG_DIR);
    }

    public Path getDefaultWorldsExportPath() {
        return getConfigBase().resolve("exported-worlds.json");
    }

    public Path getDefaultServersExportPath() {
        return getConfigBase().resolve("exported-servers.json");
    }

    /** JSON dosyasına tüm dünya klasörlerini yazar. */
    public void exportWorlds(Path dest) throws IOException {
        Files.createDirectories(dest.getParent());
        try (Writer writer = Files.newBufferedWriter(dest)) {
            GSON.toJson(worldFolders, writer);
        }
    }

    /** JSON dosyasına tüm sunucu klasörlerini yazar. */
    public void exportServers(Path dest) throws IOException {
        Files.createDirectories(dest.getParent());
        try (Writer writer = Files.newBufferedWriter(dest)) {
            GSON.toJson(serverFolders, writer);
        }
    }

    /**
     * @param replace true ise mevcut liste tamamen dosyadaki ile değiştirilir;
     *                false ise klasörler id ile birleştirilir, giriş listeleri birleşir.
     */
    public void importWorlds(Path src, boolean replace) throws IOException {
        List<ListifyFolder> loaded = readFolderList(src);
        if (replace) {
            worldFolders.clear();
            worldFolders.addAll(loaded);
        } else {
            mergeFolderLists(worldFolders, loaded);
        }
        saveWorlds();
    }

    public void importServers(Path src, boolean replace) throws IOException {
        List<ListifyFolder> loaded = readFolderList(src);
        if (replace) {
            serverFolders.clear();
            serverFolders.addAll(loaded);
        } else {
            mergeFolderLists(serverFolders, loaded);
        }
        saveServers();
    }

    private static List<ListifyFolder> readFolderList(Path src) throws IOException {
        try (Reader reader = Files.newBufferedReader(src)) {
            Type listType = new TypeToken<List<ListifyFolder>>() {}.getType();
            List<ListifyFolder> loaded = GSON.fromJson(reader, listType);
            return loaded != null ? new ArrayList<>(loaded) : new ArrayList<>();
        }
    }

    private static void mergeFolderLists(List<ListifyFolder> target, List<ListifyFolder> incoming) {
        for (ListifyFolder in : incoming) {
            Optional<ListifyFolder> existing = target.stream()
                    .filter(f -> f.getId().equals(in.getId()))
                    .findFirst();
            if (existing.isPresent()) {
                ListifyFolder ex = existing.get();
                for (String e : in.getEntryIds()) {
                    if (!ex.getEntryIds().contains(e)) {
                        ex.addEntry(e);
                    }
                }
            } else {
                target.add(in);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Worlds
    // -------------------------------------------------------------------------

    public List<ListifyFolder> getFolders()          { return worldFolders; }
    public List<ListifyFolder> getWorldFolders()     { return worldFolders; }

    public List<ListifyFolder> getWorldFoldersByParent(String parentId) {
        return worldFolders.stream()
                .filter(f -> (parentId == null && f.getParentId() == null) || (parentId != null && parentId.equals(f.getParentId())))
                .collect(Collectors.toList());
    }

    public Optional<ListifyFolder> findById(String id) {
        return worldFolders.stream().filter(f -> f.getId().equals(id)).findFirst();
    }

    public void addFolder(ListifyFolder folder) {
        worldFolders.add(folder);
        saveWorlds();
    }

    public void removeFolder(String id) {
        worldFolders.removeIf(f -> f.getId().equals(id));
        saveWorlds();
    }

    // -------------------------------------------------------------------------
    // Servers
    // -------------------------------------------------------------------------

    public List<ListifyFolder> getServerFolders() { return serverFolders; }

    public List<ListifyFolder> getServerFoldersByParent(String parentId) {
        return serverFolders.stream()
                .filter(f -> (parentId == null && f.getParentId() == null) || (parentId != null && parentId.equals(f.getParentId())))
                .collect(Collectors.toList());
    }

    public Optional<ListifyFolder> findServerFolderById(String id) {
        return serverFolders.stream().filter(f -> f.getId().equals(id)).findFirst();
    }

    public void addServerFolder(ListifyFolder folder) {
        serverFolders.add(folder);
        saveServers();
    }

    public void removeServerFolder(String id) {
        serverFolders.removeIf(f -> f.getId().equals(id));
        saveServers();
    }

    public void saveServers() { save(serversPath, serverFolders, "servers.json"); }

    // -------------------------------------------------------------------------
    // IO
    // -------------------------------------------------------------------------

    private void loadAll() {
        load(worldsPath,  worldFolders,  "worlds.json");
        load(serversPath, serverFolders, "servers.json");
    }

    private void load(Path path, List<ListifyFolder> target, String label) {
        if (!Files.exists(path)) {
            ListifyMod.LOGGER.info("No {} found, starting fresh.", label);
            return;
        }
        try (Reader reader = Files.newBufferedReader(path)) {
            Type listType = new TypeToken<List<ListifyFolder>>() {}.getType();
            List<ListifyFolder> loaded = GSON.fromJson(reader, listType);
            if (loaded != null) { target.clear(); target.addAll(loaded); }
            ListifyMod.LOGGER.info("Loaded {} folder(s) from {}", target.size(), label);
        } catch (IOException e) {
            ListifyMod.LOGGER.error("Failed to load {}", label, e);
        }
    }

    public void save() { saveWorlds(); }

    public void saveWorlds() { save(worldsPath, worldFolders, "worlds.json"); }

    private void save(Path path, List<ListifyFolder> data, String label) {
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(data, writer);
            }
        } catch (IOException e) {
            ListifyMod.LOGGER.error("Failed to save {}", label, e);
        }
    }
}
