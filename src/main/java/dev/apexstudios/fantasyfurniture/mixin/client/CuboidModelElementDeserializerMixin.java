package dev.apexstudios.fantasyfurniture.mixin.client;

import com.google.gson.JsonObject;
import dev.apexstudios.fantasyfurniture.client.model.SplitModelLoader;
import net.minecraft.client.resources.model.cuboid.CuboidModelElement;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CuboidModelElement.Deserializer.class)
@Debug(export = true)
public abstract class CuboidModelElementDeserializerMixin {
    @Shadow(aliases = "getVector3f")
    private static Vector3f getVector3f(JsonObject json, String key) {
        throw new AssertionError("Mixin not injected!");
    }

    @Inject(
            method = "Lnet/minecraft/client/resources/model/cuboid/CuboidModelElement$Deserializer;getPosition(Lcom/google/gson/JsonObject;Ljava/lang/String;)Lorg/joml/Vector3f;",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void getPosition$FantasyFurniture(JsonObject json, String key, CallbackInfoReturnable<Vector3f> cir) {
        if(SplitModelLoader.BY_PASS_BOUNDS.get()) {
            cir.setReturnValue(getVector3f(json, key));
            cir.cancel();
        }
    }
}
