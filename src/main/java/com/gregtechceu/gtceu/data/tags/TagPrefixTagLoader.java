package com.gregtechceu.gtceu.data.tags;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import com.tterrag.registrate.providers.RegistrateTagsProvider;

public class TagPrefixTagLoader {

    public static void init(RegistrateTagsProvider.IntrinsicImpl<TagPrefix> provider) {
        provider.tag(CustomTags.INHALATION_TRIGGER_PREFIXES)
                .add(TagPrefix.dust.value(),
                        TagPrefix.dustSmall.value(),
                        TagPrefix.dustTiny.value(),
                        TagPrefix.dustPure.value(),
                        TagPrefix.dustImpure.value());

        provider.tag(CustomTags.SKIN_CONTACT_TRIGGER_PREFIXES)
                .add(TagPrefix.dust.value(),
                        TagPrefix.dustSmall.value(),
                        TagPrefix.dustTiny.value());
    }
}
