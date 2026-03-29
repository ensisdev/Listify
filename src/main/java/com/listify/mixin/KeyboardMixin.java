package com.listify.mixin;

import com.listify.api.IMultiplayerScreenMixin;
import com.listify.api.ISelectWorldScreenMixin;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Yazı girişi: {@code charTyped} birçok ekranda üst sınıfta refmap'lenmediği için
 * GLFW karakter akışını burada yakalayıp klasör popup'ına iletiriz; aksi halde
 * odak arama kutusunda / listede kalır ve isim alanına yazı düşmez.
 */
@Mixin(Keyboard.class)
public class KeyboardMixin {

    @Inject(method = "onChar", at = @At("HEAD"), cancellable = true)
    private void listify$onChar(long window, int codePoint, int modifiers, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.currentScreen == null) {
            return;
        }
        var screen = client.currentScreen;
        if (screen instanceof IMultiplayerScreenMixin mp && mp.listify$isNewFolderPopupVisible()) {
            for (char c : Character.toChars(codePoint)) {
                mp.listify$handlePopupCharTyped(c, modifiers);
            }
            ci.cancel();
            return;
        }
        if (screen instanceof ISelectWorldScreenMixin sw && sw.listify$isNewFolderPopupVisible()) {
            for (char c : Character.toChars(codePoint)) {
                sw.listify$handlePopupCharTyped(c, modifiers);
            }
            ci.cancel();
        }
    }
}
