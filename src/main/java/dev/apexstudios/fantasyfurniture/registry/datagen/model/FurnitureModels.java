package dev.apexstudios.fantasyfurniture.registry.datagen.model;

import com.mojang.math.Transformation;
import dev.apexstudios.apexcore.api.multiblock.IMultiBlock;
import dev.apexstudios.fantasyfurniture.block.CarpetFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.CeilingHangingSignFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.FenceFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.FenceGateFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.PressurePlateFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.SlabFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.StairFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.StandingSignFurnitureBlock;
import dev.apexstudios.fantasyfurniture.client.model.SplitModelBuilder;
import dev.apexstudios.fantasyfurniture.registry.FurnitureEntry;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKey;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKeys;
import dev.apexstudios.fantasyfurniture.registry.datagen.FurnitureDatagenHandler;
import java.util.ArrayList;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.template.ExtendedModelTemplateBuilder;
import org.joml.Vector3f;

public interface FurnitureModels {
    static Identifier path(FurnitureDatagenHandler.Entry<?> entry, FurnitureKey<?> source) {
        var prefix = "block/";

        if(entry.variant() != null) {
            prefix += entry.variant() + '/';
        }

        return entry.entry().blockId().identifier().withPath(prefix + source.name());
    }

    static Identifier path(FurnitureDatagenHandler.Entry<?> entry) {
        return path(entry, entry.entry().key());
    }

    static void itemModel(ModelProviderContext context, FurnitureDatagenHandler.Entry<?> entry, Identifier modelId) {
        var item = entry.entry().item().value();

        if(entry.color() == null) {
            context.itemModels().itemModelOutput.accept(
                    item,
                    ItemModelUtils.plainModel(modelId)
            );
        } else {
            context.itemModels().itemModelOutput.accept(
                    item,
                    ItemModelUtils.tintedModel(
                            modelId,
                            ItemModelUtils.constantTint(CommonColors.TEXTURE_TINT_COLORS.pick(entry.color()))
                    )
            );
        }
    }

