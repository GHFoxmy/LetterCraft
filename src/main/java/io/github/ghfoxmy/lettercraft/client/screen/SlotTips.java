package io.github.ghfoxmy.lettercraft.client.screen;

import io.github.ghfoxmy.lettercraft.common.GuiLayout;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/**
 * 槽位物品提示的兜底绘制。
 *
 * <p>原版容器界面在识别到悬停槽位（{@code hoveredSlot}）时已经画过物品提示，本类只在原版
 * 没有识别到的情况按坐标补一次，因此不会出现重复的两条提示。工作台界面是自定义面板，
 * 物品栏又是逐格绘制，补这一层可以保证鼠标停在任意格子上都能看到物品名与说明。</p>
 */
public final class SlotTips {

	private SlotTips() {
	}

	/**
	 * 按鼠标位置补画悬停槽位的物品提示。
	 *
	 * @param hovered       原版识别出的悬停槽位；非空说明提示已由原版画过
	 * @param carriedEmpty  玩家手上是否没有拿着物品；拿着物品时原版不画提示
	 */
	public static void render(GuiGraphics graphics, Font font, AbstractContainerMenu menu, Slot hovered,
			int leftPos, int topPos, boolean carriedEmpty, int mouseX, int mouseY) {
		if (hovered != null || !carriedEmpty) {
			return;
		}
		for (Slot slot : menu.slots) {
			int x = leftPos + slot.x - 1;
			int y = topPos + slot.y - 1;
			if (mouseX < x || mouseX >= x + GuiLayout.SLOT || mouseY < y || mouseY >= y + GuiLayout.SLOT) {
				continue;
			}
			if (slot.hasItem()) {
				graphics.renderTooltip(font, slot.getItem(), mouseX, mouseY);
			}
			return;
		}
	}
}
