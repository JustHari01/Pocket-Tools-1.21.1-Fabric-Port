package dev.emi.pockettools.item;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import dev.emi.pockettools.tooltip.ConvertibleTooltipData;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.item.tooltip.TooltipData;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import dev.emi.pockettools.PocketData;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.StonecuttingRecipe;
import net.minecraft.screen.slot.Slot;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ClickType;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class PocketStonecutter extends Item {

	public PocketStonecutter(Settings settings) {
		super(settings);
	}

	@Override
	public boolean onClicked(ItemStack stack, ItemStack otherStack, Slot slot, ClickType clickType, PlayerEntity player, StackReference cursorStackReference) {
		World world = player.getWorld();
		PocketData nbt = new PocketData(stack);
		if (clickType == ClickType.RIGHT) {
			if (otherStack.isEmpty()) {
				if (nbt.contains("base")) {
					ItemStack base = nbt.item("base");
					List<StonecuttingRecipe> list = world.getRecipeManager().getAllMatches(RecipeType.STONECUTTING, new net.minecraft.recipe.input.SingleStackRecipeInput(base), world).stream().map(net.minecraft.recipe.RecipeEntry::value).toList();
					int offset = -1;
					if (nbt.contains("offset")) {
						offset = nbt.getInt("offset");
					}
					offset++;
					if (offset >= list.size()) {
						offset = 0;
					}
					nbt.putInt("offset", offset);
					if (world.isClient) {
						world.playSound(player, player.getBlockPos(), SoundEvents.UI_STONECUTTER_SELECT_RECIPE, SoundCategory.BLOCKS, 1.0F, 1.0F);
					}
					return true;
				}
			} else {
				List<StonecuttingRecipe> list = world.getRecipeManager().getAllMatches(RecipeType.STONECUTTING, new net.minecraft.recipe.input.SingleStackRecipeInput(otherStack), world).stream().map(net.minecraft.recipe.RecipeEntry::value).toList();
				if (!list.isEmpty()) {
					nbt.put("base", otherStack.copyWithCount(1));
					nbt.putInt("offset", 0);
					if (world.isClient) {
						world.playSound(player, player.getBlockPos(), SoundEvents.UI_STONECUTTER_SELECT_RECIPE, SoundCategory.BLOCKS, 1.0F, 1.0F);
					}
					return true;
				}
			}
		}
		return super.onClicked(stack, otherStack, slot, clickType, player, cursorStackReference);
	}

	@Override
	public boolean onStackClicked(ItemStack self, Slot slot, ClickType clickType, PlayerEntity player) {
		World world = player.getWorld();
		ItemStack stack = slot.getStack();
		if (clickType == ClickType.RIGHT) {
			PocketData tag = new PocketData(self);
			if (tag.contains("base")) {
				ItemStack base = tag.item("base");
				if (ItemStack.areItemsEqual(base, stack)) {
					List<StonecuttingRecipe> list = world.getRecipeManager().getAllMatches(RecipeType.STONECUTTING, new net.minecraft.recipe.input.SingleStackRecipeInput(stack), world).stream().map(net.minecraft.recipe.RecipeEntry::value).toList();
					int offset = 0;
					if (tag.contains("offset")) {
						offset = tag.getInt("offset");
					}
					if (offset >= 0 && offset < list.size()) {
						ItemStack output = list.get(offset).getResult(world.getRegistryManager()).copy();
						int count = output.getCount() * stack.getCount();
						output.setCount(Math.min(count, output.getMaxCount()));
						count -= output.getCount();
						if (slot.canInsert(output)) {
							slot.setStack(output);
							while (count > 0) {
								output = output.copy();
								output.setCount(Math.min(count, output.getMaxCount()));
								count -= output.getCount();
								player.getInventory().offerOrDrop(output);
							}
							if (world.isClient) {
								world.playSound(player, player.getBlockPos(), SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundCategory.BLOCKS, 1.0F, 1.0F);
							}
							return true;
						}
					}
				}
			}
		}
		return super.onStackClicked(self, slot, clickType, player);
	}

	@Override
	public Optional<TooltipData> getTooltipData(ItemStack stack) {
		return Optional.of(new PocketStonecutterTooltip(stack));
	}

	class PocketStonecutterTooltip implements ConvertibleTooltipData, TooltipComponent {
		private final Identifier TOOLTIP = Identifier.of("pockettools", "textures/gui/component/tooltip.png");
		public List<StonecuttingRecipe> list = new ArrayList<>();
		public ItemStack stack;

		public PocketStonecutterTooltip(ItemStack stack) {
			this.stack = stack;
			PocketData nbt = new PocketData(stack);
			if (nbt.contains("base")) {
				ItemStack base = nbt.item("base");
				MinecraftClient client = MinecraftClient.getInstance();
				ClientWorld world = client.world;
				list = world.getRecipeManager().getAllMatches(RecipeType.STONECUTTING, new net.minecraft.recipe.input.SingleStackRecipeInput(base), world).stream().map(net.minecraft.recipe.RecipeEntry::value).toList();
			}
		}

		@Override
		public TooltipComponent getComponent() {
			return this;
		}

		@Override
		public int getHeight() {
			if (!list.isEmpty()) {
				return ((list.size() - 1) / 4 + 1) * 18 + 4;
			}
			return 0;
		}

		@Override
		public int getWidth(TextRenderer textRenderer) {
			return 18 * 4 + 4;
		}

		@Override
		public void drawItems(TextRenderer textRenderer, int x, int y, DrawContext context) {
			PocketData nbt = new PocketData(stack);
			if (!list.isEmpty()) {
				int offset = 0;
				if (nbt.contains("offset")) {
					offset = nbt.getInt("offset");
				}

				final int maxX = x + 4 * 18;
				int sx = x;
				int sy = y;
				int i = 0;
				for (StonecuttingRecipe recipe : list) {
					ItemStack output = recipe.getResult(MinecraftClient.getInstance().world.getRegistryManager());

					if (offset == i) {
						context.drawTexture(TOOLTIP, sx + 1, sy + 1, 26, 18, 18, 18, 256, 256);
					} else {
						context.drawTexture(TOOLTIP, sx + 1, sy + 1, 0, 0, 18, 18, 256, 256);
					}
					context.drawItem(output, sx + 2, sy + 2);
					context.drawItemInSlot(textRenderer, output, sx + 2, sy + 2);

					context.setShaderColor(1.f, 1.f, 1.f, 1.f);

					sx += 18;
					if (sx >= maxX) {
						sx = x;
						sy += 18;
					}

					i++;
				}
			}
			TooltipComponent.super.drawItems(textRenderer, x, y, context);
		}
	}
}
