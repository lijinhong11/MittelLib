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
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import java.util.List;
import java.util.Objects;
import java.util.function.IntConsumer;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A text input dialog accepting decimal integers within an inclusive range.
 *
 * <p>Leading and trailing whitespace is ignored. Invalid input reopens the dialog
 * with the submitted text and an error message in its body. Only valid input
 * invokes the integer callback.
 *
 * @see IntegerInputDialog
 * @see LongDistantInputDialog
 */
public final class IntegerDistantInputDialog extends AbstractInputDialog {
    private final String initial;
    private final int min;
    private final int max;
    private final IntConsumer callback;
    private final @Nullable Component error;

    /**
     * Creates an integer text input with an inclusive range and optional cancellation handling.
     *
     * @param title the dialog title
     * @param label the input label
     * @param initial the initial integer within the range
     * @param min the inclusive lower bound
     * @param max the inclusive upper bound
     * @param callback the consumer of valid submitted integers
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     * @throws IllegalArgumentException if min exceeds max or initial is outside the range
     * @throws NullPointerException if title, label, or callback is {@code null}
     */
    IntegerDistantInputDialog(
            Component title,
            Component label,
            int initial,
            int min,
            int max,
            IntConsumer callback,
            @Nullable Runnable cancelCallback) {
        super(Objects.requireNonNull(title, "title"), Objects.requireNonNull(label, "label"), cancelCallback);

        if (min > max) {
            throw new IllegalArgumentException("min must be less than or equal to max");
        }
        if (initial < min || initial > max) {
            throw new IllegalArgumentException("initial must be within [min, max]");
        }

        this.initial = Integer.toString(initial);
        this.min = min;
        this.max = max;
        this.callback = Objects.requireNonNull(callback, "callback");
        this.error = null;
    }

    /**
     * Creates a retry view retaining the original range and callbacks.
     *
     * @param source the dialog that received invalid input
     * @param input the submitted text, or {@code null} if the input is missing
     * @param error the error message to display in red in the body
     */
    private IntegerDistantInputDialog(IntegerDistantInputDialog source, @Nullable String input, Component error) {
        super(source.getTitle(), source.label, source.cancelCallback);

        this.initial = input == null ? "" : input.substring(0, Math.min(input.length(), 10));
        this.min = source.min;
        this.max = source.max;
        this.callback = source.callback;
        this.error = error.color(NamedTextColor.RED);
    }

    /**
     * Creates a dialog with an initial value of zero and the full integer range.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer invoked only for valid submitted integers
     * @return the configured integer text input dialog
     * @throws NullPointerException if title, label, or callback is {@code null}
     */
    public static IntegerDistantInputDialog create(
            @NotNull Component title, @NotNull Component label, @NotNull IntConsumer callback) {
        return create(title, label, 0, Integer.MIN_VALUE, Integer.MAX_VALUE, callback);
    }

    /**
     * Creates a dialog with an initial value of zero and the full integer range.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer invoked only for valid submitted integers
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     * @return the configured integer text input dialog
     * @throws NullPointerException if title, label, or callback is {@code null}
     */
    public static IntegerDistantInputDialog create(
            @NotNull Component title,
            @NotNull Component label,
            @NotNull IntConsumer callback,
            @Nullable Runnable cancelCallback) {
        return create(title, label, 0, Integer.MIN_VALUE, Integer.MAX_VALUE, callback, cancelCallback);
    }

    /**
     * Creates a dialog using the minimum value as its initial value.
     *
     * @param title the dialog title
     * @param label the input label
     * @param min the inclusive lower bound and initial value
     * @param max the inclusive upper bound
     * @param callback the consumer invoked only for valid submitted integers
     * @return the configured integer text input dialog
     * @throws IllegalArgumentException if min exceeds max
     * @throws NullPointerException if title, label, or callback is {@code null}
     */
    public static IntegerDistantInputDialog create(
            @NotNull Component title, @NotNull Component label, int min, int max, @NotNull IntConsumer callback) {
        return create(title, label, min, min, max, callback);
    }

