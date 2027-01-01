package com.gregtechceu.gtceu.client.model.ctm;

import com.gregtechceu.gtceu.client.model.quad.MutableQuadView;
import com.gregtechceu.gtceu.client.util.ModelEventHelper;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * Connects the textures of neighbouring blocks. A face is drawn in four quarters, and each quarter comes from the tile
 * of the texture that has the right edges. {@code docs/content/Modpacks/Other-Topics/Connected-Textures.md} shows the
 * tiles.
 */
@UtilityClass
public class ConnectedTextures {

    /** The pack can supply the same renderer for casing models and the final quads of formed machines. */
    @FunctionalInterface
    public interface Renderer {
        boolean render(BlockAndTintGetter level, BlockPos pos, BlockState state, BakedQuad face, List<BakedQuad> output);
    }

    private static Renderer renderer;

    public static void setRenderer(Renderer renderer) {
        ConnectedTextures.renderer = renderer;
    }

    /** The tiles of a connected texture and where they are in the connection texture, which is two tiles wide. */
    @RequiredArgsConstructor
    private enum Tile {

        /** Edges all around. This one is the normal texture instead of a part of the connection texture. */
        SINGLE(0, 0),
        /** No edges. */
        INNER(0, 0),
        /** Edges on the left and right, for blocks on top of each other. */
        COLUMN(1, 0),
        /** Edges at the top and bottom, for blocks next to each other. */
        ROW(0, 1),
        /** Only the corners, for blocks that have neighbours on both sides but none diagonally between them. */
        CORNER(1, 1);

        private final int x;
        private final int y;
    }

    /**
     * @param face  the block face that the quads are on
     * @param quads the quads of that face
     * @return the quads, with those split into quarters that have a connected texture
     */
    public static List<BakedQuad> connect(BlockAndTintGetter level, BlockPos pos, BlockState state, Direction face,
                                          List<BakedQuad> quads) {
        List<BakedQuad> connected = new ArrayList<>(quads.size());
        Tile[] tiles = null;
        for (BakedQuad quad : quads) {
            TextureAtlasSprite connections = ModelEventHelper.CTM_SPRITE_CACHE
                    .get(quad.materialInfo().sprite().contents().name());
            if (connections == null) {
                connected.add(quad);
                continue;
            }
            if (renderer != null && renderer.render(level, pos, state, quad, connected)) continue;
            if (tiles == null) {
                tiles = findTiles(level, pos, state, face);
            }
            addQuarters(quad, face, tiles, connections, connected);
        }
        return connected;
    }

    /** Finds the tiles for the top left, top right, bottom left and bottom right quarter of a face. */
    private static Tile[] findTiles(BlockAndTintGetter level, BlockPos pos, BlockState state, Direction face) {
        Direction[] horizontal = { right(face).getOpposite(), right(face) };
        Direction[] vertical = { down(face).getOpposite(), down(face) };
        boolean[] row = new boolean[2];
        boolean[] column = new boolean[2];
        for (int i = 0; i < 2; i++) {
            row[i] = connects(level, pos, state, face, pos.relative(horizontal[i]));
            column[i] = connects(level, pos, state, face, pos.relative(vertical[i]));
        }

        Tile[] tiles = new Tile[4];
        for (int quarter = 0; quarter < 4; quarter++) {
            int x = quarter % 2;
            int y = quarter / 2;
            if (row[x] && column[y]) {
                BlockPos diagonal = pos.relative(horizontal[x]).relative(vertical[y]);
                tiles[quarter] = connects(level, pos, state, face, diagonal) ? Tile.INNER : Tile.CORNER;
            } else {
                tiles[quarter] = row[x] ? Tile.ROW : column[y] ? Tile.COLUMN : Tile.SINGLE;
            }
        }
        return tiles;
    }

    /** The direction of the right edge of an upright texture on a face. */
    private static Direction right(Direction face) {
        return switch (face) {
            case DOWN, UP, SOUTH -> Direction.EAST;
            case NORTH -> Direction.WEST;
            case WEST -> Direction.SOUTH;
            case EAST -> Direction.NORTH;
        };
    }

    /** The direction of the bottom edge of an upright texture on a face. */
    private static Direction down(Direction face) {
        return switch (face) {
            case DOWN -> Direction.NORTH;
            case UP -> Direction.SOUTH;
            case NORTH, SOUTH, WEST, EAST -> Direction.DOWN;
        };
    }

