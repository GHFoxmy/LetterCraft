package io.github.ghfoxmy.lettercraft.client.screen;

import io.github.ghfoxmy.lettercraft.common.GuiLayout;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/**
 * 界面绘制元件：面板、凹槽、标题条、纸条与箭头。
 *
 * <p>所有槽位（工作台自有槽位与玩家背包、快捷栏）都由 {@link #slots} 按 {@code Slot} 的坐标
 * 逐格绘制，配色与原版凹槽一致。这样物品永远落在格子正中，也不会出现整段原版贴图带进来的
 * 边框接缝。</p>
 */
public final class GuiPaint {

	public static final int SLOT_FILL = 0xFF8B8B8B;
	public static final int SLOT_DARK = 0xFF373737;
	public static final int SLOT_LIGHT = 0xFFFFFFFF;

	public static final int PARCHMENT = 0xFFFBF3DF;
	public static final int PARCHMENT_BORDER = 0xFFB49B6A;
	public static final int PARCHMENT_SHADOW = 0xFF8C7448;

	public static final int HEADER = 0xFFE3D3AF;
	public static final int HEADER_LINE = 0xFFA78C5E;
	public static final int INK = 0xFF3B2E17;

	private GuiPaint() {
	}

	/**
	 * 纸条上的文字：超出可用宽度时等比缩小（最小 62%），仍放不下就截断并加省略号。
	 *
	 * <p>纸条右侧还要放字母数，长单词（例如「Waxed Weathered Cut Copper Stairs」）按原尺寸画会顶出纸面，
	 * 因此这里统一缩放到可用宽度内，保证右侧的数量始终有位置。</p>
	 */
	public static void fittedText(GuiGraphics graphics, Font font, String text, int x, int y,
			int available, int color, boolean shadow) {
		if (text.isEmpty() || available <= 8) {
			return;
		}
		int width = font.width(text);
		float scale = width > available ? Math.max(0.62F, (float) available / width) : 1.0F;
		String shown = text;
		if (width * scale > available) {
			shown = font.plainSubstrByWidth(text, Math.max(4, (int) (available / scale) - 6)) + "…";
		}
		graphics.pose().pushPose();
		graphics.pose().translate((float) x, (float) y, 0.0F);
		graphics.pose().scale(scale, scale, 1.0F);
		graphics.drawString(font, shown, 0, 0, color, shadow);
		graphics.pose().popPose();
	}

	/** 绘制原版风格面板：灰底、白色亮边、深灰暗边与内圈高光。 */
	public static void panel(GuiGraphics graphics, int width, int height) {
		graphics.fill(0, 0, width, height, 0xFFC6C6C6);
		graphics.fill(0, 0, width, 1, 0xFFFFFFFF);
		graphics.fill(0, 0, 1, height, 0xFFFFFFFF);
		graphics.fill(0, height - 1, width, height, 0xFF555555);
		graphics.fill(width - 1, 0, width, height, 0xFF555555);
		graphics.fill(1, 1, width - 1, 2, 0xFFDFDFDF);
		graphics.fill(1, 1, 2, height - 1, 0xFFDFDFDF);
		graphics.fill(1, height - 2, width - 1, height - 1, 0xFFA7A7A7);
		graphics.fill(width - 2, 1, width - 1, height - 1, 0xFFA7A7A7);
	}

	/**
	 * 绘制 18×18 的凹槽。
	 *
	 * @param x 槽内物品左上角 x 坐标
	 * @param y 槽内物品左上角 y 坐标
	 */
	public static void slot(GuiGraphics graphics, int x, int y) {
		int left = x - 1;
		int top = y - 1;
		graphics.fill(left, top, left + GuiLayout.SLOT, top + GuiLayout.SLOT, SLOT_FILL);
		graphics.fill(left, top, left + GuiLayout.SLOT, top + 1, SLOT_DARK);
		graphics.fill(left, top, left + 1, top + GuiLayout.SLOT, SLOT_DARK);
		graphics.fill(left, top + GuiLayout.SLOT - 1, left + GuiLayout.SLOT, top + GuiLayout.SLOT, SLOT_LIGHT);
		graphics.fill(left + GuiLayout.SLOT - 1, top, left + GuiLayout.SLOT, top + GuiLayout.SLOT, SLOT_LIGHT);
	}

	/**
	 * 按菜单槽位批量绘制凹槽，包含工作台自有槽位与玩家背包、快捷栏。
	 *
	 * <p>绘制坐标直接取自 {@code Slot}，与物品渲染和悬停判定共用同一套坐标，因此不会错位。</p>
	 */
	public static void slots(GuiGraphics graphics, AbstractContainerMenu menu) {
		for (Slot slot : menu.slots) {
			slot(graphics, slot.x, slot.y);
		}
	}

	/** 绘制标题下方的横条。 */
	public static void header(GuiGraphics graphics, int width) {
		graphics.fill(1, 1, width - 1, 15, HEADER);
		graphics.fill(1, 15, width - 1, 16, HEADER_LINE);
	}

	/** 绘制用于显示单词与提示的纸条。 */
	public static void paperStrip(GuiGraphics graphics, int x, int y, int width, int height) {
		graphics.fill(x, y, x + width, y + height, PARCHMENT);
		graphics.fill(x, y, x + width, y + 1, PARCHMENT_BORDER);
		graphics.fill(x, y, x + 1, y + height, PARCHMENT_BORDER);
		graphics.fill(x, y + height - 1, x + width, y + height, PARCHMENT_SHADOW);
		graphics.fill(x + width - 1, y, x + width, y + height, PARCHMENT_SHADOW);
	}

	/** 绘制指向成果槽的箭头。 */
	public static void arrowRight(GuiGraphics graphics, int x, int y) {
		int color = 0xFF555555;
		graphics.fill(x, y + 3, x + 5, y + 5, color);
		graphics.fill(x + 4, y + 1, x + 6, y + 7, color);
		graphics.fill(x + 6, y + 2, x + 8, y + 6, color);
		graphics.fill(x + 8, y + 3, x + 9, y + 5, color);
	}
}
