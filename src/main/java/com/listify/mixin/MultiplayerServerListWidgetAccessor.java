package com.listify.mixin;

import net.minecraft.client.gui.screen.multiplayer.MultiplayerServerListWidget;
import net.minecraft.client.option.ServerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MultiplayerServerListWidget.class)
public interface MultiplayerServerListWidgetAccessor {

    /** Sunucu listesini yeniden yükler — tüm versiyonlarda mevcut */
    @Invoker("setServers")
    void listify$callSetServers(ServerList servers);
}
