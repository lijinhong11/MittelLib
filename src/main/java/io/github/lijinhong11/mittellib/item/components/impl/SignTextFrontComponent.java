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
import io.github.lijinhong11.mittellib.utils.components.ComponentUtils;
import io.github.lijinhong11.mittellib.utils.enums.MCVersion;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.SignText;
import java.util.List;
import lombok.AllArgsConstructor;
import net.kyori.adventure.text.Component;
import org.bukkit.DyeColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.checkerframework.common.value.qual.ArrayLenRange;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

@ItemComponentSpec(key = "signTextFront", requiredVersion = MCVersion.V26_3_X)
@AllArgsConstructor
public final class SignTextFrontComponent extends ReadWriteItemComponent {
    private final @ArrayLenRange(to = 4) @NotNull List<Component> lines;
    private final @Nullable DyeColor color;
    private final boolean hasGlowingText;

    public static SignTextFrontComponent fromMinecraftComponent(SignText signText) {
        return new SignTextFrontComponent(signText.lines(), signText.color(), signText.hasGlowingText());
    }

    public static DataComponentType getDataComponentType() {
        return DataComponentTypes.SIGN_TEXT_FRONT;
    }

    @Nullable public static SignTextFrontComponent readFromSection(ConfigurationSection cs) {
        List<Component> lines = cs.getStringList("lines").stream()
                .map(ComponentUtils::deserialize)
                .toList();

        String colorStr = cs.getString("color", "black");
        DyeColor color = EnumUtils.readEnum(DyeColor.class, colorStr);
        if (color == null) {
            MittelLib.getInstance().getLogger().severe("Failed to find a dye color with name " + colorStr);
            return null;
        }

        return new SignTextFrontComponent(lines, color, cs.getBoolean("glowing", false));
    }

    @Override
    public void applyToItem(ItemStack item) {
        item.setData(
                DataComponentTypes.SIGN_TEXT_FRONT,
                SignText.signText()
                        .lines(lines)
                        .color(color)
                        .hasGlowingText(hasGlowingText)
                        .build());
    }

    @Override
    public void write(@NonNull ConfigurationSection cs) {
        cs.set("lines", lines.stream().map(ComponentUtils::serialize).toList());
        if (color != null) {
            cs.set("color", color.name());
        }
        cs.set("glowing", hasGlowingText);
    }
}
