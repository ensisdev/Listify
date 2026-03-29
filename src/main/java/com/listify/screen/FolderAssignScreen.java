package com.listify.screen;

import com.listify.data.FolderManager;
import com.listify.data.ListifyFolder;
import com.listify.widget.FolderPanelWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

/**
 * Bir dünyayı klasöre atama ekranı.
 * Mevcut klasörleri listeler; seçilen klasöre levelName eklenir.
 */
public class FolderAssignScreen extends Screen {

    private static final int PANEL_W = 220;
    private static final int ITEM_H  = 22;
    private static final int PADDING = 8;

    private final Screen parent;
    private final String levelName;

    private int hoveredIndex = -1;
    private int selectedIndex = -1;

    public FolderAssignScreen(Screen parent, String levelName) {
        super(Text.translatable("listify.screen.assign.title"));
        this.parent = parent;
        this.levelName = levelName;
    }

    @Override
    protected void init() {
        int panelX = (width - PANEL_W) / 2;
        int listH   = getFolders().size() * (ITEM_H + 2);
        int panelH  = PADDING * 3 + 20 + listH + 30; // başlık + liste + butonlar
        int panelY  = (height - panelH) / 2;

        // Assign butonu
        addDrawableChild(ButtonWidget.builder(
                Text.translatable("listify.button.assign"),
                btn -> assign()
        ).dimensions(panelX, panelY + panelH - 26, 100, 20).build());

        // Cancel butonu
        addDrawableChild(ButtonWidget.builder(
                Text.translatable("listify.button.cancel"),
                btn -> close()
        ).dimensions(panelX + PANEL_W - 104, panelY + panelH - 26, 100, 20).build());
    }

    private List<ListifyFolder> getFolders() {
        return FolderManager.getInstance().getFolders();
    }

    private void assign() {
        List<ListifyFolder> folders = getFolders();
        if (selectedIndex < 0 || selectedIndex >= folders.size()) return;

        ListifyFolder target = folders.get(selectedIndex);

        // Önce diğer klasörlerden çıkar (bir dünya tek klasörde olsun)
        for (ListifyFolder f : folders) {
            f.removeEntry(levelName);
        }
        target.addEntry(levelName);
        FolderManager.getInstance().save();
        close();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Manuel arka plan — tüm versiyonlarda çalışır
        ctx.fillGradient(0, 0, this.width, this.height, 0xC0101010, 0xD0101010);

        List<ListifyFolder> folders = getFolders();
        int listH  = folders.size() * (ITEM_H + 2);
        int panelW = PANEL_W;
        int panelH = PADDING * 3 + 20 + listH + 30;
        int panelX = (width  - panelW) / 2;
        int panelY = (height - panelH) / 2;

        // Panel arka plan
        ctx.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xCC111111);
        ctx.drawBorder(panelX, panelY, panelW, panelH, 0xFF666666);

        // Başlık
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, panelY + PADDING, 0xFFFFFF);

        // Alt başlık — hangi dünya
        Text sub = Text.translatable("listify.screen.assign.subtitle", levelName);
        ctx.drawCenteredTextWithShadow(textRenderer, sub, width / 2, panelY + PADDING + 12, 0xAAAAAA);

        // Klasör listesi
        int itemY = panelY + PADDING * 2 + 20;
        hoveredIndex = -1;

        for (int i = 0; i < folders.size(); i++) {
            ListifyFolder folder = folders.get(i);
            boolean hovered  = mouseX >= panelX + 4 && mouseX <= panelX + panelW - 4
                    && mouseY >= itemY && mouseY < itemY + ITEM_H;
            boolean selected = i == selectedIndex;
            boolean assigned = folder.getEntryIds().contains(levelName);

            if (hovered) hoveredIndex = i;

            // Arka plan
            if (selected)      ctx.fill(panelX + 4, itemY, panelX + panelW - 4, itemY + ITEM_H, 0x884444AA);
            else if (hovered)  ctx.fill(panelX + 4, itemY, panelX + panelW - 4, itemY + ITEM_H, 0x44FFFFFF);

            // Renk şeridi
            ctx.fill(panelX + 4, itemY + 2, panelX + 8, itemY + ITEM_H - 2, 0xFF000000 | folder.getColor());

            // İsim
            ctx.drawTextWithShadow(textRenderer,
                    Text.literal(folder.getName()),
                    panelX + 14, itemY + 5, 0xFFFFFF);

            // "✓" — zaten bu klasörde
            if (assigned) {
                ctx.drawTextWithShadow(textRenderer,
                        Text.literal("✓"),
                        panelX + panelW - 16, itemY + 5, 0x55FF55);
            }

            itemY += ITEM_H + 2;
        }

        // Klasör yoksa uyarı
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
            List<ListifyFolder> folders = getFolders();
            int listH  = folders.size() * (ITEM_H + 2);
            int panelH = PADDING * 3 + 20 + listH + 30;
            int panelX = (width  - PANEL_W) / 2;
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
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() { return false; }
}
