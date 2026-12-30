package com.romyhc.craftpad.block;

import com.romyhc.craftpad.CraftPad;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.MapColor;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public final class CraftPadBlocks {
    public static final TabletBlock MINI_TABLET = register("mini_tablet", new TabletBlock(
            AbstractBlock.Settings.create().mapColor(MapColor.IRON_GRAY).strength(1.2f).sounds(BlockSoundGroup.METAL).nonOpaque(),
            TabletBlock.Style.MINI, "Компактный планшет"));

    public static final TabletBlock PRO_TABLET = register("pro_tablet", new TabletBlock(
            AbstractBlock.Settings.create().mapColor(MapColor.BLACK).strength(1.5f).sounds(BlockSoundGroup.METAL).nonOpaque(),
            TabletBlock.Style.PRO, "Планшет Pro"));

    public static final TabletBlock DESK_TERMINAL = register("desk_terminal", new TabletBlock(
            AbstractBlock.Settings.create().mapColor(MapColor.DEEPSLATE_GRAY).strength(2.0f).sounds(BlockSoundGroup.METAL).nonOpaque(),
            TabletBlock.Style.DESK, "Настольный терминал"));

    private CraftPadBlocks() {}

    private static TabletBlock register(String path, TabletBlock block) {
        Identifier id = Identifier.of(CraftPad.MOD_ID, path);
        Registry.register(Registries.BLOCK, id, block);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
        return block;
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> {
            entries.add(MINI_TABLET);
            entries.add(PRO_TABLET);
            entries.add(DESK_TERMINAL);
        });
    }
}
