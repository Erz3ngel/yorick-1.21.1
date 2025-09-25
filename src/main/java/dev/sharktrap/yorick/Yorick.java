package dev.sharktrap.yorick;

import dev.sharktrap.yorick.block.ModBlocks;
import dev.sharktrap.yorick.component.ModDataComponentTypes;
import dev.sharktrap.yorick.component.YorickDataComponents;
import dev.sharktrap.yorick.item.ModItemGroups;
import dev.sharktrap.yorick.item.ModItems;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.registry.FuelRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Yorick implements ModInitializer {
	public static final String MOD_ID = "yorick";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {

        ModItemGroups.registerItemGroups();

        ModItems.registerModItems();
        ModBlocks.registerModBlocks();

        ModDataComponentTypes.registerDataComponentTypes();

        FuelRegistry.INSTANCE.add(ModItems.STARLIGHT_ASHES, 600);

        YorickDataComponents.register();

	}
}