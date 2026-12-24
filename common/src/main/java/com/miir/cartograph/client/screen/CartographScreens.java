package com.miir.cartograph.client.screen;

import com.miir.cartograph.registry.CartographRegistryKeys;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public abstract class CartographScreens {
    public static boolean isCartographPreset(@Nullable Holder<WorldPreset> preset) {
        return Optional.ofNullable(preset).flatMap(Holder::unwrapKey).filter(k -> k.equals(CartographRegistryKeys.WORLD_PRESET_KEY)).isPresent();
    }

}
