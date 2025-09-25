package dev.sharktrap.yorick.block.custom;

import dev.sharktrap.yorick.util.ModTags;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;
import java.util.Map;

public class MagicBlock extends Block {
    private static final String LAST_ENTITY_ID_TAG = "LastConvertedEntityId";

    public MagicBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                                 BlockHitResult hit) {
        world.playSound(player, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.BLOCKS, 1f, 1f);
        return ActionResult.SUCCESS;
    }

    private static final Map<Item, Item> ITEM_CONVERSIONS = Map.of(
            Items.LAPIS_LAZULI, Items.REDSTONE,
            Items.DIAMOND, Items.EMERALD,
            Items.GOLD_INGOT, Items.IRON_INGOT,

            Items.REDSTONE, Items.LAPIS_LAZULI,
            Items.EMERALD, Items.DIAMOND,
            Items.IRON_INGOT, Items.GOLD_INGOT
    );

    @Override
    public void onSteppedOn(World world, BlockPos pos, BlockState state, Entity entity) {
        if (entity instanceof ItemEntity itemEntity) {
            ItemStack stack = itemEntity.getStack();
            Item currentItem = stack.getItem();

            // First check if the item is in the transformable tag
            if (!isValidItem(stack)) {
                super.onSteppedOn(world, pos, state, entity);
                return;
            }

            // Get custom data component
            NbtComponent customData = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT);
            NbtCompound nbt = customData.copyNbt();

            // Check if this is the same entity that was already converted
            int currentEntityId = itemEntity.getId();
            boolean alreadyConverted = nbt.contains(LAST_ENTITY_ID_TAG) &&
                    nbt.getInt(LAST_ENTITY_ID_TAG) == currentEntityId;

            if (!alreadyConverted && ITEM_CONVERSIONS.containsKey(currentItem)) {
                // Create new stack with converted item
                ItemStack newStack = new ItemStack(ITEM_CONVERSIONS.get(currentItem), stack.getCount());

                // Mark with this entity's ID to prevent double conversion
                NbtCompound newNbt = new NbtCompound();
                newNbt.putInt(LAST_ENTITY_ID_TAG, currentEntityId);
                newStack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(newNbt));

                itemEntity.setStack(newStack);
            }
        }

        super.onSteppedOn(world, pos, state, entity);
    }

    private boolean isValidItem(ItemStack stack) {
        return stack.isIn(ModTags.Items.TRANSFORMABLE_ITEMS);
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType options) {
        tooltip.add(Text.translatable("tooltip.yorick.magic_block.tooltip"));
        super.appendTooltip(stack, context, tooltip, options);
    }
}