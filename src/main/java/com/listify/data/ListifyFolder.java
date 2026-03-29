package com.listify.data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Bir klasörü temsil eden veri modeli.
 * JSON'a doğrudan serialize edilir.
 */
public class ListifyFolder {

    private String id;
    private String name;
    private int color;
    private String icon;        // Minecraft item ID, örn: "minecraft:iron_sword"
    private String parentId;    // Üst klasör ID'si, null ise root
    private List<String> entryIds;

    // Gson için boş constructor gerekli
    public ListifyFolder() {}

    public ListifyFolder(String name, int color) {
        this(name, color, null);
    }

    public ListifyFolder(String name, int color, String parentId) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.color = color;
        this.parentId = parentId;
        this.entryIds = new ArrayList<>();
    }

    // --- Getters & Setters ---

    public String getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getColor() { return color; }
    public void setColor(int color) { this.color = color; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public String getParentId() { return parentId; }
    public void setParentId(String parentId) { this.parentId = parentId; }

    public List<String> getEntryIds() {
        if (entryIds == null) entryIds = new ArrayList<>();
        return entryIds;
    }

    public void addEntry(String entryId) {
        getEntryIds().add(entryId);
    }

    public void removeEntry(String entryId) {
        getEntryIds().remove(entryId);
    }

    @Override
    public String toString() {
        return "ListifyFolder{id='" + id + "', name='" + name + "', entries=" + getEntryIds().size() + "}";
    }
}
