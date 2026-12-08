package dev.apexstudios.fantasyfurniture.necrolord.client;

import dev.apexstudios.fantasyfurniture.necrolord.common.NecrolordFurnitureSet;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.particle.ParticleResources;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(value = NecrolordFurnitureSet.ID, dist = Dist.CLIENT)
public final class NecrolordFurnitureSetClientEntryPoint {
    public NecrolordFurnitureSetClientEntryPoint(IEventBus modBus) {
        var particleProviders = DeferredRegister.create(ClientRegistries.PARTICLE_PROVIDER, NecrolordFurnitureSet.ID);
        particleProviders.register(NecrolordFurnitureSet.FLAME_PARTICLE.getId().getPath(), _ -> ParticleResources.instantiateSpriteParticleRegistration(NecrolordFurnitureSet.FLAME_PARTICLE.value(), FlameParticle.Provider::new));
        particleProviders.register(modBus);
    }
}