    /** Whether a neighbour looks the same on this face, unless a block that also looks the same covers it there. */
    private static boolean connects(BlockAndTintGetter level, BlockPos pos, BlockState state, Direction face,
                                    BlockPos neighbourPos) {
        BlockState neighbour = level.getBlockState(neighbourPos);
        BlockState look = state.getAppearance(level, pos, face, neighbour, neighbourPos);
        if (look != neighbour.getAppearance(level, neighbourPos, face, state, pos)) {
            return false;
        }
        BlockPos coverPos = neighbourPos.relative(face);
        return look != level.getBlockState(coverPos).getAppearance(level, coverPos, face, state, pos);
    }

    private static void addQuarters(BakedQuad quad, Direction face, Tile[] tiles, TextureAtlasSprite connections,
                                    List<BakedQuad> quads) {
        TextureAtlasSprite texture = quad.materialInfo().sprite();
        MutableQuadView view = MutableQuadView.getInstance()
                .fromVanilla(quad, face)
                .spriteUnbake(texture, 0);

        // Models may rotate or mirror a texture. Draw it upright, so its edges are where the neighbours are.
        Vector3f toRight = right(face).step();
        Vector3f toBottom = down(face).step();
        Vector3f center = new Vector3f();
        float minU = Float.MAX_VALUE, minV = Float.MAX_VALUE, maxU = -Float.MAX_VALUE, maxV = -Float.MAX_VALUE;
        for (int i = 0; i < 4; i++) {
            center.add(view.copyPos(i));
            minU = Math.min(minU, view.u(i));
            minV = Math.min(minV, view.v(i));
            maxU = Math.max(maxU, view.u(i));
            maxV = Math.max(maxV, view.v(i));
        }
        center.div(4);
        int[] corners = new int[4];
        Vector3f[] positions = new Vector3f[4];
        for (int i = 0; i < 4; i++) {
            Vector3f position = view.copyPos(i);
            Vector3f offset = new Vector3f(position).sub(center);
            corners[i] = (offset.dot(toRight) > 0 ? 1 : 0) + (offset.dot(toBottom) > 0 ? 2 : 0);
            positions[corners[i]] = position;
        }
        Vector3f origin = positions[0];
        if (origin == null || positions[1] == null || positions[2] == null || positions[3] == null) {
            quads.add(quad); // not a rectangle along the edges of the face
            return;
        }
        Vector3f width = positions[1].sub(origin);
        Vector3f height = positions[2].sub(origin);

        for (int quarter = 0; quarter < 4; quarter++) {
            // the part of the quad that shows this quarter of the texture
            float left = quarter % 2 == 0 ? minU : Math.max(minU, 0.5F);
            float right = quarter % 2 == 0 ? Math.min(maxU, 0.5F) : maxU;
            float top = quarter / 2 == 0 ? minV : Math.max(minV, 0.5F);
            float bottom = quarter / 2 == 0 ? Math.min(maxV, 0.5F) : maxV;
            if (right - left < Mth.EPSILON || bottom - top < Mth.EPSILON) {
                continue;
            }
            Tile tile = tiles[quarter];
            for (int i = 0; i < 4; i++) {
                float u = corners[i] % 2 == 0 ? left : right;
                float v = corners[i] / 2 == 0 ? top : bottom;
                view.pos(i, new Vector3f(width).mul((u - minU) / (maxU - minU))
                        .add(new Vector3f(height).mul((v - minV) / (maxV - minV)))
                        .add(origin));
                if (tile == Tile.SINGLE) {
                    view.uv(i, u, v);
                } else {
                    view.uv(i, (tile.x + u) / 2, (tile.y + v) / 2);
                }
            }
            TextureAtlasSprite sprite = tile == Tile.SINGLE ? texture : connections;
            view.spriteBake(sprite, MutableQuadView.BAKE_ROTATE_NONE);
            view.populateMissingNormals();
            quads.add(view.toBakedQuad(sprite)
                    .gtceu$setTextureKey(quad.gtceu$getTextureKey())
                    .gtceu$setFaceLayer(quad.gtceu$getFaceLayer()));
        }
    }
}