    /**
     * Creates a dialog using the minimum value as its initial value.
     *
     * @param title the dialog title
     * @param label the input label
     * @param min the inclusive lower bound and initial value
     * @param max the inclusive upper bound
     * @param callback the consumer invoked only for valid submitted integers
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     * @return the configured integer text input dialog
     * @throws IllegalArgumentException if min exceeds max
     * @throws NullPointerException if title, label, or callback is {@code null}
     */
    public static IntegerDistantInputDialog create(
            @NotNull Component title,
            @NotNull Component label,
            int min,
            int max,
            @NotNull IntConsumer callback,
            @Nullable Runnable cancelCallback) {
        return create(title, label, min, min, max, callback, cancelCallback);
    }

    /**
     * Creates a dialog with the specified initial value and inclusive range.
     *
     * @param title the dialog title
     * @param label the input label
     * @param initial the initial integer within the range
     * @param min the inclusive lower bound
     * @param max the inclusive upper bound
     * @param callback the consumer invoked only for valid submitted integers
     * @return the configured integer text input dialog
     * @throws IllegalArgumentException if min exceeds max or initial is outside the range
     * @throws NullPointerException if title, label, or callback is {@code null}
     */
    public static IntegerDistantInputDialog create(
            @NotNull Component title,
            @NotNull Component label,
            int initial,
            int min,
            int max,
            @NotNull IntConsumer callback) {
        return create(title, label, initial, min, max, callback, null);
    }

    /**
     * Creates a dialog with the specified initial value, inclusive range, and cancellation callback.
     *
     * @param title the dialog title
     * @param label the input label
     * @param initial the initial integer within the range
     * @param min the inclusive lower bound
     * @param max the inclusive upper bound
     * @param callback the consumer invoked only for valid submitted integers
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     * @return the configured integer text input dialog
     * @throws IllegalArgumentException if min exceeds max or initial is outside the range
     * @throws NullPointerException if title, label, or callback is {@code null}
     */
    public static IntegerDistantInputDialog create(
            @NotNull Component title,
            @NotNull Component label,
            int initial,
            int min,
            int max,
            @NotNull IntConsumer callback,
            @Nullable Runnable cancelCallback) {
        return new IntegerDistantInputDialog(title, label, initial, min, max, callback, cancelCallback);
    }

    /**
     * Returns the error message associated with this retry view.
     *
     * @return an empty list initially, or a list containing the current red error message
     */
    @Override
    public @NotNull List<? extends DialogBody> getBody() {
        return error == null ? List.of() : List.of(DialogBody.plainMessage(error));
    }

    /**
     * Builds a 300-pixel-wide text field accepting up to 11 characters.
     *
     * @return a list containing the integer text input with its initial or retried text
     */
    @Override
    public @NotNull List<? extends DialogInput> getInputs() {
        return List.of(DialogInput.text(INPUT_KEY, label)
                .width(300)
                .maxLength(10)
                .initial(initial)
                .build());
    }

    /**
     * Parses trimmed decimal input and invokes the consumer when it is in range.
     *
     * <p>Missing, malformed, overflowing, or out-of-range input opens a retry dialog
     * for the submitting audience with a translated error in its body.
     *
     * @param drv the response containing the submitted text
     * @param audience the audience that submitted the response and receives any retry
     */
    @Override
    void executeCallback(DialogResponseView drv, Audience audience) {
        String input = drv.getText(INPUT_KEY);
        if (input == null) {
            retry(audience, null, Component.translatable("parsing.int.expected"));
            return;
        }

        int value;
        try {
            value = Integer.parseInt(input.strip());
        } catch (NumberFormatException exception) {
            retry(audience, input, Component.translatable("parsing.int.invalid", Component.text(input)));
            return;
        }

        if (value < min) {
            retry(
                    audience,
                    input,
                    Component.translatable("argument.integer.low", Component.text(min), Component.text(value)));
            return;
        }
        if (value > max) {
            retry(
                    audience,
                    input,
                    Component.translatable("argument.integer.big", Component.text(max), Component.text(value)));
            return;
        }

        callback.accept(value);
    }

    /**
     * Opens a separate retry view with the submitted text and validation error.
     *
     * @param audience the audience that should correct the input
     * @param input the submitted text, or {@code null} if the input is missing
     * @param error the error message to display in the retry body
     */
    private void retry(Audience audience, @Nullable String input, Component error) {
        new IntegerDistantInputDialog(this, input, error).show(audience);
    }
}
