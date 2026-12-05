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
import io.github.lijinhong11.mittellib.utils.EnumUtils;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Tool;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.set.RegistryKeySet;
import io.papermc.paper.registry.set.RegistrySet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.util.TriState;
import org.bukkit.block.BlockType;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.checkerframework.checker.index.qual.NonNegative;
import org.jspecify.annotations.NonNull;

@ItemComponentSpec(key = "tool")
@NoArgsConstructor
@AllArgsConstructor
public final class ToolComponent extends ReadWriteItemComponent {
    private @NonNegative float defaultMiningSpeed = 1;
    private @NonNegative int damagePerBlock = 1;
    private boolean canDestroyBlocksInCreative = true;
    private List<Tool.Rule> rules = new ArrayList<>();

    public static ToolComponent fromMinecraftComponent(Tool tool) {
        return new ToolComponent(
                tool.defaultMiningSpeed(), tool.damagePerBlock(), tool.canDestroyBlocksInCreative(), tool.rules());
    }

    public static DataComponentType getDataComponentType() {
        return DataComponentTypes.TOOL;
    }

    public static ToolComponent readFromSection(ConfigurationSection cs) {
        float defaultMiningSpeed = (float) cs.getDouble("defaultMiningSpeed");
        int damagePerBlock = cs.getInt("damagePerBlock");
        boolean canDestroyBlocksInCreative = cs.getBoolean("canDestroyBlocksInCreative");

        List<Tool.Rule> rules = new ArrayList<>();
        List<Map<?, ?>> rawRules = cs.getMapList("rules");
        if (!rawRules.isEmpty()) {
            for (Map<?, ?> rawRule : rawRules) {
                Map<String, Object> map = (Map<String, Object>) rawRule;
                List<String> rawKeys = (List<String>) map.get("blocks");
                List<TypedKey<BlockType>> keys = BukkitUtils.getNamespacedKeys(rawKeys).stream()
                        .map(RegistryKey.BLOCK::typedKey)
                        .toList();
                RegistryKeySet<BlockType> regSet = RegistrySet.keySet(RegistryKey.BLOCK, keys);

                Float speed = null;
                if (map.containsKey("speed")) {
                    speed = (Float) map.get("speed");
                }

                TriState triState = TriState.NOT_SET;
                if (map.containsKey("correctForDrops")) {
                    triState = EnumUtils.readTriState((String) map.get("correctForDrops"));
                }

                rules.add(Tool.rule(regSet, speed, triState));
            }
        }

        return new ToolComponent(defaultMiningSpeed, damagePerBlock, canDestroyBlocksInCreative, rules);
    }

    @Override
    public void applyToItem(ItemStack item) {
        Tool tool = Tool.tool()
                .defaultMiningSpeed(defaultMiningSpeed)
                .damagePerBlock(damagePerBlock)
                .canDestroyBlocksInCreative(canDestroyBlocksInCreative)
                .addRules(rules)
                .build();

        item.setData(DataComponentTypes.TOOL, tool);
    }

    @Override
    public void write(@NonNull ConfigurationSection cs) {
        cs.set("defaultMiningSpeed", defaultMiningSpeed);
        cs.set("damagePerBlock", damagePerBlock);
        cs.set("canDestroyBlocksInCreative", canDestroyBlocksInCreative);

        if (rules != null && !rules.isEmpty()) {
            List<Map<String, Object>> rules = this.rules.stream()
                    .map(r -> {
                        Map<String, Object> map = new HashMap<>();
                        map.put(
                                "blocks",
                                r.blocks().values().stream().map(Key::asString).toList());
                        map.put("correctForDrops", r.correctForDrops().toString());

                        if (r.speed() != null) {
                            map.put("speed", r.speed());
                        }

                        return map;
                    })
                    .toList();

            cs.set("rules", rules);
        }
    }
}
