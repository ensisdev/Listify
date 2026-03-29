package com.listify.widget;

/**
 * Sürükle-bırak state'ini global olarak tutar.
 * Bir entry sürüklenirken bu sınıf aktif drag bilgisini saklar.
 */
public final class DragDropHandler {

    private static String draggingEntry = null; // sunucu adresi veya dünya adı
    private static boolean isDragging = false;
    private static int dragStartX, dragStartY;
    private static int currentX, currentY;

    public static void startDrag(String entryId, int x, int y) {
        draggingEntry = entryId;
        isDragging = true;
        dragStartX = x;
        dragStartY = y;
        currentX = x;
        currentY = y;
    }

    public static void updateDrag(int x, int y) {
        currentX = x;
        currentY = y;
    }

    public static void endDrag() {
        draggingEntry = null;
        isDragging = false;
    }

    public static boolean isDragging() { return isDragging; }
    public static String getDraggingEntry() { return draggingEntry; }
    public static int getCurrentX() { return currentX; }
    public static int getCurrentY() { return currentY; }
}
