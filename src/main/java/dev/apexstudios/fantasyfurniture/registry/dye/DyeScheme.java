package dev.apexstudios.fantasyfurniture.registry.dye;

import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKey;
import dev.apexstudios.fantasyfurniture.registry.FurnitureRegistrationContext;
import dev.apexstudios.fantasyfurniture.registry.FurnitureType;
import dev.apexstudios.registree.api.Registree;
import java.util.function.Function;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

@FunctionalInterface
public interface DyeScheme {
    <TBlock extends Block & IFurnitureBlock> DyeableFurniture<TBlock> register(
            Registree registree,
            FurnitureRegistrationContext context,
            FurnitureKey<TBlock> key,
            FurnitureType<TBlock> type,
            Function<BlockBehaviour.Properties, BlockBehaviour.Properties> blockProperties,
            Function<Item.Properties, Item.Properties> itemProperties
    );
}
