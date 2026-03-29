package com.listify.screen;

import com.listify.data.FolderManager;
import com.listify.util.ListifyToast;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.nio.file.Path;

/**
 * {@code worlds.json} / {@code servers.json} için dışa ve içe aktarma.
 */
public class ListifyBackupScreen extends Screen {

    private final Screen parent;
    private final boolean serversMode;
    private TextFieldWidget pathField;

    public ListifyBackupScreen(Screen parent, boolean serversMode) {
        super(Text.translatable("listify.screen.backup.title"));
        this.parent = parent;
        this.serversMode = serversMode;
    }

    @Override
    protected void init() {
        FolderManager fm = FolderManager.getInstance();
        Path def = serversMode ? fm.getDefaultServersExportPath() : fm.getDefaultWorldsExportPath();

        pathField = new TextFieldWidget(textRenderer, width / 2 - 160, 80, 320, 20,
                Text.translatable("listify.screen.backup.path_label"));
        pathField.setText(def.toString());
        pathField.setMaxLength(2048);
        addDrawableChild(pathField);

        int cx = width / 2 - 100;
        int y = 110;
        addDrawableChild(ButtonWidget.builder(
                Text.translatable(serversMode ? "listify.screen.backup.export_servers" : "listify.screen.backup.export_worlds"),
                b -> {
                    try {
                        Path p = Path.of(pathField.getText().trim());
                        if (serversMode) {
                            fm.exportServers(p);
                        } else {
                            fm.exportWorlds(p);
                        }
                        ListifyToast.show(client, Text.translatable("listify.toast.export_ok"),
                                Text.literal(p.toString()));
                    } catch (Exception e) {
                        ListifyToast.show(client, Text.translatable("listify.toast.export_fail"),
                                Text.literal(e.getClass().getSimpleName()));
                    }
                }).dimensions(cx, y, 200, 20).build());
        y += 24;
        addDrawableChild(ButtonWidget.builder(
                Text.translatable(serversMode ? "listify.screen.backup.import_servers_merge" : "listify.screen.backup.import_worlds_merge"),
                b -> doImport(fm, false)).dimensions(cx, y, 200, 20).build());
        y += 24;
        addDrawableChild(ButtonWidget.builder(
                Text.translatable(serversMode ? "listify.screen.backup.import_servers_replace" : "listify.screen.backup.import_worlds_replace"),
                b -> doImport(fm, true)).dimensions(cx, y, 200, 20).build());
        y += 28;
        addDrawableChild(ButtonWidget.builder(Text.translatable("listify.screen.backup.back"),
                b -> client.setScreen(parent)).dimensions(cx, y, 200, 20).build());
    }

    private void doImport(FolderManager fm, boolean replace) {
        try {
            Path p = Path.of(pathField.getText().trim());
            if (serversMode) {
                fm.importServers(p, replace);
            } else {
                fm.importWorlds(p, replace);
            }
            ListifyToast.show(client, Text.translatable("listify.toast.import_ok"), Text.literal(p.toString()));
        } catch (Exception e) {
            ListifyToast.show(client, Text.translatable("listify.toast.import_fail"),
                    Text.literal(e.getClass().getSimpleName()));
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xC0101010, 0xD0101010);
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 40, 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.translatable("listify.screen.backup.hint"),
                width / 2, 58, 0xAAAAAA);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
