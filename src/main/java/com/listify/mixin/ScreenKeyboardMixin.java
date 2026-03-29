package com.listify.mixin;

import com.listify.api.IMultiplayerScreenMixin;
import com.listify.api.ISelectWorldScreenMixin;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Popup açıkken {@code keyPressed} — {@link Screen} üzerinde tanımlı, refmap ile
 * eşlenir.
 */
@Mixin(Screen.class)
public class ScreenKeyboardMixin {

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void listify$onKeyPressed(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        Screen self = (Screen) (Object) this;
        if (self instanceof IMultiplayerScreenMixin mp && mp.listify$handlePopupKeyPressed(keyCode, scanCode, modifiers)) {
            cir.setReturnValue(true);
            return;
        }
        if (self instanceof ISelectWorldScreenMixin sw && sw.listify$handlePopupKeyPressed(keyCode, scanCode, modifiers)) {
            cir.setReturnValue(true);
        }
    }
}
