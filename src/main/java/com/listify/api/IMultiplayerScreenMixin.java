package com.listify.api;

public interface IMultiplayerScreenMixin {
    String listify$getActiveServerFolderId();
    void   listify$showServerContextMenu(int mouseX, int mouseY, String serverAddress);
    String listify$getSearchQuery();

    /** Popup açıkken tuşları metin kutusuna iletmek için (Screen mixin). */
    boolean listify$handlePopupKeyPressed(int keyCode, int scanCode, int modifiers);
    boolean listify$handlePopupCharTyped(char chr, int modifiers);
    boolean listify$isNewFolderPopupVisible();
}

