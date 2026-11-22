/*
 * MittelLib
 * Copyright (C) 2026 lijinhong11(mmmjjkx)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
*/
package io.github.lijinhong11.mittellib.math;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

/**
 * Represents a cuboid (rectangular) area defined by two block positions.
 *
 * @param pos1 the point 1
 * @param pos2 the point 2
 */
public record CuboidArea(@NotNull BlockPos pos1, @NotNull BlockPos pos2) implements AreaOfBlocks {
    /**
     * Construct a cuboid area
     * @param pos1 the point 1
     * @param pos2 the point 2
     */
    public CuboidArea {
        Objects.requireNonNull(pos1, "pos1 = null");
        Objects.requireNonNull(pos2, "pos2 = null");
    }

    /**
     * Creates a CuboidArea from two Bukkit Locations.
     *
     * @param loc1 the first location
     * @param loc2 the second location
     * @return a new CuboidArea
     */
    public static @NotNull CuboidArea createFromLocation(@NotNull Location loc1, @NotNull Location loc2) {
        return new CuboidArea(BlockPos.fromLocation(loc1), BlockPos.fromLocation(loc2));
    }

    /**
     * Gets the minimum corner position of this cuboid area.
     *
     * @return the minimum BlockPos
     */
    public @NotNull BlockPos getMin() {
        return new BlockPos(Math.min(pos1.x(), pos2.x()), Math.min(pos1.y(), pos2.y()), Math.min(pos1.z(), pos2.z()));
    }

    /**
     * Gets the maximum corner position of this cuboid area.
     *
     * @return the maximum BlockPos
     */
    public @NotNull BlockPos getMax() {
        return new BlockPos(Math.max(pos1.x(), pos2.x()), Math.max(pos1.y(), pos2.y()), Math.max(pos1.z(), pos2.z()));
    }

    /**
     * Gets the center location of this cuboid area in the specified world.
     *
     * @param world the world for the location
     * @return the center location
     */
    public @NotNull Location getCenterLocation(final @NotNull World world) {
        int minX = Math.min(pos1.x(), pos2.x());
        int maxX = Math.max(pos1.x(), pos2.x());
        int minZ = Math.min(pos1.z(), pos2.z());
        int maxZ = Math.max(pos1.z(), pos2.z());
        double centerX = (minX + maxX) / 2.0 + 0.5;
        double centerZ = (minZ + maxZ) / 2.0 + 0.5;
        return new Location(world, centerX, Math.max(pos1.y(), pos2.y()) + 1, centerZ);
    }

    /**
     * Expands this cuboid area by the specified amount in all directions.
     *
     * @param x the amount to expand in X direction
     * @return a new expanded CuboidArea
     */
    public @NotNull CuboidArea expand(final int x) {
        return expand(x, 0);
    }

    /**
     * Expands this cuboid area by the specified amounts in X and Y directions.
     *
     * @param x the amount to expand in X direction
     * @param y the amount to expand in Y direction
     * @return a new expanded CuboidArea
     */
    public @NotNull CuboidArea expand(final int x, final int y) {
        return expand(x, y, 0);
    }

    /**
     * Expands this cuboid area by the specified amounts in all directions.
     *
     * @param x the amount to expand in X direction
     * @param y the amount to expand in Y direction
     * @param z the amount to expand in Z direction
     * @return a new expanded CuboidArea
     */
    public @NotNull CuboidArea expand(final int x, final int y, final int z) {
        return new CuboidArea(pos1.minus(x, y, z), pos2.plus(x, y, z));
    }

    public boolean contains(final @NotNull BlockPos pos) {
        int x = pos.x();
        int y = pos.y();
        int z = pos.z();
        return x >= Math.min(pos1.x(), pos2.x())
                && x <= Math.max(pos1.x(), pos2.x())
                && y >= Math.min(pos1.y(), pos2.y())
                && y <= Math.max(pos1.y(), pos2.y())
                && z >= Math.min(pos1.z(), pos2.z())
                && z <= Math.max(pos1.z(), pos2.z());
    }

    /**
     * Gets the size of this cuboid area in the X direction.
     *
     * @return the X size (in blocks)
     */
    public int sizeX() {
        return Math.abs(pos1.x() - pos2.x()) + 1;
    }

    /**
     * Gets the size of this cuboid area in the Y direction.
     *
     * @return the Y size (in blocks)
     */
    public int sizeY() {
        return Math.abs(pos1.y() - pos2.y()) + 1;
    }

    /**
     * Gets the size of this cuboid area in the Z direction.
     *
     * @return the Z size (in blocks)
     */
    public int sizeZ() {
        return Math.abs(pos1.z() - pos2.z()) + 1;
    }

    public int volume() {
        return sizeX() * sizeY() * sizeZ();
    }

    @Override
    public @NotNull AreaType getType() {
        return AreaType.CUBOID;
    }

    /**
     * Performs an action for each block position in this cuboid area.
     *
     * @param action the action to perform for each position
     */
    public void forEach(final @NotNull Consumer<BlockPos> action) {
        int minX = Math.min(pos1.x(), pos2.x());
        int maxX = Math.max(pos1.x(), pos2.x());
        int minY = Math.min(pos1.y(), pos2.y());
        int maxY = Math.max(pos1.y(), pos2.y());
        int minZ = Math.min(pos1.z(), pos2.z());
        int maxZ = Math.max(pos1.z(), pos2.z());
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    action.accept(new BlockPos(x, y, z));
                }
            }
        }
    }

    public @NotNull List<BlockPos> asPosList() {
        List<BlockPos> list = new ObjectArrayList<>(volume());
        forEach(list::add);
        return list;
    }

    @Override
    public @NotNull String toString() {
        return "CuboidArea{" + getMin() + " -> " + getMax() + '}';
    }
}
