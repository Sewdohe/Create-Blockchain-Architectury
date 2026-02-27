package com.divnectar.createblockchain.client;

import com.divnectar.createblockchain.block.entity.CurrencyMinerBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class CurrencyMinerRenderer extends GeoBlockRenderer<CurrencyMinerBlockEntity> {

    public CurrencyMinerRenderer(BlockEntityRendererProvider.Context context) {
        super(new CurrencyMinerModel());
    }

    @Override
    public RenderType getRenderType(CurrencyMinerBlockEntity animatable, ResourceLocation texture,
            @Nullable MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(texture);
    }
}
