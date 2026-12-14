package io.github.ghfoxmy.lettercraft.common;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * 模组配置。
 *
 * <p>词表收录全部原版物品，其中包含创造或命令专属物品（基岩、刷怪蛋、命令方块等）。
 * 这类条目默认允许合成并标记为创造专属；若需禁止在生存模式中合成，将 {@code creativeCraftable}
 * 设为 {@code false}。词表与配方书仍会显示这些条目，仅合成操作被拒绝。</p>
 */
public final class LettercraftConfig {

	private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

	/** 是否允许通过字母合成创造专属物品。 */
	public static final ForgeConfigSpec.BooleanValue CREATIVE_CRAFTABLE = BUILDER
		.comment("Allow crafting creative-only items (bedrock, spawn eggs, command blocks, ...) from letters.",
			"Set false to keep the words in the book but block the craft.")
		.define("creativeCraftable", true);

	public static final ForgeConfigSpec SPEC = BUILDER.build();

	private LettercraftConfig() {
	}

	/** 读取开关；配置尚未加载时返回默认值 {@code true}。 */
	public static boolean creativeCraftable() {
		try {
			return CREATIVE_CRAFTABLE.get();
		} catch (IllegalStateException | NullPointerException ignored) {
			return true;
		}
	}
}
