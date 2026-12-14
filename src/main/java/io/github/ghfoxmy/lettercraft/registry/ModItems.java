package io.github.ghfoxmy.lettercraft.registry;

import io.github.ghfoxmy.lettercraft.LettercraftMod;
import io.github.ghfoxmy.lettercraft.item.LetterPouchItem;
import io.github.ghfoxmy.lettercraft.util.LetterMath;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 物品注册：26 个字母物品、两个工作台方块物品与字母储存袋。
 */
public final class ModItems {

	public static final DeferredRegister<Item> ITEMS =
		DeferredRegister.create(ForgeRegistries.ITEMS, LettercraftMod.MOD_ID);

	/** 下标 0–25 依次对应 A–Z。 */
	private static final List<RegistryObject<Item>> LETTERS = new ArrayList<>(LetterMath.LETTER_COUNT);

	static {
		for (int i = 0; i < LetterMath.LETTER_COUNT; i++) {
			char suffix = (char) ('a' + i);
			LETTERS.add(ITEMS.register("letter_" + suffix, () -> new Item(new Item.Properties())));
		}
	}

	public static final RegistryObject<Item> DECOMPOSER = ITEMS.register("decomposer",
		() -> new BlockItem(ModBlocks.DECOMPOSER.get(), new Item.Properties()));

	public static final RegistryObject<Item> COMPOSER = ITEMS.register("composer",
		() -> new BlockItem(ModBlocks.COMPOSER.get(), new Item.Properties()));

	/** 字母储存袋：保存 26 种字母的计数，不可堆叠。 */
	public static final RegistryObject<Item> LETTER_POUCH = ITEMS.register("letter_pouch",
		() -> new LetterPouchItem(new Item.Properties().stacksTo(1)));

	private ModItems() {
	}

	/** 按下标（0–25）取得对应字母物品。 */
	public static Item letter(int index) {
		return LETTERS.get(index).get();
	}

	/** 全部字母物品，顺序为 A–Z。 */
	public static List<RegistryObject<Item>> letters() {
		return LETTERS;
	}

	/**
	 * 字母物品转换为下标。
	 *
	 * @return 0–25；非字母物品返回 {@code -1}
	 */
	public static int letterIndex(Item item) {
		for (int i = 0; i < LETTERS.size(); i++) {
			if (LETTERS.get(i).get() == item) {
				return i;
			}
		}
		return -1;
	}

	public static boolean isLetter(Item item) {
		return letterIndex(item) >= 0;
	}

	public static void register(IEventBus modBus) {
		ITEMS.register(modBus);
	}
}
