package dev.apexstudios.fantasyfurniture.client.model;

import com.mojang.math.Transformation;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.apexstudios.fantasyfurniture.FantasyFurniture;
import dev.apexstudios.fantasyfurniture.data.FurnitureDataMaps;
import dev.apexstudios.fantasyfurniture.util.FurnitureModelHelper;
import dev.apexstudios.registree.api.util.Registrations;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.cuboid.CuboidModel;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.UnbakedModelParser;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

public final class FurnitureItemModel implements ItemModel {
    public static final Identifier ID = FantasyFurniture.REGISTREE.identifier("furniture");
    private static final Identifier PARENT = Identifier.withDefaultNamespace("block/block");
    private static final Map<CacheKey, CuboidItemModelWrapper> ITEM_CACHE = new ConcurrentHashMap<>();

    private final ModelBaker baker;
    private final Matrix4fc transformation;
    private final ItemModel fallback;

    public FurnitureItemModel(BakingContext context, Matrix4fc transformation) {
        this.transformation = transformation;

        baker = context.blockModelBaker();
        fallback = context.missingItemModel(transformation);
    }

    @Override
    public void update(
            ItemStackRenderState output,
            ItemStack itemStack,
            ItemModelResolver resolver,
            ItemDisplayContext displayContext,
            @Nullable ClientLevel level,
            @Nullable ItemOwner owner,
            int seed
    ) {
        if(!(itemStack.getItem() instanceof BlockItem blockItem)) {
            fallback.update(output, itemStack, resolver, displayContext, level, owner, seed);
            return;
        }

        var furniture = FurnitureDataMaps.get(blockItem.getBlock());

        if(furniture == null) {
            fallback.update(output, itemStack, resolver, displayContext, level, owner, seed);
            return;
        }

        var key = new CacheKey(furniture.model(), transformation);
        var wrapped = getOrBake(key);

        if(wrapped == null) {
            fallback.update(output, itemStack, resolver, displayContext, level, owner, seed);
            return;
        }

        wrapped.update(output, itemStack, resolver, displayContext, level, owner, seed);
    }

    private @Nullable CuboidItemModelWrapper getOrBake(CacheKey key) {
        var cached = ITEM_CACHE.get(key);

        if(cached != null) {
            return cached;
        }

        synchronized(ITEM_CACHE) {
            return ITEM_CACHE.computeIfAbsent(key, this::bake);
        }
    }

    private @Nullable CuboidItemModelWrapper bake(CacheKey key) {
        var master = FurnitureModelHelper.parseModel(key.modelId, reader ->
                UnbakedModelParser.parse(reader) instanceof CuboidModel model ? model : null
        );

        if(master == null) {
            return null;
        }

        var geometry = master.geometry();

        if(geometry == null) {
            return null;
        }

        ModelDebugName debugName = key.modelId::toDebugFileName;;
        var textureSlots = new TextureSlots.Resolver()
                .addLast(master.textureSlots())
                .resolve(debugName);

        var quads = geometry.bake(textureSlots, baker, BlockModelRotation.IDENTITY, debugName, ContextMap.EMPTY);

        if(quads.getAll().isEmpty()) {
            return null;
        }

        var transforms = master.transforms();
        var hasCustomTransforms = true;

        if(transforms == null || transforms == ItemTransforms.NO_TRANSFORMS) {
            transforms = baker.getModel(PARENT).getTopTransforms();
            hasCustomTransforms = false;
        }

        var particle = baker.materials().resolveSlot(textureSlots, TextureSlot.PARTICLE.getId(), debugName);
        var properties = new ModelRenderProperties(true, particle, transforms);
        var fitTransform = hasCustomTransforms ? key.baseTransformation : computeNormalizedTransform(quads.getAll(), key.baseTransformation);
        return new CuboidItemModelWrapper(List.of(), quads, properties, fitTransform);
    }

    private static Matrix4fc computeNormalizedTransform(List<BakedQuad> quads, Matrix4fc baseTransform) {
        var min = new Vector3f(Float.POSITIVE_INFINITY);
        var max = new Vector3f(Float.NEGATIVE_INFINITY);

        for(var quad : quads) {
            for(var i = 0; i < 4; i++) {
                var pos = quad.position(i);
                min.min(pos);
                max.max(pos);
            }
        }

        if(!min.isFinite() || !max.isFinite()) {
            return baseTransform;
        }

        var sizeX = max.x() - min.x();
        var sizeY = max.y() - min.y();
        var sizeZ = max.z() - min.z();
        var maxSpan = Math.max(sizeX, Math.max(sizeY, sizeZ));

        var scale = maxSpan > 1F ? 1F / maxSpan : 1F;
        var centerX = (min.x() + max.x()) * .5F;
        var centerY = (min.y() + max.y()) * .5F;
        var centerZ = (min.z() + max.z()) * .5F;

        return new Matrix4f(baseTransform)
                .translate(.5F, .5F, .5F)
                .scale(scale, scale, scale)
                .translate(-centerX, -centerY, -centerZ);
    }

    public static void register() {
        Registrations.register(
                FantasyFurniture.REGISTREE,
                ClientRegistries.ITEM_MODEL_TYPE,
                ID.getPath(),
                _ -> Unbaked.MAP_CODEC
        );

        FantasyFurniture.REGISTREE.events().addListener(ModelEvent.BakingCompleted.class, _ -> ITEM_CACHE.clear());
    }

    public record CacheKey(Identifier modelId, Matrix4fc baseTransformation) {}

    public record Unbaked(Optional<Transformation> transformation) implements ItemModel.Unbaked {
        public static final Unbaked DEFAULT = new Unbaked(Optional.empty());

        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Transformation.EXTENDED_CODEC.optionalFieldOf("transformation").forGetter(Unbaked::transformation)
        ).apply(i, Unbaked::new));

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public FurnitureItemModel bake(BakingContext context, Matrix4fc transformation) {
            var modelTransform = Transformation.compose(transformation, this.transformation);
            return new FurnitureItemModel(context, modelTransform);
        }

        @Override
        public void resolveDependencies(Resolver resolver) {
            resolver.markDependency(PARENT);
        }
    }
}
