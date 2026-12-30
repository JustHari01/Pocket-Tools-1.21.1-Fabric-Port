package dev.emi.pockettools.item;

import java.util.Map;
import java.util.stream.Collectors;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ClickType;
import net.minecraft.world.World;

public class PocketGrindstone extends Item {

	public PocketGrindstone(Settings settings) {
		super(settings);
	}
	
	@Override
	public boolean onClicked(ItemStack stack, ItemStack applied, Slot slot, ClickType clickType, PlayerEntity player, StackReference cursor) {
		if (clickType == ClickType.RIGHT && (applied.hasEnchantments() || applied.isOf(Items.ENCHANTED_BOOK))) {
			World world = player.getWorld();
			if (!world.isClient()) {
				ExperienceOrbEntity.spawn((ServerWorld) world, player.getPos(), getExperience(applied, world));
			}
			cursor.set(grind(applied));
			world.syncWorldEvent(1042, player.getBlockPos(), 0);
			return true;
		}
		return false;
	}

	private ItemStack grind(ItemStack stack) {
        var kept = EnchantmentHelper.apply(stack, builder ->
                builder.remove(e -> !e.isIn(net.minecraft.registry.tag.EnchantmentTags.CURSE)));
        if (stack.isOf(Items.ENCHANTED_BOOK) && kept.isEmpty()) {
            stack = stack.withItem(Items.BOOK);
            stack.remove(net.minecraft.component.DataComponentTypes.STORED_ENCHANTMENTS);
        }
        int cost = 0;
        for (int i = 0; i < kept.getSize(); i++) cost = AnvilScreenHandler.getNextCost(cost);
        stack.set(net.minecraft.component.DataComponentTypes.REPAIR_COST, cost);
        return stack;
    }

    private int getExperience(ItemStack stack, World world) {
        int power = 0;
        var enchants = EnchantmentHelper.getEnchantments(stack);
        for (var entry : enchants.getEnchantments()) {
            if (!entry.isIn(net.minecraft.registry.tag.EnchantmentTags.CURSE))
                power += entry.value().getMinPower(enchants.getLevel(entry));
        }
        int half = (power + 1) / 2;
        return half <= 0 ? 0 : half + world.random.nextInt(half);
    }
}
