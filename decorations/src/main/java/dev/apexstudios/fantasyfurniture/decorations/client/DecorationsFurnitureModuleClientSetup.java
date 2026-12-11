package dev.apexstudios.fantasyfurniture.decorations.client;

import dev.apexstudios.apexcore.api.block.Dyeable;
import dev.apexstudios.fantasyfurniture.decorations.common.DecorationsFurnitureModule;
import dev.apexstudios.fantasyfurniture.decorations.common.ber.DecorLayerDefinitions;
import dev.apexstudios.fantasyfurniture.decorations.common.ber.SimpleBlockEntityRenderer;
import dev.apexstudios.fantasyfurniture.decorations.common.ber.SimpleBlockEntitySpecialRenderer;
import dev.apexstudios.fantasyfurniture.decorations.common.cookie.CookieJarMenuScreen;
import dev.apexstudios.fantasyfurniture.decorations.common.grave.GravestoneBlockEntity;
import dev.apexstudios.fantasyfurniture.decorations.common.grave.GravestoneBlockEntityRenderer;
import dev.apexstudios.fantasyfurniture.decorations.common.grave.GravestoneEditScreen;
import dev.apexstudios.fantasyfurniture.decorations.common.plushie.PlushieBlockEntityRenderer;
import dev.apexstudios.fantasyfurniture.decorations.common.plushie.PlushieSpecialModelRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = DecorationsFurnitureModule.ID, dist = Dist.CLIENT)
public final class DecorationsFurnitureModuleClientSetup {
    static {
        DecorationsFurnitureModule.REGISTREE.register(
                ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE,
                "widow_bloom",
                () -> SimpleBlockEntitySpecialRenderer.WidowBloom.MAP_CODEC
        );

        DecorationsFurnitureModule.REGISTREE.register(
                ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE,
                "skull_blossom",
                () -> SimpleBlockEntitySpecialRenderer.SkullBlossom.MAP_CODEC
        );

        DecorationsFurnitureModule.REGISTREE.register(
                ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE,
                "plushie",
                () -> PlushieSpecialModelRenderer.Unbaked.MAP_CODEC
        );
    }

    public DecorationsFurnitureModuleClientSetup(IEventBus modBus) {
        modBus.addListener(RegisterColorHandlersEvent.BlockTintSources.class, event -> Dyeable.registerBlockColor(DecorationsFurnitureModule.REGISTREE, event));

        var blockEntityRenderers = DependentDeferredRegister.createBlockEntityRenderers(DecorationsFurnitureModule.ID);
        blockEntityRenderers.registerRenderer(DecorationsFurnitureModule.GRAVESTONE_BLOCK_ENTITY, GravestoneBlockEntityRenderer::new);
        blockEntityRenderers.registerRenderer(DecorationsFurnitureModule.WIDOW_BLOOM_BLOCK_ENTITY, SimpleBlockEntityRenderer.create(DecorLayerDefinitions.WIDOW_BLOOM, blockEntity -> DecorLayerDefinitions.WIDOW_BLOOM_TEXTURE));
        blockEntityRenderers.registerRenderer(DecorationsFurnitureModule.PLUSHIE_BLOCK_ENTITY, PlushieBlockEntityRenderer::new);
        blockEntityRenderers.registerRenderer(DecorationsFurnitureModule.SKULL_BLOSSOM_BLOCK_ENTITY, SimpleBlockEntityRenderer.create(
                DecorLayerDefinitions.SKULL_BLOSSOM,
                blockEntity -> DecorationsFurnitureModule.SKULL_BLOSSOM_SKELETON_BLOCK.is(blockEntity.getBlockState()) ? DecorLayerDefinitions.SKULL_BLOSSOM_SKELETON_TEXTURE : DecorLayerDefinitions.SKULL_BLOSSOM_WITHER_TEXTURE
        ));
        blockEntityRenderers.register(modBus);

        var screens = DependentDeferredRegister.createMenuScreens(DecorationsFurnitureModule.ID);
        screens.registerScreen(DecorationsFurnitureModule.COOKIE_JAR_MENU, CookieJarMenuScreen::new);
        screens.register(modBus);

        modBus.addListener(EntityRenderersEvent.RegisterLayerDefinitions.class, event -> {
            event.registerLayerDefinition(DecorLayerDefinitions.WIDOW_BLOOM, DecorLayerDefinitions::createWidowBloom);
            event.registerLayerDefinition(DecorLayerDefinitions.SKULL_BLOSSOM, DecorLayerDefinitions::createSkullBlossom);
        });

        NeoForge.EVENT_BUS.addListener(ScreenEvent.Opening.class, event -> {
            if(event.getNewScreen() instanceof AbstractSignEditScreen screen && !(screen instanceof GravestoneEditScreen) && DecorationsFurnitureModule.GRAVESTONE_BLOCK_ENTITY.is(screen.sign.getType())) {
                event.setNewScreen(new GravestoneEditScreen(
                        (GravestoneBlockEntity) screen.sign,
                        screen.sign.getSlotPlayerIsFacing(Minecraft.getInstance().player),
                        Minecraft.getInstance().isTextFilteringEnabled()
                ));
            }
        });
    }
}
