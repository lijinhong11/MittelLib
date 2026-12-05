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

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.experimental.UtilityClass;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.file.YamlConfigurationOptions;
import org.bukkit.plugin.Plugin;

@UtilityClass
public class ConfigFileUtils {
    private static final Pattern PLACEHOLDER = Pattern.compile("%[A-Za-z0-9_.-]+%");

    /**
     * Complete configuration(key and value, comments, etc.)
     *
     * @param resourceFile the resource file you want to complete
     */
    public static void completeFile(Plugin plugin, String resourceFile) {
        if (plugin == null) {
            return;
        }

        InputStream stream = plugin.getResource(resourceFile);
        File file = new File(plugin.getDataFolder(), resourceFile);

        if (!resourceFile.endsWith("yml")) {
            return;
        }

        if (resourceFile.contains("../")) {
            return;
        }

        if (badFileCheck(plugin, resourceFile, stream, file)) return;

        try {
            InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8);
            YamlConfiguration configuration = YamlConfiguration.loadConfiguration(reader);
            YamlConfiguration configuration2 = YamlConfiguration.loadConfiguration(file);

            for (String key : configuration.getKeys(true)) {
                complete0(configuration, configuration2, key);

                YamlConfigurationOptions options1 = configuration.options();
                YamlConfigurationOptions options2 = configuration2.options();

                if (!options2.getHeader().equals(options1.getHeader())) {
                    options2.setHeader(options1.getHeader());
                }
            }

            configuration2.save(file);
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "File completion of '" + resourceFile + "' is failed.", e);
        }
    }

    private static void complete0(YamlConfiguration configuration, YamlConfiguration configuration2, String key) {
        Object value = configuration.get(key);
        if (value instanceof List<?> defaultList) {
            List<?> list2 = configuration2.getList(key);
            if (list2 == null) {
                configuration2.set(key, value);
            } else {
                List<Object> completedList = completeList(defaultList, list2);
                if (!completedList.equals(list2)) {
                    configuration2.set(key, completedList);
                }
            }
        }

        if (!configuration2.contains(key)) {
            configuration2.set(key, value);
        }

        if (!configuration.getComments(key).equals(configuration2.getComments(key))) {
            configuration2.setComments(key, configuration.getComments(key));
        }
    }

    private static List<Object> completeList(List<?> defaultList, List<?> existingList) {
        List<String> defaultKeys = signatures(defaultList);
        List<String> existingKeys = signatures(existingList);

        Map<String, Integer> defaultCounts = new HashMap<>();
        for (String defaultKey : defaultKeys) {
            defaultCounts.merge(defaultKey, 1, Integer::sum);
        }

        int existingSize = existingList.size();
        int defaultSize = defaultList.size();
        int[][] common = new int[existingSize + 1][defaultSize + 1];
        for (int existingIndex = existingSize - 1; existingIndex >= 0; existingIndex--) {
            for (int defaultIndex = defaultSize - 1; defaultIndex >= 0; defaultIndex--) {
                common[existingIndex][defaultIndex] = existingKeys
                                .get(existingIndex)
                                .equals(defaultKeys.get(defaultIndex))
                        ? common[existingIndex + 1][defaultIndex + 1] + 1
                        : Math.max(common[existingIndex + 1][defaultIndex], common[existingIndex][defaultIndex + 1]);
            }
        }

        List<Object> merged = new ArrayList<>(Math.max(existingSize, defaultSize));
        List<String> mergedKeys = new ArrayList<>(merged.size());
        List<Boolean> fromDefaults = new ArrayList<>(merged.size());
        int existingIndex = 0;
        int defaultIndex = 0;
        while (existingIndex < existingSize || defaultIndex < defaultSize) {
            boolean matched = existingIndex < existingSize
                    && defaultIndex < defaultSize
                    && existingKeys.get(existingIndex).equals(defaultKeys.get(defaultIndex));
            boolean keepExisting = !matched
                    && existingIndex < existingSize
                    && (defaultIndex == defaultSize
                            || common[existingIndex + 1][defaultIndex] >= common[existingIndex][defaultIndex + 1]);
            if (matched || keepExisting) {
                merged.add(existingList.get(existingIndex));
                mergedKeys.add(existingKeys.get(existingIndex));
                fromDefaults.add(false);
                existingIndex++;
                if (matched) {
                    defaultIndex++;
                }
            } else {
                merged.add(defaultList.get(defaultIndex));
                mergedKeys.add(defaultKeys.get(defaultIndex));
                fromDefaults.add(true);
                defaultIndex++;
            }
        }

        List<Object> completedList = new ArrayList<>(merged.size());
        Map<String, Integer> kept = new HashMap<>();
        for (int index = 0; index < merged.size(); index++) {
            String key = mergedKeys.get(index);
            Integer allowed = defaultCounts.get(key);
            if (!key.isEmpty() && !fromDefaults.get(index) && allowed != null && kept.getOrDefault(key, 0) >= allowed) {
                continue;
            }
            completedList.add(merged.get(index));
            kept.merge(key, 1, Integer::sum);
        }
        return completedList;
    }

    private static List<String> signatures(List<?> list) {
        List<String> signatures = new ArrayList<>(list.size());
        for (Object entry : list) {
            signatures.add(signature(entry));
        }
        return signatures;
    }

    private static String signature(Object entry) {
        if (!(entry instanceof String text)) {
            return String.valueOf(entry);
        }

        Matcher matcher = PLACEHOLDER.matcher(text);
        StringBuilder builder = new StringBuilder();
        while (matcher.find()) {
            builder.append(matcher.group()).append(' ');
        }
        return builder.isEmpty() ? text.trim() : builder.toString();
    }

    /**
     * Complete language file (keys and values, comments, etc.)
     *
     * @param plugin       plugin instance
     * @param resourceFile the language file you want to complete
     */
    public static void completeLangFile(Plugin plugin, String resourceFile) {
        InputStream stream = plugin.getResource(resourceFile);

        if (!resourceFile.endsWith("yml")) {
            return;
        }

        if (resourceFile.contains("../")) {
            return;
        }

        File file = new File(plugin.getDataFolder(), resourceFile);

        if (badFileCheck(plugin, resourceFile, stream, file)) return;

        try {
            Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8);
            YamlConfiguration configuration = YamlConfiguration.loadConfiguration(reader);
            YamlConfiguration configuration2 = YamlConfiguration.loadConfiguration(file);

            Set<String> keys = configuration.getKeys(true);
            for (String key : keys) {
                complete0(configuration, configuration2, key);

                if (configuration2.contains(key) && !configuration.contains(key)) {
                    configuration2.set(key, null);
                }
            }

            configuration2.save(file);
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "File completion of '" + resourceFile + "' is failed.", e);
        }
    }

    private static boolean badFileCheck(Plugin plugin, String resourceFile, InputStream stream, File file) {
        if (!file.getAbsolutePath().startsWith(plugin.getDataFolder().getAbsolutePath())) {
            return true;
        }

        if (!file.exists()) {
            if (stream != null) {
                plugin.saveResource(resourceFile, false);
                return true;
            }

            plugin.getLogger().warning("File completion of '" + resourceFile + "' is failed.");
            return true;
        }

        if (stream == null) {
            plugin.getLogger().warning("File completion of '" + resourceFile + "' is failed.");
            return true;
        }

        return false;
    }
}
