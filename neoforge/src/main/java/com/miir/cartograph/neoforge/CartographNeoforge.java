package com.miir.cartograph.neoforge;

import com.miir.cartograph.Cartograph;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(value = Cartograph.MOD_ID)
public class CartographNeoforge {
    public CartographNeoforge(IEventBus bus, ModContainer mod) {
        Cartograph.initialize();
    }
}