package probe;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import net.minecraft.*;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.text.Text;
import dev.emi.pockettools.PocketData;
import dev.emi.pockettools.item.PocketFurnace;
public class Check implements PreLaunchEntrypoint {
    static int count;
    static void check(boolean pass) {
        if (!pass) throw new AssertionError("Failed at "+count);
        count++;
    }
    public void onPreLaunch() {
        try {
            SharedConstants.createGameVersion();
            Bootstrap.initialize();
            for (var name : new String[]{"net.minecraft.screen.slot.Slot","net.minecraft.entity.ItemEntity",
                    "net.minecraft.client.gui.screen.ingame.HandledScreen","dev.emi.pockettools.PocketToolsClient"})
                Class.forName(name,false,getClass().getClassLoader());
            var lookup = BuiltinRegistries.createWrapperLookup();
            String[] keys = {"head","chest","legs","feet"};
            for (int mask=0;mask<16;mask++) {
                var host = new ItemStack(Items.CHEST);
                var data = new PocketData(host);
                for (int i=0;i<4;i++) {
                    if ((mask & (1<<i))==0) continue;
                    var item = new ItemStack(Items.DIAMOND, i+1);
                    item.set(DataComponentTypes.CUSTOM_NAME, Text.literal(keys[i]));
                    data.put(keys[i],item);
                    item.setCount(0);
                }
                data.putInt("CustomModelData",mask);
                data.putInt("fuelTime",100);
                var decoded = new PocketData(ItemStack.fromNbt(lookup,host.encode(lookup)).orElseThrow());
                check(decoded.getInt("CustomModelData")==mask);
                check(decoded.getInt("fuelTime")==100);
                for (int i=0;i<4;i++) {
                    boolean set = (mask & (1<<i))!=0;
                    check(decoded.contains(keys[i])==set);
                    if (set) {
                        var item=decoded.item(keys[i]);
                        check(item.getCount()==i+1 && item.getName().getString().equals(keys[i]));
                        item.setCount(0);
                        check(decoded.item(keys[i]).getCount()==i+1);
                        decoded.remove(keys[i]);
                        check(!decoded.contains(keys[i]));
                    }
                }
            }
            var result = new ItemStack(Items.IRON_INGOT,2);
            check(PocketFurnace.canFit(new ItemStack(Items.IRON_INGOT,62),result));
            check(!PocketFurnace.canFit(new ItemStack(Items.IRON_INGOT,63),result));
            result.set(DataComponentTypes.CUSTOM_NAME,Text.literal("Special"));
            check(!PocketFurnace.canFit(new ItemStack(Items.IRON_INGOT),result));
            System.out.println("POCKET_TEST_PASS "+count);
            Runtime.getRuntime().halt(0);
        } catch(Throwable t){t.printStackTrace();Runtime.getRuntime().halt(3);}
    }
}
