package io.github.ghfoxmy.lettercraft.network;

import io.github.ghfoxmy.lettercraft.LettercraftMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * 模组网络通道：目前只承载「滚动滚轮切换储存袋取出的字母」这一条消息。
 *
 * <p>选中的字母存在物品 NBT 里，必须由服务端写入才算数，因此滚轮操作走一次客户端到服务端的小消息，
 * 服务端改完再随容器刷新同步回客户端。</p>
 */
public final class ModNetwork {

	private static final String VERSION = "2";

	public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
		.named(new ResourceLocation(LettercraftMod.MOD_ID, "main"))
		.clientAcceptedVersions(VERSION::equals)
		.serverAcceptedVersions(VERSION::equals)
		.networkProtocolVersion(() -> VERSION)
		.simpleChannel();

	private ModNetwork() {
	}

	/** 注册消息，主初始化时调用一次。 */
	public static void register() {
		int id = 0;
		CHANNEL.registerMessage(id++, SelectLetterPacket.class, SelectLetterPacket::encode,
			SelectLetterPacket::new, SelectLetterPacket::handle);
		CHANNEL.registerMessage(id++, StatusPacket.class, StatusPacket::encode,
			StatusPacket::new, StatusPacket::handle);
	}
}
