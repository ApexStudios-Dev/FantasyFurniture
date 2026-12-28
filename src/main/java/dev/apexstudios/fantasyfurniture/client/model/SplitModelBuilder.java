package dev.apexstudios.fantasyfurniture.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.Objects;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.model.generators.template.CustomLoaderBuilder;
import org.joml.Vector3i;
import org.joml.Vector3ic;
import org.jspecify.annotations.Nullable;

public final class SplitModelBuilder extends CustomLoaderBuilder {
    private @Nullable Identifier masterModel;
    private final Vector3i offset = new Vector3i();
    private boolean mirror = false;

    public SplitModelBuilder() {
        super(SplitModelLoader.REGISTRY_NAME, false);
    }

    public SplitModelBuilder masterModel(Identifier masterModel) {
        this.masterModel = masterModel;
        return this;
    }

    public SplitModelBuilder offset(int x, int y, int z) {
        offset.set(x, y, z);
        return this;
    }

    public SplitModelBuilder offset(Vector3ic offset) {
        this.offset.set(offset);
        return this;
    }

    public SplitModelBuilder mirror(boolean mirror) {
        this.mirror = mirror;
        return this;
    }

    @Override
    public JsonObject toJson(JsonObject json) {
        json = super.toJson(json);

        json.addProperty("model", Objects.requireNonNull(masterModel).toString());

        if(!offset.equals(0, 0, 0)) {
            var offset = new JsonArray();
            offset.add(this.offset.x());
            offset.add(this.offset.y());
            offset.add(this.offset.z());
            json.add("offset", offset);
        }

        if(mirror) {
            json.addProperty("mirror", mirror);
        }

        return json;
    }

    @Override
    protected SplitModelBuilder copyInternal() {
        var copy = new SplitModelBuilder();
        copy.masterModel = masterModel;
        copy.offset.set(offset);
        return copy;
    }
}
