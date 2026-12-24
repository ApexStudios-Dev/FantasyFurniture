package dev.apexstudios.fantasyfurniture.registry.datagen;

import dev.apexstudios.apexcore.api.data.LanguageProvider;
import dev.apexstudios.fantasyfurniture.registry.FurnitureEntry;
import dev.apexstudios.registree.api.util.CreativeModeTabRegistrations;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.DyeColor;
import org.jspecify.annotations.Nullable;

public class FurnitureLangProvider extends LanguageProvider {
    private final FurnitureSetDatagenConfig config;

    public FurnitureLangProvider(PackOutput output, FurnitureSetDatagenConfig config) {
        super(output, EN_US);

        this.config = config;
    }

    @Override
    protected void addTranslations() {
        addFurnitureTranslations();
    }

    protected final void addFurnitureTranslations() {
        var set = config.set();
        var displayName = config.displayName();
        add(CreativeModeTabRegistrations.defaultTranslationKey(set.blocks().creativeModeTab()), displayName);

        for(var entry : set.variantSet()) {
            var name = displayName + ' ' + config.variantDisplayName(entry.getKey());
            add(CreativeModeTabRegistrations.defaultTranslationKey(entry.getValue().creativeModeTab()), name);
        }

        set.blocks().forEachWithColor((color, entry) -> addFurnitureEntryTranslation(
                null,
                color,
                entry
        ));

        for(var variant : set.variantSet()) {
            variant.getValue().forEachWithColor((color, entry) -> addFurnitureEntryTranslation(
                    variant.getKey(),
                    color,
                    entry
            ));
        }
    }

    private void addFurnitureEntryTranslation(
            @Nullable String variant,
            @Nullable DyeColor color,
            FurnitureEntry<?> entry
    ) {
        var name = config.displayName();

        if(color != null) {
            name += ' ' + FurnitureSetDatagenConfig.formatIdentifier(color.getSerializedName());
        }

        if(variant != null) {
            name += ' ' + config.variantDisplayName(variant);
        }

        name += ' ' + config.pieceDisplayName(entry.key());
        addBlock(entry.block(), name.trim());
    }
}
