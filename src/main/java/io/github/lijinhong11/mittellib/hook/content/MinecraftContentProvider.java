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
package io.github.lijinhong11.mittellib.hook.content;

import io.github.lijinhong11.mittellib.iface.ContentProvider;
import io.github.lijinhong11.mittellib.iface.block.PackedBlock;
import io.github.lijinhong11.mittellib.utils.BukkitUtils;
import java.util.Arrays;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MinecraftContentProvider implements ContentProvider {
    private static final List<String> ITEM_SUGGESTIONS = Arrays.stream(Material.values())
            .filter(material -> !material.isAir() && material.isItem())
            .map(material -> "minecraft:" + material.toString().toLowerCase())
            .toList();

    private static final List<String> BLOCK_SUGGESTIONS = Arrays.stream(Material.values())
            .filter(material -> !material.isAir() && material.isBlock())
            .map(material -> "minecraft:" + material.toString().toLowerCase())
            .toList();

    @Override
    public @NotNull String getId() {
        return "Minecraft";
    }

    @Override
    public @Nullable ItemStack getItem(@NotNull String id) {
        Material material = BukkitUtils.getMaterial(id);
        if (material == null) {
            return null;
        }
        return new ItemStack(material);
    }

    @Override
    public @NotNull String getIdFromItem(@NotNull ItemStack item) {
        return "minecraft:" + item.getType().toString().toLowerCase();
    }

    @Override
    public @Nullable PackedBlock getBlock(@NotNull String id) {
        Material material = BukkitUtils.getMaterial(id);
        if (material == null || material.isAir() || !material.isBlock()) {
            return null;
        }

        return new PackedMinecraftBlock(material);
    }

    @Override
    public void destroyBlock(@NotNull Location loc) {
        Block block = loc.getBlock();
        block.setType(Material.AIR);
        block.setBlockData(Material.AIR.createBlockData());
    }

    @Override
    public @NotNull List<String> getItemSuggestions() {
        return ITEM_SUGGESTIONS;
    }

    @Override
    public @NotNull List<String> getBlockSuggestions() {
        return BLOCK_SUGGESTIONS;
    }

    @Override
    public @NotNull PackedBlock getBlockByLocation(@NotNull Location loc) {
        return new PackedMinecraftBlock(loc.getBlock().getType());
    }

    public record PackedMinecraftBlock(Material material) implements PackedBlock {
        public PackedMinecraftBlock {
            if (!material.isBlock()) {
                throw new IllegalArgumentException("Material which isn't a block is not allowed");
            }
        }

        @Override
        public void place(@NotNull Location location) {
            location.getBlock().setType(material);
        }

        @Override
        public @NotNull String getId() {
            return "minecraft:" + material.toString().toLowerCase();
        }

        @Override
        public @Nullable ItemStack toItem() {
            if (!material.isItem()) {
                return null;
            }

            return new ItemStack(material);
        }

        @Override
        public @NotNull BlockData blockData() {
            return material.createBlockData();
        }

        @Override
        public boolean isSimilar(PackedBlock block) {
            return block instanceof PackedMinecraftBlock(Material material1) && material1.equals(material);
        }
    }
}
