package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.fantasyfurniture.client.model.FurnitureBlockStateModelBuilder;
import dev.apexstudios.fantasyfurniture.client.model.FurnitureItemModel;
import dev.apexstudios.fantasyfurniture.set.FurnitureEntry;
import dev.apexstudios.fantasyfurniture.set.FurnitureKey;
import java.util.function.UnaryOperator;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;

public interface FurnitureDatagenActions {
    static <TEntry extends FurnitureEntry> FurnitureDatagenContext.Action<FurnitureDatagenContext.Model, TEntry> furnitureBlock(UnaryOperator<MultiVariantGenerator> modifier) {
        return (context, _, entry) -> {
            var block = entry.primaryBlock().value();
            var variant = MultiVariant.of(new FurnitureBlockStateModelBuilder());
            context.blockModels().blockStateOutput.accept(modifier.apply(MultiVariantGenerator.dispatch(block, variant)));
            context.itemModels().itemModelOutput.accept(entry.primaryItem().value(), FurnitureItemModel.Unbaked.DEFAULT);
        };
    }

    static <TEntry extends FurnitureEntry> FurnitureDatagenContext.Action<FurnitureDatagenContext.Model, TEntry> furnitureSimple() {
        return furnitureBlock(UnaryOperator.identity());
    }

    static <TEntry extends FurnitureEntry> FurnitureDatagenContext.Action<FurnitureDatagenContext.Model, TEntry> cubeAll() {
        return (context, _, entry) -> {
            var block = entry.primaryBlock().value();
            var mapping = TextureMapping.cube(new Material(ModelLocationUtils.getModelLocation(block)));
            var modelId = ModelTemplates.CUBE_ALL.create(block, mapping, context.blockModels().modelOutput);
            context.blockModels().blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, BlockModelGenerators.plainVariant(modelId)));
            context.itemModels().itemModelOutput.accept(entry.primaryItem().value(), ItemModelUtils.plainModel(modelId));
        };
    }

    static Identifier textureOf(FurnitureDatagenContext.Model context, FurnitureKey<?> baseKey) {
        var base = context.set().get(baseKey).orElseThrow(() -> new IllegalStateException("Missing base block: " + baseKey.name()));
        return ModelLocationUtils.getModelLocation(base.primaryBlock().value());
    }

    static <TEntry extends FurnitureEntry> FurnitureDatagenContext.Action<FurnitureDatagenContext.Model, TEntry> stairs(FurnitureKey<?> baseKey) {
        return (context, _, entry) -> {
            var block = entry.primaryBlock().value();
            var mapping = TextureMapping.cube(new Material(textureOf(context, baseKey)));
            var inner = ModelTemplates.STAIRS_INNER.create(block, mapping, context.blockModels().modelOutput);
            var straight = ModelTemplates.STAIRS_STRAIGHT.create(block, mapping, context.blockModels().modelOutput);
            var outer = ModelTemplates.STAIRS_OUTER.create(block, mapping, context.blockModels().modelOutput);
            context.blockModels().blockStateOutput.accept(BlockModelGenerators.createStairs(block, BlockModelGenerators.plainVariant(inner), BlockModelGenerators.plainVariant(straight), BlockModelGenerators.plainVariant(outer)));
            context.itemModels().itemModelOutput.accept(entry.primaryItem().value(), ItemModelUtils.plainModel(straight));
        };
    }

    static <TEntry extends FurnitureEntry> FurnitureDatagenContext.Action<FurnitureDatagenContext.Model, TEntry> slab(FurnitureKey<?> baseKey) {
        return (context, _, entry) -> {
            var block = entry.primaryBlock().value();
            var baseTex = textureOf(context, baseKey);
            var mapping = TextureMapping.cube(new Material(baseTex));
            var bottom = ModelTemplates.SLAB_BOTTOM.create(block, mapping, context.blockModels().modelOutput);
            var top = ModelTemplates.SLAB_TOP.create(block, mapping, context.blockModels().modelOutput);
            context.blockModels().blockStateOutput.accept(BlockModelGenerators.createSlab(block, BlockModelGenerators.plainVariant(bottom), BlockModelGenerators.plainVariant(top), BlockModelGenerators.plainVariant(baseTex)));
            context.itemModels().itemModelOutput.accept(entry.primaryItem().value(), ItemModelUtils.plainModel(bottom));
        };
    }

    static <TEntry extends FurnitureEntry> FurnitureDatagenContext.Action<FurnitureDatagenContext.Model, TEntry> fence(FurnitureKey<?> baseKey) {
        return (context, _, entry) -> {
            var block = entry.primaryBlock().value();
            var mapping = TextureMapping.cube(new Material(textureOf(context, baseKey)));
            var post = ModelTemplates.FENCE_POST.create(block, mapping, context.blockModels().modelOutput);
            var side = ModelTemplates.FENCE_SIDE.create(block, mapping, context.blockModels().modelOutput);
            var inv = ModelTemplates.FENCE_INVENTORY.create(block, mapping, context.blockModels().modelOutput);
            context.blockModels().blockStateOutput.accept(BlockModelGenerators.createFence(block, BlockModelGenerators.plainVariant(post), BlockModelGenerators.plainVariant(side)));
            context.itemModels().itemModelOutput.accept(entry.primaryItem().value(), ItemModelUtils.plainModel(inv));
        };
    }

    static <TEntry extends FurnitureEntry> FurnitureDatagenContext.Action<FurnitureDatagenContext.Model, TEntry> fenceGate(FurnitureKey<?> baseKey) {
        return (context, _, entry) -> {
            var block = entry.primaryBlock().value();
            var mapping = TextureMapping.cube(new Material(textureOf(context, baseKey)));
            var open = ModelTemplates.FENCE_GATE_OPEN.create(block, mapping, context.blockModels().modelOutput);
            var closed = ModelTemplates.FENCE_GATE_CLOSED.create(block, mapping, context.blockModels().modelOutput);
            var wOpen = ModelTemplates.FENCE_GATE_WALL_OPEN.create(block, mapping, context.blockModels().modelOutput);
            var wClosed = ModelTemplates.FENCE_GATE_WALL_CLOSED.create(block, mapping, context.blockModels().modelOutput);
            context.blockModels().blockStateOutput.accept(BlockModelGenerators.createFenceGate(block, BlockModelGenerators.plainVariant(open), BlockModelGenerators.plainVariant(closed), BlockModelGenerators.plainVariant(wOpen), BlockModelGenerators.plainVariant(wClosed), true));
            context.itemModels().itemModelOutput.accept(entry.primaryItem().value(), ItemModelUtils.plainModel(closed));
        };
    }

    static <TEntry extends FurnitureEntry> FurnitureDatagenContext.Action<FurnitureDatagenContext.Model, TEntry> pressurePlate(FurnitureKey<?> baseKey) {
        return (context, _, entry) -> {
            var block = entry.primaryBlock().value();
            var mapping = TextureMapping.cube(new Material(textureOf(context, baseKey)));
            var up = ModelTemplates.PRESSURE_PLATE_UP.create(block, mapping, context.blockModels().modelOutput);
            var down = ModelTemplates.PRESSURE_PLATE_DOWN.create(block, mapping, context.blockModels().modelOutput);
            context.blockModels().blockStateOutput.accept(BlockModelGenerators.createPressurePlate(block, BlockModelGenerators.plainVariant(up), BlockModelGenerators.plainVariant(down)));
            context.itemModels().itemModelOutput.accept(entry.primaryItem().value(), ItemModelUtils.plainModel(up));
        };
    }

    static <TEntry extends FurnitureEntry> FurnitureDatagenContext.Action<FurnitureDatagenContext.Model, TEntry> trapdoor() {
        return (context, _, entry) -> {
            var block = entry.primaryBlock().value();
            var tdMap = TextureMapping.defaultTexture(block);
            var top = ModelTemplates.TRAPDOOR_TOP.create(block, tdMap, context.blockModels().modelOutput);
            var bottom = ModelTemplates.TRAPDOOR_BOTTOM.create(block, tdMap, context.blockModels().modelOutput);
            var open = ModelTemplates.TRAPDOOR_OPEN.create(block, tdMap, context.blockModels().modelOutput);
            context.blockModels().blockStateOutput.accept(BlockModelGenerators.createTrapdoor(block, BlockModelGenerators.plainVariant(top), BlockModelGenerators.plainVariant(bottom), BlockModelGenerators.plainVariant(open)));
            context.itemModels().itemModelOutput.accept(entry.primaryItem().value(), ItemModelUtils.plainModel(bottom));
        };
    }

    static <TEntry extends FurnitureEntry> FurnitureDatagenContext.Action<FurnitureDatagenContext.Model, TEntry> carpet(FurnitureKey<?> woolKey) {
        return (context, _, entry) -> {
            var block = entry.primaryBlock().value();
            var mapping = TextureMapping.wool(new Material(textureOf(context, woolKey)));
            var modelId = ModelTemplates.CARPET.create(block, mapping, context.blockModels().modelOutput);
            context.blockModels().blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, BlockModelGenerators.plainVariant(modelId)));
            context.itemModels().itemModelOutput.accept(entry.primaryItem().value(), ItemModelUtils.plainModel(modelId));
        };
    }

    static FurnitureDatagenContext.Action<FurnitureDatagenContext.Model, FurnitureEntry.Sign> sign(FurnitureKey<?> baseKey) {
        return (context, _, sign) -> {
            var standing = sign.standingBlock().value();
            var wall = sign.wallBlock().value();
            var path = ModelLocationUtils.getModelLocation(standing);
            var mapping = new TextureMapping().put(TextureSlot.ALL, new Material(path)).put(TextureSlot.PARTICLE, new Material(textureOf(context, baseKey)));
            context.blockModels().blockStateOutput.accept(BlockModelGenerators.createSign(
                    standing,
                    BlockModelGenerators.plainVariant(ModelTemplates.SIGN_ROT_0.create(path.withSuffix("_rot_0"), mapping, context.blockModels().modelOutput)),
                    BlockModelGenerators.plainVariant(ModelTemplates.SIGN_ROT_1.create(path.withSuffix("_rot_1"), mapping, context.blockModels().modelOutput)),
                    BlockModelGenerators.plainVariant(ModelTemplates.SIGN_ROT_2.create(path.withSuffix("_rot_2"), mapping, context.blockModels().modelOutput)),
                    BlockModelGenerators.plainVariant(ModelTemplates.SIGN_ROT_3.create(path.withSuffix("_rot_3"), mapping, context.blockModels().modelOutput))
            ));
            context.blockModels().blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(wall, BlockModelGenerators.plainVariant(ModelTemplates.WALL_SIGN.create(wall, mapping, context.blockModels().modelOutput))));
            context.blockModels().registerSimpleFlatItemModel(sign.item().value());
        };
    }

    static FurnitureDatagenContext.Action<FurnitureDatagenContext.Model, FurnitureEntry.HangingSign> hangingSign(FurnitureKey<?> baseKey) {
        return (context, _, hanging) -> {
            var ceiling = hanging.ceilingBlock().value();
            var wall = hanging.wallBlock().value();
            var path = ModelLocationUtils.getModelLocation(ceiling);
            var mapping = new TextureMapping().put(TextureSlot.ALL, new Material(path)).put(TextureSlot.PARTICLE, new Material(textureOf(context, baseKey)));
            context.blockModels().blockStateOutput.accept(BlockModelGenerators.createHangingSign(
                    ceiling,
                    BlockModelGenerators.plainVariant(ModelTemplates.HANGING_SIGN_ROT_0.create(path.withSuffix("_rot_0"), mapping, context.blockModels().modelOutput)),
                    BlockModelGenerators.plainVariant(ModelTemplates.HANGING_SIGN_ROT_1.create(path.withSuffix("_rot_1"), mapping, context.blockModels().modelOutput)),
                    BlockModelGenerators.plainVariant(ModelTemplates.HANGING_SIGN_ROT_2.create(path.withSuffix("_rot_2"), mapping, context.blockModels().modelOutput)),
                    BlockModelGenerators.plainVariant(ModelTemplates.HANGING_SIGN_ROT_3.create(path.withSuffix("_rot_3"), mapping, context.blockModels().modelOutput)),
                    BlockModelGenerators.plainVariant(ModelTemplates.ATTACHED_HANGING_SIGN_ROT_0.create(path.withSuffix("_attached_rot_0"), mapping, context.blockModels().modelOutput)),
                    BlockModelGenerators.plainVariant(ModelTemplates.ATTACHED_HANGING_SIGN_ROT_1.create(path.withSuffix("_attached_rot_1"), mapping, context.blockModels().modelOutput)),
                    BlockModelGenerators.plainVariant(ModelTemplates.ATTACHED_HANGING_SIGN_ROT_2.create(path.withSuffix("_attached_rot_2"), mapping, context.blockModels().modelOutput)),
                    BlockModelGenerators.plainVariant(ModelTemplates.ATTACHED_HANGING_SIGN_ROT_3.create(path.withSuffix("_attached_rot_3"), mapping, context.blockModels().modelOutput))
            ));
            context.blockModels().blockStateOutput.accept(MultiVariantGenerator.dispatch(
                    wall,
                    BlockModelGenerators.plainVariant(ModelTemplates.WALL_HANGING_SIGN.create(wall, mapping, context.blockModels().modelOutput))
            ).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));

            context.blockModels().registerSimpleFlatItemModel(hanging.item().value());
        };
    }

    static <TEntry extends FurnitureEntry> FurnitureDatagenContext.Action<FurnitureSetBlockLootProvider, TEntry> dropSelf() {
        return (provider, _, entry) -> provider.dropSelf(entry.primaryBlock().value());
    }

    static <TEntry extends FurnitureEntry> FurnitureDatagenContext.Action<FurnitureSetBlockLootProvider, TEntry> slabLoot() {
        return (provider, _, entry) -> {
            var block = entry.primaryBlock().value();
            provider.add(block, provider.createSlabItemTable(block));
        };
    }
}
