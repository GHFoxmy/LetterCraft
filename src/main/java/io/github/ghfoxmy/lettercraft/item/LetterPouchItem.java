package io.github.ghfoxmy.lettercraft.item;

import io.github.ghfoxmy.lettercraft.registry.ModItems;
import io.github.ghfoxmy.lettercraft.util.LetterMath;
import io.github.ghfoxmy.lettercraft.util.PouchData;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 字母储存袋：以 26 个计数保存字母，每种字母的容量受 {@code int} 上限约束，实际使用中视为无限。
 *
 * <ul>
 *   <li>右键：取出最近存入的字母 1 个，后进先出</li>
 *   <li>潜行 + 右键：收纳背包内全部字母</li>
 *   <li>分解台与合成台自动使用储存袋：分解产物优先入袋，合成与自动摆盘优先从袋中取用</li>
 * </ul>
 */
public class LetterPouchItem extends Item {

	private static final int TOOLTIP_SUMMARY_LENGTH = 60;

	public LetterPouchItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack pouch = player.getItemInHand(hand);
		if (level.isClientSide) {
			return InteractionResultHolder.success(pouch);
		}

		if (player.isShiftKeyDown()) {
			int stored = storeAllLetters(player);
			if (stored > 0) {
				PouchData.sync(player);
				player.displayClientMessage(
					Component.translatable("message.lettercraft.pouch_stored", stored), true);
				level.playSound(null, player.blockPosition(), SoundEvents.BUNDLE_INSERT,
					SoundSource.PLAYERS, 0.8F, 1.0F);
			} else {
				player.displayClientMessage(Component.translatable("message.lettercraft.pouch_nothing"), true);
			}
			return InteractionResultHolder.sidedSuccess(pouch, false);
		}

		int letter = PouchData.lastLetter(pouch);
		if (letter < 0) {
			player.displayClientMessage(Component.translatable("message.lettercraft.pouch_empty"), true);
			return InteractionResultHolder.sidedSuccess(pouch, false);
		}

		PouchData.remove(pouch, letter, 1);
		PouchData.sync(player);
		ItemStack taken = new ItemStack(ModItems.letter(letter), 1);
		if (!player.getInventory().add(taken)) {
			player.drop(taken, false);
		}
		player.displayClientMessage(Component.translatable("message.lettercraft.pouch_took",
			Component.literal(String.valueOf(LetterMath.letterOf(letter)))), true);
		level.playSound(null, player.blockPosition(), SoundEvents.BUNDLE_REMOVE_ONE,
			SoundSource.PLAYERS, 0.8F, 1.0F);
		return InteractionResultHolder.sidedSuccess(pouch, false);
	}

	/**
	 * 收纳背包中的全部字母物品，返回实际收纳的数量。
	 * 若某个槽位的字母未能全部入袋，剩余部分保留在原槽位。
	 */
	private static int storeAllLetters(Player player) {
		var inventory = player.getInventory();
		int stored = 0;
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);
			if (stack.isEmpty()) {
				continue;
			}
			int index = ModItems.letterIndex(stack.getItem());
			if (index < 0) {
				continue;
			}
			int accepted = PouchData.deposit(player, index, stack.getCount());
			stored += accepted;
			if (accepted >= stack.getCount()) {
				inventory.setItem(slot, ItemStack.EMPTY);
			} else {
				stack.setCount(stack.getCount() - accepted);
				inventory.setItem(slot, stack);
			}
		}
		return stored;
	}

	@Override
	public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, level, tooltip, flag);
		int[] counts = PouchData.counts(stack);
		int total = 0;
		StringBuilder summary = new StringBuilder();
		for (int i = 0; i < counts.length; i++) {
			if (counts[i] <= 0) {
				continue;
			}
			total += counts[i];
			if (summary.length() > 0) {
				summary.append(' ');
			}
			summary.append(LetterMath.letterOf(i)).append('×').append(counts[i]);
		}
		if (total == 0) {
			tooltip.add(Component.translatable("tooltip.lettercraft.pouch_empty")
				.withStyle(ChatFormatting.GRAY));
		} else {
			tooltip.add(Component.translatable("tooltip.lettercraft.pouch_total", total)
				.withStyle(ChatFormatting.GOLD));
			String text = summary.length() > TOOLTIP_SUMMARY_LENGTH
				? summary.substring(0, TOOLTIP_SUMMARY_LENGTH) + "…"
				: summary.toString();
			tooltip.add(Component.literal(text).withStyle(ChatFormatting.GRAY));
		}
		tooltip.add(Component.translatable("tooltip.lettercraft.pouch_use")
			.withStyle(ChatFormatting.DARK_GRAY));
	}
}
