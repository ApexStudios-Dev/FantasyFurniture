package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.apexcore.api.data.LanguageProvider;
import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import dev.apexstudios.registree.api.util.CreativeModeTabRegistrations;
import net.minecraft.data.PackOutput;

public class FurnitureSetLangProvider extends LanguageProvider {
    private final FurnitureSet set;
    private final String setDisplayName;
    private final FurnitureDatagenTemplate template;

    public FurnitureSetLangProvider(PackOutput output, FurnitureSet set, String setDisplayName, FurnitureDatagenTemplate template) {
        super(output);

        this.set = set;
        this.setDisplayName = setDisplayName;
        this.template = template;
    }

    @Override
    protected void addTranslations() {
        addFurnitureTranslations();
    }

    protected final void addFurnitureTranslations() {
        add(CreativeModeTabRegistrations.defaultTranslationKey(set.creativeModeTab()), setDisplayName);

        set.entries().forEach((key, entry) -> {
            var displayName = (setDisplayName + ' ' + template.pieceDisplayName(key)).trim();
            addBlock(entry.primaryBlock(), displayName);
        });
    }
}
