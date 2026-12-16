package com.gregtechceu.gtceu.data.lang;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.config.GTConfig;

import com.tterrag.registrate.providers.RegistrateLangProvider;

public class ConfigurationLang {

    public static void init(final RegistrateLangProvider provider) {
        provider.add("config.screen.gtceu", GTCEu.NAME + " Configuration");

        GTConfig.optionIds().forEach(id -> provider.add("config.gtceu.option." + id, id));

        provider.add("config.gtceu.option.bloomType.load_error",
                "Could not load shaders for the bloom effect, see %s for details");
    }
}
