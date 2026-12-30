package com.romyhc.craftpad.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;

public final class TabletBlock extends Block {
    public enum Style { MINI, PRO, DESK }

    private static final VoxelShape MINI_SHAPE = VoxelShapes.cuboid(0.0625, 0.0, 0.1875, 0.9375, 0.09375, 0.8125);
    private static final VoxelShape PRO_SHAPE = VoxelShapes.cuboid(0.03125, 0.0, 0.125, 0.96875, 0.125, 0.875);
    private static final VoxelShape DESK_SHAPE = VoxelShapes.union(
            VoxelShapes.cuboid(0.0625, 0.0, 0.25, 0.9375, 0.09375, 0.875),
            VoxelShapes.cuboid(0.1875, 0.09375, 0.4375, 0.8125, 0.625, 0.5),
            VoxelShapes.cuboid(0.09375, 0.09375, 0.125, 0.90625, 0.75, 0.1875)
    );

    private final Style style;
    private final String displayName;

    public TabletBlock(Settings settings, Style style, String displayName) {
        super(settings);
        this.style = style;
        this.displayName = displayName;
    }

    public Style getStyle() { return style; }
    public String getDisplayName() { return displayName; }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return switch (style) {
            case MINI -> MINI_SHAPE;
            case PRO -> PRO_SHAPE;
            case DESK -> DESK_SHAPE;
        };
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return getOutlineShape(state, world, pos, context);
    }
}
