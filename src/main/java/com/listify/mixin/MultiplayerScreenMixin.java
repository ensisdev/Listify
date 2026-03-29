package com.listify.mixin;

import com.listify.api.IMultiplayerScreenMixin;
import com.listify.api.IServerListWidgetMixin;
import com.listify.data.FolderManager;
import com.listify.screen.ListifyBackupScreen;
import com.listify.screen.ServerFolderAssignScreen;
import com.listify.util.BulkFolderOps;
import com.listify.util.ListifyToast;
import com.listify.widget.ContextMenuWidget;
import com.listify.widget.DragDropHandler;
import com.listify.widget.FolderPanelWidget;
import com.listify.widget.NewFolderPopupWidget;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerServerListWidget;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiplayerScreen.class)
public class MultiplayerScreenMixin implements IMultiplayerScreenMixin {

    @Unique private static final int PANEL_W = 140;
    @Unique private static final int PANEL_M = 4;

    @Unique private FolderPanelWidget    listify$panel;
    @Unique private ContextMenuWidget    listify$menu;
    @Unique private NewFolderPopupWidget listify$popup;
    @Unique private net.minecraft.client.gui.widget.TextFieldWidget listify$searchBox;

    @Shadow protected MultiplayerServerListWidget serverListWidget;

    @Override
    public String listify$getActiveServerFolderId() {
        return listify$panel != null
                ? listify$panel.getSelectedFolderId()
                : FolderPanelWidget.ALL_WORLDS_ID;
    }

    @Override
    public String listify$getSearchQuery() {
        return listify$searchBox != null ? listify$searchBox.getText() : "";
    }

    @Override
    public void listify$showServerContextMenu(int mouseX, int mouseY, String serverAddress) {
        MultiplayerScreen self = (MultiplayerScreen)(Object) this;
        listify$menu.clear();
        listify$menu.addItem(
                Text.translatable("listify.menu.assign_to_folder"),
                () -> MinecraftClient.getInstance().setScreen(new ServerFolderAssignScreen(self, serverAddress))
        );
        listify$menu.addSeparator();
        listify$menu.addItem(
                Text.translatable("listify.menu.remove_from_folder"),
                () -> {
                    FolderManager.getInstance().getServerFolders().forEach(f -> f.removeEntry(serverAddress));
                    FolderManager.getInstance().saveServers();
                    listify$refresh();
                }
        );
        listify$menu.show(mouseX, mouseY);
    }

    @Unique
    private void listify$refresh() {
        MultiplayerScreen self = (MultiplayerScreen)(Object) this;
        if (serverListWidget != null && self.serverList != null) {
            ((IServerListWidgetMixin)(Object) serverListWidget).listify$resetServerLastFolder();
            ((MultiplayerServerListWidgetAccessor)(Object) serverListWidget)
                    .listify$callSetServers(self.serverList);
        }
    }

