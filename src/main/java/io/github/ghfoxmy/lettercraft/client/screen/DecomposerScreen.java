package io.github.ghfoxmy.lettercraft.client.screen;

import io.github.ghfoxmy.lettercraft.common.GuiLayout;
import io.github.ghfoxmy.lettercraft.menu.DecomposerMenu;
import io.github.ghfoxmy.lettercraft.util.LetterMath;
import io.github.ghfoxmy.lettercraft.util.WordEntry;
import io.github.ghfoxmy.lettercraft.util.WordTable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * 字母分解工作台界面：一个输入槽 + 一张显示单词和字母数的纸条。
 */
public class DecomposerScreen extends AbstractContainerScreen<DecomposerMenu> {

	public DecomposerScreen(DecomposerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title);
		this.imageWidth = GuiLayout.Decomposer.WIDTH;
		this.imageHeight = GuiLayout.Decomposer.HEIGHT;
		this.inventoryLabelY = GuiLayout.Decomposer.LABEL_Y;
	}

	@Override
	protected void init() {
		super.init();
		this.addRenderableWidget(Button.builder(Component.translatable("gui.lettercraft.decompose"),
				button -> sendButton(DecomposerMenu.BUTTON_DECOMPOSE))
			.bounds(this.leftPos + GuiLayout.Decomposer.BUTTON_X,
				this.topPos + GuiLayout.Decomposer.BUTTON_Y,
				GuiLayout.Decomposer.BUTTON_WIDTH, GuiLayout.Decomposer.BUTTON_HEIGHT)
			.build());
	}

	private void sendButton(int id) {
		if (this.minecraft != null && this.minecraft.gameMode != null) {
			this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
		}
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		// 物品栏是逐格绘制的，补一层兜底提示：鼠标停在任意格子上都能看到物品信息
		SlotTips.render(graphics, this.font, this.menu, this.hoveredSlot,
			this.leftPos, this.topPos, this.menu.getCarried().isEmpty(), mouseX, mouseY);
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		graphics.pose().pushPose();
		graphics.pose().translate((float) this.leftPos, (float) this.topPos, 0.0F);
		GuiPaint.panel(graphics, this.imageWidth, this.imageHeight);
		GuiPaint.header(graphics, this.imageWidth);
		GuiPaint.paperStrip(graphics,
			GuiLayout.Decomposer.STRIP_X, GuiLayout.Decomposer.STRIP_Y,
			GuiLayout.Decomposer.STRIP_WIDTH, GuiLayout.Decomposer.STRIP_HEIGHT);
		GuiPaint.slots(graphics, this.menu);
		graphics.pose().popPose();
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		graphics.drawString(this.font, this.title, 8, 6, GuiPaint.INK, false);
		graphics.drawString(this.font, this.playerInventoryTitle,
			GuiLayout.Decomposer.playerInvX(), GuiLayout.Decomposer.LABEL_Y, GuiPaint.INK, false);

		int textX = GuiLayout.Decomposer.TEXT_X;
		int textY = GuiLayout.Decomposer.TEXT_Y;
		ItemStack stack = this.menu.getSlot(0).getItem();
		if (stack.isEmpty()) {
			graphics.drawString(this.font, Component.translatable("gui.lettercraft.hint_input"),
				textX, textY, 0x9A8A6A, false);
			return;
		}

		// 药水与附魔书的具体种类在数据组件里，必须按物品栈取词条，否则只会看到「没有英文名」
		WordEntry entry = WordTable.entry(stack);
		if (entry == null) {
			graphics.drawString(this.font, Component.translatable("gui.lettercraft.no_word"),
				textX, textY, 0xA34A1E, false);
			return;
		}

		String name = entry.name();
		int perItem = entry.letterCount();
		int count = stack.getCount();
		Component info = count <= 1
			? Component.translatable("gui.lettercraft.letter_count", perItem)
			: Component.translatable("gui.lettercraft.stack_letters", count, perItem * count);

		// 单词与数量各占一侧：单词按可用宽度缩放，数量永远画在最右侧，长单词不会把它挤掉
		int right = GuiLayout.Decomposer.STRIP_RIGHT;
		int infoWidth = this.font.width(info);
		int available = right - textX - infoWidth - 6;
		GuiPaint.fittedText(graphics, this.font, name, textX, textY, available, 0x8A5A00, false);
		graphics.drawString(this.font, info, right - infoWidth, textY, 0x6A5A3A, false);
	}
}