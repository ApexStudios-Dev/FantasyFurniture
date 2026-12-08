package dev.apexstudios.fantasyfurniture.necrolord.client;

import dev.apexstudios.fantasyfurniture.necrolord.common.NecrolordFurnitureSet;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.particle.ParticleResources;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.registries.DeferredClientRegister;

@Mod(value = NecrolordFurnitureSet.ID, dist = Dist.CLIENT)
public final class NecrolordFurnitureSetClientEntryPoint {
    public NecrolordFurnitureSetClientEntryPoint(IEventBus modBus) {
        var particleProviders = new DeferredClientRegister.ParticleProviders(NecrolordFurnitureSet.ID);
        particleProviders.register(NecrolordFurnitureSet.FLAME_PARTICLE.getId().getPath(), _ -> ParticleResources.instantiateSpriteParticleRegistration(NecrolordFurnitureSet.FLAME_PARTICLE.value(), FlameParticle.Provider::new));
        particleProviders.register(modBus);
    }
}
