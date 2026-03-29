package com.listify.mixin;

import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.screen.world.WorldListWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * SelectWorldScreen'in package-private levelList alanına erişim.
 * Yarn 1.20.1: alan adı "levelList"
 */
@Mixin(SelectWorldScreen.class)
public interface SelectWorldScreenAccessor {

    @Accessor("levelList")
    WorldListWidget listify$getLevelList();
}
