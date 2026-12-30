package probe;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.registry.Registries;
import net.minecraft.item.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.Blocks;
import net.minecraft.inventory.Inventory;
import dev.emi.pockettools.PocketData;

public class ServerCheck implements DedicatedServerModInitializer {
    public void onInitializeServer() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            var world=server.getOverworld();
            var pos=new BlockPos(0,80,0);
            var original=world.getBlockState(pos);
            if (!original.isAir()) throw new AssertionError("Expected an empty test position");
            world.setBlockState(pos, Blocks.CHEST.getDefaultState());
            try {
                var chest=(Inventory)world.getBlockEntity(pos);
                int n=0;
                for(var id:Registries.ITEM.getIds()) {
                    if(!id.getNamespace().equals("pockettools")) continue;
                    if(server.getRecipeManager().get(id).isEmpty()) throw new AssertionError(id);
                    var stack=new ItemStack(Registries.ITEM.get(id));
                    chest.setStack(n,stack);
                    if (!chest.getStack(n++).isOf(stack.getItem())) throw new AssertionError(id);
                }
                if(n!=12) throw new AssertionError(n);
                var stack=new ItemStack(dev.emi.pockettools.PocketToolsMain.POCKET_FURNACE);
                var data=new PocketData(stack);
                data.put("input",new ItemStack(Items.RAW_IRON,2));
                data.put("fuel",new ItemStack(Items.COAL));
                var holder=new net.minecraft.entity.ItemEntity(world,0,80,0,stack);
                for(int i=0;i<410;i++) stack.inventoryTick(world,holder,0,false);
                if(!data.item("output").isOf(Items.IRON_INGOT) || data.item("output").getCount()!=2 ||
                   !data.item("input").isEmpty()) throw new AssertionError("smelting");
                System.out.println("POCKET_SERVER_PASS items=12 recipes=12 ingots=2");
            } finally {
                ((Inventory)world.getBlockEntity(pos)).clear();
                world.setBlockState(pos,original);
            }
        });
    }
}
