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
import io.github.lijinhong11.mittellib.utils.EnumUtils;
import io.github.lijinhong11.mittellib.utils.enums.MCVersion;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.SwingAnimation;
import lombok.AllArgsConstructor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

@ItemComponentSpec(key = "interactAnimation", requiredVersion = MCVersion.V26_3_X)
@AllArgsConstructor
public final class InteractAnimationComponent extends ReadWriteItemComponent {
    private final @NotNull SwingAnimation.Animation type;
    private final int duration;

    public static InteractAnimationComponent fromMinecraftComponent(SwingAnimation swingAnimation) {
        return new InteractAnimationComponent(swingAnimation.type(), swingAnimation.duration());
    }

    public static DataComponentType getDataComponentType() {
        return DataComponentTypes.INTERACT_ANIMATION;
    }

    @Nullable public static InteractAnimationComponent readFromSection(ConfigurationSection cs) {
        String typeStr = cs.getString("type", "WHACK");
        SwingAnimation.Animation type = EnumUtils.readEnum(SwingAnimation.Animation.class, typeStr);
        if (type == null) {
            MittelLib.getInstance().getLogger().severe("Failed to find a swing animation type with name " + typeStr);
            return null;
        }

        return new InteractAnimationComponent(type, cs.getInt("duration", 6));
    }

    @Override
    public void applyToItem(ItemStack item) {
        item.setData(
                DataComponentTypes.INTERACT_ANIMATION,
                SwingAnimation.swingAnimation().type(type).duration(duration).build());
    }

    @Override
    public void write(@NonNull ConfigurationSection cs) {
        cs.set("type", type.name());
        cs.set("duration", duration);
    }
}
