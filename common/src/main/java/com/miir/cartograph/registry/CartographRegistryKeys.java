package com.miir.cartograph.registry;

import com.miir.cartograph.Cartograph;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.presets.WorldPreset;

public class CartographRegistryKeys {
    public static final ResourceKey<WorldPreset> WORLD_PRESET_KEY = ResourceKey.create(Registries.WORLD_PRESET, Cartograph.id("cartograph"));
}
