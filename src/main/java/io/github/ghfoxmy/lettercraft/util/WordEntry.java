package io.github.ghfoxmy.lettercraft.util;

import net.minecraft.world.item.Item;

/**
 * 词表单条记录，描述物品与其官方英文名、字母串之间的对应关系。
 *
 * @param item       对应物品
 * @param name       官方英文名，保留空格，例如 {@code "Enchanted Golden Apple"}
 * @param word       去除空格的大写单词，例如 {@code "ENCHANTEDGOLDENAPPLE"}
 * @param category   分类标识，例如 {@code "combat"}
 * @param categoryZh 分类中文名，例如 {@code "战斗"}
 * @param creative   是否为创造或命令专属物品，例如基岩、刷怪蛋、命令方块
 */
public record WordEntry(Item item, String name, String word, String category, String categoryZh,
		boolean creative) {

	/** 单词的字母数量。 */
	public int letterCount() {
		return this.word.length();
	}
}
