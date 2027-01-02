package dev.apexstudios.fantasyfurniture.set;

import java.util.List;
import net.minecraft.references.BlockItemId;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

public interface FurnitureEntry {
    DeferredBlock<? extends Block> primaryBlock();

    DeferredItem<? extends Item> primaryItem();

    BlockItemId blockItemId();

    default List<DeferredBlock<? extends Block>> blocks() {
        return List.of(primaryBlock());
    }

    default List<DeferredItem<? extends Item>> items() {
        return List.of(primaryItem());
    }

    record Simple<TBlock extends Block>(
            DeferredBlock<TBlock> primaryBlock,
            DeferredItem<? extends BlockItem> primaryItem,
            BlockItemId blockItemId
    ) implements FurnitureEntry {
        public Simple(DeferredBlock<TBlock> primaryBlock, DeferredItem<? extends BlockItem> primaryItem) {
            this(primaryBlock, primaryItem, new BlockItemId(primaryBlock.key(), primaryItem.key()));
        }
    }

    record Sign(
            DeferredBlock<StandingSignBlock> standingBlock,
            DeferredBlock<WallSignBlock> wallBlock,
            DeferredItem<StandingAndWallBlockItem> item,
            BlockItemId blockItemId
    ) implements FurnitureEntry {
        public Sign(
                DeferredBlock<StandingSignBlock> standingBlock,
                DeferredBlock<WallSignBlock> wallBlock,
                DeferredItem<StandingAndWallBlockItem> item
        ) {
            this(standingBlock, wallBlock, item, new BlockItemId(standingBlock.key(), item.key()));
        }

        @Override
        public DeferredBlock<StandingSignBlock> primaryBlock() {
            return standingBlock;
        }

        @Override
        public DeferredItem<StandingAndWallBlockItem> primaryItem() {
            return item;
        }

        @Override
        public List<DeferredBlock<? extends Block>> blocks() {
            return List.of(standingBlock, wallBlock);
        }
    }

    record HangingSign(
            DeferredBlock<CeilingHangingSignBlock> ceilingBlock,
            DeferredBlock<WallHangingSignBlock> wallBlock,
            DeferredItem<HangingSignItem> item,
            BlockItemId blockItemId
    ) implements FurnitureEntry {
        public HangingSign(
                DeferredBlock<CeilingHangingSignBlock> ceilingBlock,
                DeferredBlock<WallHangingSignBlock> wallBlock,
                DeferredItem<HangingSignItem> item
        ) {
            this(ceilingBlock, wallBlock, item, new BlockItemId(ceilingBlock.key(), item.key()));
        }

        @Override
        public DeferredBlock<CeilingHangingSignBlock> primaryBlock() {
            return ceilingBlock;
        }

        @Override
        public DeferredItem<HangingSignItem> primaryItem() {
            return item;
        }

        @Override
        public List<DeferredBlock<? extends Block>> blocks() {
            return List.of(ceilingBlock, wallBlock);
        }
    }
}
