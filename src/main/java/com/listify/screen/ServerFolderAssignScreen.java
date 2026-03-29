package com.listify.screen;

import com.listify.data.FolderManager;
import com.listify.data.ListifyFolder;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

public class ServerFolderAssignScreen extends Screen {

    private static final int PANEL_W = 220;
    private static final int ITEM_H  = 22;
    private static final int PADDING = 8;

    private final Screen parent;
    private final String serverAddress;
    private int selectedIndex = -1;

    public ServerFolderAssignScreen(Screen parent, String serverAddress) {
        super(Text.translatable("listify.screen.assign.title"));
        this.parent = parent;
        this.serverAddress = serverAddress;
    }

    @Override
    protected void init() {
        List<ListifyFolder> folders = FolderManager.getInstance().getServerFolders();
        int listH  = folders.size() * (ITEM_H + 2);
        int panelH = PADDING * 3 + 20 + listH + 30;
        int panelX = (width - PANEL_W) / 2;
        int panelY = (height - panelH) / 2;

        addDrawableChild(ButtonWidget.builder(
                Text.translatable("listify.button.assign"),
                btn -> assign()
        ).dimensions(panelX + 10, panelY + panelH - 26, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(
                Text.translatable("listify.button.cancel"),
                btn -> close()
        ).dimensions(panelX + PANEL_W - 104, panelY + panelH - 26, 100, 20).build());
    }

    private void assign() {
        List<ListifyFolder> folders = FolderManager.getInstance().getServerFolders();
        if (selectedIndex < 0 || selectedIndex >= folders.size()) return;
        ListifyFolder target = folders.get(selectedIndex);
        for (ListifyFolder f : folders) f.removeEntry(serverAddress);
        target.addEntry(serverAddress);
        FolderManager.getInstance().saveServers();
        close();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xB0000000, 0xC0000000);

        List<ListifyFolder> folders = FolderManager.getInstance().getServerFolders();
        int listH  = folders.size() * (ITEM_H + 2);
        int panelH = PADDING * 3 + 20 + listH + 30;
        int panelX = (width - PANEL_W) / 2;
        int panelY = (height - panelH) / 2;

        ctx.fill(panelX + 3, panelY + 3, panelX + PANEL_W + 3, panelY + panelH + 3, 0x55000000);
        ctx.fill(panelX, panelY, panelX + PANEL_W, panelY + panelH, 0xFF1E1E2E);
        ctx.fill(panelX, panelY, panelX + PANEL_W, panelY + 20, 0xFF2D2D44);
        ctx.fill(panelX, panelY + 20, panelX + PANEL_W, panelY + 21, 0xFF4A4A6A);
        ctx.drawBorder(panelX, panelY, PANEL_W, panelH, 0xFF4A4A6A);

        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, panelY + 6, 0xFFFFFF);

        Text sub = Text.literal(serverAddress);
        ctx.drawCenteredTextWithShadow(textRenderer, sub, width / 2, panelY + PADDING + 12, 0x888888);

        int itemY = panelY + PADDING * 2 + 20;
        for (int i = 0; i < folders.size(); i++) {
            ListifyFolder folder = folders.get(i);
            boolean hovered  = mouseX >= panelX + 4 && mouseX <= panelX + PANEL_W - 4
                    && mouseY >= itemY && mouseY < itemY + ITEM_H;
            boolean selected = i == selectedIndex;
            boolean assigned = folder.getEntryIds().contains(serverAddress);

            if (selected)     ctx.fill(panelX + 4, itemY, panelX + PANEL_W - 4, itemY + ITEM_H, 0x884444AA);
            else if (hovered) ctx.fill(panelX + 4, itemY, panelX + PANEL_W - 4, itemY + ITEM_H, 0x44FFFFFF);

            ctx.fill(panelX + 4, itemY + 2, panelX + 8, itemY + ITEM_H - 2, 0xFF000000 | folder.getColor());
            ctx.drawTextWithShadow(textRenderer, Text.literal(folder.getName()), panelX + 14, itemY + 5, 0xFFFFFF);
            if (assigned) ctx.drawTextWithShadow(textRenderer, Text.literal("✓"), panelX + PANEL_W - 16, itemY + 5, 0x55FF55);

            itemY += ITEM_H + 2;
        }

        if (folders.isEmpty()) {
            ctx.drawCenteredTextWithShadow(textRenderer,
                    Text.translatable("listify.screen.assign.no_folders"),
                    width / 2, panelY + PADDING * 2 + 20, 0xFF5555);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            List<ListifyFolder> folders = FolderManager.getInstance().getServerFolders();
            int listH  = folders.size() * (ITEM_H + 2);
            int panelH = PADDING * 3 + 20 + listH + 30;
            int panelX = (width - PANEL_W) / 2;
            int panelY = (height - panelH) / 2;
            int itemY  = panelY + PADDING * 2 + 20;
            for (int i = 0; i < folders.size(); i++) {
                if (mouseX >= panelX + 4 && mouseX <= panelX + PANEL_W - 4
                        && mouseY >= itemY && mouseY < itemY + ITEM_H) {
                    selectedIndex = i;
                    return true;
                }
                itemY += ITEM_H + 2;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void close() { client.setScreen(parent); }

    @Override
    public boolean shouldPause() { return false; }
}
