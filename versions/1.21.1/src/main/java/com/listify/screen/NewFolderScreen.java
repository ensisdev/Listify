package com.listify.screen;

import com.listify.data.FolderManager;
import com.listify.data.ListifyFolder;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class NewFolderScreen extends Screen {

    private static final int[] COLORS = {
        0xE74C3C, 0xE67E22, 0xF1C40F, 0x2ECC71,
        0x3498DB, 0x9B59B6, 0x1ABC9C, 0xE91E63,
    };
    private static final int PANEL_W=240, PANEL_H=130, COLOR_SIZE=22, COLOR_GAP=5;

    private final Screen parent;
    private final boolean serverMode;
    private TextFieldWidget nameField;
    private int selectedColor = COLORS[0];

    public NewFolderScreen(Screen parent) { this(parent, false); }
    public NewFolderScreen(Screen parent, boolean serverMode) {
        super(Text.translatable("listify.screen.new_folder.title"));
        this.parent = parent;
        this.serverMode = serverMode;
    }

    @Override
    protected void init() {
        int cx=width/2, cy=height/2, px=cx-PANEL_W/2, py=cy-PANEL_H/2;
        nameField = new TextFieldWidget(textRenderer, px+10, py+28, PANEL_W-20, 18, Text.empty());
        nameField.setMaxLength(32);
        nameField.setPlaceholder(Text.translatable("listify.screen.new_folder.name_hint"));
        addSelectableChild(nameField);
        setInitialFocus(nameField);
        addDrawableChild(ButtonWidget.builder(Text.translatable("listify.button.create"), btn -> createFolder())
                .dimensions(px+10, py+PANEL_H-28, (PANEL_W-25)/2, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("listify.button.cancel"), btn -> close())
                .dimensions(px+15+(PANEL_W-25)/2, py+PANEL_H-28, (PANEL_W-25)/2, 20).build());
    }

    private void createFolder() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) return;
        createFolderInternal(name, selectedColor);
        close();
    }

    protected void createFolderInternal(String name, int color) {
        if (serverMode) FolderManager.getInstance().addServerFolder(new ListifyFolder(name, color));
        else FolderManager.getInstance().addFolder(new ListifyFolder(name, color));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // renderBackground çağırmıyoruz — Blur modu gibi modların blur efektini engeller
        // Sadece yarı saydam overlay çiz
        ctx.fillGradient(0, 0, width, height, 0x60000000, 0x60000000);

        int cx=width/2, cy=height/2, px=cx-PANEL_W/2, py=cy-PANEL_H/2;
        ctx.fill(px+3, py+3, px+PANEL_W+3, py+PANEL_H+3, 0x55000000);
        ctx.fill(px, py, px+PANEL_W, py+PANEL_H, 0xFF1E1E2E);
        ctx.fill(px, py, px+PANEL_W, py+20, 0xFF2D2D44);
        ctx.fill(px, py+20, px+PANEL_W, py+21, 0xFF4A4A6A);
        ctx.drawBorder(px, py, PANEL_W, PANEL_H, 0xFF4A4A6A);
        ctx.drawCenteredTextWithShadow(textRenderer, title, cx, py+6, 0xFFFFFF);
        ctx.drawTextWithShadow(textRenderer, Text.translatable("listify.screen.new_folder.name_label"), px+10, py+20, 0xAAAAAA);
        nameField.render(ctx, mouseX, mouseY, delta);
        ctx.drawTextWithShadow(textRenderer, Text.translatable("listify.screen.new_folder.color_label"), px+10, py+54, 0xAAAAAA);

        int totalW=COLORS.length*COLOR_SIZE+(COLORS.length-1)*COLOR_GAP;
        int startX=cx-totalW/2, colorY=py+64;
        for (int i=0; i<COLORS.length; i++) {
            int bx=startX+i*(COLOR_SIZE+COLOR_GAP), color=COLORS[i];
            boolean sel=color==selectedColor, hov=mouseX>=bx&&mouseX<bx+COLOR_SIZE&&mouseY>=colorY&&mouseY<colorY+COLOR_SIZE;
            if (sel) ctx.fill(bx-2, colorY-2, bx+COLOR_SIZE+2, colorY+COLOR_SIZE+2, 0xFFFFFFFF);
            else if (hov) ctx.fill(bx-1, colorY-1, bx+COLOR_SIZE+1, colorY+COLOR_SIZE+1, 0x88FFFFFF);
            ctx.fill(bx, colorY, bx+COLOR_SIZE, colorY+COLOR_SIZE, 0xFF000000|color);
            ctx.fill(bx, colorY, bx+COLOR_SIZE, colorY+1, 0x44FFFFFF);
            ctx.fill(bx, colorY, bx+1, colorY+COLOR_SIZE, 0x44FFFFFF);
        }
        ctx.fill(px+PANEL_W-20, py+26, px+PANEL_W-8, py+38, 0xFF000000|selectedColor);
        ctx.drawBorder(px+PANEL_W-21, py+25, 14, 14, 0xFF888888);

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button==0) {
            int cx=width/2, py=height/2-PANEL_H/2;
            int totalW=COLORS.length*COLOR_SIZE+(COLORS.length-1)*COLOR_GAP;
            int startX=cx-totalW/2, colorY=py+64;
            for (int i=0; i<COLORS.length; i++) {
                int bx=startX+i*(COLOR_SIZE+COLOR_GAP);
                if (mouseX>=bx&&mouseX<bx+COLOR_SIZE&&mouseY>=colorY&&mouseY<colorY+COLOR_SIZE) { selectedColor=COLORS[i]; return true; }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void close() {
        if (parent!=null) parent.init(client, client.getWindow().getScaledWidth(), client.getWindow().getScaledHeight());
        client.setScreen(parent);
    }

    @Override public boolean shouldPause() { return false; }
}
