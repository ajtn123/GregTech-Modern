package com.gregtechceu.gtceu.api.addon;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.OreProperty;
import com.gregtechceu.gtceu.api.registry.registrate.entry.TagPrefixEntry;

/**
 * A single material pass for one recipe reload. GT tests eligibility before offering a job.
 * Return true only when the provider takes responsibility for the whole operation on that grade.
 * Returning false keeps the native recipe, including any pack-specific material properties.
 */
public interface MaterialChemistry {

    MaterialChemistry NATIVE = new MaterialChemistry() {};

    default boolean decompose(Material material) {
        return false;
    }

    /** Both water and distilled water variants. */
    default boolean crystallize(Material material) {
        return false;
    }

    /** The temperature and cost include any overrides inherited from the parent blast recipe. */
    default boolean coolIngot(Material material, int blastKelvin, int ticks, int euPerTick) {
        return false;
    }

    /** Thermal separation, bathing, sifting or dust recovery. Washing, grinding and smelting stay in GT. */
    default boolean refineOre(Material material, OreProperty ore, TagPrefixEntry grade) {
        return false;
    }

    /** Publish any collected recipes before the ordinary chemistry and addon passes start. */
    default void finish() {}
}
