package com.gregtechceu.gtceu.data.model.generator;

import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;

import com.google.common.base.Preconditions;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;

/**
 * Builds a block or item model file.
 *
 * @param <T> the builder's own type
 */
@SuppressWarnings("unchecked")
public class ModelBuilder<T extends ModelBuilder<T>> extends ModelFile {

    protected @Nullable ModelFile parent;
    protected final Map<String, String> textures = new LinkedHashMap<>();
    protected final TransformsBuilder transforms = new TransformsBuilder();
    protected final ExistingFileHelper existingFileHelper;

    protected @Nullable String renderType = null;
    protected @Nullable Boolean ambientOcclusion = null;
    protected UnbakedModel.@Nullable GuiLight guiLight = null;

    protected final List<ElementBuilder> elements = new ArrayList<>();

    protected @Nullable CustomLoaderBuilder<T> customLoader = null;
    /** How this model refers to the models it uses; set by the provider that made it. */
    protected ModelSerializer serializer = ModelSerializer.SIMPLE;

    protected ModelBuilder(Identifier outputLocation, ExistingFileHelper existingFileHelper) {
        super(outputLocation);
        this.existingFileHelper = existingFileHelper;
    }

    protected T self() {
        return (T) this;
    }

    @Override
    protected boolean exists() {
        return true;
    }

    public ModelSerializer getSerializer() {
        return serializer;
    }

    public ExistingFileHelper getExistingFileHelper() {
        return existingFileHelper;
    }

    public @Nullable ModelFile getParent() {
        return parent;
    }

    public @Nullable CustomLoaderBuilder<T> getCustomLoader() {
        return customLoader;
    }

    public T parent(ModelFile parent) {
        Preconditions.checkNotNull(parent, "Parent must not be null");
        parent.assertExistence();
        this.parent = parent;
        return self();
    }

    /**
     * @param key     the texture slot
     * @param texture a texture location, or a reference to another slot ({@code #slot})
     */
    public T texture(String key, String texture) {
        Preconditions.checkNotNull(key, "Key must not be null");
        Preconditions.checkNotNull(texture, "Texture must not be null");
        if (texture.charAt(0) == '#') {
            this.textures.put(key, texture);
            return self();
        } else {
            // a texture without a namespace belongs to this model's namespace
            return texture(key, texture.indexOf(':') >= 0 ? Identifier.parse(texture) :
                    Identifier.fromNamespaceAndPath(getUncheckedLocation().getNamespace(), texture));
        }
    }

    public T texture(String key, Identifier texture) {
        Preconditions.checkNotNull(key, "Key must not be null");
        Preconditions.checkNotNull(texture, "Texture must not be null");
        Preconditions.checkArgument(existingFileHelper.exists(texture, ExistingFileHelper.TEXTURE),
                "Texture %s does not exist in any known resource pack", texture);
        this.textures.put(key, texture.toString());
        return self();
    }

    /**
     * 26.1 picks a quad's chunk layer from its texture's transparency, so only {@code translucent} has an effect:
     * it forces this model's textures translucent.
     */
    public T renderType(String renderType) {
        Preconditions.checkNotNull(renderType, "Render type must not be null");
        return renderType(Identifier.parse(renderType));
    }

    public T renderType(Identifier renderType) {
        Preconditions.checkNotNull(renderType, "Render type must not be null");
        this.renderType = renderType.getPath();
        return self();
    }

    public TransformsBuilder transforms() {
        return transforms;
    }

    public T ao(boolean ao) {
        this.ambientOcclusion = ao;
        return self();
    }

    public T guiLight(UnbakedModel.GuiLight light) {
        this.guiLight = light;
        return self();
    }

    public ElementBuilder element() {
        Preconditions.checkState(customLoader == null || customLoader.allowInlineElements,
                "Custom model loader %s does not support inline elements", customLoader);
        ElementBuilder ret = new ElementBuilder();
        elements.add(ret);
        return ret;
    }

    public ElementBuilder element(int index) {
        Preconditions.checkElementIndex(index, elements.size(), "Element index");
        return elements.get(index);
    }

    public int getElementCount() {
        return elements.size();
    }

