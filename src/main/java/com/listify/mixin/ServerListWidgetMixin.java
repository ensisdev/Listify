package com.listify.mixin;

import com.listify.api.IMultiplayerScreenMixin;
import com.listify.api.IServerListWidgetMixin;
import com.listify.data.FolderManager;
import com.listify.data.ListifyFolder;
import com.listify.widget.FolderPanelWidget;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerServerListWidget;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.ServerList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Optional;

@Mixin(MultiplayerServerListWidget.class)
public abstract class ServerListWidgetMixin implements IServerListWidgetMixin {

    @Shadow @Final private MultiplayerScreen screen;

    @Unique private String  listify$lastFolderId = null;
    @Unique private boolean listify$pendingFilter = false;

    @Override
    public void listify$resetServerLastFolder() {
        listify$lastFolderId = null;
        listify$pendingFilter = true;
    }

    /**
     * setServers çağrıldığında filtre uygula.
     * Bu metod vanilla'nın sunucu listesini yüklediği nokta.
     */
    @Inject(method = "setServers", at = @At("TAIL"))
    private void listify$onSetServers(ServerList servers, CallbackInfo ci) {
        listify$applyFilter(servers);
    }

    @Unique
    private void listify$applyFilter(ServerList servers) {
        String folderId = ((IMultiplayerScreenMixin)(Object) screen).listify$getActiveServerFolderId();
        String search = ((IMultiplayerScreenMixin)(Object) screen).listify$getSearchQuery();

        final String finalSearch = search.toLowerCase();
        
        Optional<ListifyFolder> opt = folderId.equals(FolderPanelWidget.ALL_WORLDS_ID) 
            ? Optional.empty() 
            : FolderManager.getInstance().findServerFolderById(folderId);

        List<String> allowed = opt.map(ListifyFolder::getEntryIds).orElse(null);
        MultiplayerServerListWidget self = (MultiplayerServerListWidget)(Object) this;

        // Entry listesini filtrele
        self.children().removeIf(entry -> {
            if (entry instanceof MultiplayerServerListWidget.ServerEntry serverEntry) {
                ServerInfo info = ((ServerEntryAccessor)(Object) serverEntry).listify$getServer();
                if (info == null) return true;
                
                // Klasör filtresi
                if (allowed != null && !allowed.contains(info.address)) return true;
                
                // Arama filtresi
                if (!finalSearch.isEmpty()) {
                    boolean match = info.name.toLowerCase().contains(finalSearch) 
                                 || info.address.toLowerCase().contains(finalSearch);
                    return !match;
                }
                
                return false;
            }
            return false;
        });
    }
}
