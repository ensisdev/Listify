package com.listify.mixin;

import com.listify.api.ISelectWorldScreenMixin;
import com.listify.api.IWorldListWidgetMixin;
import com.listify.data.FolderManager;
import com.listify.screen.FolderAssignScreen;
import com.listify.screen.ListifyBackupScreen;
import com.listify.util.BulkFolderOps;
import com.listify.util.ListifyToast;
import com.listify.widget.ContextMenuWidget;
import com.listify.widget.DragDropHandler;
import com.listify.widget.FolderPanelWidget;
import com.listify.mixin.SelectWorldScreenAccessor;
import com.listify.widget.NewFolderPopupWidget;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.screen.world.WorldListWidget;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SelectWorldScreen.class)
public class SelectWorldScreenMixin implements ISelectWorldScreenMixin {

    @Unique private static final int PANEL_W = 140;
    @Unique private static final int PANEL_M = 4;

    @Unique private FolderPanelWidget    listify$folderPanel;
    @Unique private ContextMenuWidget    listify$contextMenu;
    @Unique private NewFolderPopupWidget listify$popup;

    @Override
    public String listify$getActiveFolderId() {
        return listify$folderPanel != null
                ? listify$folderPanel.getSelectedFolderId()
                : FolderPanelWidget.ALL_WORLDS_ID;
    }

    @Override
    public void listify$showContextMenu(int mouseX, int mouseY, String levelName) {
        SelectWorldScreen self = (SelectWorldScreen)(Object) this;
        listify$contextMenu.clear();
        listify$contextMenu.addItem(
                Text.translatable("listify.menu.assign_to_folder"),
                () -> MinecraftClient.getInstance().setScreen(new FolderAssignScreen(self, levelName))
        );
        listify$contextMenu.addSeparator();
        listify$contextMenu.addItem(
                Text.translatable("listify.menu.remove_from_folder"),
                () -> listify$removeFromAllFolders(levelName)
        );
        listify$contextMenu.show(mouseX, mouseY);
    }

    @Unique
    private void listify$triggerRefresh() {
        WorldListWidget levelList = ((SelectWorldScreenAccessor)(Object) this).listify$getLevelList();
        if (levelList != null) {
            ((IWorldListWidgetMixin)(Object) levelList).listify$resetLastFolder();
            levelList.setSearch("");
        }
    }

    @Unique
    private void listify$removeFromAllFolders(String levelName) {
        FolderManager.getInstance().getFolders().forEach(f -> f.removeEntry(levelName));
        FolderManager.getInstance().save();
        listify$triggerRefresh();
    }

    @Unique
    private void listify$handleWorldDrop(int mouseX, int mouseY) {
        if (!DragDropHandler.isDragging() || listify$folderPanel == null) return;
        String levelName = DragDropHandler.getDraggingEntry();
        DragDropHandler.endDrag();
        if (levelName == null) return;
        String targetFolderId = listify$folderPanel.getFolderAt(mouseX, mouseY);
        if (targetFolderId == null || targetFolderId.equals(FolderPanelWidget.ALL_WORLDS_ID)) return;
        FolderManager.getInstance().getFolders().forEach(f -> f.removeEntry(levelName));
        FolderManager.getInstance().findById(targetFolderId).ifPresent(f -> f.addEntry(levelName));
        FolderManager.getInstance().save();
        listify$triggerRefresh();
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void listify$init(CallbackInfo ci) {
        SelectWorldScreen self = (SelectWorldScreen)(Object) this;
        MinecraftClient mc = MinecraftClient.getInstance();

        int panelY = 32;
        int panelH = self.height - panelY - 36;

        int popupX = self.width / 2 - 140;   // W=280
        int popupY = self.height / 2 - 80;   // H=160

        listify$popup = new NewFolderPopupWidget(
                popupX, popupY,
                mc.textRenderer,
                () -> listify$triggerRefresh()
        );

        listify$folderPanel = new FolderPanelWidget(
                PANEL_M, panelY, PANEL_W, panelH,
                folderId -> listify$triggerRefresh()
        ) {
            @Override
            public boolean mouseClicked(double mx, double my, int button) {
                if (DragDropHandler.isDragging()) {
                    listify$handleWorldDrop((int) mx, (int) my);
                    return true;
                }
                return super.mouseClicked(mx, my, button);
            }
        };

        listify$folderPanel.setOnRightClick((folderId, pos) -> {
            if (folderId.equals(FolderPanelWidget.ALL_WORLDS_ID) || folderId.equals("..")) return;
            FolderManager.getInstance().findById(folderId).ifPresent(f -> {
                listify$contextMenu.clear();
                listify$contextMenu.addItem(Text.translatable("listify.menu.edit_folder"), () -> listify$popup.edit(f));
                listify$contextMenu.addItem(Text.translatable("listify.menu.delete_folder"), () -> {
                    FolderManager.getInstance().removeFolder(folderId);
                    listify$triggerRefresh();
                });
                listify$contextMenu.show(pos[0], pos[1]);
            });
        });

        listify$contextMenu = new ContextMenuWidget(mc.textRenderer);

        self.addDrawableChild(listify$folderPanel);
        self.addDrawableChild(listify$contextMenu);
        self.addDrawableChild(listify$popup);

        self.addDrawableChild(ButtonWidget.builder(
                Text.translatable("listify.button.backup"),
                btn -> mc.setScreen(new ListifyBackupScreen(self, false))
        ).dimensions(PANEL_M, self.height - 76, PANEL_W, 20).build());
        self.addDrawableChild(ButtonWidget.builder(
                Text.translatable("listify.button.bulk_assign_visible"),
                btn -> listify$bulkWorlds()
        ).dimensions(PANEL_M, self.height - 54, PANEL_W, 20).build());
        self.addDrawableChild(ButtonWidget.builder(
                Text.translatable("listify.button.new_folder"),
                btn -> listify$popup.show(listify$folderPanel.getCurrentParentId())
        ).dimensions(PANEL_M, self.height - 30, PANEL_W, 20).build());
    }

    @Unique
    private void listify$bulkWorlds() {
        SelectWorldScreen self = (SelectWorldScreen) (Object) this;
        WorldListWidget list = ((SelectWorldScreenAccessor) (Object) self).listify$getLevelList();
        if (listify$folderPanel == null) {
            return;
        }
        int n = BulkFolderOps.addVisibleWorldsToFolder(list, listify$folderPanel.getSelectedFolderId());
        if (n < 0) {
            ListifyToast.show(MinecraftClient.getInstance(), Text.translatable("listify.toast.bulk_no_folder"), Text.empty());
            return;
        }
        listify$triggerRefresh();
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
            ctx.fill(dx - 55, dy - 7, dx + 55, dy + 7, 0xDD2ECC71);
            ctx.drawBorder(dx - 55, dy - 7, 110, 14, 0xFF27AE60);
            var tr = MinecraftClient.getInstance().textRenderer;
            String name = DragDropHandler.getDraggingEntry();
            if (name != null) {
                String d = name.length() > 22 ? name.substring(0, 19) + "..." : name;
                ctx.drawCenteredTextWithShadow(tr, Text.literal(d), dx, dy - 4, 0xFFFFFF);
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