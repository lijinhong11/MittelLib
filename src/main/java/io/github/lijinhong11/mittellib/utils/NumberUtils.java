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
package io.github.lijinhong11.mittellib.utils;

import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.Nullable;

@UtilityClass
public class NumberUtils {
    public static int asUnsigned(int i) {
        i = i < 0 ? -i : i;
        return i;
    }

    public static long asUnsigned(long l) {
        l = l < 0 ? -l : l;
        return l;
    }

    public static double asUnsigned(double d) {
        d = d < 0 ? -d : d;
        return d;
    }

    public static float asUnsigned(float f) {
        f = f < 0 ? -f : f;
        return f;
    }

    public static @Nullable Number asNumber(Object obj) {
        return obj instanceof Number n ? n : null;
    }
}
