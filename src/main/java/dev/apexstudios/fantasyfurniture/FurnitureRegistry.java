package dev.apexstudios.fantasyfurniture;

import dev.apexstudios.fantasyfurniture.block.BaseFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.FurnitureBlockEntity;
import dev.apexstudios.fantasyfurniture.block.FurniturePartBlock;
import dev.apexstudios.registree.api.holders.DeferredBlockEntityType;
import dev.apexstudios.registree.api.util.BlockEntityRegistrations;
import dev.apexstudios.registree.api.util.BlockRegistrations;
import java.util.Collections;
import java.util.HashSet;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.mixins.BlockEntityTypeAccessor;
import net.neoforged.neoforge.registries.DeferredBlock;

public interface FurnitureRegistry {
    UnaryOperator<BlockBehaviour.Properties> PROPERTIES_MODIFIER = properties -> properties
            .noOcclusion()
            .dynamicShape();

    Supplier<BlockBehaviour.Properties> INITIAL_PROPERTIES = () -> PROPERTIES_MODIFIER.apply(BlockBehaviour.Properties.of());

    DeferredBlock<FurniturePartBlock> PART_BLOCK = BlockRegistrations.register(
            FantasyFurniture.REGISTREE,
            "part",
            FurniturePartBlock::new,
            PROPERTIES_MODIFIER
    );

    DeferredBlockEntityType<FurnitureBlockEntity> BLOCK_ENTITY = BlockEntityRegistrations.register(
            FantasyFurniture.REGISTREE,
            "furniture",
            FurnitureBlockEntity::new,
            PART_BLOCK
    );

    static void register() {
        FantasyFurniture.REGISTREE.events().addListener(BlockEntityTypeAddBlocksEvent.class, event -> {
            for(var block : BuiltInRegistries.BLOCK) {
                if(!(block instanceof BaseFurnitureBlock)) {
                    continue;
                }

                if(block == PART_BLOCK.value()) {
                    continue;
                }

                // event.modify(BLOCK_ENTITY.value(), block);
                var validBlocks = new HashSet<>(BLOCK_ENTITY.value().getValidBlocks());
                Collections.addAll(validBlocks, block);
                ((BlockEntityTypeAccessor) BLOCK_ENTITY.value()).neoforge$setValidBlocks(validBlocks);
            }
        });
    }
}
