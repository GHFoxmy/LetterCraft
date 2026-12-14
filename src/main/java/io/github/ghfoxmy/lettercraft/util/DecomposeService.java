package io.github.ghfoxmy.lettercraft.util;

import io.github.ghfoxmy.lettercraft.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 分解逻辑：把输入槽中的整组物品按其官方英文单词拆解为字母物品。
 */
public final class DecomposeService {

	/** 单词长度下限，与词表规则保持一致。 */
	private static final int MIN_WORD_LENGTH = 2;

	/** 单个物品栈的最大数量，用于拆分超出背包容量的字母。 */
	private static final int MAX_STACK_SIZE = 64;

	private DecomposeService() {
	}

	/**
	 * 消耗输入槽中的整组物品，按单词拆解出字母。
	 *
	 * <p>字母优先存入储存袋，其余进入背包，背包无法容纳的部分掉落在玩家脚下。</p>
	 *
	 * @return 是否完成分解
	 */
	public static boolean decompose(Container input, Player player) {
		ItemStack stack = input.getItem(0);
		if (stack.isEmpty()) {
			player.displayClientMessage(Component.translatable("message.lettercraft.empty_input"), true);
			return false;
		}
		if (stack.is(ModItems.LETTER_POUCH.get())) {
			player.displayClientMessage(Component.translatable("message.lettercraft.pouch_not_decomposable"), true);
			return false;
		}

		String word = WordTable.decompositionWord(stack);
		if (word == null || word.length() < MIN_WORD_LENGTH) {
			player.displayClientMessage(Component.translatable("message.lettercraft.no_word"), true);
			return false;
		}

		int amount = stack.getCount();
		Component itemName = stack.getHoverName();
		int[] counts = LetterMath.countsFor(word, amount);
		input.removeItem(0, amount);

		int total = 0;
		for (int letter = 0; letter < counts.length; letter++) {
			total += counts[letter];
			int remaining = counts[letter] - PouchData.deposit(player, letter, counts[letter]);
			while (remaining > 0) {
				int size = Math.min(remaining, MAX_STACK_SIZE);
				ItemStack letters = new ItemStack(ModItems.letter(letter), size);
				if (!player.getInventory().add(letters)) {
					player.drop(letters, false);
				}
				remaining -= size;
			}
		}

		player.displayClientMessage(
			Component.translatable("message.lettercraft.decomposed", amount, itemName, total), true);
		return true;
	}
}
