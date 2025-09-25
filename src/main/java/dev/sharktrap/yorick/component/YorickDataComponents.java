package dev.sharktrap.yorick.component;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class YorickDataComponents {

    private static final String WEAPON_OWNER_KEY = "yorick_weapon_owner";

    public static @Nullable UUID getWeaponOwner(ItemStack stack) {
        NbtComponent nbtComponent = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (nbtComponent == null) {
            return null;
        }

        NbtCompound nbt = nbtComponent.copyNbt();
        if (nbt.contains(WEAPON_OWNER_KEY)) {
            return  nbt.getUuid(WEAPON_OWNER_KEY);
        }
        return null;
    }

    public static void setWeaponOwner(ItemStack stack, UUID owner) {
        NbtComponent nbtComponent = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT);
        NbtCompound nbt = nbtComponent.copyNbt();
        nbt.putUuid(WEAPON_OWNER_KEY, owner);
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
    }

    public static void removeWeaponOwner(ItemStack stack) {
        NbtComponent nbtComponent = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (nbtComponent != null) {
            NbtCompound nbt = nbtComponent.copyNbt();
            nbt.remove(WEAPON_OWNER_KEY);
            if (nbt.isEmpty()) {
                stack.remove(DataComponentTypes.CUSTOM_DATA);
            } else {
                stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
            }
        }
    }

    public static boolean hasWeaponOwner(ItemStack stack) {
        return getWeaponOwner(stack) != null;
    }

    public static void register(){

    }
}
