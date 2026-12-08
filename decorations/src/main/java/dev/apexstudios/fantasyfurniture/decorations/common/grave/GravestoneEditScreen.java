package dev.apexstudios.fantasyfurniture.decorations.common.grave;

import dev.apexstudios.fantasyfurniture.decorations.common.DecorationsFurnitureModule;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.SignTextSlot;

public final class GravestoneEditScreen extends AbstractSignEditScreen {
    public static final Identifier TEXTURE = DecorationsFurnitureModule.identifier("textures/gui/gravestone.png");
    public static final String TRANSLATION = DecorationsFurnitureModule.ID + ".gravestone.edit";

    public GravestoneEditScreen(GravestoneBlockEntity blockEntity, SignTextSlot slot, boolean isFiltered) {
        super(blockEntity, slot, isFiltered, Component.translatable(TRANSLATION));
    }

    @Override
    protected void extractSignBackground(GuiGraphicsExtractor graphics) {
        graphics.blit(
                GuiPipeline.TEXTURED,
                TEXTURE,
                -64, -64,
                0F, 0F,
                128, 128,
                128, 128
        );
    }

    @Override
    protected int getSignTextYOffset() {
        return -26;
    }

    @Override
    protected int getSignTextSpacing() {
        return 10;
    }
}
