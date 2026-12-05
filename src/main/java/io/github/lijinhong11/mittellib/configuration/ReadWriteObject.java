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
package io.github.lijinhong11.mittellib.configuration;

import com.google.common.base.Preconditions;
import io.github.lijinhong11.mittellib.MittelLib;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ReadWriteObject {
    /**
     * Reads an object from a configuration section.
     *
     * <p>A static {@code readFromSection(ConfigurationSection)} method is used when the class
     * declares one, otherwise the {@code (ConfigurationSection)} constructor is used. The method
     * lookup is cached per class.
     *
     * @param clazz the class to read
     * @param cs the section to read from
     * @return the read object, or {@code null} when the class could not be read
     */
    static @Nullable <T extends ReadWriteObject> T read(@NotNull Class<T> clazz, @NotNull ConfigurationSection cs) {
        Preconditions.checkNotNull(clazz);

        Optional<Method> readMethod = ReadMethods.of(clazz);
        if (readMethod.isPresent()) {
            try {
                return clazz.cast(readMethod.get().invoke(null, cs));
            } catch (IllegalAccessException | InvocationTargetException e) {
                MittelLib.getInstance().getLogger().log(Level.SEVERE, "Failed to read " + clazz.getName(), e);
                return null;
            }
        }

        try {
            return clazz.getConstructor(ConfigurationSection.class).newInstance(cs);
        } catch (InstantiationException
                | IllegalAccessException
                | InvocationTargetException
                | NoSuchMethodException e) {
            MittelLib.getInstance().getLogger().log(Level.SEVERE, "Failed to instance " + clazz.getName(), e);
        }

        return null;
    }

    /** Resolves and caches the static {@code readFromSection} method of a class. */
    final class ReadMethods {
        private static final Map<Class<?>, Optional<Method>> METHODS = new ConcurrentHashMap<>();

        private ReadMethods() {}

        static Optional<Method> of(Class<?> clazz) {
            return METHODS.computeIfAbsent(clazz, ReadMethods::find);
        }

        private static Optional<Method> find(Class<?> clazz) {
            try {
                Method method = clazz.getDeclaredMethod("readFromSection", ConfigurationSection.class);
                if (!Modifier.isStatic(method.getModifiers())) {
                    return Optional.empty();
                }
                method.setAccessible(true);
                return Optional.of(method);
            } catch (NoSuchMethodException | RuntimeException exception) {
                return Optional.empty();
            }
        }
    }

    void write(@NotNull ConfigurationSection cs);
}
