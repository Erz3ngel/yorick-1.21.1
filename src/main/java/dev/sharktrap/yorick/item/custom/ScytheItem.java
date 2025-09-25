package dev.sharktrap.yorick.item.custom;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ScytheItem extends SwordItem {

    public ScytheItem(ToolMaterial toolMaterial, Settings settings) {
        super(toolMaterial, settings);
    }


    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        // Check if this was a critical hit
        if (!attacker.getWorld().isClient) {
            // Check for critical hit conditions
            boolean isCritialHit = attacker.fallDistance > 0.0F &&
                    !attacker.isOnGround() &&
                    !attacker.isClimbing() &&
                    !attacker.isTouchingWater() &&
                    !attacker.hasStatusEffect(StatusEffects.BLINDNESS) &&
                    !attacker.hasVehicle() &&
                    !attacker.isSprinting();

            if (isCritialHit) {
                // Calculate direction from target to attacker
                Vec3d attackerPos = attacker.getPos();
                Vec3d targetPos = target.getPos();
                Vec3d direction = attackerPos.subtract(targetPos).normalize();

                // Drag strength
                double dragStrength = 0.75;

                // Apply velocity to drag the entity toward the attacker
                Vec3d dragVelocity = direction.multiply(dragStrength);
                target.setVelocity(target.getVelocity().add(dragVelocity));
                target.velocityModified = true;

                // Particles for visual effect
                if (attacker.getWorld() instanceof ServerWorld serverWorld) {
                    serverWorld.spawnParticles(
                            ParticleTypes.SWEEP_ATTACK,
                            target.getX(), target.getY() + target.getHeight() / 2, target.getZ(),
                            5, 0.5, 0.5, 0.5, 0.1
                    );
                }
            }
        }

        return super.postHit(stack, target, attacker);
    }


    @Override
    public float getMiningSpeed(ItemStack stack, BlockState state) {
        // VERY fast for leaves
        if (state.isIn(BlockTags.LEAVES)) {
            return 25.0F; // Extremely fast leaf breaking
        }

        // Fast for other plant matter
        if (state.isOf(Blocks.SHORT_GRASS) ||
                state.isOf(Blocks.FERN) ||
                state.isOf(Blocks.DEAD_BUSH) ||
                state.isOf(Blocks.HANGING_ROOTS) ||
                state.isOf(Blocks.VINE) ||
                state.isOf(Blocks.GLOW_LICHEN) ||
                state.isOf(Blocks.TALL_GRASS) ||
                state.isOf(Blocks.LARGE_FERN)) {
            return 8.0F;
        }

        return super.getMiningSpeed(stack, state);
    }

    @Override
    public boolean postMine(ItemStack stack, World world, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!world.isClient) {
            // For leaves, force them to drop and take minimal durability damage
            if (state.isIn(BlockTags.LEAVES)) {
                // Force the block to drop its items (like apples, saplings, etc.)
                if (world instanceof ServerWorld serverWorld) {
                    state.getBlock().dropStacks(state, serverWorld, pos, null, miner, stack);
                }
                // Only 1 durability damage for leaves
                stack.damage(1, miner, EquipmentSlot.MAINHAND);
            }
            // Other plant matter also gets reduced durability damage
            else if (state.isOf(Blocks.SHORT_GRASS) ||
                    state.isOf(Blocks.FERN) ||
                    state.isOf(Blocks.DEAD_BUSH) ||
                    state.isOf(Blocks.HANGING_ROOTS) ||
                    state.isOf(Blocks.VINE) ||
                    state.isOf(Blocks.GLOW_LICHEN) ||
                    state.isOf(Blocks.TALL_GRASS) ||
                    state.isOf(Blocks.LARGE_FERN)) {
                stack.damage(1, miner, EquipmentSlot.MAINHAND);
            }
            // Normal blocks take standard sword durability damage
            else {
                stack.damage(2, miner, EquipmentSlot.MAINHAND);
            }
        }
        return true;
    }
}