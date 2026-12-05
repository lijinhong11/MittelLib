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
package io.github.lijinhong11.mittellib.item;

import io.github.lijinhong11.mittellib.configuration.ReadWriteObject;
import io.github.lijinhong11.mittellib.item.meta.BannerDefinition;
import io.github.lijinhong11.mittellib.item.meta.FireworkDefinition;
import io.github.lijinhong11.mittellib.item.meta.MapDefinition;
import io.github.lijinhong11.mittellib.item.meta.PotionDefinition;
import io.github.lijinhong11.mittellib.item.meta.SkullDefinition;
import io.github.lijinhong11.mittellib.utils.BukkitUtils;
import io.github.lijinhong11.mittellib.utils.EnumUtils;
import io.github.lijinhong11.mittellib.utils.components.ComponentUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.Data;
import lombok.EqualsAndHashCode;
import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BannerMeta;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EqualsAndHashCode(callSuper = false)
@Data
@SuppressWarnings("UnstableApiUsage")
public class MittelItemMeta implements ReadWriteObject {
    private @Nullable Component displayName;
    private @Nullable List<Component> lore;
    private @Nullable Set<ItemFlag> itemFlags;
    private @Nullable CustomModelDataComponent customModelDataComponent;
    private boolean unbreakable = false;

    private @Nullable BannerDefinition banner;
    private @Nullable SkullDefinition skull;
    private @Nullable FireworkDefinition firework;
    private @Nullable MapDefinition map;
    private @Nullable PotionDefinition potion;
    private @Nullable Color leatherArmorColor;

    private MittelItemMeta() {}

    static @NotNull MittelItemMeta empty() {
        return new MittelItemMeta();
    }

    public static @NotNull MittelItemMeta fromItemStack(@NotNull ItemStack itemStack) {
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) {
            return empty();
        }

        MittelItemMeta newOne = empty();

        newOne.displayName = meta.hasDisplayName() ? meta.displayName() : null;
        newOne.lore = meta.hasLore() ? meta.lore() : null;
        newOne.itemFlags = meta.getItemFlags().isEmpty() ? null : new HashSet<>(meta.getItemFlags());
        newOne.unbreakable = meta.isUnbreakable();
        newOne.customModelDataComponent =
                meta.hasCustomModelDataComponent() ? meta.getCustomModelDataComponent() : null;

        if (meta instanceof BannerMeta bannerMeta) {
            newOne.banner = BannerDefinition.fromBannerMeta(bannerMeta);
        }

        if (meta instanceof FireworkMeta fireworkMeta) {
            newOne.firework = FireworkDefinition.fromFireworkMeta(fireworkMeta);
        }

        if (meta instanceof MapMeta mapMeta) {
            newOne.map = MapDefinition.fromMapMeta(mapMeta);
        }

        if (meta instanceof SkullMeta skullMeta) {
            newOne.skull = SkullDefinition.fromSkullMeta(skullMeta);
        }

        if (meta instanceof PotionMeta potionMeta) {
            newOne.potion = PotionDefinition.fromPotionMeta(potionMeta);
        }

        if (meta instanceof LeatherArmorMeta leatherArmorMeta) {
            newOne.leatherArmorColor = leatherArmorMeta.getColor();
        }

