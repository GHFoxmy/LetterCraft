package io.github.ghfoxmy.lettercraft.util;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * 在物品提示里显示它对应的官方英文单词和字母数。
 */
public class TooltipHandler {

	@SubscribeEvent
	public void onItemTooltip(ItemTooltipEvent event) {
		ItemStack stack = event.getItemStack();
		WordEntry entry = WordTable.entry(stack.getItem());
		if (entry == null) {
			return;
		}
		List<Component> tooltip = event.getToolTip();
		tooltip.add(Component.empty());
		tooltip.add(Component.translatable("tooltip.lettercraft.word", entry.name())
			.withStyle(ChatFormatting.GOLD));
		tooltip.add(Component.translatable("tooltip.lettercraft.letters", entry.letterCount())
			.withStyle(ChatFormatting.DARK_GRAY));
		if (!entry.categoryZh().isEmpty()) {
			tooltip.add(Component.translatable("tooltip.lettercraft.category", entry.categoryZh())
				.withStyle(ChatFormatting.DARK_GRAY));
		}
		if (entry.creative()) {
			tooltip.add(Component.translatable("tooltip.lettercraft.creative")
				.withStyle(ChatFormatting.LIGHT_PURPLE));
		}
	}
}