package com.divnectar.createblockchain.block;

import com.divnectar.createblockchain.block.entity.MiningCoreGeodeBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class MiningCoreGeodeBlock extends BaseEntityBlock {

    public static final MapCodec<MiningCoreGeodeBlock> CODEC = simpleCodec(MiningCoreGeodeBlock::new);

    public MiningCoreGeodeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MiningCoreGeodeBlockEntity(pos, state);
    }
}
