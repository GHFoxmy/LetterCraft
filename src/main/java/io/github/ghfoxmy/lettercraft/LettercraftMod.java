package io.github.ghfoxmy.lettercraft;

import io.github.ghfoxmy.lettercraft.common.LettercraftConfig;
import io.github.ghfoxmy.lettercraft.network.ModNetwork;
import io.github.ghfoxmy.lettercraft.registry.ModBlockEntities;
import io.github.ghfoxmy.lettercraft.registry.ModBlocks;
import io.github.ghfoxmy.lettercraft.registry.ModItems;
import io.github.ghfoxmy.lettercraft.registry.ModMenus;
import io.github.ghfoxmy.lettercraft.registry.ModTabs;
import io.github.ghfoxmy.lettercraft.util.TooltipHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 模组入口：按官方英文名把物品拆解为字母，并支持按顺序把字母还原为物品。
 */
@Mod(LettercraftMod.MOD_ID)
public class LettercraftMod {

	public static final String MOD_ID = "lettercraft";
	public static final Logger LOGGER = LoggerFactory.getLogger("LetterCraft");

	public LettercraftMod() {
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, LettercraftConfig.SPEC);

		ModBlocks.register(modBus);
		ModItems.register(modBus);
		ModBlockEntities.register(modBus);
		ModMenus.register(modBus);
		ModTabs.register(modBus);
		ModNetwork.register();

		MinecraftForge.EVENT_BUS.register(new TooltipHandler());
		LOGGER.info("LetterCraft 已加载：26 个字母物品与 2 个工作台");
	}
}
