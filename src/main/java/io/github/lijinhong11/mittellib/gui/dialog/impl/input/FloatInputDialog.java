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
import it.unimi.dsi.fastutil.floats.FloatConsumer;
import java.util.List;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Collects a floating-point value through a number-range slider.
 *
 * <p>Factories accept an explicit step or use {@code 0.1f}. The selected float
 * is delivered to the consumer when the Done button is clicked.
 */
public final class FloatInputDialog extends AbstractInputDialog {
    private final float min;
    private final float max;
    private final float initial;
    private final float step;
    private final FloatConsumer callback;

    /**
     * Creates a float slider without a cancellation callback.
     *
     * @param title the dialog title
     * @param label the input label
     * @param initial the initial slider value
     * @param min the inclusive lower slider bound
     * @param max the inclusive upper slider bound
     * @param step the increment between selectable values
     * @param callback the consumer of the submitted float
     */
    FloatInputDialog(
            Component title, Component label, float initial, float min, float max, float step, FloatConsumer callback) {
        this(title, label, initial, min, max, step, callback, null);
    }

    /**
     * Creates a float slider with optional cancellation handling.
     *
     * @param title the dialog title
     * @param label the input label
     * @param initial the initial slider value
     * @param min the inclusive lower slider bound
     * @param max the inclusive upper slider bound
     * @param step the increment between selectable values
     * @param callback the consumer of the submitted float
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     */
    FloatInputDialog(
            Component title,
            Component label,
            float initial,
            float min,
            float max,
            float step,
            FloatConsumer callback,
            @Nullable Runnable cancelCallback) {
        super(title, label, cancelCallback);

        this.initial = initial;
        this.min = min;
        this.max = max;
        this.step = step;
        this.callback = callback;
    }

    /**
     * Creates a float slider using the minimum as its initial value.
     *
     * @param title the dialog title
     * @param label the input label
     * @param min the inclusive lower slider bound and initial value
     * @param max the inclusive upper slider bound
     * @param step the positive increment between selectable values
     * @param callback the consumer invoked when the value is submitted
     * @return the configured float slider dialog
     */
    public static FloatInputDialog create(
            Component title, Component label, float min, float max, float step, FloatConsumer callback) {
        return new FloatInputDialog(title, label, min, min, max, step, callback);
    }

    /**
     * Creates a float slider starting at the minimum with optional cancellation handling.
     *
     * @param title the dialog title
     * @param label the input label
     * @param min the inclusive lower slider bound and initial value
     * @param max the inclusive upper slider bound
     * @param step the positive increment between selectable values
     * @param callback the consumer invoked when the value is submitted
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     * @return the configured float slider dialog
     */
    public static FloatInputDialog create(
            @NotNull Component title,
            @NotNull Component label,
            float min,
            float max,
            float step,
            @NotNull FloatConsumer callback,
            @Nullable Runnable cancelCallback) {
        return new FloatInputDialog(title, label, min, min, max, step, callback, cancelCallback);
    }

    /**
     * Creates a float slider with an explicit initial value and step.
     *
     * @param title the dialog title
     * @param label the input label
     * @param initial the initial slider value within the range
     * @param min the inclusive lower slider bound
     * @param max the inclusive upper slider bound
     * @param step the positive increment between selectable values
     * @param callback the consumer invoked when the value is submitted
     * @return the configured float slider dialog
     */
    public static FloatInputDialog create(
            Component title, Component label, float initial, float min, float max, float step, FloatConsumer callback) {
        return new FloatInputDialog(title, label, initial, min, max, step, callback);
    }

    /**
     * Creates a float slider with an explicit initial value, step, and optional cancellation handling.
     *
     * @param title the dialog title
     * @param label the input label
     * @param initial the initial slider value within the range
     * @param min the inclusive lower slider bound
     * @param max the inclusive upper slider bound
     * @param step the positive increment between selectable values
     * @param callback the consumer invoked when the value is submitted
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     * @return the configured float slider dialog
     */
    public static FloatInputDialog create(
            @NotNull Component title,
            @NotNull Component label,
            float initial,
            float min,
            float max,
            float step,
            @NotNull FloatConsumer callback,
            @Nullable Runnable cancelCallback) {
        return new FloatInputDialog(title, label, initial, min, max, step, callback, cancelCallback);
    }

    /**
     * Creates a float slider using a step of {@code 0.1f}.
     *
     * @param title the dialog title
     * @param label the input label
     * @param initial the initial slider value within the range
     * @param min the inclusive lower slider bound
     * @param max the inclusive upper slider bound
     * @param callback the consumer invoked when the value is submitted
     * @return the configured float slider dialog
     */
    public static FloatInputDialog createWithDefaultStep(
            Component title, Component label, float initial, float min, float max, FloatConsumer callback) {
        return new FloatInputDialog(title, label, initial, min, max, 0.1f, callback);
    }

    /**
     * Creates a float slider using a step of {@code 0.1f} and optional cancellation handling.
     *
     * @param title the dialog title
     * @param label the input label
     * @param initial the initial slider value within the range
     * @param min the inclusive lower slider bound
     * @param max the inclusive upper slider bound
     * @param callback the consumer invoked when the value is submitted
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     * @return the configured float slider dialog
     */
    public static FloatInputDialog createWithDefaultStep(
            @NotNull Component title,
            @NotNull Component label,
            float initial,
            float min,
            float max,
            @NotNull FloatConsumer callback,
            @Nullable Runnable cancelCallback) {
        return new FloatInputDialog(title, label, initial, min, max, 0.1f, callback, cancelCallback);
    }

    /**
     * Delivers the submitted slider value to the float consumer.
     *
     * @param drv the response containing the slider value
     * @param audience the audience that submitted the response
     */
    @Override
    void executeCallback(DialogResponseView drv, Audience audience) {
        callback.accept(drv.getFloat(INPUT_KEY).floatValue());
    }

    /**
     * Builds a number-range input with the configured bounds, step, and initial value.
     *
     * @return a list containing the float slider
     */
    @Override
    public @NotNull List<? extends DialogInput> getInputs() {
        return List.of(DialogInput.numberRange(INPUT_KEY, label, min, max)
                .step(step)
                .initial(initial)
                .build());
    }
}
