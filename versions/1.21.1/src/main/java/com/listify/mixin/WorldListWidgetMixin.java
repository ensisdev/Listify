package com.listify.mixin;

import com.listify.api.ISelectWorldScreenMixin;
import com.listify.api.IWorldListWidgetMixin;
import com.listify.data.FolderManager;
import com.listify.data.ListifyFolder;
import com.listify.widget.FolderPanelWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.screen.world.WorldListWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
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

    @Inject(method = "<init>", at = @At("TAIL"))
    private void listify$shiftRight(CallbackInfo ci) {
        ClickableWidget cw = (ClickableWidget)(Object) this;
        cw.setX(cw.getX() + PANEL_OFFSET);
        cw.setWidth(cw.getWidth() - PANEL_OFFSET);
    }

    @Inject(method = "showSummaries", at = @At("HEAD"), cancellable = true)
    private void listify$onShowSummaries(String search, List<LevelSummary> summaries, CallbackInfo ci) {
        // Eğer metod zaten bizim tarafımızdan çağrılmadıysa (infinite loop önlemek için)
        // ve bir klasör seçiliyse, listeyi filtrele.
        String activeFolderId = ((ISelectWorldScreenMixin)(Object) parent).listify$getActiveFolderId();
        if (activeFolderId.equals(FolderPanelWidget.ALL_WORLDS_ID)) return;

        // "search" parametresi vanilla tarafından gelen arama sorgusu.
        // "summaries" tüm dünyalar listesi.
        // Sadece klasöre ait olanları ayıkla.
        Optional<ListifyFolder> opt = FolderManager.getInstance().findById(activeFolderId);
        if (opt.isPresent()) {
            List<String> allowed = opt.get().getEntryIds();
            List<LevelSummary> filtered = summaries.stream()
                    .filter(s -> allowed.contains(s.getName()))
                    .collect(Collectors.toList());
            
            // Eğer liste zaten filtrelenmişse (bizim çağırdığımız durum), devam et.
            // Ama vanilla çağırdıysa, biz kendi filtrelenmiş listemizle tekrar çağıralım ve orjinal çağrıyı iptal edelim.
            // Stacktrace kontrolü pahalı olabilir, onun yerine bir flag kullanalım.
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

    @Unique private boolean listify$isFiltering = false;

    @Inject(method = "renderWidget", at = @At("HEAD"))
    private void listify$onRender(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!listify$pendingFilter) return;
        listify$pendingFilter = false;
        
        // Klasör değiştiğinde listeyi yenile.
        // setSearch("") -> showSummaries("", allLevels) çağırır.
        // Bizim inject'imiz sayesinde orada klasör filtresi uygulanacaktır.
        WorldListWidget self = (WorldListWidget)(Object) this;
        self.setSearch(""); 
    }

    @Override
    public void listify$resetLastFolder() { listify$lastFolderId = null; listify$pendingFilter = true; }
}
