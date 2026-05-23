package com.walkietalkie.mod.blockentity;

import com.walkietalkie.mod.WalkieTalkie;
import com.walkietalkie.mod.block.ModBlocks;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, WalkieTalkie.MOD_ID);

    public static final RegistryObject<BlockEntityType<WalkieTalkieBlockEntity>> WALKIE_TALKIE_BE =
            BLOCK_ENTITIES.register("walkie_talkie_be",
                    () -> BlockEntityType.Builder
                            .of(WalkieTalkieBlockEntity::new, ModBlocks.WALKIE_TALKIE_BLOCK.get())
                            .build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
