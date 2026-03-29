package com.listify.mixin;

import net.minecraft.client.gui.screen.world.WorldListWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

/**
 * WorldListWidget'ın private "levels" field'ına erişim.
 * Bu field tüm yüklenmiş LevelSummary listesini tutar.
 * Entry listesini doğrudan manipüle etmek yerine
 * WorldListWidgetMixin içinde shadow children() kullanıyoruz.
 */
@Mixin(WorldListWidget.class)
public interface WorldListWidgetAccessor {

    @Accessor("levels")
    List<net.minecraft.world.level.storage.LevelSummary> listify$getLevels();
}
