package dev.apexstudios.fantasyfurniture.registry.datagen.model;

import dev.apexstudios.fantasyfurniture.block.CarpetFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.CeilingHangingSignFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.FenceFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.FenceGateFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.IFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.PressurePlateFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.SlabFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.StairFurnitureBlock;
import dev.apexstudios.fantasyfurniture.block.StandingSignFurnitureBlock;
import dev.apexstudios.fantasyfurniture.registry.FurnitureEntry;
import dev.apexstudios.fantasyfurniture.registry.FurnitureKey;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

public interface FurnitureModels {
    static Identifier path(@Nullable String variant, FurnitureEntry<?> entry, FurnitureKey<?> source) {
        var prefix = "block/";

        if(variant != null) {
            prefix += variant + '/';
        }

        return entry.blockId().identifier().withPath(prefix + source.name());
    }

    static Identifier path(@Nullable String variant, FurnitureEntry<?> entry) {
        return path(variant, entry, entry.key());
    }

    static void itemModel(@Nullable DyeColor color, FurnitureEntry<?> entry, Identifier modelId, ItemModelGenerators itemModels) {
        var item = entry.item().value();

        if(color == null) {
            itemModels.itemModelOutput.accept(
                    item,
                    ItemModelUtils.plainModel(modelId)
            );
        } else {
            itemModels.itemModelOutput.accept(
                    item,
                    ItemModelUtils.tintedModel(
                            modelId,
                            ItemModelUtils.constantTint(CommonColors.TEXTURE_TINT_COLORS.pick(color))
                    )
            );
        }
    }

