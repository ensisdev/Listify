package com.listify.api;

/**
 * SelectWorldScreenMixin'in tüm versiyonlarda expose ettiği metodlar.
 * WorldListWidgetMixin ve WorldEntryMixin bu interface üzerinden erişir.
 */
public interface ISelectWorldScreenMixin {
    String listify$getActiveFolderId();
    void listify$showContextMenu(int mouseX, int mouseY, String levelName);

    /** Popup açıkken tuşları metin kutusuna iletmek için (Screen mixin). */
    boolean listify$handlePopupKeyPressed(int keyCode, int scanCode, int modifiers);
    boolean listify$handlePopupCharTyped(char chr, int modifiers);
    boolean listify$isNewFolderPopupVisible();
}
