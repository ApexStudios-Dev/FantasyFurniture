package dev.apexstudios.fantasyfurniture.util;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jspecify.annotations.Nullable;

public interface FurnitureModelHelper {
    String FOLDER = "furniture";
    FileToIdConverter CONVERTER = FileToIdConverter.json(FOLDER);
    ThreadLocal<Boolean> BY_PASS_BOUNDS = ThreadLocal.withInitial(() -> false);

    static Identifier getModelId(Holder<?> holder) {
        return holder.key().identifier();
    }

    static @Nullable ResourceManager getActiveResourceManager() {
        var server = ServerLifecycleHooks.getCurrentServer();

        if(server != null) {
            return server.getResourceManager();
        }

        if(FMLEnvironment.getDist().isClient()) {
            return ClientHelper.getResourceManager();
        }

        return null;
    }

    static <T extends @Nullable Object> @Nullable T parseModel(Identifier modelId, Function<Reader, @Nullable T> parser) {
        var server = ServerLifecycleHooks.getCurrentServer();
        var fileLoc = CONVERTER.idToFile(modelId);
        BY_PASS_BOUNDS.set(true);

        try {
            if(server != null) {
                var resource = server.getResourceManager().getResource(fileLoc);

                if(resource.isPresent()) {
                    try(var reader = resource.get().openAsReader()) {
                        var parsed = parser.apply(reader);

                        if(parsed != null) {
                            return parsed;
                        }
                    }
                }

                return null;
            }

            var dataPath = "data/" + fileLoc.getNamespace() + '/' + fileLoc.getPath();

            try(var stream = Thread.currentThread().getContextClassLoader().getResourceAsStream(dataPath)) {
                if(stream != null) {
                    try(var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                        var parsed = parser.apply(reader);

                        if(parsed != null) {
                            return parsed;
                        }
                    }
                }
            }
        } catch(IOException e) {
            return null;
        } finally {
            BY_PASS_BOUNDS.remove();
        }

        return null;
    }

    interface ClientHelper {
        static ResourceManager getResourceManager() {
            return Minecraft.getInstance().getResourceManager();
        }
    }
}