    static <TBlock extends Block & IFurnitureBlock> FurnitureBlockModelHandler<TBlock> customSimpleModel() {
        return (blockModels, itemModels, variant, color, entry) -> {
            var block = entry.block().value();
            var modelId = path(variant, entry);

            blockModels.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, BlockModelGenerators.plainVariant(modelId)));
            itemModel(color, entry, ModelLocationUtils.getModelLocation(block), itemModels);
        };
    }

    static <TBlock extends Block & IFurnitureBlock> FurnitureBlockModelHandler<TBlock> customHorizontalModel() {
        return (blockModels, itemModels, variant, color, entry) -> {
            var block = entry.block().value();
            var modelId = path(variant, entry);

            MultiVariant model = BlockModelGenerators.plainVariant(modelId);
            blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, model).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
            itemModel(color, entry, ModelLocationUtils.getModelLocation(block), itemModels);
        };
    }

    static <TBlock extends Block & IFurnitureBlock> FurnitureBlockModelHandler<TBlock> texturedCubeAll() {
        return (blockModels, itemModels, variant, color, entry) -> {
            var block = entry.block().value();
            var mapping = TextureMapping.cube(new Material(path(variant, entry)));
            var modelId = ModelTemplates.CUBE_ALL.create(block, mapping, blockModels.modelOutput);
            blockModels.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, BlockModelGenerators.plainVariant(modelId)));
            itemModel(color, entry, modelId, itemModels);
        };
    }

    static FurnitureBlockModelHandler<StairFurnitureBlock> stairs(FurnitureKey<?> baseBlock) {
        return (blockModels, itemModels, variant, color, entry) -> {
            var block = entry.block().value();
            var mapping = TextureMapping.cube(new Material(path(variant, entry, baseBlock)));
            var inner = ModelTemplates.STAIRS_INNER.create(block, mapping, blockModels.modelOutput);
            var straight = ModelTemplates.STAIRS_STRAIGHT.create(block, mapping, blockModels.modelOutput);
            var outer = ModelTemplates.STAIRS_OUTER.create(block, mapping, blockModels.modelOutput);

            blockModels.blockStateOutput.accept(BlockModelGenerators.createStairs(
                    block,
                    BlockModelGenerators.plainVariant(inner),
                    BlockModelGenerators.plainVariant(straight),
                    BlockModelGenerators.plainVariant(outer)
            ));

            itemModel(color, entry, straight, itemModels);
        };
    }

    static FurnitureBlockModelHandler<SlabFurnitureBlock> slab(FurnitureKey<?> fullBlock) {
        return (blockModels, itemModels, variant, color, entry) -> {
            var block = entry.block().value();
            var fullBlockModel = path(variant, entry, fullBlock);
            var mapping = TextureMapping.cube(new Material(fullBlockModel));
            var bottom = ModelTemplates.SLAB_BOTTOM.create(block, mapping, blockModels.modelOutput);
            var top = ModelTemplates.SLAB_TOP.create(block, mapping, blockModels.modelOutput);

            blockModels.blockStateOutput.accept(BlockModelGenerators.createSlab(
                    block,
                    BlockModelGenerators.plainVariant(bottom),
                    BlockModelGenerators.plainVariant(top),
                    BlockModelGenerators.plainVariant(fullBlockModel)
            ));

            itemModel(color, entry, bottom, itemModels);
        };
    }

    static FurnitureBlockModelHandler<FenceFurnitureBlock> fence(FurnitureKey<?> baseBlock) {
        return (blockModels, itemModels, variant, color, entry) -> {
            var block = entry.block().value();
            var mapping = TextureMapping.cube(new Material(path(variant, entry, baseBlock)));
            var post = ModelTemplates.FENCE_POST.create(block, mapping, blockModels.modelOutput);
            var side = ModelTemplates.FENCE_SIDE.create(block, mapping, blockModels.modelOutput);
            var inventory = ModelTemplates.FENCE_INVENTORY.create(block, mapping, blockModels.modelOutput);

            blockModels.blockStateOutput.accept(BlockModelGenerators.createFence(
                    block,
                    BlockModelGenerators.plainVariant(post),
                    BlockModelGenerators.plainVariant(side)
            ));

            itemModel(color, entry, inventory, itemModels);
        };
    }

    static FurnitureBlockModelHandler<FenceGateFurnitureBlock> fenceGate(FurnitureKey<?> baseBlock) {
        return (blockModels, itemModels, variant, color, entry) -> {
            var block = entry.block().value();
            var mapping = TextureMapping.cube(new Material(path(variant, entry, baseBlock)));
            var open = ModelTemplates.FENCE_GATE_OPEN.create(block, mapping, blockModels.modelOutput);
            var closed = ModelTemplates.FENCE_GATE_CLOSED.create(block, mapping, blockModels.modelOutput);
            var wallOpen = ModelTemplates.FENCE_GATE_WALL_OPEN.create(block, mapping, blockModels.modelOutput);
            var wallClosed = ModelTemplates.FENCE_GATE_WALL_CLOSED.create(block, mapping, blockModels.modelOutput);

            blockModels.blockStateOutput.accept(BlockModelGenerators.createFenceGate(
                    block,
                    BlockModelGenerators.plainVariant(open),
                    BlockModelGenerators.plainVariant(closed),
                    BlockModelGenerators.plainVariant(wallOpen),
                    BlockModelGenerators.plainVariant(wallClosed),
                    true
            ));

            itemModel(color, entry, closed, itemModels);
        };
    }

    static FurnitureBlockModelHandler<PressurePlateFurnitureBlock> pressurePlate(FurnitureKey<?> baseBlock) {
        return (blockModels, itemModels, variant, color, entry) -> {
            var block = entry.block().value();
            var mapping = TextureMapping.cube(new Material(path(variant, entry, baseBlock)));
            var up = ModelTemplates.PRESSURE_PLATE_UP.create(block, mapping, blockModels.modelOutput);
            var down = ModelTemplates.PRESSURE_PLATE_DOWN.create(block, mapping, blockModels.modelOutput);

            blockModels.blockStateOutput.accept(BlockModelGenerators.createPressurePlate(
                    block,
                    BlockModelGenerators.plainVariant(up),
                    BlockModelGenerators.plainVariant(down)
            ));

            itemModel(color, entry, up, itemModels);
        };
    }

    static FurnitureBlockModelHandler<StandingSignFurnitureBlock> sign(FurnitureKey<?> baseBlock) {
        return (blockModels, _, variant, _, entry) -> {
            var block = entry.block().value();
            var wallBlock = ((FurnitureEntry.StandingSign) entry).wallBlock().value();
            var path = path(variant, entry);

            var mapping = new TextureMapping()
                    .put(TextureSlot.ALL, new Material(path))
                    .put(TextureSlot.PARTICLE, new Material(path(variant, entry, baseBlock)));

            var standingRot0 = ModelTemplates.SIGN_ROT_0.create(path.withSuffix("_rot_0"), mapping, blockModels.modelOutput);
            var standingRot1 = ModelTemplates.SIGN_ROT_1.create(path.withSuffix("_rot_1"), mapping, blockModels.modelOutput);
            var standingRot2 = ModelTemplates.SIGN_ROT_2.create(path.withSuffix("_rot_2"), mapping, blockModels.modelOutput);
            var standingRot3 = ModelTemplates.SIGN_ROT_3.create(path.withSuffix("_rot_3"), mapping, blockModels.modelOutput);
            var wall = ModelTemplates.WALL_SIGN.create(wallBlock, mapping, blockModels.modelOutput);

            blockModels.blockStateOutput.accept(BlockModelGenerators.createSign(
                    block,
                    BlockModelGenerators.plainVariant(standingRot0),
                    BlockModelGenerators.plainVariant(standingRot1),
                    BlockModelGenerators.plainVariant(standingRot2),
                    BlockModelGenerators.plainVariant(standingRot3)
            ));

            blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(
                    wallBlock,
                    BlockModelGenerators.plainVariant(wall)
            ).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING_ALT));

            blockModels.registerSimpleFlatItemModel(entry.item().value());
        };
    }

    static FurnitureBlockModelHandler<CeilingHangingSignFurnitureBlock> hangingSign(FurnitureKey<?> baseBlock) {
        return (blockModels, _, variant, _, entry) -> {
            var block = entry.block().value();
            var wallBlock = ((FurnitureEntry.HangingSign) entry).wallBlock().value();
            var path = path(variant, entry);

            var mapping = new TextureMapping()
                    .put(TextureSlot.ALL, new Material(path))
                    .put(TextureSlot.PARTICLE, new Material(path(variant, entry, baseBlock)));

            var hangingRot0 = ModelTemplates.HANGING_SIGN_ROT_0.create(path.withSuffix("_rot_0"), mapping, blockModels.modelOutput);
            var hangingRot1 = ModelTemplates.HANGING_SIGN_ROT_1.create(path.withSuffix("_rot_1"), mapping, blockModels.modelOutput);
            var hangingRot2 = ModelTemplates.HANGING_SIGN_ROT_2.create(path.withSuffix("_rot_2"), mapping, blockModels.modelOutput);
            var hangingRot3 = ModelTemplates.HANGING_SIGN_ROT_3.create(path.withSuffix("_rot_3"), mapping, blockModels.modelOutput);
            var attachedRot0 = ModelTemplates.ATTACHED_HANGING_SIGN_ROT_0.create(path.withSuffix("_attached_rot_0"), mapping, blockModels.modelOutput);
            var attachedRot1 = ModelTemplates.ATTACHED_HANGING_SIGN_ROT_1.create(path.withSuffix("_attached_rot_1"), mapping, blockModels.modelOutput);
            var attachedRot2 = ModelTemplates.ATTACHED_HANGING_SIGN_ROT_2.create(path.withSuffix("_attached_rot_2"), mapping, blockModels.modelOutput);
            var attachedRot3 = ModelTemplates.ATTACHED_HANGING_SIGN_ROT_3.create(path.withSuffix("_attached_rot_3"), mapping, blockModels.modelOutput);
            var wall = ModelTemplates.WALL_HANGING_SIGN.create(wallBlock, mapping, blockModels.modelOutput);

            blockModels.blockStateOutput.accept(BlockModelGenerators.createHangingSign(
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

            blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(
                    wallBlock,
                    BlockModelGenerators.plainVariant(wall)
            ).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING_ALT));

            blockModels.registerSimpleFlatItemModel(entry.item().value());
        };
    }

    static FurnitureBlockModelHandler<CarpetFurnitureBlock> carpet(FurnitureKey<?> baseBlock) {
        return (blockModels, itemModels, variant, color, entry) -> {
            var block = entry.block().value();
            var mapping = TextureMapping.wool(new Material(path(variant, entry, baseBlock)));
            var modelId = ModelTemplates.CARPET.create(block, mapping, blockModels.modelOutput);

            blockModels.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(
                    block,
                    BlockModelGenerators.plainVariant(modelId)
            ));

            itemModel(color, entry, modelId, itemModels);
        };
    }
}
