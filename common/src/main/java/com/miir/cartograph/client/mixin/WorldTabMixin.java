package com.miir.cartograph.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.miir.cartograph.client.screen.CartographScreens;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Consumer;

@Mixin(CreateWorldScreen.WorldTab.class)
public class WorldTabMixin {
	@Unique
	private static final Component CARTOGRAPH_HELP_TEXT = Component.translatable("generator.cartograph.cartograph.info");

	@ModifyArg(method = "<init>", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screens/worldselection/WorldCreationUiState;addListener(Ljava/util/function/Consumer;)V"))
	private Consumer<WorldCreationUiState> init(Consumer<WorldCreationUiState> action, @Local CycleButton<WorldCreationUiState.WorldTypeEntry> typeButton) {
        return (data -> {
            action.accept(data);
            WorldCreationUiState.WorldTypeEntry worldType = data.getWorldType();
            if (CartographScreens.isCartographPreset(worldType.preset())) {
                typeButton.setTooltip(Tooltip.create(CARTOGRAPH_HELP_TEXT));
            }
        });
	}
}