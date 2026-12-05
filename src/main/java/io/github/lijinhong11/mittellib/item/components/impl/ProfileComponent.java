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

import com.destroystokyo.paper.profile.ProfileProperty;
import io.github.lijinhong11.mittellib.MittelLib;
import io.github.lijinhong11.mittellib.configuration.ReadWriteItemComponent;
import io.github.lijinhong11.mittellib.item.components.internal.ItemComponentSpec;
import io.github.lijinhong11.mittellib.utils.BukkitUtils;
import io.github.lijinhong11.mittellib.utils.EnumUtils;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.profile.PlayerTextures;
import org.jspecify.annotations.NonNull;

@ItemComponentSpec(key = "profile")
@SuppressWarnings("unchecked")
@RequiredArgsConstructor
@AllArgsConstructor
public final class ProfileComponent extends ReadWriteItemComponent {
    private final UUID uuid;
    private String name;
    private Collection<ProfileProperty> properties;
    private ResolvableProfile.SkinPatch skinPatch;

    public static ProfileComponent fromMinecraftComponent(ResolvableProfile profile) {
        return new ProfileComponent(profile.uuid(), profile.name(), profile.properties(), profile.skinPatch());
    }

    public static DataComponentType getDataComponentType() {
        return DataComponentTypes.PROFILE;
    }

    public static ProfileComponent readFromSection(ConfigurationSection cs) {
        String id = cs.getString("id", "null");
        UUID uuid;
        try {
            uuid = UUID.fromString(id);
        } catch (Exception e) {
            MittelLib.getInstance().getLogger().severe("Failed to define profile component: " + id + " is not an UUID");
            return null;
        }
        String name = cs.getString("name");

        List<Map<?, ?>> propertiesMap = cs.getMapList("properties");
        List<ProfileProperty> properties = new ArrayList<>();
        if (!propertiesMap.isEmpty()) {
            properties = propertiesMap.stream()
                    .map(m -> {
                        Map<String, String> map = (Map<String, String>) m;
                        return new ProfileProperty(map.get("name"), map.get("value"), map.get("signature"));
                    })
                    .toList();
        }

        ResolvableProfile.SkinPatch skinPatch = ResolvableProfile.SkinPatch.empty();
        ConfigurationSection skin = cs.getConfigurationSection("skin");
        if (skin != null) {
            ResolvableProfile.SkinPatchBuilder skinPatchBuilder = ResolvableProfile.SkinPatch.skinPatch();

            String bodyKey = skin.getString("body");
            if (bodyKey != null) {
                NamespacedKey body = BukkitUtils.getNamespacedKey(bodyKey);
                if (body != null) {
                    skinPatchBuilder.body(body);
                }
            }

            String capeKey = skin.getString("cape");
            if (capeKey != null) {
                NamespacedKey cape = BukkitUtils.getNamespacedKey(capeKey);
                if (cape != null) {
                    skinPatchBuilder.cape(cape);
                }
            }

            String elytraKey = skin.getString("elytra");
            if (elytraKey != null) {
                NamespacedKey elytra = BukkitUtils.getNamespacedKey(elytraKey);
                if (elytra != null) {
                    skinPatchBuilder.elytra(elytra);
                }
            }

            String modelStr = skin.getString("model");
            if (modelStr != null) {
                PlayerTextures.SkinModel model = EnumUtils.readEnum(PlayerTextures.SkinModel.class, modelStr);
                if (model == null) {
                    MittelLib.getInstance()
                            .getLogger()
                            .severe("Failed to find a skin model with the name " + modelStr
                                    + "! Available options are SLIM and CLASSIC");
                } else {
                    skinPatchBuilder.model(model);
                }
            }

            skinPatch = skinPatchBuilder.build();
        }

        return new ProfileComponent(uuid, name, properties, skinPatch);
    }

    @Override
    public void write(@NonNull ConfigurationSection cs) {
        List<Map<String, String>> propertiesMap = properties.stream()
                .map(s -> {
                    Map<String, String> map = new HashMap<>();
                    map.put("name", s.getName());
                    map.put("value", s.getValue());
                    map.put("signature", s.getSignature());
                    return map;
                })
                .toList();

        cs.set("id", uuid.toString());
        cs.set("name", name);
        cs.set("properties", propertiesMap);

        if (this.skinPatch != null) {
            ConfigurationSection skin = cs.createSection("skin");
            skin.set("body", this.skinPatch.body().asString());
            skin.set("cape", this.skinPatch.cape().asString());
            skin.set("elytra", this.skinPatch.elytra().asString());
            skin.set("model", this.skinPatch.model().toString());
        }
    }

    @Override
    public void applyToItem(ItemStack item) {
        if (uuid == null) {
            MittelLib.getInstance().getLogger().severe("Failed to define a profile without an UUID");
            return;
        }

        ResolvableProfile profile = ResolvableProfile.resolvableProfile()
                .uuid(uuid)
                .name(name)
                .addProperties(properties)
                .skinPatch(skinPatch)
                .build();

        item.setData(DataComponentTypes.PROFILE, profile);
    }
}