    public <L extends CustomLoaderBuilder<T>> L customLoader(BiFunction<T, ExistingFileHelper, L> customLoaderFactory) {
        Preconditions.checkNotNull(customLoaderFactory, "customLoaderFactory must not be null");
        L customLoader = customLoaderFactory.apply(self(), existingFileHelper);
        this.customLoader = customLoader;
        return customLoader;
    }

    public JsonObject toJson() {
        JsonObject root = new JsonObject();

        if (this.parent != null) {
            root.addProperty("parent", serializeLocation(this.parent.getLocation()));
        }
        if (this.ambientOcclusion != null) {
            root.addProperty("ambientocclusion", this.ambientOcclusion);
        }
        if (this.guiLight != null) {
            root.addProperty("gui_light", this.guiLight.getSerializedName());
        }

        JsonObject display = this.transforms.toJson();
        if (!display.isEmpty()) {
            root.add("display", display);
        }

        if (!this.textures.isEmpty()) {
            JsonObject textures = new JsonObject();
            boolean translucent = "translucent".equals(this.renderType);
            for (Map.Entry<String, String> e : this.textures.entrySet()) {
                String value = serializeTexture(e.getValue());
                if (translucent && value.charAt(0) != '#') {
                    JsonObject material = new JsonObject();
                    material.addProperty("sprite", value);
                    material.addProperty("force_translucent", true);
                    textures.add(e.getKey(), material);
                } else {
                    textures.addProperty(e.getKey(), value);
                }
            }
            root.add("textures", textures);
        }

        if (!this.elements.isEmpty()) {
            JsonArray elements = new JsonArray();
            this.elements.stream().map(ElementBuilder::toJson).forEach(elements::add);
            root.add("elements", elements);
        }

        if (this.customLoader != null) {
            return this.customLoader.toJson(root);
        }
        return root;
    }

    protected static String serializeTexture(String texture) {
        return texture.charAt(0) == '#' ? texture : serializeLocation(Identifier.parse(texture));
    }

    protected static String serializeLocation(Identifier location) {
        return location.getNamespace().equals(Identifier.DEFAULT_NAMESPACE) ? location.getPath() :
                location.toString();
    }

    private static JsonArray toArray(float... values) {
        JsonArray array = new JsonArray();
        for (float value : values) {
            array.add(serializeFloat(value));
        }
        return array;
    }

    private static Number serializeFloat(float f) {
        return f == (int) f ? (Number) (int) f : (Number) f;
    }

    public enum FaceRotation {

        ZERO(0),
        CLOCKWISE_90(90),
        UPSIDE_DOWN(180),
        COUNTERCLOCKWISE_90(270);

        final int rotation;

        FaceRotation(int rotation) {
            this.rotation = rotation;
        }
    }

    public class ElementBuilder {

        private float fromX, fromY, fromZ;
        private float toX = 16, toY = 16, toZ = 16;
        private final Map<Direction, FaceBuilder> faces = new LinkedHashMap<>();
        private @Nullable RotationBuilder rotation;
        private boolean shade = true;
        private int lightEmission = 0;

        private static void validateCoordinate(float coord, char name) {
            Preconditions.checkArgument(!(coord < -16.0F) && !(coord > 32.0F),
                    "Position " + name + " out of range, must be within [-16, 32]. Found: %s", coord);
        }

        private static void validatePosition(float x, float y, float z) {
            validateCoordinate(x, 'x');
            validateCoordinate(y, 'y');
            validateCoordinate(z, 'z');
        }

        public ElementBuilder from(float x, float y, float z) {
            validatePosition(x, y, z);
            this.fromX = x;
            this.fromY = y;
            this.fromZ = z;
            return this;
        }

        public ElementBuilder to(float x, float y, float z) {
            validatePosition(x, y, z);
            this.toX = x;
            this.toY = y;
            this.toZ = z;
            return this;
        }

        public FaceBuilder face(Direction dir) {
            Preconditions.checkNotNull(dir, "Direction must not be null");
            return faces.computeIfAbsent(dir, FaceBuilder::new);
        }

        public RotationBuilder rotation() {
            if (this.rotation == null) {
                this.rotation = new RotationBuilder();
            }
            return this.rotation;
        }

