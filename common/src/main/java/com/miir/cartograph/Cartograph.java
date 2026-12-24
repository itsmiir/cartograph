package com.miir.cartograph;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Cartograph {
	/**
	 * todo:
	 * - grab biomes from installed datapacks + dimension
	 * - new world type: cartograph
	 * - painting minigame
	 *   - open in image editor
	 * - generate noise maps (diffusion?)
	 * - generate datapack and apply it to the top of the list
	 */
	public static final String MOD_ID = "cartograph";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static void initialize() {
		// init logic called from loader entry points
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
