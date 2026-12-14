package io.github.ghfoxmy.lettercraft.common;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * 模组配置。
 *
 * <p>词表收录全部原版物品，其中包含创造或命令专属物品（基岩、刷怪蛋、命令方块、收纳袋等）。
 * 这类条目只允许在创造模式中合成，生存与冒险模式会被拒绝；{@code creativeCraftable} 是总开关，
 * 设为 {@code false} 时连创造模式也一并禁止。词表与配方书仍会显示这些条目，仅合成操作被拒绝。</p>
 */
public final class LettercraftConfig {

	private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

	/** 是否允许在创造模式中合成创造专属物品。 */
	public static final ForgeConfigSpec.BooleanValue CREATIVE_CRAFTABLE = BUILDER
		.comment("Allow crafting creative-only items (bedrock, spawn eggs, command blocks, bundles, ...) from letters.",
			"Creative-only items are always refused in survival and adventure mode.",
			"Set false to block them in creative mode as well.")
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
