package com.miir.cartograph.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.miir.cartograph.client.screen.WorldPainterScreen;
import com.miir.cartograph.registry.CartographRegistryKeys;
import net.minecraft.client.gui.screens.worldselection.PresetEditor;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WorldCreationUiState.class)
public abstract class WorldCreationUIStateMixin {

    @Shadow
    public abstract WorldCreationUiState.WorldTypeEntry getWorldType();

    @ModifyReturnValue(method = "getPresetEditor", at = @At("RETURN"))
    private @Nullable PresetEditor cartograph$getWorldPainterScreenHandler(@Nullable PresetEditor original) {
        Holder<WorldPreset> preset = this.getWorldType().preset();
        if (preset != null
            && preset.unwrapKey().isPresent()
            && preset.unwrapKey().get().equals(CartographRegistryKeys.WORLD_PRESET_KEY)) {
            return WorldPainterScreen::new;
        }
        return original;
    }
}
