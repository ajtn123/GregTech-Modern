package com.gregtechceu.gtceu.client.model.runtimegen;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.ArmorProperty;
import com.gregtechceu.gtceu.api.item.armor.ArmorLayer;
import com.gregtechceu.gtceu.common.item.armor.GTArmorItem;
import com.gregtechceu.gtceu.data.pack.GTDynamicResourcePack;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class ArmorItemModelGenerator {

    private static final Set<ArmorItemModelGenerator> MODELS = new HashSet<>();

    public static void reinitModels() {
        for (ArmorItemModelGenerator model : MODELS) {
            // read the base armor model JSON
            Identifier modelLocation = GTCEu.id("models/item/armor/%s.json".formatted(model.armorType.getName()));
            JsonObject original;
            try (BufferedReader reader = Minecraft.getInstance().getResourceManager().openAsReader(modelLocation)) {
                original = GsonHelper.parse(reader, true);
            } catch (IOException e) {
                GTCEu.LOGGER.warn("Unable to load model: '{}': {}", modelLocation, e);
                continue;
            }

            GTDynamicResourcePack.addItemModel(BuiltInRegistries.ITEM.getKey(model.item), original);
            if (model.item instanceof GTArmorItem armor) {
                addEquipmentAsset(armor.armorProperty);
            }
        }
    }

    /**
     * Writes the equipment asset ({@code assets/<ns>/equipment/<material>.json}) of a material's armor from its
     * layers. Each layer's texture is {@code <ns>:textures/entity/equipment/<layer type>/<path><suffix>.png}.
     */
    private static void addEquipmentAsset(ArmorProperty property) {
        Identifier assetId = property.getArmorMaterial().assetId().identifier();
        JsonArray layers = new JsonArray();
        for (ArmorLayer layer : property.getLayers()) {
            JsonObject json = new JsonObject();
            json.addProperty("texture", layer.texture().withSuffix(layer.suffix()).toString());
            if (layer.dyeable()) {
                json.add("dyeable", new JsonObject());
            }
            layers.add(json);
        }
        JsonObject byType = new JsonObject();
        byType.add("humanoid", layers);
        byType.add("humanoid_leggings", layers);
        JsonObject asset = new JsonObject();
        asset.add("layers", byType);
        GTDynamicResourcePack.addResource(assetId.withPath(path -> "equipment/" + path + ".json"), asset);
    }

    private final Item item;
    private final ArmorType armorType;

    protected ArmorItemModelGenerator(Item item, ArmorType armorType) {
        this.item = item;
        this.armorType = armorType;
    }

    public static void add(Item item, ArmorType armorType) {
        MODELS.add(new ArmorItemModelGenerator(item, armorType));
    }
}
