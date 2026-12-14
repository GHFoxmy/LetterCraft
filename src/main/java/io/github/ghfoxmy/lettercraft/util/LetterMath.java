package io.github.ghfoxmy.lettercraft.util;

import io.github.ghfoxmy.lettercraft.registry.ModItems;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/**
 * 纯字母计算工具：只处理字符串与槽位内容，不涉及玩家状态与方块逻辑。
 */
public final class LetterMath {

	/** 字母表容量，字母下标范围为 {@code 0..25}，对应 {@code A..Z}。 */
	public static final int LETTER_COUNT = 26;

	private LetterMath() {
	}

	/** 仅保留 A–Z 并转为大写，例如 {@code "Melon Slice"} → {@code "MELONSLICE"}。 */
	public static String normalize(String text) {
		StringBuilder builder = new StringBuilder(text.length());
		for (char c : text.toUpperCase(Locale.ROOT).toCharArray()) {
			if (c >= 'A' && c <= 'Z') {
				builder.append(c);
			}
		}
		return builder.toString();
	}

	/** 统计单词中各字母的需求数量，返回长度 26 的计数数组。 */
	public static int[] counts(String word) {
		int[] counts = new int[LETTER_COUNT];
		for (char c : normalize(word).toCharArray()) {
			counts[c - 'A']++;
		}
		return counts;
	}

	/** 统计 {@code copies} 份同类物品拆解后的字母数量。 */
	public static int[] countsFor(String word, int copies) {
		int[] counts = counts(word);
		if (copies == 1) {
			return counts;
		}
		for (int i = 0; i < counts.length; i++) {
			counts[i] *= copies;
		}
		return counts;
	}

	/** 单词的字母总数。 */
	public static int total(String word) {
		return normalize(word).length();
	}

	/**
	 * 按槽位顺序拼接字母槽内容，空槽跳过。
	 *
	 * @return 拼接结果；槽位中出现非字母物品时返回 {@code null}
	 */
	@Nullable
	public static String sequence(Container input, int slots) {
		StringBuilder builder = new StringBuilder(slots);
		for (int i = 0; i < slots; i++) {
			ItemStack stack = input.getItem(i);
			if (stack.isEmpty()) {
				continue;
			}
			int index = ModItems.letterIndex(stack.getItem());
			if (index < 0) {
				return null;
			}
			builder.append(letterOf(index));
		}
		return builder.toString();
	}

	/** 字母下标（0–25）转为字母字符。 */
	public static char letterOf(int index) {
		return (char) ('A' + index);
	}

	/** 将单词拆为字母下标数组，用于逐字摆放槽位。 */
	public static int[] letterIndexes(String word) {
		String normalized = normalize(word);
		int[] indexes = new int[normalized.length()];
		for (int i = 0; i < normalized.length(); i++) {
			indexes[i] = normalized.charAt(i) - 'A';
		}
		return indexes;
	}
}