        return newOne;
    }

    public void applyToItemStack(@NotNull ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }

        if (displayName != null) {
            meta.displayName(displayName);
        }

        if (lore != null && !lore.isEmpty()) {
            meta.lore(lore);
        }

        if (itemFlags != null) {
            meta.removeItemFlags(ItemFlag.values());
            meta.addItemFlags(itemFlags.toArray(new ItemFlag[0]));
        }

        if (customModelDataComponent != null) {
            meta.setCustomModelDataComponent(customModelDataComponent);
        }

        if (meta instanceof BannerMeta bm && banner != null) {
            banner.applyTo(bm);
        }

        if (meta instanceof FireworkMeta fm && firework != null) {
            firework.applyTo(fm);
        }

        if (meta instanceof PotionMeta pm && potion != null) {
            potion.applyTo(pm);
        }

        if (meta instanceof MapMeta mm && map != null) {
            map.applyTo(mm);
        }

        if (meta instanceof LeatherArmorMeta lam && leatherArmorColor != null) {
            lam.setColor(leatherArmorColor);
        }

        meta.setUnbreakable(unbreakable);

        item.setItemMeta(meta);
    }

    @Override
    public void write(@NotNull ConfigurationSection cs) {
        if (displayName != null) {
            cs.set("displayName", ComponentUtils.serialize(displayName));
        }

        if (lore != null && !lore.isEmpty()) {
            cs.set("lore", lore.stream().map(ComponentUtils::serialize).toList());
        }

        if (unbreakable) {
            cs.set("unbreakable", true);
        }

        if (itemFlags != null && !itemFlags.isEmpty()) {
            cs.set("itemFlags", itemFlags.stream().map(Enum::toString).toList());
        }

        if (banner != null) {
            ConfigurationSection bannerSection = cs.createSection("banner");
            banner.write(bannerSection);
        }

        if (skull != null) {
            ConfigurationSection skullSection = cs.createSection("skull");
            skull.write(skullSection);
        }

        if (firework != null) {
            ConfigurationSection fireworkSection = cs.createSection("firework");
            firework.write(fireworkSection);
        }

        if (map != null) {
            ConfigurationSection mapSection = cs.createSection("map");
            map.write(mapSection);
        }

        if (potion != null) {
            ConfigurationSection potionSection = cs.createSection("potion");
            potion.write(potionSection);
        }

        if (leatherArmorColor != null) {
            ConfigurationSection colorSection = cs.createSection("leatherArmorColor");
            colorSection.set("alpha", leatherArmorColor.getAlpha());
            colorSection.set("red", leatherArmorColor.getRed());
            colorSection.set("green", leatherArmorColor.getGreen());
            colorSection.set("blue", leatherArmorColor.getBlue());
        }

        if (customModelDataComponent != null) {
            ConfigurationSection modelDataSection = cs.createSection("customModelData");
            modelDataSection.set("floats", customModelDataComponent.getFloats());
            modelDataSection.set("flags", customModelDataComponent.getFlags());
            modelDataSection.set("strings", customModelDataComponent.getStrings());
            modelDataSection.set("colors", BukkitUtils.writeColors(customModelDataComponent.getColors()));
        }
    }

    static @NotNull MittelItemMeta readFromSection(@NotNull ConfigurationSection cs) {
        return readFromSection(empty(), cs);
    }

    static @NotNull MittelItemMeta readFromSection(@NotNull MittelItemMeta target, @NotNull ConfigurationSection cs) {
        if (cs.contains("displayName")) {
            String displayName = cs.getString("displayName", "");
            target.displayName = ComponentUtils.deserialize(displayName);
        }

        if (cs.contains("lore")) {
            target.lore = cs.getStringList("lore").stream()
                    .map(ComponentUtils::deserialize)
                    .toList();
            if (target.lore.isEmpty()) {
                target.lore = null;
            }
        }

        if (cs.contains("unbreakable")) {
            target.unbreakable = cs.getBoolean("unbreakable", false);
        }

        if (cs.contains("itemFlags")) {
            target.itemFlags = cs.getStringList("itemFlags").stream()
                    .map(s -> EnumUtils.readEnum(ItemFlag.class, s))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            if (target.itemFlags.isEmpty()) {
                target.itemFlags = null;
            }
        }

        ConfigurationSection bannerSection = cs.getConfigurationSection("banner");
        if (bannerSection != null) {
            target.banner = new BannerDefinition(bannerSection);
        }

        ConfigurationSection skullSection = cs.getConfigurationSection("skull");
        if (skullSection != null) {
            target.skull = new SkullDefinition(skullSection);
        }

        ConfigurationSection fireworkSection = cs.getConfigurationSection("firework");
        if (fireworkSection != null) {
            target.firework = new FireworkDefinition(fireworkSection);
        }

        ConfigurationSection mapSection = cs.getConfigurationSection("map");
        if (mapSection != null) {
            target.map = new MapDefinition(mapSection);
        }

        ConfigurationSection potionSection = cs.getConfigurationSection("potion");
        if (potionSection != null) {
            target.potion = new PotionDefinition(potionSection);
        }

        ConfigurationSection modelDataSection = cs.getConfigurationSection("customModelData");
        if (modelDataSection != null) {
            ItemMeta meta = new ItemStack(Material.STONE).getItemMeta();
            if (meta != null) {
                CustomModelDataComponent cmd = meta.getCustomModelDataComponent();
                cmd.setFloats(modelDataSection.getFloatList("floats"));
                cmd.setFlags(modelDataSection.getBooleanList("flags"));
                cmd.setStrings(modelDataSection.getStringList("strings"));
                cmd.setColors(BukkitUtils.toColors(modelDataSection.getMapList("colors")));
                target.customModelDataComponent = cmd;
            }
        }

        ConfigurationSection colorSection = cs.getConfigurationSection("leatherArmorColor");
        if (colorSection != null) {
            int alpha = colorSection.getInt("alpha", 255);
            int red = colorSection.getInt("red", 0);
            int green = colorSection.getInt("green", 0);
            int blue = colorSection.getInt("blue", 0);
            target.leatherArmorColor = Color.fromARGB(alpha, red, green, blue);
        }

        return target;
    }

    public void setDisplayName(@NotNull String displayName) {
        this.displayName = ComponentUtils.deserialize(displayName);
    }

    public void setDisplayName(@NotNull Component displayName) {
        this.displayName = displayName;
    }

    public void setLore(@NotNull Component @NotNull ... lore) {
        this.lore = Arrays.asList(lore);
    }

    public void setLore(@NotNull String @NotNull ... lore) {
        setLore(Arrays.asList(lore));
    }

    public void setLore(@NotNull Iterable<String> lore) {
        this.lore = new ArrayList<>();

        for (String loreLine : lore) {
            this.lore.add(ComponentUtils.deserialize(loreLine));
        }
    }
}
