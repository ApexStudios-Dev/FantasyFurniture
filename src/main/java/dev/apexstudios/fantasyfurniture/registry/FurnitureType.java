package dev.apexstudios.fantasyfurniture.registry;

import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.registree.api.Registree;
import java.util.function.Function;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

@FunctionalInterface
public interface FurnitureType<TBlock extends Block & IFurnitureBlock> {
    FurnitureEntry<TBlock> register(
            Registree registree,
            FurnitureRegistrationContext context,
            FurnitureKey<TBlock> key,
            Function<BlockBehaviour.Properties, BlockBehaviour.Properties> blockProperties,
            Function<Item.Properties, Item.Properties> itemProperties
    );
}
