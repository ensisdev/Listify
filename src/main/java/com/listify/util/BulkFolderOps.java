package com.listify.util;

import com.listify.data.FolderManager;
import com.listify.data.ListifyFolder;
import com.listify.mixin.ServerEntryAccessor;
import com.listify.mixin.WorldEntryAccessor;
import com.listify.widget.FolderPanelWidget;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerServerListWidget;
import net.minecraft.client.gui.screen.world.WorldListWidget;

import java.util.Optional;

/**
 * Şu an ekranda listelenen dünya / sunucu girdilerini seçili klasöre toplu ekler.
 */
public final class BulkFolderOps {

    private BulkFolderOps() {}

    /** @return eklenen yeni girdi sayısı; klasör seçilmediyse -1 */
    public static int addVisibleWorldsToFolder(WorldListWidget list, String folderId) {
        if (list == null || folderId == null || FolderPanelWidget.ALL_WORLDS_ID.equals(folderId)) {
            return -1;
        }
        Optional<ListifyFolder> fo = FolderManager.getInstance().findById(folderId);
        if (fo.isEmpty()) {
            return 0;
        }
        ListifyFolder folder = fo.get();
        int added = 0;
        for (var child : list.children()) {
            if (child instanceof WorldListWidget.WorldEntry we) {
                String name = ((WorldEntryAccessor) (Object) we).listify$getLevel().getName();
                FolderManager.getInstance().getFolders().forEach(f -> f.removeEntry(name));
                if (!folder.getEntryIds().contains(name)) {
                    folder.addEntry(name);
                    added++;
                }
            }
        }
        FolderManager.getInstance().save();
        return added;
    }

    /** @return eklenen yeni girdi sayısı; klasör seçilmediyse -1 */
    public static int addVisibleServersToFolder(MultiplayerServerListWidget widget, String folderId) {
        if (widget == null || folderId == null || FolderPanelWidget.ALL_WORLDS_ID.equals(folderId)) {
            return -1;
        }
        Optional<ListifyFolder> fo = FolderManager.getInstance().findServerFolderById(folderId);
        if (fo.isEmpty()) {
            return 0;
        }
        ListifyFolder folder = fo.get();
        int added = 0;
        for (var child : widget.children()) {
            if (child instanceof MultiplayerServerListWidget.ServerEntry se) {
                var info = ((ServerEntryAccessor) (Object) se).listify$getServer();
                if (info != null && info.address != null) {
                    String addr = info.address;
                    FolderManager.getInstance().getServerFolders().forEach(f -> f.removeEntry(addr));
                    if (!folder.getEntryIds().contains(addr)) {
                        folder.addEntry(addr);
                        added++;
                    }
                }
            }
        }
        FolderManager.getInstance().saveServers();
        return added;
    }
}
