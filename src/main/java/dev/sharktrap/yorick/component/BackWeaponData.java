package dev.sharktrap.yorick.component;


import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;

public class BackWeaponData {
    private ItemStack backWeapon;
    private boolean holdingBackWeapon;

    public BackWeaponData() {
        this.backWeapon = ItemStack.EMPTY;
        this.holdingBackWeapon = false;
    }

    public BackWeaponData(ItemStack backWeapon, boolean holdingBackWeapon) {
        this.backWeapon = backWeapon;
        this.holdingBackWeapon = holdingBackWeapon;
    }

    public ItemStack getBackWeapon() {
        return backWeapon;
    }

    public void setBackWeapon(ItemStack backWeapon) {
        this.backWeapon = backWeapon;
    }

    public boolean isHoldingBackWeapon() {
        return holdingBackWeapon;
    }

    public void setHoldingBackWeapon(boolean holdingBackWeapon) {
        this.holdingBackWeapon = holdingBackWeapon;
    }

    public void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        nbt.put("backWeapon", backWeapon.writeNbt(registryLookup, new NbtCompound()));
        nbt.putBoolean("holdingBackWeapon", holdingBackWeapon);
    }

    public void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        this.backWeapon = ItemStack.fromNbt(registryLookup, nbt.getCompound("backWeapon"))
                .orElse(ItemStack.EMPTY);
        this.holdingBackWeapon = nbt.getBoolean("holdingBackWeapon");
    }
}
