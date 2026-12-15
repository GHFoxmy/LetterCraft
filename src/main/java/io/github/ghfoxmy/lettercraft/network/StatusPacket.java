package io.github.ghfoxmy.lettercraft.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * 服务端到客户端的「一行状态提示」。
 *
 * <p>原版的动作栏文字会被容器界面盖住，因此模组自己把提示发到客户端，由界面在画完自己之后补画在最上层，
 * 保证合成、分解、储存袋切换这些反馈在任何界面下都看得见。</p>
 */
public class StatusPacket {

	private final Component message;

	public StatusPacket(Component message) {
		this.message = message;
	}

	public StatusPacket(FriendlyByteBuf buffer) {
		this.message = Component.Serializer.fromJson(buffer.readUtf(32767));
	}

	public void encode(FriendlyByteBuf buffer) {
		buffer.writeUtf(Component.Serializer.toJson(this.message), 32767);
	}

	public void handle(Supplier<NetworkEvent.Context> context) {
		NetworkEvent.Context ctx = context.get();
		ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
			() -> () -> io.github.ghfoxmy.lettercraft.client.StatusOverlay.show(this.message)));
		ctx.setPacketHandled(true);
	}
}
