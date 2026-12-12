package dev.apexstudios.fantasyfurniture.necrolord.client;

import dev.apexstudios.fantasyfurniture.necrolord.common.NecrolordFurnitureSet;
import net.minecraft.client.particle.FlameParticle;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

@Mod(value = NecrolordFurnitureSet.ID, dist = Dist.CLIENT)
public final class NecrolordFurnitureSetClientEntryPoint {
    public NecrolordFurnitureSetClientEntryPoint(IEventBus modBus) {
        var particleProviders = DependentDeferredRegister.createParticleProviders(NecrolordFurnitureSet.ID);
        particleProviders.registerSpriteRegistration(NecrolordFurnitureSet.FLAME_PARTICLE, FlameParticle.Provider::new);
        particleProviders.register(modBus);
    }
}
