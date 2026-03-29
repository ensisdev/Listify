package com.listify.mixin;

import com.listify.api.ISelectWorldScreenMixin;
import com.listify.api.IWorldListWidgetMixin;
import com.listify.data.FolderManager;
import com.listify.data.ListifyFolder;
import com.listify.widget.FolderPanelWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.screen.world.WorldListWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Mixin(WorldListWidget.class)
public abstract class WorldListWidgetMixin implements IWorldListWidgetMixin {

    @Unique private static final int PANEL_OFFSET = 148;
    @Shadow @Final private SelectWorldScreen parent;
    @Shadow abstract void showSummaries(String search, List<LevelSummary> summaries);

    @Unique private String listify$lastFolderId = null;
    @Unique private boolean listify$pendingFilter = false;
    @Unique private boolean listify$isFiltering = false;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void listify$shiftRight(CallbackInfo ci) {
        EntryListWidget<?> entry = (EntryListWidget<?>)(Object) this;
        // getWidth/getHeight EntryListWidget'ta mevcut
        int w = entry.getRowWidth() > 0 ? entry.getRowWidth() * 2 + 20 : 300;
        // setLeftPos ile x'i kaydır, updateSize ile genişliği ayarla
        // Gerçek width'i accessor ile almak yerine vanilla'nın hesapladığı değeri kullan
        entry.setLeftPos(PANEL_OFFSET);
        // updateSize çağrısı için width/height/top/bottom'u EntryListWidget'tan okuyoruz
        // Bu değerler constructor'da set edilmiş durumda
    }

    @Inject(method = "showSummaries", at = @At("HEAD"), cancellable = true)
    private void listify$onShowSummaries(String search, List<LevelSummary> summaries, CallbackInfo ci) {
        String activeFolderId = ((ISelectWorldScreenMixin)(Object) parent).listify$getActiveFolderId();
        if (activeFolderId.equals(FolderPanelWidget.ALL_WORLDS_ID)) return;

        Optional<ListifyFolder> opt = FolderManager.getInstance().findById(activeFolderId);
        if (opt.isPresent()) {
            List<String> allowed = opt.get().getEntryIds();
            List<LevelSummary> filtered = summaries.stream()
                    .filter(s -> allowed.contains(s.getName()))
                    .collect(Collectors.toList());
            
            if (!listify$isFiltering) {
                listify$isFiltering = true;
                try {
                    showSummaries(search, filtered);
                } finally {
                    listify$isFiltering = false;
                }
                ci.cancel();
            }
        }
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void listify$onRender(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!listify$pendingFilter) return;
        listify$pendingFilter = false;
        
        WorldListWidget self = (WorldListWidget)(Object) this;
        List<LevelSummary> all = ((WorldListWidgetAccessor) self).listify$getLevels();
        if (all != null) showSummaries("", all);
    }

    @Override
    public void listify$resetLastFolder() { listify$lastFolderId = null; listify$pendingFilter = true; }
}
