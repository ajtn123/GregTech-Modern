package com.gregtechceu.gtceu.data.model.generator;

import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import org.jetbrains.annotations.Nullable;

import java.io.FileNotFoundException;
import java.util.List;
import java.util.function.Function;

/**
 * Tells model builders whether the textures and models they refer to exist. Generated resources count as existing.
 * When checking is disabled, everything exists.
 */
public class ExistingFileHelper {

    public interface IResourceType {

        PackType getPackType();

        String getSuffix();

        String getPrefix();
    }

    public record ResourceType(PackType packType, String suffix, String prefix) implements IResourceType {

        @Override
        public PackType getPackType() {
            return packType;
        }

        @Override
        public String getSuffix() {
            return suffix;
        }

        @Override
        public String getPrefix() {
            return prefix;
        }
    }

    public static final ResourceType TEXTURE = new ResourceType(PackType.CLIENT_RESOURCES, ".png", "textures");
    public static final ResourceType MODEL = new ResourceType(PackType.CLIENT_RESOURCES, ".json", "models");

    private final Multimap<PackType, Identifier> generated = HashMultimap.create();
    private final @Nullable Function<PackType, ResourceManager> managers;
    private final boolean enabled;

    /**
     * @param managers the resources to check against, by pack type
     * @param enabled  whether to check at all
     */
    public ExistingFileHelper(@Nullable Function<PackType, ResourceManager> managers, boolean enabled) {
        this.managers = managers;
        this.enabled = enabled && managers != null;
    }

    /**
     * @return a helper that treats every resource as existing
     */
    public static ExistingFileHelper unchecked() {
        return new ExistingFileHelper(null, false);
    }

    public boolean isEnabled() {
        return enabled;
    }

    protected ResourceManager getResourceManager(PackType packType) {
        if (managers == null) {
            throw new IllegalStateException("This file helper has no resources");
        }
        return managers.apply(packType);
    }

    protected static Identifier getLocation(Identifier base, String prefix, String suffix) {
        return base.withPath(path -> prefix + "/" + path + suffix);
    }

    public boolean exists(Identifier loc, PackType packType) {
        if (!isEnabled()) return true;
        return generated.get(packType).contains(loc) || getResourceManager(packType).getResource(loc).isPresent();
    }

    public boolean exists(Identifier loc, IResourceType type) {
        return exists(getLocation(loc, type.getPrefix(), type.getSuffix()), type.getPackType());
    }

    public boolean exists(Identifier loc, PackType packType, String pathSuffix, String pathPrefix) {
        return exists(getLocation(loc, pathPrefix, pathSuffix), packType);
    }

    public void trackGenerated(Identifier loc, IResourceType type) {
        trackGenerated(loc, type.getPackType(), type.getSuffix(), type.getPrefix());
    }

    public void trackGenerated(Identifier loc, PackType packType, String pathSuffix, String pathPrefix) {
        generated.put(packType, getLocation(loc, pathPrefix, pathSuffix));
    }

    public Resource getResource(Identifier loc, PackType packType, String pathSuffix,
                                String pathPrefix) throws FileNotFoundException {
        return getResource(getLocation(loc, pathPrefix, pathSuffix), packType);
    }

    public Resource getResource(Identifier loc, PackType packType) throws FileNotFoundException {
        return getResourceManager(packType).getResource(loc)
                .orElseThrow(() -> new FileNotFoundException(loc.toString()));
    }

    public List<Resource> getResourceStack(Identifier loc, PackType packType) {
        return getResourceManager(packType).getResourceStack(loc);
    }
}
