package dev.apexstudios.fantasyfurniture.client.model;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import dev.apexstudios.fantasyfurniture.FantasyFurniture;
import java.io.IOException;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.resources.model.cuboid.CuboidModel;
import net.minecraft.client.resources.model.cuboid.CuboidModelElement;
import net.minecraft.client.resources.model.cuboid.CuboidRotation;
import net.minecraft.client.resources.model.cuboid.UnbakedCuboidGeometry;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.neoforged.neoforge.client.model.UnbakedModelLoader;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector3i;
import org.joml.Vector3ic;

public final class SplitModelLoader implements UnbakedModelLoader<CuboidModel> {
    public static final String ID = "split_model";
    public static final Identifier REGISTRY_NAME = FantasyFurniture.REGISTREE.identifier(ID);
    public static final SplitModelLoader INSTANCE = new SplitModelLoader();
    public static final ThreadLocal<Boolean> BY_PASS_BOUNDS = ThreadLocal.withInitial(() -> false);

    @Override
    public CuboidModel read(JsonObject wrapperJson, JsonDeserializationContext context) throws JsonParseException {
        var master = parseMaster(wrapperJson, context);
        var offset = new Vector3i();

        if(wrapperJson.has("offset")) {
            var offsetArray = GsonHelper.getAsJsonArray(wrapperJson, "offset");

            offset.set(
                    GsonHelper.convertToInt(offsetArray.get(0), "offset[0]"),
                    GsonHelper.convertToInt(offsetArray.get(1), "offset[1]"),
                    GsonHelper.convertToInt(offsetArray.get(2), "offset[2]")
            );
        }

        return splitModel(master, offset);
    }

    private CuboidModel parseMaster(JsonObject wrapperJson, JsonDeserializationContext context) throws JsonParseException {
        var modelId = Identifier.parse(GsonHelper.getAsString(wrapperJson, "model"));
        var fileLoc = modelId.withPath(path -> "split_models/" + path + ".json");
        var resource = Minecraft.getInstance().getResourceManager().getResource(fileLoc).orElseThrow(() -> new JsonParseException(
                "Missing master split model: " + fileLoc
        ));

        JsonObject masterJson;

        try(var reader = resource.openAsReader()) {
            masterJson = GsonHelper.parse(reader);
        } catch(IOException e) {
            throw new JsonParseException("Failed to read master split model: " + fileLoc, e);
        }

        UnbakedModel masterUnbaked;
        BY_PASS_BOUNDS.set(true);

        try {
            masterUnbaked = context.deserialize(masterJson, UnbakedModel.class);
        } finally {
            BY_PASS_BOUNDS.remove();
        }

        if(!(masterUnbaked instanceof CuboidModel master)) {
            throw new JsonParseException("Expected CuboidModel for split master model: " + modelId);
        }

        return master;
    }

    private CuboidModel splitModel(CuboidModel master, Vector3ic offset) throws JsonParseException {
        var sectionElements = new ArrayList<CuboidModelElement>();
        var pixelOffset = new Vector3f(offset).mul(16F);

        if(master.geometry() instanceof UnbakedCuboidGeometry(var elements)) {
            for(var element : elements) {
                var from = element.from();
                var to = element.to();
                var box = box(from, to);

                if(!box.equals(offset)) {
                    continue;
                }

                var shiftedFrom = from.sub(pixelOffset, new Vector3f());
                var shiftedTo = to.sub(pixelOffset, new Vector3f());
                CuboidRotation shiftedRotation = null;
                var originalRotation = element.rotation();

                if(originalRotation != null) {
                    var shiftedOrigin = originalRotation.origin().sub(new Vector3f(offset), new Vector3f());
                    shiftedRotation = new CuboidRotation(shiftedOrigin, originalRotation.value(), originalRotation.rescale(), originalRotation.transform());
                }

                sectionElements.add(new CuboidModelElement(
                        shiftedFrom,
                        shiftedTo,
                        element.faces(),
                        shiftedRotation,
                        element.shadeDirectionOverride(),
                        element.lightEmission(),
                        element.faceData()
                ));
            }
        }

        return new CuboidModel(
                new UnbakedCuboidGeometry(sectionElements),
                master.guiLight(),
                master.ambientOcclusion(),
                master.transforms(),
                master.textureSlots(),
                master.parent(),
                master.rootTransform(),
                master.partVisibility(),
                master.itemLayerFaceData()
        );
    }

    private Vector3ic box(Vector3fc from, Vector3fc to) {
        return new Vector3i(
                box(from.x(), to.x()),
                box(from.y(), to.y()),
                box(from.z(), to.z())
        );
    }

    private int box(float from, float to) {
        return (int) Math.floor(((from + to) * .5F) / 16F);
    }
}
