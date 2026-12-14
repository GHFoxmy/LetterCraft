package io.github.ghfoxmy.lettercraft.util;

import io.github.ghfoxmy.lettercraft.common.LettercraftConfig;
import io.github.ghfoxmy.lettercraft.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 合成逻辑：把按顺序摆放的字母还原为物品。
 *
 * <p>字母槽允许堆叠，每次合成消耗每格 1 个字母，因此堆叠数量决定可连续合成的次数。</p>
 */
public final class ComposeService {

	private static final int MIN_WORD_LENGTH = 2;

	private ComposeService() {
	}

	/** 当前槽位拼出的字母序列，无法拼接时返回空串。 */
	public static String sequence(Container input, int slots) {
		String letters = LetterMath.sequence(input, slots);
		return letters == null ? "" : letters;
	}

	/**
	 * 当前槽位可合成的物品。
	 *
	 * @return 匹配到的物品；无法合成时返回 {@link ItemStack#EMPTY}
	 */
	public static ItemStack preview(Container input, int slots) {
		Item item = matchedItem(LetterMath.sequence(input, slots));
		return item == null ? ItemStack.EMPTY : new ItemStack(item);
	}

	/** 还能合成几次：取所有非空字母槽中最小的堆叠数；无法合成时为 0。 */
	public static int craftsAvailable(Container input, int slots) {
		if (matchedItem(LetterMath.sequence(input, slots)) == null) {
			return 0;
		}
		int available = Integer.MAX_VALUE;
		for (int i = 0; i < slots; i++) {
			ItemStack stack = input.getItem(i);
			if (!stack.isEmpty()) {
				available = Math.min(available, stack.getCount());
			}
		}
		return available == Integer.MAX_VALUE ? 0 : available;
	}

