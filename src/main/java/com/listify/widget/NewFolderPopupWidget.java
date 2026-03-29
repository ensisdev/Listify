package com.listify.widget;

import com.listify.data.FolderManager;
import com.listify.data.ListifyFolder;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Inline popup widget — ayrı Screen açmadan mevcut ekranın üzerinde render
 * edilir.
 */
public class NewFolderPopupWidget extends ClickableWidget {

    private static final int[] COLORS = {
            0xE74C3C, 0xE67E22, 0xF1C40F, 0x2ECC71,
            0x3498DB, 0x9B59B6, 0x1ABC9C, 0xE91E63
    };

    // Preset ikonlar — Minecraft item ID'leri
    private static final String[] ICONS = {
            "minecraft:iron_sword",
            "minecraft:bow",
            "minecraft:diamond_pickaxe",
            "minecraft:grass_block",
            "minecraft:ender_pearl",
            "minecraft:golden_apple",
            "minecraft:compass",
            "minecraft:book",
            "minecraft:shield",
            "minecraft:elytra",
    };

    private static final int COLOR_SIZE = 20, COLOR_GAP = 4;
    private static final int ICON_SIZE = 16, ICON_GAP = 4;
    protected static final int W = 280, H = 160;

    protected int selectedColor = COLORS[0];
    protected String selectedIcon = null; // null = ikon yok
    protected String parentId = null;
    private final TextFieldWidget nameField;
    private boolean visible = false;
    private final Runnable onClose;

    public NewFolderPopupWidget(int x, int y, TextRenderer tr, Runnable onClose) {
        super(x, y, W, H, Text.empty());
        this.onClose = onClose;
        nameField = new TextFieldWidget(tr, x + 10, y + 28, W - 20, 18, Text.empty());
        nameField.setMaxLength(32);
        nameField.setPlaceholder(Text.translatable("listify.screen.new_folder.name_hint"));
    }

    private ListifyFolder editingFolder = null;

    public void show() {
        show(null);
    }

    public void show(String parentId) {
        this.editingFolder = null;
        this.parentId = parentId;
        this.visible = true;
        this.nameField.setText("");
        this.nameField.setFocused(true);
        this.selectedColor = COLORS[0];
        this.selectedIcon = null;
    }

    public void edit(ListifyFolder folder) {
        editingFolder = folder;
        visible = true;
        nameField.setText(folder.getName());
        nameField.setFocused(true);
        selectedColor = folder.getColor();
        selectedIcon = folder.getIcon();
    }

    public void hide() {
        visible = false;
        nameField.setFocused(false);
    }

    public boolean isVisible() {
        return visible;
    }

    protected void saveFolder(String name, int color) {
        ListifyFolder f = new ListifyFolder(name, color, parentId);
        f.setIcon(selectedIcon);
        FolderManager.getInstance().addFolder(f);
    }

    private void create() {
        String name = nameField.getText().trim();
        if (name.isEmpty())
            return;
        if (editingFolder != null) {
            editingFolder.setName(name);
            editingFolder.setColor(selectedColor);
            editingFolder.setIcon(selectedIcon);
            FolderManager.getInstance().saveServers();
            FolderManager.getInstance().saveWorlds();
        } else {
            saveFolder(name, selectedColor);
        }
        hide();
        onClose.run();
    }

    // -------------------------------------------------------------------------
    // Render
    // -------------------------------------------------------------------------

    protected void renderButton(DrawContext ctx, int mx, int my, float delta) {
        drawPopup(ctx, mx, my);
    }

    @SuppressWarnings("unused")
    protected void renderWidget(DrawContext ctx, int mx, int my, float delta) {
        drawPopup(ctx, mx, my);
    }

