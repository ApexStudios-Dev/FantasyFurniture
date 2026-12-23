package dev.apexstudios.fantasyfurniture.registry;

import dev.apexstudios.fantasyfurniture.block.CeilingHangingSignFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.StandingSignFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.WallHangingSignFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.WallSignFurnitureBlock;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SignBlock;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

public interface FurnitureEntry<TBlock extends Block & IFurnitureBlock> {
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

    interface Sign<TBlock extends SignBlock & IFurnitureBlock, TWall extends SignBlock & IFurnitureBlock> extends FurnitureEntry<TBlock> {
        DeferredBlock<TWall> wallBlock();

        default ResourceKey<Block> wallBlockId() {
            return wallBlock().key();
        }
    }

    record Simple<TBlock extends Block & IFurnitureBlock>(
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
            FurnitureKey<StandingSignFurnitureBlock> key,
            BlockItemId blockItemId,
            DeferredBlock<StandingSignFurnitureBlock> block,
            DeferredBlock<WallSignFurnitureBlock> wallBlock,
            DeferredItem<StandingAndWallBlockItem> item
    ) implements Sign<StandingSignFurnitureBlock, WallSignFurnitureBlock> {
        public StandingSign(FurnitureKey<StandingSignFurnitureBlock> key, DeferredBlock<StandingSignFurnitureBlock> block, DeferredBlock<WallSignFurnitureBlock> wallBlock, DeferredItem<StandingAndWallBlockItem> item) {
            this(key, new BlockItemId(block.key(), item.key()), block, wallBlock, item);
        }
    }

    record HangingSign(
            FurnitureKey<CeilingHangingSignFurnitureBlock> key,
            BlockItemId blockItemId,
            DeferredBlock<CeilingHangingSignFurnitureBlock> block,
            DeferredBlock<WallHangingSignFurnitureBlock> wallBlock,
            DeferredItem<HangingSignItem> item
    ) implements Sign<CeilingHangingSignFurnitureBlock, WallHangingSignFurnitureBlock> {
        public HangingSign(FurnitureKey<CeilingHangingSignFurnitureBlock> key, DeferredBlock<CeilingHangingSignFurnitureBlock> block, DeferredBlock<WallHangingSignFurnitureBlock> wallBlock, DeferredItem<HangingSignItem> item) {
            this(key, new BlockItemId(block.key(), item.key()), block, wallBlock, item);
        }
    }
}
