package io.github.ghfoxmy.lettercraft.util;

import io.github.ghfoxmy.lettercraft.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 字母储存袋的数据模型：26 种字母的计数，以及最近存入顺序（后进先出）。
 *
 * <p>每种字母的计数为 {@code int}，单个袋子的上限受 {@link Integer#MAX_VALUE} 限制，实际使用中不构成约束。</p>
 * <p>数据保存在物品 NBT 中：{@code Letters} 为 26 个计数，{@code Order} 为存入顺序中的字母下标。</p>
 */
public final class PouchData {

	private static final int LETTER_COUNT = LetterMath.LETTER_COUNT;

	private static final String TAG_COUNTS = "Letters";
	private static final String TAG_ORDER = "Order";

	private PouchData() {
	}

	/** 读取 26 个字母的计数，缺失字段按 0 处理。 */
	public static int[] counts(ItemStack pouch) {
		int[] counts = new int[LETTER_COUNT];
		CompoundTag tag = pouch.getTag();
		if (tag != null && tag.contains(TAG_COUNTS)) {
			int[] raw = tag.getIntArray(TAG_COUNTS);
			System.arraycopy(raw, 0, counts, 0, Math.min(raw.length, LETTER_COUNT));
		}
		return counts;
	}

	public static int total(ItemStack pouch) {
		int total = 0;
		for (int count : counts(pouch)) {
			total += count;
		}
		return total;
	}

	public static boolean isEmpty(ItemStack pouch) {
		return total(pouch) == 0;
	}

	/** 存入字母，返回实际收下的数量。容量不足的情况不会发生，除非计数触及 {@link Integer#MAX_VALUE}。 */
	public static int add(ItemStack pouch, int letter, int amount) {
		if (amount <= 0 || !isValidLetter(letter)) {
			return 0;
		}
		int[] counts = counts(pouch);
		int[] order = order(pouch);
		int accepted = Math.min(amount, Integer.MAX_VALUE - 1 - counts[letter]);
		if (accepted <= 0) {
			return 0;
		}
		counts[letter] += accepted;
		if (order.length == 0 || indexOf(order, letter) < 0) {
			order = append(order, letter);
		}
		write(pouch, counts, order);
		return accepted;
	}

	/** 取出字母，返回实际取出的数量。 */
	public static int remove(ItemStack pouch, int letter, int amount) {
		if (amount <= 0 || !isValidLetter(letter)) {
			return 0;
		}
		int[] counts = counts(pouch);
		int taken = Math.min(counts[letter], amount);
		if (taken <= 0) {
			return 0;
		}
		counts[letter] -= taken;
		int[] order = order(pouch);
		if (counts[letter] == 0) {
			order = without(order, letter);
		}
		write(pouch, counts, order);
		return taken;
	}

	/** 返回最近存入且仍有存货的字母下标，空袋子返回 -1。 */
	public static int lastLetter(ItemStack pouch) {
		int[] counts = counts(pouch);
		int[] order = order(pouch);
		for (int i = order.length - 1; i >= 0; i--) {
			if (isValidLetter(order[i]) && counts[order[i]] > 0) {
				return order[i];
			}
		}
		// 顺序表缺失或不完整时，退化为按字母下标顺序返回第一个有存货的字母。
		for (int i = 0; i < LETTER_COUNT; i++) {
			if (counts[i] > 0) {
				return i;
			}
		}
		return -1;
	}

	/** 收集玩家背包中的全部储存袋。 */
	public static List<ItemStack> pouches(Player player) {
		List<ItemStack> pouches = new ArrayList<>(1);
		var inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.is(ModItems.LETTER_POUCH.get())) {
				pouches.add(stack);
			}
		}
		return pouches;
	}

	/** 汇总玩家全部储存袋的字母计数。 */
	public static int[] countsOf(Player player) {
		int[] total = new int[LETTER_COUNT];
		for (ItemStack pouch : pouches(player)) {
			int[] counts = counts(pouch);
			for (int i = 0; i < LETTER_COUNT; i++) {
				total[i] = (int) Math.min(Integer.MAX_VALUE - 1L, (long) total[i] + counts[i]);
			}
		}
		return total;
	}

	/** 通知客户端刷新物品 NBT。背包栏与配方书高亮均读取该数据。 */
	public static void sync(Player player) {
		player.getInventory().setChanged();
		if (player.containerMenu != null) {
			player.containerMenu.broadcastChanges();
		}
	}

	/** 依次存入玩家全部储存袋，返回实际存入的数量。 */
	public static int deposit(Player player, int letter, int amount) {
		if (amount <= 0) {
			return 0;
		}
		int stored = 0;
		for (ItemStack pouch : pouches(player)) {
			if (stored >= amount) {
				break;
			}
			stored += add(pouch, letter, amount - stored);
		}
		if (stored > 0) {
			sync(player);
		}
		return stored;
	}

	/** 依次从玩家全部储存袋扣除字母，不产出物品栈，返回实际取出的数量。 */
	public static int takeRaw(Player player, int letter, int amount) {
		if (amount <= 0) {
			return 0;
		}
		int taken = 0;
		for (ItemStack pouch : pouches(player)) {
			if (taken >= amount) {
				break;
			}
			taken += remove(pouch, letter, amount - taken);
		}
		if (taken > 0) {
			sync(player);
		}
		return taken;
	}

	@Nullable
	private static CompoundTag tagOrNull(ItemStack pouch) {
		return pouch.hasTag() ? pouch.getTag() : null;
	}

	private static int[] order(ItemStack pouch) {
		CompoundTag tag = tagOrNull(pouch);
		if (tag == null || !tag.contains(TAG_ORDER)) {
			return new int[0];
		}
		return tag.getIntArray(TAG_ORDER);
	}

	private static void write(ItemStack pouch, int[] counts, int[] order) {
		CompoundTag tag = pouch.getOrCreateTag();
		tag.put(TAG_COUNTS, new IntArrayTag(counts));
		tag.put(TAG_ORDER, new IntArrayTag(order));
	}

	private static boolean isValidLetter(int letter) {
		return letter >= 0 && letter < LETTER_COUNT;
	}

	private static int indexOf(int[] values, int value) {
		for (int i = 0; i < values.length; i++) {
			if (values[i] == value) {
				return i;
			}
		}
		return -1;
	}

	private static int[] append(int[] values, int value) {
		int[] result = new int[values.length + 1];
		System.arraycopy(values, 0, result, 0, values.length);
		result[values.length] = value;
		return result;
	}

	private static int[] without(int[] values, int value) {
		int[] result = new int[values.length];
		int size = 0;
		for (int current : values) {
			if (current != value) {
				result[size++] = current;
			}
		}
		int[] trimmed = new int[size];
		System.arraycopy(result, 0, trimmed, 0, size);
		return trimmed;
	}
}
