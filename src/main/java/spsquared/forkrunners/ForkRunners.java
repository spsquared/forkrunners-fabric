package spsquared.forkrunners;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import spsquared.forkrunners.event.FREvents;
import spsquared.forkrunners.network.FRNetworking;
import spsquared.forkrunners.sounds.FRSounds;
import spsquared.forkrunners.world.block.FRBlocks;
import spsquared.forkrunners.world.block.entity.FRBlockEntityTypes;
import spsquared.forkrunners.world.item.FRItems;
import spsquared.forkrunners.world.item.component.FRDataComponents;

public class ForkRunners implements ModInitializer {
	public static final String MOD_ID = "forkrunners";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

		LOGGER.info("oof!");

		// registry init
		FRBlocks.init();
		FRItems.init();
		FRBlockEntityTypes.init();
		FRDataComponents.init();
		FRSounds.init();

		FRNetworking.init();
		FREvents.init();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
