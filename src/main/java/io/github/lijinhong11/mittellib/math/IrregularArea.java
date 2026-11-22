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

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import org.jetbrains.annotations.NotNull;

/**
 * Represents an area made of an arbitrary set of blocks instead of a regular shape.
 *
 * <p>Positions are stored keyed by {@link BlockPos#getBlockKey()}, so lookups, additions and
 * removals are constant time and duplicate positions are collapsed automatically.
 */
public final class IrregularArea implements AreaOfBlocks {
    private final Long2ObjectOpenHashMap<@NotNull BlockPos> posMap = new Long2ObjectOpenHashMap<>();

    /**
     * Creates an empty irregular area.
     */
    public IrregularArea() {}

    /**
     * Creates an irregular area containing all the given positions.
     *
     * @param positions the positions to add
     */
    public IrregularArea(final @NotNull Collection<BlockPos> positions) {
        addAll(positions);
    }

    /**
     * Creates an irregular area from every position of another area.
     *
     * @param area the source area
     */
    public IrregularArea(final @NotNull AreaOfBlocks area) {
        Objects.requireNonNull(area, "area");
        area.forEach(this::add);
    }

    /**
     * Creates an irregular area from every position of another area.
     *
     * @param area the source area
     * @return a new irregular area containing the positions of the given area
     */
    public static @NotNull IrregularArea of(final @NotNull AreaOfBlocks area) {
        return new IrregularArea(area);
    }

    /**
     * Adds a position to this area.
     *
     * @param pos the position to add
     */
    public void add(final @NotNull BlockPos pos) {
        Objects.requireNonNull(pos, "pos");
        posMap.put(pos.getBlockKey(), pos);
    }

    /**
     * Adds a position to this area.
     *
     * @param x the x coordinate
     * @param y the y coordinate
     * @param z the z coordinate
     */
    public void add(final int x, final int y, final int z) {
        add(new BlockPos(x, y, z));
    }

    /**
     * Adds all the given positions to this area.
     *
     * @param positions the positions to add
     */
    public void addAll(final @NotNull Collection<BlockPos> positions) {
        Objects.requireNonNull(positions, "positions");
        for (BlockPos pos : positions) {
            add(pos);
        }
    }

    /**
     * Removes a position from this area.
     *
     * @param pos the position to remove
     */
    public void remove(final @NotNull BlockPos pos) {
        Objects.requireNonNull(pos, "pos");
        posMap.remove(pos.getBlockKey());
    }

    /**
     * Removes every position from this area.
     */
    public void clear() {
        posMap.clear();
    }

    /**
     * Checks whether this area contains no blocks.
     *
     * @return true if this area is empty
     */
    public boolean isEmpty() {
        return posMap.isEmpty();
    }

    @Override
    public boolean contains(final @NotNull BlockPos pos) {
        return posMap.containsKey(pos.getBlockKey());
    }

    @Override
    public @NotNull List<BlockPos> asPosList() {
        return new ObjectArrayList<>(posMap.values());
    }

    @Override
    public void forEach(final @NotNull Consumer<BlockPos> action) {
        for (Map.Entry<Long, BlockPos> entry : posMap.long2ObjectEntrySet()) {
            action.accept(entry.getValue());
        }
    }

    @Override
    public int volume() {
        return posMap.size();
    }

    @Override
    public @NotNull AreaType getType() {
        return AreaType.IRREGULAR;
    }

    @Override
    public @NotNull String toString() {
        return "IrregularArea{size=" + posMap.size() + '}';
    }
}
