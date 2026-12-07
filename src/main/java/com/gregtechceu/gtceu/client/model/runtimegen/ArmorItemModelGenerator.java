package com.gregtechceu.gtceu.client.model.runtimegen;

import com.gregtechceu.gtceu.client.color.GTItemTints;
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
                original = GsonHelper.parse(reader);
            } catch (IOException e) {
                GTCEu.LOGGER.warn("Unable to load model: '{}': {}", modelLocation, e);
                continue;
            }

            Identifier itemId = BuiltInRegistries.ITEM.getKey(model.item);
            // 26.1 picks the trimmed model by the trim material in the client item, not by model overrides
            JsonArray overrides = original.has("overrides") ? original.getAsJsonArray("overrides") : new JsonArray();
            original.remove("overrides");
            Identifier itemModel = itemId.withPrefix("item/");
            GTDynamicResourcePack.addModel(itemModel, original);
            GTDynamicResourcePack.addClientItem(itemId, trimSelect(model.item, itemModel, overrides));
            if (model.item instanceof GTArmorItem armor) {
                addEquipmentAsset(armor.armorProperty);
            }
        }
    }

    /** The trim materials GT's armor models had overrides for, by their old {@code trim_type} predicate value. */
    private static final String[] TRIM_MATERIALS = { "quartz", "iron", "netherite", "redstone", "copper", "gold",
            "emerald", "diamond", "lapis", "amethyst" };

    /**
     * A {@code select} over the stack's trim material, from the base model's old {@code trim_type} overrides.
     */
    private static JsonObject trimSelect(Item item, Identifier baseModel, JsonArray overrides) {
        JsonArray cases = new JsonArray();
        for (var element : overrides) {
            JsonObject override = element.getAsJsonObject();
            float trimType = override.getAsJsonObject("predicate").get("trim_type").getAsFloat();
            int index = Math.round(trimType * 10) - 1;
            if (index < 0 || index >= TRIM_MATERIALS.length) continue;
            JsonObject entry = new JsonObject();
            entry.addProperty("when", "minecraft:" + TRIM_MATERIALS[index]);
            entry.add("model", plainModel(item, Identifier.parse(override.get("model").getAsString())));
            cases.add(entry);
        }
        JsonObject select = new JsonObject();
        select.addProperty("type", "minecraft:select");
        select.addProperty("property", "minecraft:trim_material");
        select.add("cases", cases);
        select.add("fallback", plainModel(item, baseModel));
        return select;
    }

    private static JsonObject plainModel(Item item, Identifier model) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "minecraft:model");
        json.addProperty("model", model.toString());
        return GTItemTints.withTints(item, json);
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
