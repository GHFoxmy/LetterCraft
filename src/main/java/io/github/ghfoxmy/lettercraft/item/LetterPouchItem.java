package io.github.ghfoxmy.lettercraft.item;

import io.github.ghfoxmy.lettercraft.registry.ModItems;
import io.github.ghfoxmy.lettercraft.util.LetterMath;
import io.github.ghfoxmy.lettercraft.util.PouchData;
import io.github.ghfoxmy.lettercraft.util.StatusMessenger;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 字母储存袋：以 26 个计数保存字母，每种字母的容量受 {@code int} 上限约束，实际使用中视为无限。
 *
 * <p>用法与原版收纳袋一致，操作全部在物品本身上完成，没有额外的潜行组合键：</p>
 * <ul>
 *   <li>拿在手上右键：取出一个字母，放进背包</li>
 *   <li>在物品栏里拿起袋子后右键槽位：槽位为空则取一个字母放进该槽位，槽位是字母则把字母收进袋子</li>
 *   <li>拿起袋子后滚动滚轮：切换下一次取出的是哪个字母</li>
 *   <li>分解台与合成台自动使用储存袋：分解产物优先入袋，合成与自动摆盘优先从袋中取用</li>
 * </ul>
 */
public class LetterPouchItem extends Item {

	/** 提示里每行排几个字母，26 个字母排成 2 列 13 行，一次看全。 */
	private static final int TOOLTIP_COLUMNS = 2;

	public LetterPouchItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack pouch = player.getItemInHand(hand);
		if (level.isClientSide) {
			return InteractionResultHolder.success(pouch);
		}

		int letter = PouchData.selectedLetter(pouch);
		if (letter < 0) {
			StatusMessenger.send(player, Component.translatable("message.lettercraft.pouch_empty"));
			return InteractionResultHolder.sidedSuccess(pouch, false);
		}

		PouchData.remove(pouch, letter, 1);
		PouchData.sync(player);
		ItemStack taken = new ItemStack(ModItems.letter(letter), 1);
		if (!player.getInventory().add(taken)) {
			player.drop(taken, false);
		}
		StatusMessenger.send(player, Component.translatable("message.lettercraft.pouch_took",
			Component.literal(String.valueOf(LetterMath.letterOf(letter)))));
		level.playSound(null, player.blockPosition(), SoundEvents.BUNDLE_REMOVE_ONE,
			SoundSource.PLAYERS, 0.8F, 1.0F);
		return InteractionResultHolder.sidedSuccess(pouch, false);
	}

	/** 光标上拿着袋子、右击槽位：空格位取一个字母出来，字母格则把字母收进去。 */
	@Override
	public boolean overrideStackedOnOther(ItemStack pouch, Slot slot, ClickAction action, Player player) {
		if (pouch.getCount() != 1 || action != ClickAction.SECONDARY) {
			return false;
		}
		ItemStack target = slot.getItem();
		if (target.isEmpty()) {
			int letter = PouchData.selectedLetter(pouch);
			if (letter < 0) {
				return false;
			}
			PouchData.remove(pouch, letter, 1);
			slot.setByPlayer(new ItemStack(ModItems.letter(letter), 1));
			slot.setChanged();
			player.level().playSound(null, player.blockPosition(), SoundEvents.BUNDLE_REMOVE_ONE,
				SoundSource.PLAYERS, 0.8F, 1.0F);
			return true;
		}
		return absorb(pouch, target, player);
	}

	/** 袋子在槽位里、手上拿着字母右击：字母收进袋子。 */
	@Override
	public boolean overrideOtherStackedOnMe(ItemStack pouch, ItemStack carried, Slot slot, ClickAction action,
			Player player, SlotAccess access) {
		if (pouch.getCount() != 1 || action != ClickAction.SECONDARY || carried.isEmpty()) {
			return false;
		}
		if (!absorb(pouch, carried, player)) {
			return false;
		}
		if (carried.isEmpty()) {
			access.set(ItemStack.EMPTY);
		}
		return true;
	}

	/** 把一堆字母收进袋子，返回是否收进了至少一个。 */
	private static boolean absorb(ItemStack pouch, ItemStack letters, Player player) {
		int index = ModItems.letterIndex(letters.getItem());
		if (index < 0) {
			return false;
		}
		int accepted = PouchData.add(pouch, index, letters.getCount());
		if (accepted <= 0) {
			return false;
		}
		letters.shrink(accepted);
		player.level().playSound(null, player.blockPosition(), SoundEvents.BUNDLE_INSERT,
			SoundSource.PLAYERS, 0.8F, 1.0F);
		return true;
	}

	@Override
	public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, level, tooltip, flag);
		int[] counts = PouchData.counts(stack);
		int total = PouchData.total(stack);
		if (total == 0) {
			tooltip.add(Component.translatable("tooltip.lettercraft.pouch_empty").withStyle(ChatFormatting.GRAY));
		} else {
			tooltip.add(Component.translatable("tooltip.lettercraft.pouch_total", total)
				.withStyle(ChatFormatting.GOLD));
		}

		int selected = PouchData.selectedLetter(stack);
		// 26 个字母一次全列出来，按 2 列 13 行排，空字母淡显
		int rows = (LetterMath.LETTER_COUNT + TOOLTIP_COLUMNS - 1) / TOOLTIP_COLUMNS;
		for (int row = 0; row < rows; row++) {
			StringBuilder line = new StringBuilder();
			for (int column = 0; column < TOOLTIP_COLUMNS; column++) {
				int index = row + column * rows;
				if (index >= LetterMath.LETTER_COUNT) {
					continue;
				}
				if (column > 0) {
					line.append("  ");
				}
				line.append(LetterMath.letterOf(index)).append('×').append(counts[index]);
			}
			tooltip.add(Component.literal(line.toString()).withStyle(ChatFormatting.GRAY));
		}

		if (selected >= 0) {
			tooltip.add(Component.translatable("tooltip.lettercraft.pouch_selected",
				Component.literal(String.valueOf(LetterMath.letterOf(selected)))).withStyle(ChatFormatting.YELLOW));
		}
		tooltip.add(Component.translatable("tooltip.lettercraft.pouch_use").withStyle(ChatFormatting.DARK_GRAY));
	}
}
