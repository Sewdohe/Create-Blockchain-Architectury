package com.divnectar.createblockchain.sound;

import com.divnectar.createblockchain.CreateBlockchain;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(CreateBlockchain.MODID, Registries.SOUND_EVENT);

    public static final RegistrySupplier<SoundEvent> COIN_CHACHING =
            SOUND_EVENTS.register("coin_chaching", () ->
                    SoundEvent.createVariableRangeEvent(
                            ResourceLocation.fromNamespaceAndPath(CreateBlockchain.MODID, "coin_chaching")));

    public static void register() {
        SOUND_EVENTS.register();
    }
}
