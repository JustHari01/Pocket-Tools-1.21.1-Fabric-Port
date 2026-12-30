package dev.emi.pockettools.item;

import dev.emi.pockettools.sound.PocketRecordSoundInstance;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.component.DataComponentTypes;
import dev.emi.pockettools.PocketData;
import net.minecraft.screen.slot.Slot;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.ClickType;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

import java.util.List;
import java.util.UUID;

public class PocketJukebox extends Item {

	public PocketJukebox(Settings settings) {
		super(settings);
	}

	@Override
	public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
		PocketData nbt = new PocketData(stack);
		if (world.isClient()) {
			if (nbt.contains("start") && nbt.getInt("start") >= 1) {
				if (nbt.contains("disc") && nbt.contains("uuid") && entity instanceof PlayerEntity) {
					PocketRecordSoundInstance.activeUuid = nbt.getUuid("uuid");
					if (PocketRecordSoundInstance.inst != null && !PocketRecordSoundInstance.inst.isDone()) {
						PocketRecordSoundInstance.inst.end();
					}
					ItemStack d = nbt.item("disc");
					var playable = d.get(DataComponentTypes.JUKEBOX_PLAYABLE);
                    if (playable == null) return;
                    var disc = playable.song().getEntry(world.getRegistryManager());
                    if (disc.isEmpty()) return;
					PocketRecordSoundInstance.inst = new PocketRecordSoundInstance(disc.get().value().soundEvent().value(), SoundCategory.RECORDS, (PlayerEntity) entity);
					PocketRecordSoundInstance.inst.start();
					PocketRecordSoundInstance.lastCheckin = 5;
				}
			}
			if (nbt.contains("uuid") && nbt.getUuid("uuid").equals(PocketRecordSoundInstance.activeUuid) && !PocketRecordSoundInstance.inst.isDone()) {
				PocketRecordSoundInstance.lastCheckin = 5;
			}
		} else {
			if (nbt.contains("start") && nbt.getInt("start") > 0) {
				nbt.putInt("start", nbt.getInt("start") - 1);
			}
		}
	}

	@Override
	public boolean onClicked(ItemStack self, ItemStack stack, Slot slot, ClickType clickType, PlayerEntity player, StackReference cursor) {
		PocketData nbt = new PocketData(self);
		if (clickType == ClickType.RIGHT) {
			World world = player.getWorld();
			if (nbt.contains("disc")) {
				if (stack.isEmpty()) {
					cursor.set(nbt.item("disc"));
					if (world.isClient) {
						if (nbt.contains("uuid") && nbt.getUuid("uuid").equals(PocketRecordSoundInstance.activeUuid) && PocketRecordSoundInstance.inst != null && !PocketRecordSoundInstance.inst.isDone()) {
							PocketRecordSoundInstance.inst.end();
						}
					}
					nbt.remove("start");
					nbt.remove("uuid");
					nbt.remove("disc");
					return true;
				}
			} else {
				if (stack.contains(DataComponentTypes.JUKEBOX_PLAYABLE)) {
					if (!world.isClient()) {
						UUID uuid = UUID.randomUUID();
						nbt.putUuid("uuid", uuid);
						nbt.putInt("start", 2);
					}
					nbt.put("disc", stack.copyWithCount(1));
					stack.decrement(1);
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public void appendTooltip(ItemStack stack, Item.TooltipContext world, List<Text> tooltip, TooltipType context) {
		PocketData nbt = new PocketData(stack);
		//boolean on = false;
		//if (nbt.contains("uuid") && nbt.getUuid("uuid").equals(activeUuid) && inst != null && !inst.isDone()) {
		//	on = true;
		//}
		if (nbt.contains("disc")) {
			ItemStack disc = nbt.item("disc");
			var playable = disc.get(DataComponentTypes.JUKEBOX_PLAYABLE);
            if (playable == null || world.getRegistryLookup() == null) return;
            var song = playable.song().getEntry(world.getRegistryLookup());
            MutableText text = song.map(e -> e.value().description()).orElse(disc.getName()).copy();
			//if (on) {
			//	//text = text.formatted(Formatting.byColorIndex((int) world.getTime() / 12 % 16));
			//	text = new TranslatableText("record.nowPlaying", new Object[]{text}).formatted(Formatting.LIGHT_PURPLE);
			//} else {
				text = text.formatted(Formatting.GRAY);
			//}
			tooltip.add(text);
		}
	}
}
