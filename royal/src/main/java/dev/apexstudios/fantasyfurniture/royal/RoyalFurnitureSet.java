package dev.apexstudios.fantasyfurniture.royal;

import dev.apexstudios.fantasyfurniture.registry.FurnitureBundles;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKeys;
import dev.apexstudios.fantasyfurniture.registry.FurnitureSet;
import dev.apexstudios.fantasyfurniture.registry.dye.DyeSchemes;
import dev.apexstudios.registree.api.Registree;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(RoyalFurnitureSet.ID)
public class RoyalFurnitureSet {
    public static final String ID = "fantasyfurniture_royal";
    public static final Registree REGISTREE = Registree.create(ID);
    public static final WoodType WOOD_TYPE = new WoodType("royal", BlockSetType.STONE);

    public static final FurnitureSet FURNITURE_SET = FurnitureSet.builder("royal")
            .prefixId(false)
            .withDyeScheme(DyeSchemes.blockState(EnumProperty.create("color", DyeColor.class)))
            // .withDyeScheme(DyeSchemes.PER_BLOCK)
            .overrideDyeScheme(FurnitureKeys.BRICKS, null)
            .overrideDyeScheme(FurnitureKeys.PAINTING_SMALL, null)
            .overrideDyeScheme(FurnitureKeys.PAINTING_WIDE, null)
            .overrideDyeScheme(FurnitureKeys.FLOOR_LIGHT, null)
            .overrideDyeScheme(FurnitureKeys.CHANDELIER, null)
            .overrideDyeScheme(FurnitureKeys.WALL_LIGHT, null)
            .overrideDyeScheme(FurnitureKeys.STAIRS, null)
            .overrideDyeScheme(FurnitureKeys.SLAB, null)
            .overrideDyeScheme(FurnitureKeys.FENCE, null)
            .overrideDyeScheme(FurnitureKeys.FENCE_GATE, null)
            .overrideDyeScheme(FurnitureKeys.TRAPDOOR, null)
            .overrideDyeScheme(FurnitureKeys.PRESSURE_PLATE, null)
            .overrideDyeScheme(FurnitureKeys.SIGN, null)
            .overrideDyeScheme(FurnitureKeys.HANGING_SIGN, null)
            .withBundle(FurnitureBundles.CORE)
            .withBundle(FurnitureBundles.WOOL_SET)
            .withBundle(FurnitureBundles.baseBricks(WOOD_TYPE).build())
            .build(REGISTREE);

    public RoyalFurnitureSet(IEventBus modBus) {
        REGISTREE.register(modBus);
    }
}
