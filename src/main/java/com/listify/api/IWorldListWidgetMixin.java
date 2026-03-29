package com.listify.api;

/**
 * WorldListWidgetMixin'in tüm versiyonlarda expose ettiği metod.
 * SelectWorldScreenMixin bu interface üzerinden erişir — cast sorunu olmaz.
 */
public interface IWorldListWidgetMixin {
    void listify$resetLastFolder();
}