	/**
	 * 执行一次合成：校验拼写顺序、消耗每格 1 个字母并将产物放入成果槽。
	 *
	 * @return 是否合成成功
	 */
	public static boolean craft(Container container, int inputSlots, int outputSlot, Player player) {
		String letters = LetterMath.sequence(container, inputSlots);
		if (letters == null || letters.length() < MIN_WORD_LENGTH) {
			player.displayClientMessage(Component.translatable("message.lettercraft.no_letters"), true);
			return false;
		}

		Item matched = matchedItem(letters);
		if (matched == null) {
			player.displayClientMessage(Component.translatable("message.lettercraft.no_match", letters), true);
			return false;
		}
		ItemStack result = new ItemStack(matched);

		if (!craftAllowed(WordTable.entry(result.getItem()))) {
			player.displayClientMessage(Component.translatable("message.lettercraft.creative_blocked"), true);
			return false;
		}

		ItemStack output = container.getItem(outputSlot);
		if (!output.isEmpty()
			&& (!ItemStack.isSameItemSameTags(output, result) || output.getCount() >= output.getMaxStackSize())) {
			player.displayClientMessage(Component.translatable("message.lettercraft.output_blocked"), true);
			return false;
		}

		for (int i = 0; i < inputSlots; i++) {
			if (!container.getItem(i).isEmpty()) {
				container.removeItem(i, 1);
			}
		}
		if (output.isEmpty()) {
			container.setItem(outputSlot, result);
		} else {
			output.grow(1);
			container.setChanged();
		}

		player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP,
			SoundSource.PLAYERS, 0.35F, 1.6F);
		player.displayClientMessage(
			Component.translatable("message.lettercraft.combined", result.getHoverName()), true);
		return true;
	}

	/**
	 * 清空字母槽：字母优先存入储存袋，其余进入背包，背包无法容纳时掉落在玩家脚下。
	 *
	 * @return 是否清空了至少一个槽位
	 */
	public static boolean clear(Container container, int inputSlots, Player player) {
		boolean moved = false;
		for (int i = 0; i < inputSlots; i++) {
			ItemStack stack = container.getItem(i);
			if (stack.isEmpty()) {
				continue;
			}
			ItemStack moving = stack.copy();
			container.setItem(i, ItemStack.EMPTY);
			moved = true;

			int letter = ModItems.letterIndex(moving.getItem());
			int stored = letter < 0 ? 0 : PouchData.deposit(player, letter, moving.getCount());
			if (stored < moving.getCount()) {
				ItemStack remainder = new ItemStack(moving.getItem(), moving.getCount() - stored);
				if (!player.getInventory().add(remainder)) {
					player.drop(remainder, false);
				}
			}
		}
		return moved;
	}

	/**
	 * 依据配方书条目自动摆盘：按顺序从背包与储存袋取出一份字母填入槽位。
	 *
	 * <p>字母槽非空或字母不足时不做任何改动，仅提示原因。</p>
	 *
	 * @return 是否摆放成功
	 */
	public static boolean fillFromRecipe(Container container, int inputSlots, WordEntry entry, Player player) {
		for (int i = 0; i < inputSlots; i++) {
			if (!container.getItem(i).isEmpty()) {
				player.displayClientMessage(Component.translatable("message.lettercraft.grid_not_empty"), true);
				return false;
			}
		}

		int[] required = LetterMath.counts(entry.word());
		int[] owned = countLetters(player);
		List<String> missing = new ArrayList<>();
		for (int i = 0; i < required.length; i++) {
			if (owned[i] < required[i]) {
				missing.add(LetterMath.letterOf(i) + "×" + (required[i] - owned[i]));
			}
		}
		if (!missing.isEmpty()) {
			player.displayClientMessage(
				Component.translatable("message.lettercraft.missing_letters", String.join(" ", missing)), true);
			return false;
		}

		int[] indexes = LetterMath.letterIndexes(entry.word());
		for (int i = 0; i < indexes.length; i++) {
			consumeOne(player, indexes[i]);
			container.setItem(i, new ItemStack(ModItems.letter(indexes[i]), 1));
		}
		player.level().playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN,
			SoundSource.PLAYERS, 0.6F, 1.0F);
		player.displayClientMessage(
			Component.translatable("message.lettercraft.filled", entry.name()), true);
		return true;
	}

	/** 从背包取 1 个指定字母；背包中没有时从储存袋扣除。 */
	private static boolean consumeOne(Player player, int letter) {
		var inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.isEmpty() || ModItems.letterIndex(stack.getItem()) != letter) {
				continue;
			}
			inventory.removeItem(i, 1);
			return true;
		}
		return PouchData.takeRaw(player, letter, 1) > 0;
	}

	/** 统计玩家可用的每种字母数量：背包与储存袋合计。 */
	public static int[] countLetters(Player player) {
		int[] counts = new int[LetterMath.LETTER_COUNT];
		var inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.isEmpty()) {
				continue;
			}
			int index = ModItems.letterIndex(stack.getItem());
			if (index >= 0) {
				counts[index] += stack.getCount();
			}
		}
		int[] pouched = PouchData.countsOf(player);
		for (int i = 0; i < counts.length; i++) {
			counts[i] = (int) Math.min(Integer.MAX_VALUE - 1L, (long) counts[i] + pouched[i]);
		}
		return counts;
	}

	/** 判断条目当前是否允许合成：创造专属条目受配置开关限制。 */
	public static boolean craftAllowed(@Nullable WordEntry entry) {
		return entry == null || !entry.creative() || LettercraftConfig.creativeCraftable();
	}

	/**
	 * 将槽位拼接结果解析为物品。
	 *
	 * @return 匹配到的物品；长度不足或无对应记录时返回 {@code null}
	 */
	@Nullable
	private static Item matchedItem(@Nullable String letters) {
		if (letters == null || letters.length() < MIN_WORD_LENGTH) {
			return null;
		}
		return WordTable.exactMatch(letters);
	}
}
