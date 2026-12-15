package io.github.ghfoxmy.lettercraft.client;

import io.github.ghfoxmy.lettercraft.LettercraftMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 界面内的状态提示：把合成、分解、储存袋切换这类反馈画在界面最上层。
 *
 * <p>原版 {@code displayClientMessage(..., true)} 画在最底层，容器界面一打开就被盖住，
 * 因此模组另发一条 {@code StatusPacket}，在打开界面时由这里补画在屏幕下方居中位置。
 * 没有打开界面时不补画，仍用原版动作栏，避免同一句话出现两次。</p>
 */
@Mod.EventBusSubscriber(modid = LettercraftMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class StatusOverlay {

	/** 提示停留时长，毫秒。 */
	private static final long DURATION = 3000L;

	/** 最后 600 毫秒淡出。 */
	private static final long FADE = 600L;

	/** 提示文字距屏幕底部的距离：与容器界面下沿留出余量。 */
	private static final int BOTTOM_MARGIN = 34;

	private static Component message;
	private static long expiresAt;

	private StatusOverlay() {
	}

	/** 显示一条提示，后来的覆盖先前的。 */
	public static void show(Component text) {
		message = text;
		expiresAt = System.currentTimeMillis() + DURATION;
	}

	@SubscribeEvent
	public static void onScreenRender(ScreenEvent.Render.Post event) {
		GuiGraphics graphics = event.getGuiGraphics();
		Font font = Minecraft.getInstance().font;
		long remaining = expiresAt - System.currentTimeMillis();
		if (message == null || remaining <= 0L) {
			return;
		}
		String text = message.getString();
		if (text.isEmpty()) {
			return;
		}
		int width = event.getScreen().width;
		int height = event.getScreen().height;
		int alpha = remaining < FADE ? (int) (255L * remaining / FADE) : 255;
		int color = (alpha << 24) | 0xFFFFFF;
		graphics.drawString(font, text, (width - font.width(text)) / 2, height - BOTTOM_MARGIN, color, true);
	}
}
