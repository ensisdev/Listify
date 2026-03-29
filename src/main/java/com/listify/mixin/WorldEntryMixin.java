package com.listify.mixin;

import com.listify.api.ISelectWorldScreenMixin;
import com.listify.widget.DragDropHandler;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.screen.world.WorldListWidget;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldListWidget.WorldEntry.class)
public class WorldEntryMixin {

    @Shadow @Final private SelectWorldScreen screen;

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void listify$onMouseClicked(double mouseX, double mouseY, int button,
                                        CallbackInfoReturnable<Boolean> cir) {
        WorldListWidget.WorldEntry self = (WorldListWidget.WorldEntry)(Object) this;
        LevelSummary level = ((WorldEntryAccessor)(Object) self).listify$getLevel();
        if (level == null) return;

        if (button == 1) {
            // Sağ tık — context menu
            ((ISelectWorldScreenMixin)(Object) screen)
                    .listify$showContextMenu((int) mouseX, (int) mouseY, level.getName());
            cir.setReturnValue(true);
        } else if (button == 0) {
            // Sol tık — sürükleme başlat
            DragDropHandler.startDrag(level.getName(), (int) mouseX, (int) mouseY);
            // Vanilla seçim mantığını da çalıştır — cancel etme
        }
    }
}