        public ElementBuilder shade(boolean shade) {
            this.shade = shade;
            return this;
        }

        public ElementBuilder lightEmission(int lightEmission) {
            this.lightEmission = lightEmission;
            return this;
        }

        public ElementBuilder allFaces(BiConsumer<Direction, FaceBuilder> action) {
            for (Direction dir : Direction.values()) {
                action.accept(dir, face(dir));
            }
            return this;
        }

        public ElementBuilder allFacesExcept(BiConsumer<Direction, FaceBuilder> action, Set<Direction> except) {
            for (Direction dir : Direction.values()) {
                if (!except.contains(dir)) {
                    action.accept(dir, face(dir));
                }
            }
            return this;
        }

        /**
         * Applies an action to the faces this element has so far.
         */
        public ElementBuilder faces(BiConsumer<Direction, FaceBuilder> action) {
            this.faces.forEach(action);
            return this;
        }

        public ElementBuilder textureAll(String texture) {
            return allFaces((dir, f) -> f.texture(texture));
        }

        /**
         * Sets the texture of the faces this element has so far.
         */
        public ElementBuilder texture(String texture) {
            return faces((dir, f) -> f.texture(texture));
        }

        /**
         * Gives every face the texture and its own side as cull face.
         */
        public ElementBuilder cube(String texture) {
            return allFaces((dir, f) -> f.texture(texture).cullface(dir));
        }

        public ElementBuilder emissivity(int blockLight, int skyLight) {
            return allFaces((dir, f) -> f.emissivity(blockLight, skyLight));
        }

        public ElementBuilder ao(boolean ao) {
            return allFaces((dir, f) -> f.ao(ao));
        }

        public ElementBuilder color(int color) {
            return allFaces((dir, f) -> f.color(color));
        }

        public T end() {
            return self();
        }

        JsonObject toJson() {
            JsonObject element = new JsonObject();
            element.add("from", toArray(fromX, fromY, fromZ));
            element.add("to", toArray(toX, toY, toZ));
            if (rotation != null) {
                element.add("rotation", rotation.toJson());
            }
            if (!shade) {
                element.addProperty("shade", false);
            }
            if (lightEmission != 0) {
                element.addProperty("light_emission", lightEmission);
            }
            JsonObject faces = new JsonObject();
            for (Direction dir : Direction.values()) {
                FaceBuilder face = this.faces.get(dir);
                if (face != null) {
                    faces.add(dir.getSerializedName(), face.toJson());
                }
            }
            if (!faces.isEmpty()) {
                element.add("faces", faces);
            }
            return element;
        }

        public class FaceBuilder {

            private @Nullable Direction cullface;
            private int tintindex = -1;
            private @Nullable String texture;
            private float @Nullable [] uvs;
            private FaceRotation rotation = FaceRotation.ZERO;
            private int color = 0xFFFFFFFF;
            private int lightEmission = 0;
            private boolean ambientOcclusion = true;

            FaceBuilder(Direction dir) {}

            public FaceBuilder cullface(@Nullable Direction dir) {
                this.cullface = dir;
                return this;
            }

            public FaceBuilder tintindex(int index) {
                this.tintindex = index;
                return this;
            }

            public FaceBuilder texture(String texture) {
                Preconditions.checkNotNull(texture, "Texture must not be null");
                this.texture = texture;
                return this;
            }

            public FaceBuilder uvs(float u1, float v1, float u2, float v2) {
                this.uvs = new float[] { u1, v1, u2, v2 };
                return this;
            }

            public FaceBuilder rotation(FaceRotation rot) {
                Preconditions.checkNotNull(rot, "Rotation must not be null");
                this.rotation = rot;
                return this;
            }

            /**
             * 26.1 faces have one light emission value; the larger of the two is used.
             */
            public FaceBuilder emissivity(int blockLight, int skyLight) {
                this.lightEmission = Mth.clamp(Math.max(blockLight, skyLight), 0, 15);
                return this;
            }

            public FaceBuilder color(int color) {
                this.color = color;
                return this;
            }

            public FaceBuilder ao(boolean ao) {
                this.ambientOcclusion = ao;
                return this;
            }

