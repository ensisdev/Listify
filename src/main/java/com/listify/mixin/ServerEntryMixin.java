package com.listify.mixin;

import com.listify.api.IMultiplayerScreenMixin;
import com.listify.widget.DragDropHandler;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerServerListWidget;
import net.minecraft.client.network.ServerInfo;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiplayerServerListWidget.ServerEntry.class)
public class ServerEntryMixin {

    @Shadow @Final private MultiplayerScreen screen;

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void listify$onMouseClicked(double mouseX, double mouseY, int button,
                                        CallbackInfoReturnable<Boolean> cir) {
        MultiplayerServerListWidget.ServerEntry self =
                (MultiplayerServerListWidget.ServerEntry)(Object) this;
        ServerInfo info = ((ServerEntryAccessor)(Object) self).listify$getServer();
        if (info == null) return;

        if (button == 1) {
            // Sağ tık — context menu
            ((IMultiplayerScreenMixin)(Object) screen)
                    .listify$showServerContextMenu((int) mouseX, (int) mouseY, info.address);
            cir.setReturnValue(true);
        } else if (button == 0) {
            // Sol tık — sürükleme başlat (mouseReleased'da bırakma kontrol edilir)
            DragDropHandler.startDrag(info.address, (int) mouseX, (int) mouseY);
            // Vanilla seçim mantığını da çalıştır — cancel etme
        }
    }
}