    protected void drawPopup(DrawContext ctx, int mouseX, int mouseY) {
        if (!visible)
            return;
        int px = getX(), py = getY();
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;

        // Ekranı hafif karartarak popupa odaklanmayı sağla
        int sw = MinecraftClient.getInstance().getWindow().getScaledWidth();
        int sh = MinecraftClient.getInstance().getWindow().getScaledHeight();
        ctx.fill(0, 0, sw, sh, 0x88000000);

        // Gölge + panel
        ctx.fill(px + 3, py + 3, px + W + 3, py + H + 3, 0x66000000);
        ctx.fill(px, py, px + W, py + H, 0xFF1E1E2E);
        ctx.fill(px, py, px + W, py + 20, 0xFF2D2D44);
        ctx.fill(px, py + 20, px + W, py + 21, 0xFF4A4A6A);
        ctx.drawBorder(px, py, W, H, 0xFF4A4A6A);

        // Başlık
        ctx.drawCenteredTextWithShadow(tr,
                Text.translatable("listify.screen.new_folder.title"),
                px + W / 2, py + 6, 0xFFFFFF);

        // İsim
        ctx.drawTextWithShadow(tr,
                Text.translatable("listify.screen.new_folder.name_label"),
                px + 10, py + 20, 0xAAAAAA);
        ctx.fill(px + W - 20, py + 26, px + W - 8, py + 38, 0xFF000000 | selectedColor);
        ctx.drawBorder(px + W - 21, py + 25, 14, 14, 0xFF888888);
        nameField.render(ctx, mouseX, mouseY, 0);

        // Renk
        ctx.drawTextWithShadow(tr,
                Text.translatable("listify.screen.new_folder.color_label"),
                px + 10, py + 52, 0xAAAAAA);
        int totalCW = COLORS.length * COLOR_SIZE + (COLORS.length - 1) * COLOR_GAP;
        int cStartX = px + W / 2 - totalCW / 2;
        int colorY = py + 62;
        for (int i = 0; i < COLORS.length; i++) {
            int bx = cStartX + i * (COLOR_SIZE + COLOR_GAP);
            int color = COLORS[i];
            boolean sel = color == selectedColor;
            boolean hov = mouseX >= bx && mouseX < bx + COLOR_SIZE
                    && mouseY >= colorY && mouseY < colorY + COLOR_SIZE;
            if (sel)
                ctx.fill(bx - 2, colorY - 2, bx + COLOR_SIZE + 2, colorY + COLOR_SIZE + 2, 0xFFFFFFFF);
            else if (hov)
                ctx.fill(bx - 1, colorY - 1, bx + COLOR_SIZE + 1, colorY + COLOR_SIZE + 1, 0x88FFFFFF);
            ctx.fill(bx, colorY, bx + COLOR_SIZE, colorY + COLOR_SIZE, 0xFF000000 | color);
            ctx.fill(bx, colorY, bx + COLOR_SIZE, colorY + 1, 0x44FFFFFF);
            ctx.fill(bx, colorY, bx + 1, colorY + COLOR_SIZE, 0x44FFFFFF);
        }

        // İkon
        ctx.drawTextWithShadow(tr,
                Text.translatable("listify.screen.new_folder.icon_label"),
                px + 10, py + 90, 0xAAAAAA);
        int iconRowY = py + 100;
        int totalIW = ICONS.length * (ICON_SIZE + ICON_GAP) - ICON_GAP;
        int iStartX = px + W / 2 - totalIW / 2;
        for (int i = 0; i < ICONS.length; i++) {
            int bx = iStartX + i * (ICON_SIZE + ICON_GAP);
            boolean sel = ICONS[i].equals(selectedIcon);
            boolean hov = mouseX >= bx && mouseX < bx + ICON_SIZE
                    && mouseY >= iconRowY && mouseY < iconRowY + ICON_SIZE;
            if (sel)
                ctx.fill(bx - 2, iconRowY - 2, bx + ICON_SIZE + 2, iconRowY + ICON_SIZE + 2, 0xFFFFFFFF);
            else if (hov)
                ctx.fill(bx - 1, iconRowY - 1, bx + ICON_SIZE + 1, iconRowY + ICON_SIZE + 1, 0x88FFFFFF);
            ctx.fill(bx, iconRowY, bx + ICON_SIZE, iconRowY + ICON_SIZE, 0x33FFFFFF);
            drawItemIcon(ctx, ICONS[i], bx, iconRowY);
        }

        // Butonlar
        int btnY = py + H - 26;
        int btnW = (W - 25) / 2;
        drawBtn(ctx, tr, px + 10, btnY, btnW,
                Text.translatable("listify.button.create"), mouseX, mouseY);
        drawBtn(ctx, tr, px + 15 + btnW, btnY, btnW,
                Text.translatable("listify.button.cancel"), mouseX, mouseY);
    }

