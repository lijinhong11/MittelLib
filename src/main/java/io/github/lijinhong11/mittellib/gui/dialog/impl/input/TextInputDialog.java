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
import java.util.function.Consumer;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Collects a single line of text and delivers the submitted string to a consumer.
 *
 * <p>The default input is empty and accepts up to 512 characters. Factories can
 * configure the initial text, length limit, and cancellation callback.
 */
public final class TextInputDialog extends AbstractInputDialog {
    private final int maxLength;
    private final String initial;
    private final Consumer<String> callback;

    /**
     * Creates a text input without a cancellation callback.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer of the submitted text
     * @param maxLength the maximum input length in characters
     * @param initial the text initially displayed in the input
     */
    TextInputDialog(Component title, Component label, Consumer<String> callback, int maxLength, String initial) {
        this(title, label, callback, maxLength, initial, null);
    }

    /**
     * Creates a text input with optional cancellation handling.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer of the submitted text
     * @param maxLength the maximum input length in characters
     * @param initial the text initially displayed in the input
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     */
    TextInputDialog(
            Component title,
            Component label,
            Consumer<String> callback,
            int maxLength,
            String initial,
            @Nullable Runnable cancelCallback) {
        super(title, label, cancelCallback);

        this.callback = callback;
        this.maxLength = maxLength;
        this.initial = initial;
    }

    /**
     * Creates an empty text input with a maximum length of 512 characters.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer invoked when the text is submitted
     * @return the configured single-line text input dialog
     */
    public static TextInputDialog create(
            @NotNull Component title, @NotNull Component label, @NotNull Consumer<String> callback) {
        return new TextInputDialog(title, label, callback, 512, "");
    }

    /**
     * Creates an empty 512-character text input with optional cancellation handling.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer invoked when the text is submitted
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     * @return the configured single-line text input dialog
     */
    public static TextInputDialog create(
            @NotNull Component title,
            @NotNull Component label,
            @NotNull Consumer<String> callback,
            @Nullable Runnable cancelCallback) {
        return new TextInputDialog(title, label, callback, 512, "", cancelCallback);
    }

    /**
     * Creates an empty text input with a custom length limit.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer invoked when the text is submitted
     * @param maxLength the maximum input length in characters
     * @return the configured single-line text input dialog
     */
    public static TextInputDialog create(
            @NotNull Component title, @NotNull Component label, @NotNull Consumer<String> callback, int maxLength) {
        return new TextInputDialog(title, label, callback, maxLength, "");
    }

    /**
     * Creates an empty text input with a custom length limit and optional cancellation handling.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer invoked when the text is submitted
     * @param maxLength the maximum input length in characters
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     * @return the configured single-line text input dialog
     */
    public static TextInputDialog create(
            @NotNull Component title,
            @NotNull Component label,
            @NotNull Consumer<String> callback,
            int maxLength,
            @Nullable Runnable cancelCallback) {
        return new TextInputDialog(title, label, callback, maxLength, "", cancelCallback);
    }

    /**
     * Creates a text input with an initial value and a custom length limit.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer invoked when the text is submitted
     * @param maxLength the maximum input length in characters
     * @param initial the text initially displayed in the input
     * @return the configured single-line text input dialog
     */
    public static TextInputDialog create(
            @NotNull Component title,
            @NotNull Component label,
            @NotNull Consumer<String> callback,
            int maxLength,
            @NotNull String initial) {
        return new TextInputDialog(title, label, callback, maxLength, initial);
    }

    /**
     * Creates a text input with custom text, a length limit, and optional cancellation handling.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer invoked when the text is submitted
     * @param maxLength the maximum input length in characters
     * @param initial the text initially displayed in the input
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     * @return the configured single-line text input dialog
     */
    public static TextInputDialog create(
            @NotNull Component title,
            @NotNull Component label,
            @NotNull Consumer<String> callback,
            int maxLength,
            @NotNull String initial,
            @Nullable Runnable cancelCallback) {
        return new TextInputDialog(title, label, callback, maxLength, initial, cancelCallback);
    }

    /**
     * Builds a 400-pixel-wide text field with the configured initial text and length limit.
     *
     * @return a list containing the single-line text input
     */
    @Override
    public @NotNull List<? extends DialogInput> getInputs() {
        return List.of(DialogInput.text(INPUT_KEY, label)
                .width(400)
                .maxLength(maxLength)
                .initial(initial)
                .build());
    }

    /**
     * Delivers the submitted text to the consumer without trimming or parsing it.
     *
     * @param drv the response containing the submitted text
     * @param audience the audience that submitted the response
     */
    @Override
    void executeCallback(DialogResponseView drv, Audience audience) {
        callback.accept(drv.getText(INPUT_KEY));
    }
}
