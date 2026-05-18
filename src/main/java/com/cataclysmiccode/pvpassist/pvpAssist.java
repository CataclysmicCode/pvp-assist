package com.cataclysmiccode.pvpassist;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class pvpAssist implements ModInitializer {
    public static final String MOD_ID = "pvpassist";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("pvpAssist core (Universal) initialized.");
        // We don't initialize the ModuleManager here anymore
    }
}