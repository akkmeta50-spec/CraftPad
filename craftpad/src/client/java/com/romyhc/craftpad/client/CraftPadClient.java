package com.romyhc.craftpad.client;

import com.romyhc.craftpad.block.TabletBlock;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.ActionResult;

public final class CraftPadClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (!world.isClient() || player.isSpectator()) return ActionResult.PASS;
            var block = world.getBlockState(hit.getBlockPos()).getBlock();
            if (block instanceof TabletBlock tablet) {
                MinecraftClient.getInstance().setScreen(new TabletScreen(tablet.getDisplayName(), tablet.getStyle()));
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }
}
