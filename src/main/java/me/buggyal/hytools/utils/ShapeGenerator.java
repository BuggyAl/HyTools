/*
 *     HyTools, a collection of tools for Hytale
 *     Copyright (C) BuggyAl
 *
 *     This program is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     This program is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 *     Portions of this file are derived from WorldEdit,
 *     Copyright (C) sk89q <http://www.sk89q.com>
 *     Copyright (C) WorldEdit team and contributors
 *     Source: https://github.com/EngineHub/WorldEdit/blob/version/7.4.x/worldedit-core/src/main/java/com/sk89q/worldedit/EditSession.java
 */

package me.buggyal.hytools.utils;

import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.prefab.selection.mask.BlockPattern;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import org.joml.Vector3i;

import javax.annotation.Nonnull;
import java.util.Random;

public class ShapeGenerator {

    private ShapeGenerator() {
        throw new IllegalStateException("Utility class");
    }

    private static final int MIN_BLOCK_HEIGHT = 0;
    private static final int MAX_BLOCK_HEIGHT = 319;
    private static final Random RANDOM = new Random();
    private static final int SETBLOCK_SETTINGS = 4 | 8 | 16;

    private static boolean setBlock(int x, int y, int z, World world, BlockPattern pattern, boolean clear) {
        WorldChunk chunk = world.getChunk(ChunkUtil.indexChunkFromBlock(x, z));
        if (clear) chunk.setBlock(x, y, z, BlockType.EMPTY, SETBLOCK_SETTINGS);
        else chunk.setBlock(x, y, z, pattern.nextBlock(RANDOM), SETBLOCK_SETTINGS);
        return true;
    }

    public static int makeCylinder(Vector3i pos, BlockPattern pattern, World world, double radius, int height, boolean filled, boolean clear) {
        return makeCylinder(pos, pattern, world, radius, radius, height, filled, clear);
    }

    public static int makeCylinder(Vector3i pos, @Nonnull final BlockPattern pattern, World world, double radiusX, double radiusZ, int height, boolean filled, boolean clear) {
        if (pattern.isEmpty()) return 0;

        int affected = 0;
        radiusX += 0.5;
        radiusZ += 0.5;

        if (height == 0) return 0;
        else if (height < MIN_BLOCK_HEIGHT) {
            height = -height;
            pos = pos.sub(0, MIN_BLOCK_HEIGHT, 0);
        }

        if (pos.y() < 0) pos = pos.set(pos.x, 0, pos.z);
        else if (pos.y() + height - 1 > MAX_BLOCK_HEIGHT) {
            height = MAX_BLOCK_HEIGHT - pos.y() + 1;
        }

        final double invRadiusX = 1 / radiusX;
        final double invRadiusZ = 1 / radiusZ;

        final int ceilRadiusX = (int) Math.ceil(radiusX);
        final int ceilRadiusZ = (int) Math.ceil(radiusZ);

        double nextXn = 0;
        forX:
        for (int x = 0; x <= ceilRadiusX; ++x) {
            final double xn = nextXn;
            nextXn = (x + 1) * invRadiusX;
            double nextZn = 0;
            for (int z = 0; z <= ceilRadiusZ; ++z) {
                final double zn = nextZn;
                nextZn = (z + 1) * invRadiusZ;
                double distanceSq = lengthSq(xn, zn);
                if (distanceSq > 1) {
                    if (z == 0) {
                        break forX;
                    }
                    break;
                }
                if (!filled && lengthSq(nextXn, zn) <= 1 && lengthSq(xn, nextZn) <= 1) {
                    continue;
                }

                final int baseX = pos.x;
                final int baseY = pos.y;
                final int baseZ = pos.z;

                for (int y = 0; y < height; ++y) {
                    int worldY = baseY + y;
                    if (setBlock(baseX + x, worldY, baseZ + z, world, pattern, clear)) ++affected;
                    if (x != 0 && setBlock(baseX - x, worldY, baseZ + z, world, pattern, clear)) ++affected;
                    if (z != 0 && setBlock(baseX + x, worldY, baseZ - z, world, pattern, clear)) ++affected;
                    if (x != 0 && z != 0 && setBlock(baseX - x, worldY, baseZ - z, world, pattern, clear)) ++affected;
                }
            }
        }

        return affected;
    }

    public static int makeSphere(Vector3i pos, BlockPattern pattern, World world, double radius, boolean filled, boolean clear) {
        return makeSphere(pos, pattern, world, radius, radius, radius, filled, clear);
    }

    public static int makeSphere(Vector3i pos, BlockPattern pattern, World world, double radiusX, double radiusY, double radiusZ, boolean filled, boolean clear) {
        int affected = 0;

        radiusX += 0.5;
        radiusY += 0.5;
        radiusZ += 0.5;

        final double invRadiusX = 1.0 / radiusX;
        final double invRadiusY = 1.0 / radiusY;
        final double invRadiusZ = 1.0 / radiusZ;

        final int ceilRadiusX = (int) Math.ceil(radiusX);
        final int ceilRadiusY = (int) Math.ceil(radiusY);
        final int ceilRadiusZ = (int) Math.ceil(radiusZ);

        final int baseX = pos.x;
        final int baseY = pos.y;
        final int baseZ = pos.z;

        double nextXn = 0;
        forX:
        for (int x = 0; x <= ceilRadiusX; ++x) {
            final double xn = nextXn;
            nextXn = (x + 1) * invRadiusX;
            double nextYn = 0;
            forY:
            for (int y = 0; y <= ceilRadiusY; ++y) {
                final double yn = nextYn;
                nextYn = (y + 1) * invRadiusY;
                double nextZn = 0;
                for (int z = 0; z <= ceilRadiusZ; ++z) {
                    final double zn = nextZn;
                    nextZn = (z + 1) * invRadiusZ;
                    if (lengthSq(xn, yn, zn) > 1) {
                        if (z == 0) {
                            if (y == 0) break forX;
                            break forY;
                        }
                        break;
                    }
                    if (!filled && lengthSq(nextXn, yn, zn) <= 1 && lengthSq(xn, nextYn, zn) <= 1 && lengthSq(xn, yn, nextZn) <= 1)
                        continue;

                    if (setBlock(baseX + x, baseY + y, baseZ + z, world, pattern, clear)) ++affected;
                    if (x != 0 && setBlock(baseX - x, baseY + y, baseZ + z, world, pattern, clear)) ++affected;
                    if (y != 0 && setBlock(baseX + x, baseY - y, baseZ + z, world, pattern, clear)) ++affected;
                    if (z != 0 && setBlock(baseX + x, baseY + y, baseZ - z, world, pattern, clear)) ++affected;
                    if (x != 0 && y != 0 && setBlock(baseX - x, baseY - y, baseZ + z, world, pattern, clear))
                        ++affected;
                    if (y != 0 && z != 0 && setBlock(baseX + x, baseY - y, baseZ - z, world, pattern, clear))
                        ++affected;
                    if (x != 0 && z != 0 && setBlock(baseX - x, baseY + y, baseZ - z, world, pattern, clear))
                        ++affected;
                    if (x != 0 && y != 0 && z != 0 && setBlock(baseX - x, baseY - y, baseZ - z, world, pattern, clear))
                        ++affected;
                }
            }
        }

        return affected;
    }

    private static double lengthSq(double x, double y, double z) {
        return (x * x) + (y * y) + (z * z);
    }

    private static double lengthSq(double x, double z) {
        return (x * x) + (z * z);
    }

}
