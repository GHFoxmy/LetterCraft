package io.github.ghfoxmy.lettercraft.client;

import io.github.ghfoxmy.lettercraft.LettercraftMod;
import io.github.ghfoxmy.lettercraft.network.ModNetwork;
import io.github.ghfoxmy.lettercraft.network.SelectLetterPacket;
import io.github.ghfoxmy.lettercraft.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 客户端滚轮处理：光标上拿着储存袋时，滚轮切换下一次取出的字母。
 *
 * <p>滚动本身在原版界面里没有任何默认行为，因此这里拦下事件并发一条消息，由服务端改写物品 NBT，
 * 结果随容器刷新回到客户端。</p>
 */
@Mod.EventBusSubscriber(modid = LettercraftMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PouchScrollHandler {

	private PouchScrollHandler() {
	}

	@SubscribeEvent
	public static void onScroll(ScreenEvent.MouseScrolled.Pre event) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null || !(minecraft.screen instanceof AbstractContainerScreen<?> screen)) {
			return;
		}
		ItemStack carried = screen.getMenu().getCarried();
		if (carried.isEmpty() || !carried.is(ModItems.LETTER_POUCH.get()) || carried.getCount() != 1) {
			return;
		}
		double delta = event.getScrollDelta();
		if (delta == 0.0D) {
			return;
		}
		ModNetwork.CHANNEL.sendToServer(new SelectLetterPacket(delta > 0.0D ? -1 : 1));
		event.setCanceled(true);
	}
}
