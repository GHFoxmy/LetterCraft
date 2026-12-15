package io.github.ghfoxmy.lettercraft.util;

import io.github.ghfoxmy.lettercraft.network.ModNetwork;
import io.github.ghfoxmy.lettercraft.network.StatusPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.PacketDistributor;

/**
 * 状态提示的统一出口：动作栏文字 + 界面内提示。
 *
 * <p>动作栏在没打开界面时可见；容器界面打开时它会被界面盖住，所以同时发一条
 * {@link StatusPacket}，由界面把自己画完之后补画在最上层。</p>
 */
public final class StatusMessenger {

	private StatusMessenger() {
	}

	/** 给玩家一句提示。 */
	public static void send(Player player, Component message) {
		player.displayClientMessage(message, true);
		if (player instanceof ServerPlayer serverPlayer) {
			ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer),
				new StatusPacket(message));
		}
	}
}
