package dev.apexstudios.fantasyfurniture;

import dev.apexstudios.fantasyfurniture.block.FurnitureBase;
import dev.apexstudios.fantasyfurniture.block.FurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.FurnitureBlockEntity;
import dev.apexstudios.fantasyfurniture.data.FurnitureDefinition;
import dev.apexstudios.fantasyfurniture.set.FurnitureEntry;
import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import dev.apexstudios.registree.api.holders.DeferredBlockEntityType;
import dev.apexstudios.registree.api.util.BlockEntityRegistrations;
import dev.apexstudios.registree.api.util.BlockRegistrations;
import java.util.Collections;
import java.util.HashSet;
import java.util.function.UnaryOperator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.mixins.BlockEntityTypeAccessor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

public interface FurnitureRegistry {
    UnaryOperator<BlockBehaviour.Properties> PROPERTIES_MODIFIER = properties -> properties
            .noOcclusion()
            .dynamicShape();

    DeferredBlock<FurnitureBlock> PART_BLOCK = BlockRegistrations.register(
            FantasyFurniture.REGISTREE,
            "part",
            FurnitureBlock::new,
            properties -> properties
                    .noOcclusion()
                    .dynamicShape()
    );

    DeferredBlockEntityType<FurnitureBlockEntity> BLOCK_ENTITY = BlockEntityRegistrations.register(
            FantasyFurniture.REGISTREE,
            "furniture",
            FurnitureBlockEntity::new,
            PART_BLOCK
    );

    DataMapType<Block, FurnitureDefinition> DATA_MAP = DataMapType
            .builder(FantasyFurniture.REGISTREE.identifier("furniture"), Registries.BLOCK, FurnitureDefinition.CODEC)
            .synced(FurnitureDefinition.NETWORK_CODEC, true)
            .build();

    static void register() {
        var events = FantasyFurniture.REGISTREE.events();

        events.addListener(RegisterDataMapTypesEvent.class, event -> event.register(DATA_MAP));

        events.addListener(BlockEntityTypeAddBlocksEvent.class, event -> {
            for(var block : BuiltInRegistries.BLOCK) {
                if(!(block instanceof FurnitureBase)) {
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

            for(var set : FurnitureSet.allSets()) {
                for(var entry : set.entries().values()) {
                    if(entry instanceof FurnitureEntry.Sign sign) {
                        event.modify(BlockEntityTypes.SIGN, sign.standingBlock().value(), sign.wallBlock().value());
                    } else if(entry instanceof FurnitureEntry.HangingSign hangingSign) {
                        event.modify(BlockEntityTypes.HANGING_SIGN, hangingSign.ceilingBlock().value(), hangingSign.wallBlock().value());
                    }
                }
            }
        });
    }
}
