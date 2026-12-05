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

import io.github.lijinhong11.mittellib.configuration.ReadWriteObject;
import io.github.lijinhong11.mittellib.hook.ContentProviders;
import io.github.lijinhong11.mittellib.iface.block.PackedBlock;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrays;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.util.Base64;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

/**
 * Represents an area made of an arbitrary set of blocks instead of a regular shape.
 *
 * <p>Positions are stored by their coordinates, so lookups, additions and removals are constant
 * time and duplicate positions are collapsed automatically.
 */
public final class IrregularArea implements AreaOfBlocks, ReadWriteObject {
    private final ObjectOpenHashSet<@NotNull BlockPos> posSet = new ObjectOpenHashSet<>();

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
     * Reads an irregular area from a configuration section.
     *
     * @param cs the section to read from
     * @throws IllegalArgumentException if the stored positions are malformed
     */
    public IrregularArea(final @NotNull ConfigurationSection cs) {
        String encoded = cs.getString("positions");
        if (encoded == null || encoded.isEmpty()) {
            return;
        }

        ByteBuffer buffer = ByteBuffer.wrap(decompress(encoded));
        int x = 0;
        int y = 0;
        int z = 0;
        while (buffer.hasRemaining()) {
            x += readVarInt(buffer);
            z += readVarInt(buffer);
            y += readVarInt(buffer);
            add(x, y, z);
        }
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
     * Creates an irregular area from every position of another area.
     *
     * @param area the source area
     * @return a new irregular area containing the positions of the given area
     */
    public static @NotNull IrregularArea selectUsingBlock(
            final @NotNull AreaOfBlocks area, final @NotNull World world, final @NotNull PackedBlock pb) {
        ObjectOpenHashSet<BlockPos> pos = new ObjectOpenHashSet<>();
        area.forEach(p -> {
            Location loc = p.toLocation(world);
            PackedBlock compare = ContentProviders.getBlockByLocation(loc);
            if (compare != null && compare.isSimilar(pb)) {
                pos.add(p);
            }
        });
        return new IrregularArea(pos);
    }

    /**
     * Adds a position to this area.
     *
     * @param pos the position to add
     */
    public void add(final @NotNull BlockPos pos) {
        Objects.requireNonNull(pos, "pos");
        posSet.add(pos);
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
        posSet.remove(pos);
    }

    /**
     * Removes every position from this area.
     */
    public void clear() {
        posSet.clear();
    }

    /**
     * Checks whether this area contains no blocks.
     *
     * @return true if this area is empty
     */
    public boolean isEmpty() {
        return posSet.isEmpty();
    }

    @Override
    public boolean contains(final @NotNull BlockPos pos) {
        return posSet.contains(pos);
    }

    @Override
    public @NotNull List<BlockPos> asPosList() {
        return new ObjectArrayList<>(posSet);
    }

    @Override
    public void forEach(final @NotNull Consumer<BlockPos> action) {
        for (BlockPos pos : posSet) {
            action.accept(pos);
        }
    }

    @Override
    public int volume() {
        return posSet.size();
    }

    @Override
    public @NotNull AreaType getType() {
        return AreaType.IRREGULAR;
    }

    @Override
    public @NotNull String toString() {
        return "IrregularArea{size=" + posSet.size() + '}';
    }

    /**
     * Writes every position of this area into the given section.
     *
     * <p>Positions are grouped by their x column and sorted by z and y, then stored as
     * delta-encoded varints of their x, z and y coordinates and compressed into a single Base64
     * string. Primitive sorts instead of sorting positions avoid most of the writing cost, and
     * neighboring positions only take a few bytes each, so large areas stay small on disk and are
     * fast to read and write.
     *
     * @param cs the section to write to
     */
    @Override
    public void write(@NotNull ConfigurationSection cs) {
        if (posSet.isEmpty()) {
            cs.set("positions", null);
            return;
        }

        Int2ObjectOpenHashMap<LongArrayList> columns = new Int2ObjectOpenHashMap<>();
        for (BlockPos pos : posSet) {
            columns.computeIfAbsent(pos.x(), x -> new LongArrayList())
                    .add(((long) pos.z() << 32) | (pos.y() & 0xFFFFFFFFL));
        }

        ByteArrayOutputStream body = new ByteArrayOutputStream(posSet.size() * 3);
        int lastX = 0;
        int lastY = 0;
        int lastZ = 0;
        int[] xs = columns.keySet().toIntArray();
        IntArrays.quickSort(xs);
        for (int x : xs) {
            LongArrayList column = columns.get(x);
            column.sort(null);
            for (int i = 0; i < column.size(); i++) {
                long packed = column.getLong(i);
                int z = (int) (packed >> 32);
                int y = (int) packed;
                writeVarInt(body, x - lastX);
                writeVarInt(body, z - lastZ);
                writeVarInt(body, y - lastY);
                lastX = x;
                lastZ = z;
                lastY = y;
            }
        }

        cs.set("positions", Base64.getEncoder().encodeToString(compress(body.toByteArray())));
    }

    private static void writeVarInt(final @NotNull ByteArrayOutputStream out, final int value) {
        int encoded = (value << 1) ^ (value >> 31);
        while ((encoded & ~0x7F) != 0) {
            out.write((encoded & 0x7F) | 0x80);
            encoded >>>= 7;
        }

        out.write(encoded);
    }

    private static int readVarInt(final @NotNull ByteBuffer buffer) {
        int encoded = 0;
        for (int shift = 0; shift < 32; shift += 7) {
            if (!buffer.hasRemaining()) {
                throw new IllegalArgumentException("Truncated irregular area data");
            }

            byte current = buffer.get();
            encoded |= (current & 0x7F) << shift;
            if ((current & 0x80) == 0) {
                return (encoded >>> 1) ^ -(encoded & 1);
            }
        }

        throw new IllegalArgumentException("Malformed irregular area data");
    }

    private static byte @NotNull [] compress(final byte @NotNull [] data) {
        try (Deflater deflater = new Deflater(Deflater.BEST_SPEED)) {
            deflater.setInput(data);
            deflater.finish();

            ByteArrayOutputStream output = new ByteArrayOutputStream(Math.max(64, data.length / 4));
            byte[] buffer = new byte[8192];
            while (!deflater.finished()) {
                output.write(buffer, 0, deflater.deflate(buffer));
            }

            return output.toByteArray();
        }
    }

    private static byte @NotNull [] decompress(final @NotNull String encoded) {
        try (Inflater inflater = new Inflater()) {
            inflater.setInput(Base64.getDecoder().decode(encoded));

            ByteArrayOutputStream output = new ByteArrayOutputStream(encoded.length());
            byte[] buffer = new byte[8192];
            while (!inflater.finished()) {
                int count = inflater.inflate(buffer);
                if (count == 0 && (inflater.needsInput() || inflater.needsDictionary())) {
                    throw new IllegalArgumentException("Truncated irregular area data");
                }

                output.write(buffer, 0, count);
            }

            return output.toByteArray();
        } catch (DataFormatException e) {
            throw new IllegalArgumentException("Malformed irregular area data", e);
        }
    }
}