    @Unique
    public void listify$handleDrop(int mouseX, int mouseY) {
        if (!DragDropHandler.isDragging() || listify$panel == null) return;
        String entryId = DragDropHandler.getDraggingEntry();
        DragDropHandler.endDrag();
        if (entryId == null) return;

        String targetFolderId = listify$panel.getFolderAt(mouseX, mouseY);
        if (targetFolderId == null || targetFolderId.equals(FolderPanelWidget.ALL_WORLDS_ID)) return;

        FolderManager.getInstance().getServerFolders().forEach(f -> f.removeEntry(entryId));
        FolderManager.getInstance().findServerFolderById(targetFolderId)
                .ifPresent(f -> f.addEntry(entryId));
        FolderManager.getInstance().saveServers();
        listify$refresh();
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void listify$init(CallbackInfo ci) {
        MultiplayerScreen self = (MultiplayerScreen)(Object) this;
        MinecraftClient mc = MinecraftClient.getInstance();

        int panelY = 32;
        int panelH = self.height - panelY - 36;

        listify$panel = new FolderPanelWidget(PANEL_M, panelY, PANEL_W, panelH,
                folderId -> listify$refresh(), true) {
            @Override
            public boolean mouseClicked(double mx, double my, int button) {
                if (DragDropHandler.isDragging()) {
                    listify$handleDrop((int) mx, (int) my);
                    return true;
                }
                return super.mouseClicked(mx, my, button);
            }
        };

        listify$panel.setOnRightClick((folderId, pos) -> {
            if (folderId.equals(FolderPanelWidget.ALL_WORLDS_ID) || folderId.equals("..")) return;
            FolderManager.getInstance().findServerFolderById(folderId).ifPresent(f -> {
                listify$menu.clear();
                listify$menu.addItem(Text.translatable("listify.menu.edit_folder"), () -> listify$popup.edit(f));
                listify$menu.addItem(Text.translatable("listify.menu.delete_folder"), () -> {
                    FolderManager.getInstance().removeServerFolder(folderId);
                    listify$refresh();
                });
                listify$menu.show(pos[0], pos[1]);
            });
        });

        listify$menu = new ContextMenuWidget(mc.textRenderer);

        // Search Bar
        int searchW = 140;
        listify$searchBox = new net.minecraft.client.gui.widget.TextFieldWidget(mc.textRenderer, self.width - searchW - 10, 8, searchW, 16, Text.translatable("listify.search.hint"));
        listify$searchBox.setChangedListener(s -> listify$refresh());

        // Popup — sunucu klasörlerine kaydeder
        int popupX = self.width / 2 - 140;
        int popupY = self.height / 2 - 80;
        listify$popup = new NewFolderPopupWidget(popupX, popupY, mc.textRenderer, () -> listify$refresh()) {
            @Override
            protected void saveFolder(String name, int color) {
                com.listify.data.ListifyFolder f = new com.listify.data.ListifyFolder(name, color, listify$panel.getCurrentParentId());
                f.setIcon(selectedIcon);
                FolderManager.getInstance().addServerFolder(f);
            }
        };

        self.addDrawableChild(listify$panel);
        self.addDrawableChild(listify$menu);
        self.addDrawableChild(listify$popup);
        self.addDrawableChild(listify$searchBox);
        self.addDrawableChild(ButtonWidget.builder(
                Text.translatable("listify.button.backup"),
                btn -> mc.setScreen(new ListifyBackupScreen(self, true))
        ).dimensions(PANEL_M, self.height - 76, PANEL_W, 20).build());
        self.addDrawableChild(ButtonWidget.builder(
                Text.translatable("listify.button.bulk_assign_visible"),
                btn -> listify$bulkServers()
        ).dimensions(PANEL_M, self.height - 54, PANEL_W, 20).build());
        self.addDrawableChild(ButtonWidget.builder(
                Text.translatable("listify.button.new_folder"),
                btn -> listify$popup.show(listify$panel.getCurrentParentId())
        ).dimensions(PANEL_M, self.height - 30, PANEL_W, 20).build());
    }

    @Unique
    private void listify$bulkServers() {
        if (listify$panel == null || serverListWidget == null) {
            return;
        }
        int n = BulkFolderOps.addVisibleServersToFolder(serverListWidget, listify$panel.getSelectedFolderId());
        if (n < 0) {
            ListifyToast.show(MinecraftClient.getInstance(), Text.translatable("listify.toast.bulk_no_folder"), Text.empty());
            return;
        }
        listify$refresh();
        if (n == 0) {
            ListifyToast.show(MinecraftClient.getInstance(), Text.translatable("listify.toast.bulk_none"), Text.empty());
        } else {
            ListifyToast.show(MinecraftClient.getInstance(), Text.translatable("listify.toast.bulk_ok", n), Text.empty());
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void listify$render(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (DragDropHandler.isDragging()) {
            DragDropHandler.updateDrag(mouseX, mouseY);
            int dx = mouseX, dy = mouseY - 12;
            ctx.fill(dx - 55, dy - 7, dx + 55, dy + 7, 0xDD3498DB);
            ctx.drawBorder(dx - 55, dy - 7, 110, 14, 0xFF5DADE2);
            net.minecraft.client.font.TextRenderer tr = MinecraftClient.getInstance().textRenderer;
            String addr = DragDropHandler.getDraggingEntry();
            if (addr != null) {
                String display = addr.length() > 22 ? addr.substring(0, 19) + "..." : addr;
                ctx.drawCenteredTextWithShadow(tr, Text.literal(display), dx, dy - 4, 0xFFFFFF);
            }
        }
    }

    @Override
    public boolean listify$handlePopupKeyPressed(int keyCode, int scanCode, int modifiers) {
        if (listify$popup != null && listify$popup.isVisible()) {
            return listify$popup.keyPressed(keyCode, scanCode, modifiers);
        }
        return false;
    }

    @Override
    public boolean listify$handlePopupCharTyped(char chr, int modifiers) {
        if (listify$popup != null && listify$popup.isVisible()) {
            return listify$popup.charTyped(chr, modifiers);
        }
        return false;
    }

    @Override
    public boolean listify$isNewFolderPopupVisible() {
        return listify$popup != null && listify$popup.isVisible();
    }
}
