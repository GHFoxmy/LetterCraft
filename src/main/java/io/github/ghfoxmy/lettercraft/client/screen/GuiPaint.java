package io.github.ghfoxmy.lettercraft.client.screen;

import io.github.ghfoxmy.lettercraft.common.GuiLayout;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/**
 * 界面绘制元件：面板、凹槽、原版物品栏、标题条、纸条与箭头。
 *
 * <p>工作台自有的槽位（字母格、成果槽、分解输入槽）按坐标实时绘制，玩家背包与快捷栏直接
 * 取原版 {@code inventory.png} 中对应的那一段，因此打开工作台时的物品栏与打开原版工作台
 * 完全一致。</p>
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

	/** 原版容器界面贴图，玩家背包段位于 (0, 83)，176 × 83。 */
	private static final ResourceLocation INVENTORY_TEXTURE =
		new ResourceLocation("textures/gui/container/inventory.png");

	private GuiPaint() {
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
	 * 铺原版玩家物品栏：包含 3 行背包、快捷栏与它们之间的分隔。
	 *
	 * @param invX 背包首列槽位的面板内 x 坐标
	 * @param invY 背包首行槽位的面板内 y 坐标
	 */
	public static void playerInventory(GuiGraphics graphics, int invX, int invY) {
		graphics.blit(INVENTORY_TEXTURE,
			invX - GuiLayout.INV_X, invY - 1,
			GuiLayout.VANILLA_INV_U, GuiLayout.VANILLA_INV_V,
			GuiLayout.VANILLA_INV_WIDTH, GuiLayout.VANILLA_INV_HEIGHT);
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
	 * 按菜单槽位批量绘制凹槽。
	 *
	 * @param limit 只绘制前若干个槽位；玩家背包由原版贴图提供底纹，传工作台自有槽位数即可
	 */
	public static void slots(GuiGraphics graphics, AbstractContainerMenu menu, int limit) {
		int count = Math.min(limit, menu.slots.size());
		for (int i = 0; i < count; i++) {
			Slot slot = menu.slots.get(i);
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
