package dev.apexstudios.fantasyfurniture;

import net.minecraft.tags.BlockItemTagId;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public interface FurnitureTags {
    interface Blocks {
        TagKey<Block> FURNITURE = BlockItems.FURNITURE.block();
    }

    interface Items {
        TagKey<Item> FURNITURE = BlockItems.FURNITURE.item();
    }

    interface BlockItems {
        BlockItemTagId FURNITURE = mod("furniture");

        private static BlockItemTagId mod(String path) {
            var tagId = FantasyFurniture.REGISTREE.identifier(path);
            return BlockItemTagId.create(tagId, tagId);
        }
    }
}
