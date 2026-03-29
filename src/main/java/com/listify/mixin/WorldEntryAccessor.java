package com.listify.mixin;

import net.minecraft.client.gui.screen.world.WorldListWidget;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * WorldListWidget.WorldEntry'nin level alanına erişim.
 * 1.20.1 ve 1.21.x'te field adı "level" (LevelSummary).
 */
@Mixin(WorldListWidget.WorldEntry.class)
public interface WorldEntryAccessor {
    @Accessor("level")
    LevelSummary listify$getLevel();
}
