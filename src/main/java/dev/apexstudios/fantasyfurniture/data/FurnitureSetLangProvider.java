package dev.apexstudios.fantasyfurniture.data;

import dev.apexstudios.apexcore.api.data.LanguageProvider;
import dev.apexstudios.fantasyfurniture.set.FurnitureSet;
import dev.apexstudios.registree.api.util.CreativeModeTabRegistrations;
import java.util.Collection;
import java.util.Objects;
import net.minecraft.data.PackOutput;
import org.jspecify.annotations.Nullable;

final class FurnitureSetLangProvider extends LanguageProvider {
    private final Collection<FurnitureSet> sets;
    private final @Nullable String customDisplayName;
    private final FurnitureDatagenTemplate template;

    public FurnitureSetLangProvider(PackOutput output, Collection<FurnitureSet> sets, @Nullable String customDisplayName, FurnitureDatagenTemplate template) {
        super(output);

        this.sets = sets;
        this.customDisplayName = customDisplayName;
        this.template = template;
    }

    @Override
    protected void addTranslations() {
        for(var set : sets) {
            var setDisplayName = Objects.requireNonNullElseGet(customDisplayName, () -> FurnitureDatagenTemplate.formatName(set.id()));
            add(CreativeModeTabRegistrations.defaultTranslationKey(set.creativeModeTab()), setDisplayName);

            set.entries().forEach((key, entry) -> {
                var displayName = (setDisplayName + ' ' + template.pieceDisplayName(key)).trim();
                addBlock(entry.primaryBlock(), displayName);
            });
        }
    }
}
