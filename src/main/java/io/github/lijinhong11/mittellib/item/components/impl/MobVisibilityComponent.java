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

import io.github.lijinhong11.mittellib.configuration.ReadWriteItemComponent;
import io.github.lijinhong11.mittellib.item.components.internal.ItemComponentSpec;
import io.github.lijinhong11.mittellib.utils.BukkitUtils;
import io.github.lijinhong11.mittellib.utils.enums.MCVersion;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.MobVisibility;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.set.RegistryKeySet;
import io.papermc.paper.registry.set.RegistrySet;
import java.util.List;
import java.util.Objects;
import lombok.AllArgsConstructor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

@ItemComponentSpec(key = "mobVisibility", requiredVersion = MCVersion.V26_3_X)
@AllArgsConstructor
public final class MobVisibilityComponent extends ReadWriteItemComponent {
    private final @NotNull RegistryKeySet<EntityType> targetingEntityTypes;
    private final float visibility;

    public static MobVisibilityComponent fromMinecraftComponent(MobVisibility mobVisibility) {
        return new MobVisibilityComponent(mobVisibility.targetingEntityTypes(), mobVisibility.visibility());
    }

    public static DataComponentType getDataComponentType() {
        return DataComponentTypes.MOB_VISIBILITY;
    }

    public static MobVisibilityComponent readFromSection(ConfigurationSection cs) {
        List<TypedKey<EntityType>> keys = cs.getStringList("targetingEntityTypes").stream()
                .map(BukkitUtils::getNamespacedKey)
                .filter(Objects::nonNull)
                .map(key -> TypedKey.create(RegistryKey.ENTITY_TYPE, key))
                .toList();

        return new MobVisibilityComponent(
                RegistrySet.keySet(RegistryKey.ENTITY_TYPE, keys), (float) cs.getDouble("visibility", 1.0));
    }

    @Override
    public void applyToItem(ItemStack item) {
        item.setData(DataComponentTypes.MOB_VISIBILITY, MobVisibility.mobVisibility(targetingEntityTypes, visibility));
    }

    @Override
    public void write(@NonNull ConfigurationSection cs) {
        cs.set(
                "targetingEntityTypes",
                targetingEntityTypes.values().stream()
                        .map(key -> key.key().asString())
                        .toList());
        cs.set("visibility", visibility);
    }
}