    static <TBlock extends Block & IFurnitureBlock> FurnitureDatagenHandler.Action<ModelProviderContext, TBlock> customSimpleModel() {
        return (context, entry) -> {
            var block = entry.entry().block().value();
            context.blockModels().blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, BlockModelGenerators.plainVariant(path(entry))));
            itemModel(context, entry, ModelLocationUtils.getModelLocation(block));
        };
    }

    static <TBlock extends Block & IFurnitureBlock> FurnitureDatagenHandler.Action<ModelProviderContext, TBlock> customHorizontalModel() {
        return (context, entry) -> {
            var block = entry.entry().block().value();
            MultiVariant model = BlockModelGenerators.plainVariant(path(entry));
            context.blockModels().blockStateOutput.accept(MultiVariantGenerator.dispatch(block, model).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
            itemModel(context, entry, ModelLocationUtils.getModelLocation(block));
        };
    }

    static <TBlock extends Block & IFurnitureBlock> FurnitureDatagenHandler.Action<ModelProviderContext, TBlock> texturedCubeAll() {
        return (context, entry) -> {
            var block = entry.entry().block().value();
            var mapping = TextureMapping.cube(new Material(path(entry)));
            var modelId = ModelTemplates.CUBE_ALL.create(block, mapping, context.blockModels().modelOutput);
            context.blockModels().blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, BlockModelGenerators.plainVariant(modelId)));
            itemModel(context, entry, modelId);
        };
    }

    static <TBlock extends Block & IFurnitureBlock & IMultiBlock>FurnitureDatagenHandler.Action<ModelProviderContext, TBlock> multiBlock() {
        return (context, entry) -> {
            var block = entry.entry().block().value();
            var multiBlock = block.multiBlockInfo();

            var modelPath = ModelLocationUtils.getModelLocation(block);
            var itemModels = new ArrayList<ItemModel.Unbaked>();

            var blockState = MultiVariantGenerator.dispatch(block)
                    .with(PropertyDispatch.initial(multiBlock.property()).generate(i -> {
                        var local = multiBlock.get(i);
                        var model = ExtendedModelTemplateBuilder.builder()
                                .customLoader(SplitModelBuilder::new, split -> split.masterModel(modelPath).offset(local))
                                .build();

                        var sectionPath = model.create(
                                modelPath.withSuffix("_" + i),
                                new TextureMapping(),
                                context.blockModels().modelOutput
                        );

                        itemModels.add(ItemModelUtils.plainModel(sectionPath, new Transformation(
                                new Vector3f(local),
                                null,
                                null,
                                null
                        )));

                        return BlockModelGenerators.plainVariant(sectionPath);
                    }));

            context.blockModels().blockStateOutput.accept(blockState);

            context.itemModels().itemModelOutput.accept(
                    entry.entry().item().value(),
                    ItemModelUtils.composite(itemModels.toArray(ItemModel.Unbaked[]::new))
            );
        };
    }

    static FurnitureDatagenHandler.Action<ModelProviderContext, StairFurnitureBlock> stairs(FurnitureKey<?> baseBlock) {
        return (context, entry) -> {
            var block = entry.entry().block().value();
            var mapping = TextureMapping.cube(new Material(path(entry, baseBlock)));
            var inner = ModelTemplates.STAIRS_INNER.create(block, mapping, context.blockModels().modelOutput);
            var straight = ModelTemplates.STAIRS_STRAIGHT.create(block, mapping, context.blockModels().modelOutput);
            var outer = ModelTemplates.STAIRS_OUTER.create(block, mapping, context.blockModels().modelOutput);

            context.blockModels().blockStateOutput.accept(BlockModelGenerators.createStairs(
                    block,
                    BlockModelGenerators.plainVariant(inner),
                    BlockModelGenerators.plainVariant(straight),
                    BlockModelGenerators.plainVariant(outer)
            ));

            itemModel(context, entry, straight);
        };
    }

    static FurnitureDatagenHandler.Action<ModelProviderContext, SlabFurnitureBlock> slab(FurnitureKey<?> fullBlock) {
        return (context, entry) -> {
            var block = entry.entry().block().value();
            var fullBlockModel = path(entry, fullBlock);
            var mapping = TextureMapping.cube(new Material(fullBlockModel));
            var bottom = ModelTemplates.SLAB_BOTTOM.create(block, mapping, context.blockModels().modelOutput);
            var top = ModelTemplates.SLAB_TOP.create(block, mapping, context.blockModels().modelOutput);

            context.blockModels().blockStateOutput.accept(BlockModelGenerators.createSlab(
                    block,
                    BlockModelGenerators.plainVariant(bottom),
                    BlockModelGenerators.plainVariant(top),
                    BlockModelGenerators.plainVariant(fullBlockModel)
            ));

            itemModel(context, entry, bottom);
        };
    }

    static FurnitureDatagenHandler.Action<ModelProviderContext, FenceFurnitureBlock> fence(FurnitureKey<?> baseBlock) {
        return (context, entry) -> {
            var block = entry.entry().block().value();
            var mapping = TextureMapping.cube(new Material(path(entry, baseBlock)));
            var post = ModelTemplates.FENCE_POST.create(block, mapping, context.blockModels().modelOutput);
            var side = ModelTemplates.FENCE_SIDE.create(block, mapping, context.blockModels().modelOutput);
            var inventory = ModelTemplates.FENCE_INVENTORY.create(block, mapping, context.blockModels().modelOutput);

            context.blockModels().blockStateOutput.accept(BlockModelGenerators.createFence(
                    block,
                    BlockModelGenerators.plainVariant(post),
                    BlockModelGenerators.plainVariant(side)
            ));

            itemModel(context, entry, inventory);
        };
    }

    static FurnitureDatagenHandler.Action<ModelProviderContext, FenceGateFurnitureBlock> fenceGate(FurnitureKey<?> baseBlock) {
        return (context, entry) -> {
            var block = entry.entry().block().value();
            var mapping = TextureMapping.cube(new Material(path(entry, baseBlock)));
            var open = ModelTemplates.FENCE_GATE_OPEN.create(block, mapping, context.blockModels().modelOutput);
            var closed = ModelTemplates.FENCE_GATE_CLOSED.create(block, mapping, context.blockModels().modelOutput);
            var wallOpen = ModelTemplates.FENCE_GATE_WALL_OPEN.create(block, mapping, context.blockModels().modelOutput);
            var wallClosed = ModelTemplates.FENCE_GATE_WALL_CLOSED.create(block, mapping, context.blockModels().modelOutput);

            context.blockModels().blockStateOutput.accept(BlockModelGenerators.createFenceGate(
                    block,
                    BlockModelGenerators.plainVariant(open),
                    BlockModelGenerators.plainVariant(closed),
                    BlockModelGenerators.plainVariant(wallOpen),
                    BlockModelGenerators.plainVariant(wallClosed),
                    true
            ));

            itemModel(context, entry, closed);
        };
    }

    static FurnitureDatagenHandler.Action<ModelProviderContext, PressurePlateFurnitureBlock> pressurePlate(FurnitureKey<?> baseBlock) {
        return (context, entry) -> {
            var block = entry.entry().block().value();
            var mapping = TextureMapping.cube(new Material(path(entry, baseBlock)));
            var up = ModelTemplates.PRESSURE_PLATE_UP.create(block, mapping, context.blockModels().modelOutput);
            var down = ModelTemplates.PRESSURE_PLATE_DOWN.create(block, mapping, context.blockModels().modelOutput);

            context.blockModels().blockStateOutput.accept(BlockModelGenerators.createPressurePlate(
                    block,
                    BlockModelGenerators.plainVariant(up),
                    BlockModelGenerators.plainVariant(down)
            ));

            itemModel(context, entry, up);
        };
    }

    static FurnitureDatagenHandler.Action<ModelProviderContext, StandingSignFurnitureBlock> sign(FurnitureKey<?> baseBlock) {
        return (context, entry) -> {
            var block = entry.entry().block().value();
            var wallBlock = ((FurnitureEntry.StandingSign) entry.entry()).wallBlock().value();
            var path = path(entry);

            var mapping = new TextureMapping()
                    .put(TextureSlot.ALL, new Material(path))
                    .put(TextureSlot.PARTICLE, new Material(path(entry, baseBlock)));

            var standingRot0 = ModelTemplates.SIGN_ROT_0.create(path.withSuffix("_rot_0"), mapping, context.blockModels().modelOutput);
            var standingRot1 = ModelTemplates.SIGN_ROT_1.create(path.withSuffix("_rot_1"), mapping, context.blockModels().modelOutput);
            var standingRot2 = ModelTemplates.SIGN_ROT_2.create(path.withSuffix("_rot_2"), mapping, context.blockModels().modelOutput);
            var standingRot3 = ModelTemplates.SIGN_ROT_3.create(path.withSuffix("_rot_3"), mapping, context.blockModels().modelOutput);
            var wall = ModelTemplates.WALL_SIGN.create(wallBlock, mapping, context.blockModels().modelOutput);

            context.blockModels().blockStateOutput.accept(BlockModelGenerators.createSign(
                    block,
                    BlockModelGenerators.plainVariant(standingRot0),
                    BlockModelGenerators.plainVariant(standingRot1),
                    BlockModelGenerators.plainVariant(standingRot2),
                    BlockModelGenerators.plainVariant(standingRot3)
            ));

            context.blockModels().blockStateOutput.accept(MultiVariantGenerator.dispatch(
                    wallBlock,
                    BlockModelGenerators.plainVariant(wall)
            ).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING_ALT));

            context.blockModels().registerSimpleFlatItemModel(entry.entry().item().value());
        };
    }

    static FurnitureDatagenHandler.Action<ModelProviderContext, CeilingHangingSignFurnitureBlock> hangingSign(FurnitureKey<?> baseBlock) {
        return (context, entry) -> {
            var block = entry.entry().block().value();
            var wallBlock = ((FurnitureEntry.HangingSign) entry.entry()).wallBlock().value();
            var path = path(entry);

            var mapping = new TextureMapping()
                    .put(TextureSlot.ALL, new Material(path))
                    .put(TextureSlot.PARTICLE, new Material(path(entry, baseBlock)));

            var hangingRot0 = ModelTemplates.HANGING_SIGN_ROT_0.create(path.withSuffix("_rot_0"), mapping, context.blockModels().modelOutput);
            var hangingRot1 = ModelTemplates.HANGING_SIGN_ROT_1.create(path.withSuffix("_rot_1"), mapping, context.blockModels().modelOutput);
            var hangingRot2 = ModelTemplates.HANGING_SIGN_ROT_2.create(path.withSuffix("_rot_2"), mapping, context.blockModels().modelOutput);
            var hangingRot3 = ModelTemplates.HANGING_SIGN_ROT_3.create(path.withSuffix("_rot_3"), mapping, context.blockModels().modelOutput);
            var attachedRot0 = ModelTemplates.ATTACHED_HANGING_SIGN_ROT_0.create(path.withSuffix("_attached_rot_0"), mapping, context.blockModels().modelOutput);
            var attachedRot1 = ModelTemplates.ATTACHED_HANGING_SIGN_ROT_1.create(path.withSuffix("_attached_rot_1"), mapping, context.blockModels().modelOutput);
            var attachedRot2 = ModelTemplates.ATTACHED_HANGING_SIGN_ROT_2.create(path.withSuffix("_attached_rot_2"), mapping, context.blockModels().modelOutput);
            var attachedRot3 = ModelTemplates.ATTACHED_HANGING_SIGN_ROT_3.create(path.withSuffix("_attached_rot_3"), mapping, context.blockModels().modelOutput);
            var wall = ModelTemplates.WALL_HANGING_SIGN.create(wallBlock, mapping, context.blockModels().modelOutput);

            context.blockModels().blockStateOutput.accept(BlockModelGenerators.createHangingSign(
                    block,
                    BlockModelGenerators.plainVariant(hangingRot0),
                    BlockModelGenerators.plainVariant(hangingRot1),
                    BlockModelGenerators.plainVariant(hangingRot2),
                    BlockModelGenerators.plainVariant(hangingRot3),
                    BlockModelGenerators.plainVariant(attachedRot0),
                    BlockModelGenerators.plainVariant(attachedRot1),
                    BlockModelGenerators.plainVariant(attachedRot2),
                    BlockModelGenerators.plainVariant(attachedRot3)
            ));

            context.blockModels().blockStateOutput.accept(MultiVariantGenerator.dispatch(
                    wallBlock,
                    BlockModelGenerators.plainVariant(wall)
            ).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING_ALT));

            context.blockModels().registerSimpleFlatItemModel(entry.entry().item().value());
        };
    }

    static FurnitureDatagenHandler.Action<ModelProviderContext, CarpetFurnitureBlock> carpet(FurnitureKey<?> baseBlock) {
        return (context, entry) -> {
            var block = entry.entry().block().value();
            var mapping = TextureMapping.wool(new Material(path(entry, baseBlock)));
            var modelId = ModelTemplates.CARPET.create(block, mapping, context.blockModels().modelOutput);

            context.blockModels().blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(
                    block,
                    BlockModelGenerators.plainVariant(modelId)
            ));

            itemModel(context, entry, modelId);
        };
    }

    static FurnitureDatagenHandler.Builder<ModelProviderContext, ?> registerDefaults(FurnitureDatagenHandler.Builder<ModelProviderContext, ?> models) {
        return models.addAction(FurnitureKeys.CHAIR, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.STOOL, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.BENCH, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.SOFA, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.CUSHION, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.BED_SINGLE, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.BED_DOUBLE, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.TABLE, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.DESK, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.COUNTER, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.SHELF, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.CHEST, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.DRAWER, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.DRESSER, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.BOOKSHELF, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.WARDROBE, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.LOCKBOX, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.OVEN, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.CHANDELIER, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.FLOOR_LIGHT, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.WALL_LIGHT, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.DOOR_SINGLE, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.DOOR_DOUBLE, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.PAINTING_SMALL, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.PAINTING_WIDE, FurnitureModels.customSimpleModel())
                .addAction(FurnitureKeys.PLANKS, FurnitureModels.texturedCubeAll())
                .addAction(FurnitureKeys.BRICKS, FurnitureModels.texturedCubeAll())
                .addAction(FurnitureKeys.STAIRS, FurnitureModels.stairs(FurnitureKeys.PLANKS))
                .addAction(FurnitureKeys.SLAB, FurnitureModels.slab(FurnitureKeys.PLANKS))
                .addAction(FurnitureKeys.FENCE, FurnitureModels.fence(FurnitureKeys.PLANKS))
                .addAction(FurnitureKeys.FENCE_GATE, FurnitureModels.fenceGate(FurnitureKeys.PLANKS))
                .addAction(FurnitureKeys.PRESSURE_PLATE, FurnitureModels.pressurePlate(FurnitureKeys.PLANKS))
                .addAction(FurnitureKeys.TRAPDOOR, FurnitureModels.customHorizontalModel())
                .addAction(FurnitureKeys.SIGN, FurnitureModels.sign(FurnitureKeys.PLANKS))
                .addAction(FurnitureKeys.HANGING_SIGN, FurnitureModels.hangingSign(FurnitureKeys.PLANKS))
                .addAction(FurnitureKeys.WOOL, FurnitureModels.texturedCubeAll())
                .addAction(FurnitureKeys.CARPET, FurnitureModels.carpet(FurnitureKeys.WOOL));
    }
}
