package com.divnectar.createblockchain.client;

import com.divnectar.createblockchain.block.entity.MiningCoreGeodeBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class MiningCoreGeodeRenderer extends GeoBlockRenderer<MiningCoreGeodeBlockEntity> {

    public MiningCoreGeodeRenderer(BlockEntityRendererProvider.Context context) {
        super(new MiningCoreGeodeModel());
    }
}
