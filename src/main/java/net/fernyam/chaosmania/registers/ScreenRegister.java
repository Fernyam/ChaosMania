package net.fernyam.chaosmania.registers;

import net.fernyam.chaosmania.data.settings.base.BaseClientSettings;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ScreenRegister extends DeferredRegister<BaseClientSettings> {


    protected ScreenRegister(ResourceKey<? extends Registry<BaseClientSettings>> registryKey, String namespace) {
        super(registryKey, namespace);
    }
}
