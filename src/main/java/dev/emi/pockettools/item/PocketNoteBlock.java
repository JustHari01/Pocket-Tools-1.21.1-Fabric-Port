package dev.emi.pockettools.item;

import java.util.List;

import dev.emi.pockettools.particle.GuiParticleHolder;
import net.minecraft.block.enums.NoteBlockInstrument;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import dev.emi.pockettools.PocketData;
import net.minecraft.screen.slot.Slot;
import net.minecraft.sound.SoundCategory;

import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.ClickType;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class PocketNoteBlock extends Item {
	public static final String[] NOTE_NAMES = {
			"F#", "G", "G#", "A", "A#", "B", "C", "C#", "D", "D#", "E", "F",
			"F#", "G", "G#", "A", "A#", "B", "C", "C#", "D", "D#", "E", "F"
	};

	public PocketNoteBlock(Settings settings) {
		super(settings);
	}

	@Override
	public boolean onClicked(ItemStack self, ItemStack stack, Slot slot, ClickType clickType, PlayerEntity player, StackReference cursor) {
		PocketData nbt = new PocketData(self);
		if (clickType == ClickType.RIGHT) {
			if (stack.isEmpty()) {
				playNote(player, self, false);
				return true;
			} else if (stack.getItem() instanceof BlockItem) {
				if (nbt.contains("instrument")) {
					NoteBlockInstrument instrument = getInstrument(self);
					NoteBlockInstrument newInstrument = ((BlockItem) stack.getItem()).getBlock().getDefaultState().getInstrument();
					if (!instrument.equals(newInstrument)) {
						setInstrument(self, stack);
					} else {
						pitchUp(self);
					}
				} else {
					setInstrument(self, stack);
				}
				playNote(player, self, true);
				return true;
			}
		}
		return false;
	}

	public void playNote(PlayerEntity player, ItemStack stack, boolean tune) {
		PocketData tag = new PocketData(stack);
		NoteBlockInstrument instrument = getInstrument(stack);
		int pitch = 0;
		if (tag.contains("pitch")) {
			pitch = tag.getInt("pitch");
		}
		if (player.getWorld().isClient) {
			float f = (float) Math.pow(2.0D, (pitch - 12) / 12.0D);
			float red = Math.max(0.0F, MathHelper.sin((f + 0.0F) * 6.2831855F) * 0.65F + 0.35F);
			float green = Math.max(0.0F, MathHelper.sin((f + 0.33333334F) * 6.2831855F) * 0.65F + 0.35F);
			float blue = Math.max(0.0F, MathHelper.sin((f + 0.6666667F) * 6.2831855F) * 0.65F + 0.35F);
			GuiParticleHolder.addNote(stack, tune ? pitch : -1, red, green, blue);
		}
		float f = (float) Math.pow(2.0D, (pitch - 12) / 12.0D);
		player.playSoundToPlayer(instrument.getSound().value(), SoundCategory.RECORDS, 3.0F, f);
	}

	public NoteBlockInstrument getInstrument(ItemStack stack) {
		var nbt = new PocketData(stack);
		NoteBlockInstrument instrument = NoteBlockInstrument.HARP;
		if (nbt.contains("instrument")) {
			var ins = nbt.item("instrument");
			if (ins.getItem() instanceof BlockItem blockItem)
				instrument = blockItem.getBlock().getDefaultState().getInstrument();
		}
		return instrument;
	}

	public void setInstrument(ItemStack self, ItemStack instrument) {
		PocketData nbt = new PocketData(self);
		nbt.put("instrument", new ItemStack(instrument.getItem()));
		nbt.putInt("pitch", 0);
	}

	public void pitchUp(ItemStack stack) {
		PocketData nbt = new PocketData(stack);
		int pitch = -1;
		if (nbt.contains("pitch")) {
			pitch = nbt.getInt("pitch");
		}
		pitch++;
		if (pitch >= 24) pitch = 0;
		nbt.putInt("pitch", pitch);
	}

	@Override
	public void appendTooltip(ItemStack stack, Item.TooltipContext world, List<Text> tooltip, TooltipType context) {
		super.appendTooltip(stack, world, tooltip, context);
		PocketData nbt = new PocketData(stack);
		if (nbt.contains("pitch")) {
			int pitch = nbt.getInt("pitch");
			float f = (float) Math.pow(2.0D, (pitch - 12) / 12.0D);
			float red = Math.max(0.0F, MathHelper.sin((f + 0.0F) * 6.2831855F) * 0.65F + 0.35F);
			float green = Math.max(0.0F, MathHelper.sin((f + 0.33333334F) * 6.2831855F) * 0.65F + 0.35F);
			float blue = Math.max(0.0F, MathHelper.sin((f + 0.6666667F) * 6.2831855F) * 0.65F + 0.35F);
			tooltip.add(Text.literal(NOTE_NAMES[pitch]).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(MathHelper.packRgb(red, green, blue)))));
		}
	}
}
