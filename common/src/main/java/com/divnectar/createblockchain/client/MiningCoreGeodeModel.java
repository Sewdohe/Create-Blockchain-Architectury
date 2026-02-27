package com.divnectar.createblockchain.client;

import com.divnectar.createblockchain.CreateBlockchain;
import com.divnectar.createblockchain.block.entity.MiningCoreGeodeBlockEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MiningCoreGeodeModel extends GeoModel<MiningCoreGeodeBlockEntity> {

    @Override
    public ResourceLocation getModelResource(MiningCoreGeodeBlockEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(CreateBlockchain.MODID, "geo/geode.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(MiningCoreGeodeBlockEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(CreateBlockchain.MODID, "textures/block/geode.png");
    }

    @Override
    public ResourceLocation getAnimationResource(MiningCoreGeodeBlockEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(CreateBlockchain.MODID, "animations/geode.animation.json");
    }
}
