package dev.sharktrap.yorick;

import dev.sharktrap.yorick.item.custom.ScytheItem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import dev.sharktrap.yorick.block.ModBlocks;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public class YorickClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.PINK_GARNET_DOOR, RenderLayer.getCutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.PINK_GARNET_TRAPDOOR, RenderLayer.getCutout());

        // Simple client tick event to handle scythe model switching
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && client.world != null) {
                updateScytheModels(client.player);
            }
        });
    }

    private static void updateScytheModels(PlayerEntity player) {
        // Get selected hotbar slot
        int selectedSlot = player.getInventory().selectedSlot;

        // Check all inventory slots
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);

            if (stack.getItem() instanceof ScytheItem) {
                boolean isSelected = (i == selectedSlot);

                if (!isSelected) {
                    // Not selected - use inventory texture
                    if (!stack.contains(DataComponentTypes.CUSTOM_MODEL_DATA) ||
                            stack.get(DataComponentTypes.CUSTOM_MODEL_DATA).value() != 1) {
                        stack.set(DataComponentTypes.CUSTOM_MODEL_DATA, new CustomModelDataComponent(1));
                    }
                } else {
                    // Selected - use handheld texture
                    if (stack.contains(DataComponentTypes.CUSTOM_MODEL_DATA)) {
                        stack.remove(DataComponentTypes.CUSTOM_MODEL_DATA);
                    }
                }
            }
        }
    }
}