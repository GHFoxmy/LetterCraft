package io.github.ghfoxmy.lettercraft.registry;

import io.github.ghfoxmy.lettercraft.LettercraftMod;
import io.github.ghfoxmy.lettercraft.block.entity.ComposerBlockEntity;
import io.github.ghfoxmy.lettercraft.block.entity.DecomposerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 方块实体注册。
 */
public final class ModBlockEntities {

	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
		DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, LettercraftMod.MOD_ID);

	public static final RegistryObject<BlockEntityType<DecomposerBlockEntity>> DECOMPOSER =
		BLOCK_ENTITIES.register("decomposer",
			() -> BlockEntityType.Builder.of(DecomposerBlockEntity::new, ModBlocks.DECOMPOSER.get()).build(null));

	public static final RegistryObject<BlockEntityType<ComposerBlockEntity>> COMPOSER =
		BLOCK_ENTITIES.register("composer",
			() -> BlockEntityType.Builder.of(ComposerBlockEntity::new, ModBlocks.COMPOSER.get()).build(null));

	private ModBlockEntities() {
	}

	public static void register(IEventBus modBus) {
		BLOCK_ENTITIES.register(modBus);
	}
}