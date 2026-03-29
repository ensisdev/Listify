package com.listify.api;

import java.util.function.BiConsumer;

/**
 * FolderPanelWidget'ın tüm versiyonlarda expose ettiği metodlar.
 * Mixin'ler bu interface üzerinden erişir.
 */
public interface IFolderPanelWidget {
    String getCurrentParentId();
    void setOnRightClick(BiConsumer<String, int[]> callback);
}
