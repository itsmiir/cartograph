package com.miir.cartograph.fabric.client;

import com.miir.cartograph.client.CartographClient;
import net.fabricmc.api.ClientModInitializer;

public class CartographClientFaric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CartographClient.initialize();
    }
}