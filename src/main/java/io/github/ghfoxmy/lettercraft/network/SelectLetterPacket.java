package io.github.ghfoxmy.lettercraft.network;

import io.github.ghfoxmy.lettercraft.util.LetterMath;
import io.github.ghfoxmy.lettercraft.util.PouchData;
import io.github.ghfoxmy.lettercraft.util.StatusMessenger;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

/**
 * 「滚轮切换储存袋取出的字母」的客户端到服务端消息。
 *
 * <p>只携带滚动方向，服务端在光标拿着的那个储存袋上循环选中的字母，并把结果同步回客户端。</p>
 */
public class SelectLetterPacket {

	private final int step;

	public SelectLetterPacket(int step) {
		this.step = step;
	}

	public SelectLetterPacket(FriendlyByteBuf buffer) {
		this.step = buffer.readByte();
	}

	public void encode(FriendlyByteBuf buffer) {
		buffer.writeByte(this.step);
	}

	public void handle(Supplier<NetworkEvent.Context> context) {
		NetworkEvent.Context ctx = context.get();
		ctx.enqueueWork(() -> {
			ServerPlayer player = ctx.getSender();
			if (player == null || player.containerMenu == null) {
				return;
			}
			ItemStack carried = player.containerMenu.getCarried();
			if (carried.isEmpty()) {
				return;
			}
			int selected = PouchData.cycleSelected(carried, this.step);
			player.containerMenu.broadcastChanges();
			// 滚轮本身没有任何可见反馈，这里回一句「下一次取出：X」，界面打开时也看得见
			if (selected >= 0) {
				StatusMessenger.send(player, Component.translatable("message.lettercraft.pouch_next",
					Component.literal(String.valueOf(LetterMath.letterOf(selected)))));
			}
		});
		ctx.setPacketHandled(true);
	}
}
