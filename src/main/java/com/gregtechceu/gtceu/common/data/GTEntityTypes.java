package com.gregtechceu.gtceu.common.data;

import com.gregtechceu.gtceu.common.entity.*;

import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.minecraft.world.item.Item;

import com.tterrag.registrate.util.entry.EntityEntry;

import java.util.function.Supplier;

import static com.gregtechceu.gtceu.common.registry.GTRegistration.REGISTRATE;

public class GTEntityTypes {

    public static final EntityEntry<DynamiteEntity> DYNAMITE = REGISTRATE
            .<DynamiteEntity>entity("dynamite", DynamiteEntity::new, MobCategory.MISC)
            .lang("Dynamite")
            .properties(builder -> builder.noLootTable().sized(0.25F, 0.25F).fireImmune().clientTrackingRange(4).updateInterval(10))
            .tag(EntityTypeTags.IMPACT_PROJECTILES)
            .register();

    public static final EntityEntry<PowderbarrelEntity> POWDERBARREL = REGISTRATE
            .<PowderbarrelEntity>entity("powderbarrel", PowderbarrelEntity::new, MobCategory.MISC)
            .lang("Powder Barrel")
            .properties(builder -> builder.noLootTable().sized(0.98F, 0.98F).fireImmune().clientTrackingRange(10).updateInterval(10))
            .register();

    public static final EntityEntry<IndustrialTNTEntity> INDUSTRIAL_TNT = REGISTRATE
            .<IndustrialTNTEntity>entity("industrial_tnt", IndustrialTNTEntity::new, MobCategory.MISC)
            .lang("Industrial TNT")
            .properties(builder -> builder.noLootTable().sized(0.98F, 0.98F).fireImmune().clientTrackingRange(10).updateInterval(10))
            .register();

    public static final EntityEntry<Boat> RUBBER_BOAT = boat("rubber_boat", () -> GTItems.RUBBER_BOAT.get());
    public static final EntityEntry<ChestBoat> RUBBER_CHEST_BOAT = chestBoat("rubber_chest_boat",
            () -> GTItems.RUBBER_CHEST_BOAT.get());
    public static final EntityEntry<Boat> TREATED_WOOD_BOAT = boat("treated_wood_boat",
            () -> GTItems.TREATED_WOOD_BOAT.get());
    public static final EntityEntry<ChestBoat> TREATED_WOOD_CHEST_BOAT = chestBoat("treated_wood_chest_boat",
            () -> GTItems.TREATED_WOOD_CHEST_BOAT.get());

    // boats are an entity type per wood since 1.21.2; these match vanilla's boat entity types
    private static EntityEntry<Boat> boat(String name, Supplier<Item> dropItem) {
        return REGISTRATE
                .<Boat>entity(name, (type, level) -> new Boat(type, level, dropItem), MobCategory.MISC)
                .properties(builder -> builder.noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F)
                        .clientTrackingRange(10))
                .register();
    }

    private static EntityEntry<ChestBoat> chestBoat(String name, Supplier<Item> dropItem) {
        return REGISTRATE
                .<ChestBoat>entity(name, (type, level) -> new ChestBoat(type, level, dropItem), MobCategory.MISC)
                .properties(builder -> builder.noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F)
                        .clientTrackingRange(10))
                .register();
    }

    public static void init() {}
}
