package com.gregtechceu.gtceu.utils.data;

import com.gregtechceu.gtceu.api.registry.registrate.provider.GTBlockstateProvider;
import com.gregtechceu.gtceu.common.registry.GTRegistration;
import com.gregtechceu.gtceu.data.pack.GTDynamicResourcePack;

import net.minecraft.resources.Identifier;

import com.google.gson.JsonElement;
import com.tterrag.registrate.AbstractRegistrate;

import java.util.function.BiConsumer;

/**
 * Runs GT's model builders outside datagen, writing what they build to GT's dynamic resource pack.
 */
public class RuntimeBlockstateProvider extends GTBlockstateProvider {

    public static final RuntimeBlockstateProvider INSTANCE = new RuntimeBlockstateProvider(
            GTRegistration.REGISTRATE, GTDynamicResourcePack::addResource);

    protected final BiConsumer<Identifier, JsonElement> consumer;

    public RuntimeBlockstateProvider(AbstractRegistrate<?> parent, BiConsumer<Identifier, JsonElement> consumer) {
        super(parent, null, RuntimeExistingFileHelper.INSTANCE);
        this.consumer = consumer;
    }

    public void run() {
        collect(this.consumer);
        // only clear the data *after* saving so we can keep track of it during the KJS event
        clear();
    }
}
