package com.miir.cartograph.neoforge.client;

import com.miir.cartograph.Cartograph;
import com.miir.cartograph.client.CartographClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(value = Cartograph.MOD_ID, dist = Dist.CLIENT)
public class CartographClientNeoforge {
    public CartographClientNeoforge(IEventBus bus, ModContainer mod) {
        CartographClient.initialize();
    }
}