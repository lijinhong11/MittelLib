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
package io.github.lijinhong11.mittellib.item.components.impl;

import io.github.lijinhong11.mittellib.MittelLib;
import io.github.lijinhong11.mittellib.configuration.ReadWriteItemComponent;
import io.github.lijinhong11.mittellib.item.components.internal.ItemComponentSpec;
import io.github.lijinhong11.mittellib.utils.BukkitUtils;
import io.github.lijinhong11.mittellib.utils.enums.MCVersion;
import io.papermc.paper.block.pot.PotPatternType;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import lombok.AllArgsConstructor;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

@ItemComponentSpec(key = "providesPotteryPattern", requiredVersion = MCVersion.V26_3_X)
@AllArgsConstructor
public final class ProvidesPotteryPatternComponent extends ReadWriteItemComponent {
    private final @NotNull PotPatternType pattern;

    public static ProvidesPotteryPatternComponent fromMinecraftComponent(PotPatternType pattern) {
        return new ProvidesPotteryPatternComponent(pattern);
    }

    public static DataComponentType getDataComponentType() {
        return DataComponentTypes.PROVIDES_POTTERY_PATTERN;
    }

    @Nullable public static ProvidesPotteryPatternComponent readFromSection(ConfigurationSection cs) {
        NamespacedKey key = BukkitUtils.getNamespacedKey(cs.getString("pattern", "null"));
        if (key == null) {
            return null;
        }

        PotPatternType pattern = RegistryAccess.registryAccess()
                .getRegistry(RegistryKey.DECORATED_POT_PATTERN)
                .get(key);
        if (pattern == null) {
            MittelLib.getInstance().getLogger().severe("Failed to find a pottery pattern with key " + key.asString());
            return null;
        }

        return new ProvidesPotteryPatternComponent(pattern);
    }

    @Override
    public void applyToItem(ItemStack item) {
        item.setData(DataComponentTypes.PROVIDES_POTTERY_PATTERN, pattern);
    }

    @Override
    public void write(@NonNull ConfigurationSection cs) {
        NamespacedKey key = RegistryAccess.registryAccess()
                .getRegistry(RegistryKey.DECORATED_POT_PATTERN)
                .getKey(pattern);

        if (key != null) {
            cs.set("pattern", key.asString());
        }
    }
}
