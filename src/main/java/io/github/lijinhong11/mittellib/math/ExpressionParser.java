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
package io.github.lijinhong11.mittellib.math;

import com.ezylang.evalex.EvaluationException;
import com.ezylang.evalex.Expression;
import com.ezylang.evalex.config.ExpressionConfiguration;
import com.ezylang.evalex.data.EvaluationValue;
import com.ezylang.evalex.functions.FunctionIfc;
import com.ezylang.evalex.parser.ParseException;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.NotNull;

public final class ExpressionParser {
    private static final Map<String, FunctionIfc> IMPORTED_FUNCTIONS = new ConcurrentHashMap<>();
    private static final ExpressionConfiguration DEFAULT_CONFIGURATION = ExpressionConfiguration.defaultConfiguration();

    /**
     * Cached configuration, rebuilt only when the imported function set changes.
     */
    private static volatile ExpressionConfiguration configuration;

    private ExpressionParser() {}

    public static boolean forBooleanResult(@NotNull String expression) throws EvaluationException, ParseException {
        return forBooleanResult(expression, Map.of());
    }

    public static boolean forBooleanResult(@NotNull String expression, @NotNull Map<String, ?> variables)
            throws EvaluationException, ParseException {
        return evaluate(expression, variables).getBooleanValue();
    }

    public static double forDoubleResult(@NotNull String expression) throws EvaluationException, ParseException {
        return forDoubleResult(expression, Map.of());
    }

    public static double forDoubleResult(@NotNull String expression, @NotNull Map<String, ?> variables)
            throws EvaluationException, ParseException {
        return evaluate(expression, variables).getNumberValue().doubleValue();
    }

    public static int forIntResult(@NotNull String expression) throws EvaluationException, ParseException {
        return forIntResult(expression, Map.of());
    }

    public static int forIntResult(@NotNull String expression, @NotNull Map<String, ?> variables)
            throws EvaluationException, ParseException {
        return evaluate(expression, variables).getNumberValue().intValue();
    }

    public static @NotNull EvaluationValue evaluate(@NotNull String expression)
            throws EvaluationException, ParseException {
        return evaluate(expression, Map.of());
    }

    public static @NotNull EvaluationValue evaluate(@NotNull String expression, @NotNull Map<String, ?> variables)
            throws EvaluationException, ParseException {
        Objects.requireNonNull(expression, "expression");
        Objects.requireNonNull(variables, "variables");

        return new Expression(expression, configuration()).withValues(variables).evaluate();
    }

    private static @NotNull ExpressionConfiguration configuration() {
        ExpressionConfiguration current = configuration;
        if (current == null) {
            current = buildConfiguration();
            configuration = current;
        }
        return current;
    }

    @SuppressWarnings("unchecked")
    private static @NotNull ExpressionConfiguration buildConfiguration() {
        if (IMPORTED_FUNCTIONS.isEmpty()) {
            return DEFAULT_CONFIGURATION;
        }

        Map.Entry<String, FunctionIfc>[] functions =
                IMPORTED_FUNCTIONS.entrySet().toArray(new Map.Entry[0]);
        return DEFAULT_CONFIGURATION.withAdditionalFunctions(functions);
    }

    public static void importFunction(@NotNull String name, @NotNull FunctionIfc function) {
        importFunction(name, function, false);
    }

    public static void importFunction(@NotNull String name, @NotNull FunctionIfc function, boolean replaceExisting) {
        String normalizedName = normalizeFunctionName(name);
        Objects.requireNonNull(function, "function");

        if (!replaceExisting && isFunctionDefined(normalizedName)) {
            throw new IllegalArgumentException("Function is already defined: " + normalizedName);
        }
        synchronized (IMPORTED_FUNCTIONS) {
            IMPORTED_FUNCTIONS.put(normalizedName, function);
            configuration = null;
        }
    }

    public static void importFunctions(@NotNull Map<String, ? extends FunctionIfc> functions) {
        Objects.requireNonNull(functions, "functions");
        functions.forEach(ExpressionParser::importFunction);
    }

    public static boolean removeImportedFunction(@NotNull String name) {
        synchronized (IMPORTED_FUNCTIONS) {
            boolean removed = IMPORTED_FUNCTIONS.remove(normalizeFunctionName(name)) != null;
            if (removed) {
                configuration = null;
            }
            return removed;
        }
    }

    public static void clearImportedFunctions() {
        synchronized (IMPORTED_FUNCTIONS) {
            IMPORTED_FUNCTIONS.clear();
            configuration = null;
        }
    }

    public static boolean isFunctionDefined(@NotNull String name) {
        String normalizedName = normalizeFunctionName(name);
        return IMPORTED_FUNCTIONS.containsKey(normalizedName)
                || DEFAULT_CONFIGURATION.getFunctionDictionary().getFunction(normalizedName) != null;
    }

    private static @NotNull String normalizeFunctionName(@NotNull String name) {
        Objects.requireNonNull(name, "name");
        String normalizedName = name.strip().toUpperCase(Locale.ROOT);
        if (normalizedName.isEmpty()) {
            throw new IllegalArgumentException("Function name cannot be blank");
        }
        return normalizedName;
    }
}