    private void drawItemIcon(DrawContext ctx, String itemId, int x, int y) {
        try {
            String[] parts = itemId.split(":", 2);
            String namespace = parts.length == 2 ? parts[0] : "minecraft";
            String path = parts.length == 2 ? parts[1] : itemId;
            
            // 1.21+ uyumlu Identifier oluşturma
            net.minecraft.util.Identifier id = Identifier.of(namespace, path);
            
            Item item = Registries.ITEM.get(id);
            if (item != null && item != net.minecraft.item.Items.AIR) {
                ctx.drawItem(new ItemStack(item), x, y);
            }
        } catch (Exception ignored) {
        }
    }

    private void drawBtn(DrawContext ctx, TextRenderer tr, int bx, int by, int bw,
            Text label, int mx, int my) {
        boolean hov = mx >= bx && mx < bx + bw && my >= by && my < by + 18;
        ctx.fill(bx, by, bx + bw, by + 18, hov ? 0xFF4A4A6A : 0xFF2D2D44);
        ctx.drawBorder(bx, by, bw, 18, 0xFF666688);
        ctx.drawCenteredTextWithShadow(tr, label, bx + bw / 2, by + 5, 0xFFFFFF);
    }

    // -------------------------------------------------------------------------
    // Input
    // -------------------------------------------------------------------------

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!visible)
            return false;
        int px = getX(), py = getY();

        if (mouseX < px || mouseX > px + W || mouseY < py || mouseY > py + H) {
            hide();
            return true;
        }

        // Renk
        int totalCW = COLORS.length * COLOR_SIZE + (COLORS.length - 1) * COLOR_GAP;
        int cStartX = px + W / 2 - totalCW / 2;
        int colorY = py + 62;
        for (int i = 0; i < COLORS.length; i++) {
            int bx = cStartX + i * (COLOR_SIZE + COLOR_GAP);
            if (mouseX >= bx && mouseX < bx + COLOR_SIZE
                    && mouseY >= colorY && mouseY < colorY + COLOR_SIZE) {
                selectedColor = COLORS[i];
                return true;
            }
        }

        // İkon
        int iconRowY = py + 100;
        int totalIW = ICONS.length * (ICON_SIZE + ICON_GAP) - ICON_GAP;
        int iStartX = px + W / 2 - totalIW / 2;
        for (int i = 0; i < ICONS.length; i++) {
            int bx = iStartX + i * (ICON_SIZE + ICON_GAP);
            if (mouseX >= bx && mouseX < bx + ICON_SIZE
                    && mouseY >= iconRowY && mouseY < iconRowY + ICON_SIZE) {
                selectedIcon = ICONS[i].equals(selectedIcon) ? null : ICONS[i];
                return true;
            }
        }

        // Butonlar
        int btnY = py + H - 26;
        int btnW = (W - 25) / 2;
        if (mouseY >= btnY && mouseY < btnY + 18) {
            if (mouseX >= px + 10 && mouseX < px + 10 + btnW) {
                create();
                return true;
            }
            int cancelX = px + 15 + btnW;
            if (mouseX >= cancelX && mouseX < cancelX + btnW) {
                hide();
                return true;
            }
        }

        nameField.mouseClicked(mouseX, mouseY, button);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!visible)
            return false;
        if (keyCode == 256) {
            hide();
            return true;
        }
        if (keyCode == 257 || keyCode == 335) {
            create();
            return true;
        }
        return nameField.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (!visible)
            return false;
        return nameField.charTyped(chr, modifiers);
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return visible && mouseX >= getX() && mouseX <= getX() + W
                && mouseY >= getY() && mouseY <= getY() + H;
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder b) {
    }
}
