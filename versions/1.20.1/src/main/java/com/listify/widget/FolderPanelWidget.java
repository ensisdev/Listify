package com.listify.widget;

import com.listify.api.IFolderPanelWidget;
import com.listify.data.FolderManager;
import com.listify.data.ListifyFolder;
import com.listify.widget.DragDropHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/** 1.20.1 — mouseScrolled(DDD)Z */
public class FolderPanelWidget extends ClickableWidget implements IFolderPanelWidget {

    public static final String ALL_WORLDS_ID = "__all__";

    private static final int ITEM_H = 24, PADDING = 6, STRIP_W = 4, SCROLL_SPEED = 3;
    private static final int BG = 0xCC1A1A2E, HOVER = 0x44FFFFFF, SEL = 0x66FFFFFF;
    private static final int BORDER = 0xFF4A4A6A, TEXT = 0xFFFFFF, SUB = 0xAAAAAA;

    private int scrollOffset = 0;
    private String selectedFolderId = ALL_WORLDS_ID;
    private String currentParentId = null; // null = root
    private final Consumer<String> onFolderSelected;
    private final boolean serverMode;
    private java.util.function.BiConsumer<String, int[]> onRightClick = null;

    public void setOnRightClick(java.util.function.BiConsumer<String, int[]> cb) {
        this.onRightClick = cb;
    }

    public FolderPanelWidget(int x, int y, int w, int h, Consumer<String> cb) {
        this(x, y, w, h, cb, false);
    }

    public FolderPanelWidget(int x, int y, int w, int h, Consumer<String> cb, boolean serverMode) {
        super(x, y, w, h, Text.empty());
        this.onFolderSelected = cb;
        this.serverMode = serverMode;
    }

    private List<ListifyFolder> folders() {
        List<ListifyFolder> list = new ArrayList<>(serverMode ? FolderManager.getInstance().getServerFoldersByParent(currentParentId)
                : FolderManager.getInstance().getWorldFoldersByParent(currentParentId));
        list.sort(Comparator.comparing(f -> f.getName().toLowerCase(Locale.ROOT)));
        return list;
    }

    private Text allLabel() {
        return serverMode
                ? Text.translatable("listify.panel.all_servers")
                : Text.translatable("listify.panel.all_worlds");
    }