            public ElementBuilder end() {
                return ElementBuilder.this;
            }

            JsonObject toJson() {
                Preconditions.checkNotNull(texture, "No texture set for face");
                JsonObject face = new JsonObject();
                face.addProperty("texture", serializeTexture(texture));
                if (uvs != null) {
                    face.add("uv", toArray(uvs));
                }
                if (cullface != null) {
                    face.addProperty("cullface", cullface.getSerializedName());
                }
                if (rotation != FaceRotation.ZERO) {
                    face.addProperty("rotation", rotation.rotation);
                }
                if (tintindex != -1) {
                    face.addProperty("tintindex", tintindex);
                }
                if (color != 0xFFFFFFFF || lightEmission != 0 || !ambientOcclusion) {
                    JsonObject data = new JsonObject();
                    if (color != 0xFFFFFFFF) data.addProperty("color", Integer.toHexString(color));
                    if (lightEmission != 0) data.addProperty("light_emission", lightEmission);
                    if (!ambientOcclusion) data.addProperty("ambient_occlusion", false);
                    face.add("neoforge_data", data);
                }
                return face;
            }
        }

        public class RotationBuilder {

            private float originX = 8, originY = 8, originZ = 8;
            private Direction.Axis axis = Direction.Axis.Y;
            private float angle;
            private boolean rescale;

            public RotationBuilder origin(float x, float y, float z) {
                this.originX = x;
                this.originY = y;
                this.originZ = z;
                return this;
            }

            public RotationBuilder axis(Direction.Axis axis) {
                Preconditions.checkNotNull(axis, "Axis must not be null");
                this.axis = axis;
                return this;
            }

            public RotationBuilder angle(float angle) {
                this.angle = angle;
                return this;
            }

            public RotationBuilder rescale(boolean rescale) {
                this.rescale = rescale;
                return this;
            }

            public ElementBuilder end() {
                return ElementBuilder.this;
            }

            JsonObject toJson() {
                JsonObject rotation = new JsonObject();
                rotation.add("origin", toArray(originX, originY, originZ));
                rotation.addProperty("axis", axis.getSerializedName());
                rotation.addProperty("angle", serializeFloat(angle));
                if (rescale) {
                    rotation.addProperty("rescale", true);
                }
                return rotation;
            }
        }
    }

    public class TransformsBuilder {

        private final Map<ItemDisplayContext, TransformVecBuilder> transforms = new LinkedHashMap<>();

        public TransformVecBuilder transform(ItemDisplayContext type) {
            Preconditions.checkNotNull(type, "Perspective cannot be null");
            return transforms.computeIfAbsent(type, TransformVecBuilder::new);
        }

        public T end() {
            return self();
        }

        JsonObject toJson() {
            JsonObject display = new JsonObject();
            for (var entry : transforms.entrySet()) {
                display.add(entry.getKey().getSerializedName(), entry.getValue().toJson());
            }
            return display;
        }

        public class TransformVecBuilder {

            private float[] rotation = new float[3];
            private float[] translation = new float[3];
            private float[] scale = { 1, 1, 1 };

            TransformVecBuilder(ItemDisplayContext type) {}

            public TransformVecBuilder rotation(float x, float y, float z) {
                this.rotation = new float[] { x, y, z };
                return this;
            }

            public TransformVecBuilder translation(float x, float y, float z) {
                this.translation = new float[] { x, y, z };
                return this;
            }

            public TransformVecBuilder scale(float sc) {
                return scale(sc, sc, sc);
            }

            public TransformVecBuilder scale(float x, float y, float z) {
                this.scale = new float[] { x, y, z };
                return this;
            }

            public TransformsBuilder end() {
                return TransformsBuilder.this;
            }

            JsonObject toJson() {
                JsonObject transform = new JsonObject();
                if (!Arrays.equals(rotation, new float[3])) transform.add("rotation", toArray(rotation));
                if (!Arrays.equals(translation, new float[3])) transform.add("translation", toArray(translation));
                if (!Arrays.equals(scale, new float[] { 1, 1, 1 })) transform.add("scale", toArray(scale));
                return transform;
            }
        }
    }
}
