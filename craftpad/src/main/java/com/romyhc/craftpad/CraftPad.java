package com.romyhc.craftpad;

import com.romyhc.craftpad.block.CraftPadBlocks;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CraftPad implements ModInitializer {
    public static final String MOD_ID = "craftpad";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        CraftPadBlocks.register();
        LOGGER.info("CraftPad devices registered. Welcome to your in-game digital workspace.");
    }
}
