package dev.sharktrap.yorick.item.custom;

import dev.sharktrap.yorick.component.ModDataComponentTypes;
import net.fabricmc.fabric.api.item.v1.EnchantingContext;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.world.World;

import java.util.List;
import java.util.Map;

public class ChiselItem extends Item {
    private static final Map<Block, Block> CHISEL_MAP =
            Map.of(
                    Blocks.STONE, Blocks.STONE_BRICKS,
                    Blocks.END_STONE, Blocks.END_STONE_BRICKS,
                    Blocks.COBBLED_DEEPSLATE, Blocks.DEEPSLATE_BRICKS,
                    Blocks.MOSSY_COBBLESTONE, Blocks.MOSSY_STONE_BRICKS,
                    Blocks.BLACKSTONE, Blocks.POLISHED_BLACKSTONE_BRICKS,

                    Blocks.STONE_BRICKS, Blocks.STONE,
                    Blocks.END_STONE_BRICKS, Blocks.END_STONE,
                    Blocks.DEEPSLATE_BRICKS, Blocks.COBBLED_DEEPSLATE,
                    Blocks.MOSSY_STONE_BRICKS, Blocks.MOSSY_COBBLESTONE,
                    Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.BLACKSTONE
            );

    public ChiselItem(Settings settings) {
        super(settings);
    }

    public boolean canBeEnchantedWith(ItemStack stack, RegistryEntry<Enchantment> enchantment, EnchantingContext context) {
        return enchantment.matchesKey(Enchantments.UNBREAKING) ||
                enchantment.matchesKey(Enchantments.MENDING);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public int getEnchantability() {
        return 15;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        Block clickedBlock = world.getBlockState(context.getBlockPos()).getBlock();

        if (CHISEL_MAP.containsKey(clickedBlock)) {
            if (!world.isClient()) {
                ServerPlayerEntity player = (ServerPlayerEntity) context.getPlayer();

                if (player != null) {

                    NbtComponent customData = context.getStack().getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT);
                    NbtCompound nbt = customData.copyNbt();
                    int uses = nbt.getInt("chisel_uses");

                    boolean needsXp = uses % 2 == 1;

                    if(!needsXp || player.totalExperience >= 1){
                        world.setBlockState(context.getBlockPos(), CHISEL_MAP.get(clickedBlock).getDefaultState());

                        context.getStack().damage(1, ((ServerWorld) world), ((ServerPlayerEntity) context.getPlayer()),
                                item -> context.getPlayer().sendEquipmentBreakStatus(item, EquipmentSlot.MAINHAND));

                        world.playSound(null, context.getBlockPos(), SoundEvents.BLOCK_GRINDSTONE_USE, SoundCategory.BLOCKS);

                        context.getStack().set(ModDataComponentTypes.COORDINATES, null);

                        uses++;
                        nbt.putInt("chisel_uses", uses);
                        context.getStack().set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));

                        if (uses % 2 == 0) {
                            int beforeXp = player.totalExperience;
                            player.addExperience(-1);
                            System.out.println("XP deducted! Before: " + beforeXp + ", After " + player.totalExperience);
                        } else {
                            System.out.println("Use count: " + uses + " - no XP deducted yet");
                        }

                        return ActionResult.SUCCESS;
                     } else {
                        return ActionResult.FAIL;
                    }
                }
            }

            return ActionResult.SUCCESS;
        }

        return ActionResult.PASS;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        if (Screen.hasShiftDown()) {
            tooltip.add(Text.translatable("tooltip.yorick.chisel.shift_down"));
        } else {
            tooltip.add(Text.translatable("tooltip.yorick.chisel"));
        }

        if (stack.get(ModDataComponentTypes.COORDINATES) != null) {
            tooltip.add(Text.literal("Last Block Changed at " + stack.get(ModDataComponentTypes.COORDINATES)));
        }

        super.appendTooltip(stack, context, tooltip, type);
    }
}