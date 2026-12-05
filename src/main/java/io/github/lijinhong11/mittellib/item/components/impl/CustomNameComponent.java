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
import io.github.lijinhong11.mittellib.utils.components.ComponentUtils;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.text.Component;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

@ItemComponentSpec(key = "customName")
public final class CustomNameComponent extends ReadWriteItemComponent {
    private final Component value;

    public CustomNameComponent(@NotNull Component value) {
        this.value = value;
    }

    public static DataComponentType getDataComponentType() {
        return DataComponentTypes.CUSTOM_NAME;
    }

    public static CustomNameComponent fromMinecraftComponent(Component value) {
        return new CustomNameComponent(value);
    }

    public static CustomNameComponent readFromSection(ConfigurationSection cs) {
        return new CustomNameComponent(ComponentUtils.deserialize(cs.getString("value")));
    }

    @Override
    public void applyToItem(ItemStack item) {
        item.setData(DataComponentTypes.CUSTOM_NAME, value);
    }

    @Override
    public void write(@NonNull ConfigurationSection cs) {
        cs.set("value", ComponentUtils.serialize(value));
    }
}
