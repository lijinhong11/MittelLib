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
import io.github.lijinhong11.mittellib.utils.EnumUtils;
import io.github.lijinhong11.mittellib.utils.NumberUtils;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Consumable;
import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import net.kyori.adventure.key.Key;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.checkerframework.checker.index.qual.NonNegative;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

@ItemComponentSpec(key = "consumable")
@NoArgsConstructor
@AllArgsConstructor
public final class ConsumableComponent extends ReadWriteItemComponent {
    private @NonNegative float consumeSeconds = 1.6f;
    private ItemUseAnimation animation = ItemUseAnimation.EAT;
    private Key sound = NamespacedKey.minecraft("entity.generic.eat");
    private boolean hasConsumeParticles = false;
    private List<ConsumeEffect> effects = new ArrayList<>();

    public static ConsumableComponent fromMinecraftComponent(Consumable consumable) {
        return new ConsumableComponent(
                consumable.consumeSeconds(),
                consumable.animation(),
                consumable.sound(),
                consumable.hasConsumeParticles(),
                consumable.consumeEffects());
    }

    public static DataComponentType getDataComponentType() {
        return DataComponentTypes.CONSUMABLE;
    }

    public static @NotNull ConsumableComponent readFromSection(ConfigurationSection cs) {
        float consumeSeconds = NumberUtils.asUnsigned((float) cs.getDouble("consumeSeconds", 1.6));

        String animationStr = cs.getString("animation", "EAT");
        ItemUseAnimation animation = EnumUtils.readEnum(ItemUseAnimation.class, animationStr);
        if (animation == null) {
            MittelLib.getInstance()
                    .getLogger()
                    .severe("Failed to find a item use animation with the name " + animationStr + "! Fallback to EAT");
            animation = ItemUseAnimation.EAT;
        }

        Key sound = BukkitUtils.getNamespacedKey(cs.getString("sound", "minecraft:entity.generic.eat"));
        boolean hasConsumeParticles = cs.getBoolean("hasConsumeParticles", true);

        List<ConsumeEffect> effects = ComponentCommons.readConsumeEffects(cs);

        return new ConsumableComponent(consumeSeconds, animation, sound, hasConsumeParticles, effects);
    }

    @Override
    public void applyToItem(ItemStack item) {
        Consumable consumable = Consumable.consumable()
                .consumeSeconds(consumeSeconds)
                .animation(animation)
                .sound(sound)
                .hasConsumeParticles(hasConsumeParticles)
                .effects(effects)
                .build();

        item.setData(DataComponentTypes.CONSUMABLE, consumable);
    }

    @Override
    public void write(@NonNull ConfigurationSection cs) {
        cs.set("consumeSeconds", consumeSeconds);
        cs.set("animation", animation.toString());
        cs.set("sound", sound.asString());
        cs.set("hasConsumeParticles", hasConsumeParticles);

        if (effects != null && !effects.isEmpty()) {
            ComponentCommons.writeConsumeEffects(effects, cs);
        }
    }
}
