package com.listify.widget;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** 1.21.1 — renderWidget */
public class ContextMenuWidget extends ClickableWidget {

    private static final int ITEM_H=18,PADDING_X=8,PADDING_Y=4;
    private static final int BG=0xFF2D2D2D,BORDER=0xFF666666,HOVER=0xFF4A4A8A,TEXT=0xFFFFFFFF,SEP=0xFF555555;

    public record MenuItem(Text label, Runnable action, boolean separator) {}

    private final List<MenuItem> items = new ArrayList<>();
    private final TextRenderer tr;
    private boolean visible = false;

    public ContextMenuWidget(TextRenderer tr) { super(0,0,0,0,Text.empty()); this.tr=tr; }

    public void addItem(Text label, Runnable action) { items.add(new MenuItem(label,action,false)); }
    public void addSeparator() { items.add(new MenuItem(Text.empty(),()->{},true)); }
    public void show(int x,int y) { setX(x); setY(y); setWidth(computeW()); setHeight(computeH()); visible=true; }
    public void hide() { visible=false; }
    public boolean isVisible() { return visible; }
    public void clear() { items.clear(); }

    @Override
    protected void renderWidget(DrawContext ctx, int mx, int my, float delta) {
        if (!visible) return;
        int w=getWidth(),h=getHeight(),sw=ctx.getScaledWindowWidth(),sh=ctx.getScaledWindowHeight();
        int rx=Math.min(getX(),sw-w-2), ry=Math.min(getY(),sh-h-2);
        ctx.fill(rx+2,ry+2,rx+w+2,ry+h+2,0x88000000);
        ctx.fill(rx,ry,rx+w,ry+h,BG);
        ctx.drawBorder(rx,ry,w,h,BORDER);
        int iy=ry+PADDING_Y;
        for (MenuItem item:items) {
            if (item.separator()) { ctx.fill(rx+4,iy+3,rx+w-4,iy+4,SEP); iy+=8; continue; }
            if (mx>=rx&&mx<=rx+w&&my>=iy&&my<iy+ITEM_H) ctx.fill(rx+1,iy,rx+w-1,iy+ITEM_H,HOVER);
            ctx.drawTextWithShadow(tr,item.label(),rx+PADDING_X,iy+4,TEXT);
            iy+=ITEM_H;
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (!visible) return false;
        
        int w = getWidth(), h = getHeight();
        int sw = MinecraftClient.getInstance().getWindow().getScaledWidth();
        int sh = MinecraftClient.getInstance().getWindow().getScaledHeight();
        int rx = Math.min(getX(), sw - w - 2), ry = Math.min(getY(), sh - h - 2);

        if (mx < rx || mx > rx + w || my < ry || my > ry + h) {
            hide();
            return false;
        }
        if (button != 0) {
            hide();
            return true;
        }
        int iy = ry + PADDING_Y;
        for (MenuItem item : items) {
            if (item.separator()) {
                iy += 8;
                continue;
            }
            if (my >= iy && my < iy + ITEM_H) {
                hide();
                item.action().run();
                return true;
            }
            iy += ITEM_H;
        }
        return true;
    }

    @Override
    public boolean isMouseOver(double mx, double my) {
        if (!visible) return false;
        int w = getWidth(), h = getHeight();
        int sw = MinecraftClient.getInstance().getWindow().getScaledWidth();
        int sh = MinecraftClient.getInstance().getWindow().getScaledHeight();
        int rx = Math.min(getX(), sw - w - 2), ry = Math.min(getY(), sh - h - 2);
        return mx >= rx && mx <= rx + w && my >= ry && my <= ry + h;
    }

    private int computeW() { int m=80; for (MenuItem i:items) if (!i.separator()) m=Math.max(m,tr.getWidth(i.label())+PADDING_X*2); return m; }
    private int computeH() { int h=PADDING_Y*2; for (MenuItem i:items) h+=i.separator()?8:ITEM_H; return h; }

    @Override protected void appendClickableNarrations(NarrationMessageBuilder b) {}
}
