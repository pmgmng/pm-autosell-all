package com.autosell.mod;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AutosellMod implements ModInitializer {
    
    public static final String MOD_ID = "autosell";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("AutoSell Mod (Client Only) berhasil dimuat!");
    }
}