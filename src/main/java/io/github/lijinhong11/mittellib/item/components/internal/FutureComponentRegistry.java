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
package io.github.lijinhong11.mittellib.item.components.internal;

import io.github.lijinhong11.mittellib.utils.NumberUtils;
import io.github.lijinhong11.mittellib.utils.enums.MCVersion;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.VillagerFood;
import org.bukkit.DyeColor;

@SuppressWarnings({"unchecked", ""})
class FutureComponentRegistry {
    static void register() {
        MCVersion mcv = MCVersion.getCurrent();
        if (mcv.isAtLeast(MCVersion.V26_3_X)) {
            ItemComponentSerializer.registerNonValued("waxed", DataComponentTypes.WAXED);
            ItemComponentSerializer.registerEnum(
                    "cushionColor",
                    DyeColor.class,
                    DataComponentTypes.CUSHION_COLOR,
                    (i, e) -> i.setData(DataComponentTypes.CUSHION_COLOR, e));
            ItemComponentSerializer.registerSimple(
                    "villagerFood",
                    Integer.class,
                    DataComponentTypes.VILLAGER_FOOD,
                    (i, e) -> i.setData(
                            DataComponentTypes.VILLAGER_FOOD, VillagerFood.villagerFood(NumberUtils.asUnsigned(e))));
        }
    }
}
