package com.listify;

import com.listify.data.FolderManager;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ListifyMod implements ClientModInitializer {

    public static final String MOD_ID = "listify";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        FolderManager.getInstance().init();
        LOGGER.info("Listify loaded. Time to get organized.");
    }
}
