package probe;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Items;
import static com.turtlearmymc.slotswap.SwapManager.*;
public class Check implements net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint {
 static void eq(int n){if(getCurrentRow()!=n)throw new AssertionError(getCurrentRow()+" expected "+n);}
 public void onPreLaunch(){try{
 net.minecraft.SharedConstants.createGameVersion();net.minecraft.Bootstrap.initialize();
 Class.forName("net.minecraft.client.gui.hud.InGameHud",false,getClass().getClassLoader());
 PlayerInventory inv=new PlayerInventory(null);
 for(int col=0;col<9;col++){
 inv.selectedSlot=col;
 scroll(inv,1);eq(0);
 inv.main.set(9+col,Items.STONE.getDefaultStack());
 inv.main.set(27+col,Items.APPLE.getDefaultStack());
 scroll(inv,1);eq(3);scroll(inv,0);eq(3);scroll(inv,1);eq(1);scroll(inv,1);eq(0);
 scroll(inv,-1);eq(1);scroll(inv,-2);eq(3);cancel();eq(0);
 }
 System.out.println("PASS Slot Swap 9 columns, empty, skip, wrap, reverse, cancel and HUD class load");
 Runtime.getRuntime().halt(0);
 }catch(Throwable e){e.printStackTrace();Runtime.getRuntime().halt(3);}}
}