    @Override
    protected void renderButton(DrawContext ctx, int mx, int my, float delta) {
        var tr = MinecraftClient.getInstance().textRenderer;
        ctx.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), BG);
        ctx.drawBorder(getX(), getY(), getWidth(), getHeight(), BORDER);
        ctx.enableScissor(getX(), getY(), getX() + getWidth(), getY() + getHeight());

        int dy = getY() + PADDING - scrollOffset;
        // Drag hedefi highlight
        String dragOver = DragDropHandler.isDragging()
                ? getFolderAt(DragDropHandler.getCurrentX(), DragDropHandler.getCurrentY())
                : null;

        // Root'ta isek "Tümü" göster
        if (currentParentId == null) {
            drawItemWithDrop(ctx, tr, mx, my, dy, ALL_WORLDS_ID, allLabel(), 0, 0x888888, dragOver, null, false);
            dy += ITEM_H + 2;
        } else {
            // Değilsek "Geri" butonu
            drawItemWithDrop(ctx, tr, mx, my, dy, "..", Text.literal("<- Geri"), 0, 0x888888, null, null, false);
            dy += ITEM_H + 2;
        }

        for (var f : folders()) {
            drawItemWithDrop(ctx, tr, mx, my, dy, f.getId(), Text.literal(f.getName()), f.getEntryIds().size(),
                    f.getColor(), dragOver, f.getIcon(), true);
            dy += ITEM_H + 2;
        }
        ctx.disableScissor();
        int totalH = (1 + folders().size()) * (ITEM_H + 2) + PADDING * 2;
        if (totalH > getHeight())
            drawScrollbar(ctx, totalH);

        if (isMouseOver(mx, my)) {
            String hoverId = getFolderAt(mx, my);
            if (hoverId != null && !hoverId.equals(ALL_WORLDS_ID) && !hoverId.equals("..")) {
                var folderList = serverMode ? FolderManager.getInstance().getServerFolders() : FolderManager.getInstance().getWorldFolders();
                folderList.stream().filter(f -> f.getId().equals(hoverId)).findFirst().ifPresent(f -> {
                    List<Text> tooltip = new java.util.ArrayList<>();
                    if (f.getEntryIds().isEmpty()) {
                        tooltip.add(Text.translatable("listify.tooltip.folder_empty").formatted(net.minecraft.util.Formatting.GRAY));
                    } else {
                        int count = 0;
                        for (String entry : f.getEntryIds()) {
                            if (count >= 5) {
                                tooltip.add(Text.translatable("listify.tooltip.folder_more_entries", f.getEntryIds().size() - 5)
                                        .formatted(net.minecraft.util.Formatting.GRAY,
                                                net.minecraft.util.Formatting.ITALIC));
                                break;
                            }
                            tooltip.add(Text.translatable("listify.tooltip.folder_entry_line", entry)
                                    .formatted(net.minecraft.util.Formatting.WHITE));
                            count++;
                        }
                    }
                    ctx.drawTooltip(tr, tooltip, mx, my);
                });
            }
        }
    }

    private void drawItemWithDrop(DrawContext ctx, net.minecraft.client.font.TextRenderer tr,
            int mx, int my, int iy, String id, Text label, int count, int color,
            String dragOverId, String icon, boolean isFolder) {
        boolean h = isOver(mx, my, iy), s = id.equals(selectedFolderId),
                drop = id.equals(dragOverId) && !id.equals(ALL_WORLDS_ID) && !id.equals("..");

        int itemX = getX() + 1 + (h && !drop && !s ? 2 : 0);

        if (drop) {
            ctx.fill(itemX, iy, getX() + getWidth() - 1, iy + ITEM_H, 0xAA3498DB);
            ctx.drawBorder(itemX, iy, getWidth() - 2, ITEM_H, 0xFF5DADE2);
        } else if (s) {
            ctx.fill(itemX, iy, getX() + getWidth() - 1, iy + ITEM_H, SEL);
        } else if (h) {
            ctx.fill(itemX, iy, getX() + getWidth() - 1, iy + ITEM_H, HOVER);
            ctx.drawBorder(itemX, iy, getWidth() - 2 - (h && !drop && !s ? 2 : 0), ITEM_H, 0x44FFFFFF);
        }
        
        if (!id.equals("..")) {
            ctx.fill(itemX, iy + 2, itemX + STRIP_W, iy + ITEM_H - 2, 0xFF000000 | color);
        }

        int textX = itemX + PADDING + (id.equals("..") ? 0 : STRIP_W + 3);
        if (icon != null && !icon.isEmpty()) {
            drawIconSafely(ctx, icon, textX, iy + 4);
            textX += 18;
        }
        ctx.drawTextWithShadow(tr, label, textX, iy + (ITEM_H - 8) / 2, TEXT);
        
        if (!id.equals(ALL_WORLDS_ID) && !id.equals("..")) {
            String c = String.valueOf(count);
            ctx.drawTextWithShadow(tr, Text.literal(c), getX() + getWidth() - tr.getWidth(c) - PADDING,
                    iy + (ITEM_H - 8) / 2, SUB);
        }
    }

    private static java.lang.reflect.Method idOfMethod;
    private static java.lang.reflect.Constructor<?> idConstructor;
    static {
        try {
            idOfMethod = net.minecraft.util.Identifier.class.getMethod("of", String.class);
        } catch (Exception e) {
            try {
                idConstructor = net.minecraft.util.Identifier.class.getConstructor(String.class);
            } catch (Exception ignored) {
            }
        }
    }

    private void drawIconSafely(DrawContext ctx, String itemId, int x, int y) {
        try {
            net.minecraft.util.Identifier id = null;
            if (idOfMethod != null) {
                id = (net.minecraft.util.Identifier) idOfMethod.invoke(null, itemId);
            } else if (idConstructor != null) {
                id = (net.minecraft.util.Identifier) idConstructor.newInstance(itemId);
            }
            if (id != null) {
                net.minecraft.item.Item item = net.minecraft.registry.Registries.ITEM.get(id);
                if (item != null && item != net.minecraft.item.Items.AIR) {
                    ctx.drawItem(new net.minecraft.item.ItemStack(item), x, y);
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void drawScrollbar(DrawContext ctx, int total) {
        int tx = getX() + getWidth() - 4, th = getHeight() - PADDING * 2;
        int thumbH = Math.max(20, (int) (th * (float) getHeight() / total));
        int ms = total - getHeight();
        int ty = getY() + PADDING + (ms > 0 ? (int) ((float) scrollOffset / ms * (th - thumbH)) : 0);
        ctx.fill(tx, getY() + PADDING, tx + 3, getY() + PADDING + th, 0x44FFFFFF);
        ctx.fill(tx, ty, tx + 3, ty + thumbH, 0xAAFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (!isMouseOver(mx, my))
            return false;
        int dy = getY() + PADDING - scrollOffset;

        // Root'ta "Tümü" veya alt klasörde "Geri"
        if (isOver((int) mx, (int) my, dy)) {
            if (button == 0) {
                if (currentParentId == null) {
                    select(ALL_WORLDS_ID);
                } else {
                    goBack();
                }
            }
            return true;
        }
        dy += ITEM_H + 2;

        for (var f : folders()) {
            if (isOver((int) mx, (int) my, dy)) {
                if (button == 1 && onRightClick != null) {
                    onRightClick.accept(f.getId(), new int[] { (int) mx, (int) my });
                } else if (button == 0) {
                    if (f.getId().equals(selectedFolderId)) {
                        enterFolder(f.getId());
                    } else {
                        select(f.getId());
                    }
                }
                return true;
            }
            dy += ITEM_H + 2;
        }
        return false;
    }

    private void enterFolder(String folderId) {
        currentParentId = folderId;
        scrollOffset = 0;
        select(folderId); // Klasörün kendisine odaklan
    }

    private void goBack() {
        var folders = serverMode ? FolderManager.getInstance().getServerFolders() : FolderManager.getInstance().getWorldFolders();
        final String oldParent = currentParentId;
        currentParentId = folders.stream()
                .filter(f -> f.getId().equals(oldParent))
                .findFirst()
                .map(ListifyFolder::getParentId)
                .orElse(null);
        scrollOffset = 0;
        select(currentParentId == null ? ALL_WORLDS_ID : currentParentId);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        if (!isMouseOver(mx, my))
            return false;
        int totalH = (1 + folders().size()) * (ITEM_H + 2) + PADDING * 2;
        int max = Math.max(0, totalH - getHeight());
        scrollOffset = (int) Math.max(0, Math.min(max, scrollOffset - amount * SCROLL_SPEED));
        return true;
    }

    private void select(String id) {
        selectedFolderId = id;
        MinecraftClient.getInstance().getSoundManager()
                .play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0f));
        onFolderSelected.accept(id);
    }

    private boolean isOver(int mx, int my, int iy) {
        return mx >= getX() && mx <= getX() + getWidth() && my >= iy && my < iy + ITEM_H;
    }

    public String getSelectedFolderId() {
        return selectedFolderId;
    }

    public String getCurrentParentId() {
        return currentParentId;
    }

    public void refresh() {
        scrollOffset = 0;
    }

    /** Verilen koordinatta hangi klasör var? Drag-drop için. */
    public String getFolderAt(int mx, int my) {
        if (!isMouseOver(mx, my))
            return null;
        int dy = getY() + PADDING - scrollOffset;
        if (isOver(mx, my, dy))
            return currentParentId == null ? ALL_WORLDS_ID : "..";
        dy += ITEM_H + 2;
        for (var f : folders()) {
            if (isOver(mx, my, dy))
                return f.getId();
            dy += ITEM_H + 2;
        }
        return null;
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder b) {
    }
}
