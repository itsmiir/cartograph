package com.miir.cartograph.fabric;

import com.miir.cartograph.Cartograph;
import net.fabricmc.api.ModInitializer;

public class CartographFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Cartograph.initialize();
    }
}