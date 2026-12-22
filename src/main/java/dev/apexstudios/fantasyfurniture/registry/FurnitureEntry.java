package dev.apexstudios.fantasyfurniture.registry;

import net.minecraft.references.BlockItemId;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

public interface FurnitureEntry<TBlock extends Block> {
    FurnitureKey<TBlock> key();

    BlockItemId blockItemId();

    DeferredBlock<TBlock> block();

    DeferredItem<? extends Item> item();

    default ResourceKey<Block> blockId() {
        return blockItemId().block();
    }

    default ResourceKey<Item> itemId() {
        return blockItemId().item();
    }

    interface Sign<TBlock extends SignBlock, TWall extends SignBlock> extends FurnitureEntry<TBlock> {
        DeferredBlock<TWall> wallBlock();

        default ResourceKey<Block> wallBlockId() {
            return wallBlock().key();
        }
    }

    record Simple<TBlock extends Block>(
            FurnitureKey<TBlock> key,
            BlockItemId blockItemId,
            DeferredBlock<TBlock> block,
            DeferredItem<? extends Item> item
    ) implements FurnitureEntry<TBlock> {
        public Simple(FurnitureKey<TBlock> key, DeferredBlock<TBlock> block, DeferredItem<? extends Item> item) {
            this(key, new BlockItemId(block.key(), item.key()), block, item);
        }
    }

    record StandingSign(
            FurnitureKey<StandingSignBlock> key,
            BlockItemId blockItemId,
            DeferredBlock<StandingSignBlock> block,
            DeferredBlock<WallSignBlock> wallBlock,
            DeferredItem<StandingAndWallBlockItem> item
    ) implements Sign<StandingSignBlock, WallSignBlock> {
        public StandingSign(FurnitureKey<StandingSignBlock> key, DeferredBlock<StandingSignBlock> block, DeferredBlock<WallSignBlock> wallBlock, DeferredItem<StandingAndWallBlockItem> item) {
            this(key, new BlockItemId(block.key(), item.key()), block, wallBlock, item);
        }
    }

    record HangingSign(
            FurnitureKey<CeilingHangingSignBlock> key,
            BlockItemId blockItemId,
            DeferredBlock<CeilingHangingSignBlock> block,
            DeferredBlock<WallHangingSignBlock> wallBlock,
            DeferredItem<HangingSignItem> item
    ) implements Sign<CeilingHangingSignBlock, WallHangingSignBlock> {
        public HangingSign(FurnitureKey<CeilingHangingSignBlock> key, DeferredBlock<CeilingHangingSignBlock> block, DeferredBlock<WallHangingSignBlock> wallBlock, DeferredItem<HangingSignItem> item) {
            this(key, new BlockItemId(block.key(), item.key()), block, wallBlock, item);
        }
    }
}
