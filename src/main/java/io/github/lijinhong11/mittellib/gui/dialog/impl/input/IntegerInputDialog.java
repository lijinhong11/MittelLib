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
package io.github.lijinhong11.mittellib.gui.dialog.impl.input;

import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import java.util.List;
import java.util.function.IntConsumer;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Collects an integer using a number-range slider with a step of one.
 *
 * <p>The slider represents values as floats and converts the submitted value to
 * an integer. Use {@link IntegerDistantInputDialog} for exact text input across
 * the full integer range.
 */
public final class IntegerInputDialog extends AbstractInputDialog {
    private final int min;
    private final int max;
    private final int initial;
    private final IntConsumer callback;

    /**
     * Creates an integer slider without a cancellation callback.
     *
     * @param title the dialog title
     * @param label the input label
     * @param initial the initial slider value
     * @param min the inclusive lower slider bound
     * @param max the inclusive upper slider bound
     * @param callback the consumer of the submitted integer
     */
    IntegerInputDialog(Component title, Component label, int initial, int min, int max, IntConsumer callback) {
        this(title, label, initial, min, max, callback, null);
    }

    /**
     * Creates an integer slider with optional cancellation handling.
     *
     * @param title the dialog title
     * @param label the input label
     * @param initial the initial slider value
     * @param min the inclusive lower slider bound
     * @param max the inclusive upper slider bound
     * @param callback the consumer of the submitted integer
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     */
    IntegerInputDialog(
            Component title,
            Component label,
            int initial,
            int min,
            int max,
            IntConsumer callback,
            @Nullable Runnable cancelCallback) {
        super(title, label, cancelCallback);

        this.initial = initial;
        this.min = min;
        this.max = max;
        this.callback = callback;
    }

    /**
     * Creates an integer slider using the minimum as its initial value.
     *
     * @param title the dialog title
     * @param label the input label
     * @param min the inclusive lower slider bound and initial value
     * @param max the inclusive upper slider bound
     * @param callback the consumer invoked when the value is submitted
     * @return the configured integer slider dialog
     */
    public static IntegerInputDialog create(Component title, Component label, int min, int max, IntConsumer callback) {
        return new IntegerInputDialog(title, label, min, min, max, callback);
    }

    /**
     * Creates an integer slider starting at the minimum with optional cancellation handling.
     *
     * @param title the dialog title
     * @param label the input label
     * @param min the inclusive lower slider bound and initial value
     * @param max the inclusive upper slider bound
     * @param callback the consumer invoked when the value is submitted
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     * @return the configured integer slider dialog
     */
    public static IntegerInputDialog create(
            @NotNull Component title,
            @NotNull Component label,
            int min,
            int max,
            @NotNull IntConsumer callback,
            @Nullable Runnable cancelCallback) {
        return new IntegerInputDialog(title, label, min, min, max, callback, cancelCallback);
    }

    /**
     * Creates an integer slider with an explicit initial value.
     *
     * @param title the dialog title
     * @param label the input label
     * @param initial the initial slider value within the range
     * @param min the inclusive lower slider bound
     * @param max the inclusive upper slider bound
     * @param callback the consumer invoked when the value is submitted
     * @return the configured integer slider dialog
     */
    public static IntegerInputDialog create(
            Component title, Component label, int initial, int min, int max, IntConsumer callback) {
        return new IntegerInputDialog(title, label, initial, min, max, callback);
    }

    /**
     * Creates an integer slider with an explicit initial value and optional cancellation handling.
     *
     * @param title the dialog title
     * @param label the input label
     * @param initial the initial slider value within the range
     * @param min the inclusive lower slider bound
     * @param max the inclusive upper slider bound
     * @param callback the consumer invoked when the value is submitted
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     * @return the configured integer slider dialog
     */
    public static IntegerInputDialog create(
            @NotNull Component title,
            @NotNull Component label,
            int initial,
            int min,
            int max,
            @NotNull IntConsumer callback,
            @Nullable Runnable cancelCallback) {
        return new IntegerInputDialog(title, label, initial, min, max, callback, cancelCallback);
    }

    /**
     * Converts the submitted slider value to an integer and invokes the consumer.
     *
     * @param drv the response containing the slider value
     * @param audience the audience that submitted the response
     */
    @Override
    void executeCallback(DialogResponseView drv, Audience audience) {
        callback.accept(drv.getFloat(INPUT_KEY).intValue());
    }

    /**
     * Builds a number-range input with the configured bounds and a step of one.
     *
     * @return a list containing the integer slider
     */
    @Override
    public @NotNull List<? extends DialogInput> getInputs() {
        return List.of(DialogInput.numberRange(INPUT_KEY, label, min, max)
                .step(1f)
                .initial((float) initial)
                .build());
    }
}
