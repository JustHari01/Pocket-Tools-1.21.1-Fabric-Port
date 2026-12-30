package dev.emi.pockettools;

import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.collection.DefaultedList;
import java.util.UUID;
import static net.minecraft.component.DataComponentTypes.*;

public record PocketData(ItemStack stack) {
    private static final String MODEL = "CustomModelData";

    // Each tool owns its own container. Keep slot positions stable across empty stacks.
    private static int slot(String key) {
        return switch (key) {
            case "input", "base", "head", "held", "instrument", "disc" -> 0;
            case "fuel", "chest" -> 1;
            case "output", "legs" -> 2;
            case "feet" -> 3;
            default -> -1;
        };
    }

    private NbtCompound read() {
        return stack.getOrDefault(CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();
    }

    public static boolean present(ItemStack stack) {
        return stack.contains(CUSTOM_DATA) || stack.contains(CONTAINER) || stack.contains(CUSTOM_MODEL_DATA);
    }

    public ItemStack item(String key) {
        var entries = stack.getOrDefault(CONTAINER, ContainerComponent.DEFAULT);
        return entries.stream().skip(slot(key)).findFirst().orElse(ItemStack.EMPTY).copy();
    }

    public void put(String key, ItemStack value) {
        var contents = DefaultedList.ofSize(4, ItemStack.EMPTY);
        stack.getOrDefault(CONTAINER, ContainerComponent.DEFAULT).copyTo(contents);
        contents.set(slot(key), value.copy());
        if (contents.stream().allMatch(ItemStack::isEmpty)) stack.remove(CONTAINER);
        else stack.set(CONTAINER, ContainerComponent.fromStacks(contents));
    }

    public boolean contains(String key) {
        if (slot(key) >= 0) return !item(key).isEmpty();
        return MODEL.equals(key) ? stack.contains(CUSTOM_MODEL_DATA) : read().contains(key);
    }

    public int getInt(String key) {
        return MODEL.equals(key) ? stack.getOrDefault(CUSTOM_MODEL_DATA, new CustomModelDataComponent(0)).value() : read().getInt(key);
    }

    public void putInt(String key, int value) {
        if (MODEL.equals(key)) stack.set(CUSTOM_MODEL_DATA, new CustomModelDataComponent(value));
        else NbtComponent.set(CUSTOM_DATA, stack, tag -> tag.putInt(key, value));
    }

    public boolean getBoolean(String key) { return read().getBoolean(key); }
    public void putBoolean(String key, boolean value) {
        NbtComponent.set(CUSTOM_DATA, stack, tag -> tag.putBoolean(key, value));
    }
    public UUID getUuid(String key) { return read().getUuid(key); }
    public void putUuid(String key, UUID value) {
        NbtComponent.set(CUSTOM_DATA, stack, tag -> tag.putUuid(key, value));
    }
    public void remove(String key) {
        if (slot(key) >= 0) put(key, ItemStack.EMPTY);
        else if (MODEL.equals(key)) stack.remove(CUSTOM_MODEL_DATA);
        else NbtComponent.set(CUSTOM_DATA, stack, tag -> tag.remove(key));
    }
    public void clear() {
        stack.remove(CUSTOM_DATA);
        stack.remove(CONTAINER);
        stack.remove(CUSTOM_MODEL_DATA);
    }
}
