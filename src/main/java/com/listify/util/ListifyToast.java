package com.listify.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.toast.SystemToast;
import net.minecraft.text.Text;

/** Oyun içi kısa bildirimler (menüde sohbet olmadığı için). */
public final class ListifyToast {

    private ListifyToast() {}

    public static void show(MinecraftClient client, Text title, Text description) {
        client.getToastManager().add(
                SystemToast.create(client, SystemToast.Type.PERIODIC_NOTIFICATION, title, description));
    }
}
