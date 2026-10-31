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
import io.papermc.paper.registry.data.dialog.input.TextDialogInput;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Collects multiple lines of text and delivers them as a list of strings.
 *
 * <p>Defaults allow 7500 characters and 50 lines with a client-selected height.
 * Submitted text is split at line boundaries, preserving trailing empty lines.
 */
public final class MultiLineTextInputDialog extends AbstractInputDialog {
    private final int maxLength;
    private final int maxLines;
    private final int height;
    private final List<String> initial;
    private final Consumer<List<String>> callback;

    /**
     * Creates a multiline text input without a cancellation callback.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer of the submitted lines
     * @param maxLength the maximum total input length in characters
     * @param maxLines the maximum number of lines
     * @param height the input height in pixels, or a nonpositive value for the client default
     * @param initial the initial text lines
     */
    MultiLineTextInputDialog(
            Component title,
            Component label,
            Consumer<List<String>> callback,
            int maxLength,
            int maxLines,
            int height,
            List<String> initial) {
        this(title, label, callback, maxLength, maxLines, height, initial, null);
    }

    /**
     * Creates a multiline text input with optional cancellation handling.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer of the submitted lines
     * @param maxLength the maximum total input length in characters
     * @param maxLines the maximum number of lines
     * @param height the input height in pixels, or a nonpositive value for the client default
     * @param initial the initial text lines
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     */
    MultiLineTextInputDialog(
            Component title,
            Component label,
            Consumer<List<String>> callback,
            int maxLength,
            int maxLines,
            int height,
            List<String> initial,
            @Nullable Runnable cancelCallback) {
        super(title, label, cancelCallback);

        this.callback = callback;
        this.maxLength = maxLength;
        this.maxLines = maxLines;
        this.height = height;
        this.initial = initial;
    }

    /**
     * Creates an empty multiline input allowing 7500 characters and 50 lines.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer invoked with the submitted lines
     * @return the configured multiline text input dialog with the client-default height
     */
    public static MultiLineTextInputDialog create(
            @NotNull Component title, @NotNull Component label, @NotNull Consumer<List<String>> callback) {
        return new MultiLineTextInputDialog(title, label, callback, 7500, 50, 0, new ArrayList<>());
    }

    /**
     * Creates an empty input with default limits and optional cancellation handling.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer invoked with the submitted lines
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     * @return the configured dialog allowing 7500 characters and 50 lines at the client-default height
     */
    public static MultiLineTextInputDialog create(
            @NotNull Component title,
            @NotNull Component label,
            @NotNull Consumer<List<String>> callback,
            @Nullable Runnable cancelCallback) {
        return new MultiLineTextInputDialog(title, label, callback, 7500, 50, 0, new ArrayList<>(), cancelCallback);
    }

    /**
     * Creates an empty multiline input with custom limits and the client-default height.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer invoked with the submitted lines
     * @param maxLength the maximum total input length in characters
     * @param maxLines the maximum number of lines
     * @return the configured multiline text input dialog
     */
    public static MultiLineTextInputDialog create(
            @NotNull Component title,
            @NotNull Component label,
            @NotNull Consumer<List<String>> callback,
            int maxLength,
            int maxLines) {
        return new MultiLineTextInputDialog(title, label, callback, maxLength, maxLines, 0, new ArrayList<>());
    }

    /**
     * Creates an empty multiline input with custom limits and optional cancellation handling.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer invoked with the submitted lines
     * @param maxLength the maximum total input length in characters
     * @param maxLines the maximum number of lines
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     * @return the configured multiline text input dialog with the client-default height
     */
    public static MultiLineTextInputDialog create(
            @NotNull Component title,
            @NotNull Component label,
            @NotNull Consumer<List<String>> callback,
            int maxLength,
            int maxLines,
            @Nullable Runnable cancelCallback) {
        return new MultiLineTextInputDialog(
                title, label, callback, maxLength, maxLines, 0, new ArrayList<>(), cancelCallback);
    }

    /**
     * Creates a multiline input with custom limits, height, and initial lines.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer invoked with the submitted lines
     * @param maxLength the maximum total input length in characters
     * @param maxLines the maximum number of lines
     * @param height the input height in pixels, or a nonpositive value for the client default
     * @param initial the initial text lines
     * @return the configured multiline text input dialog
     */
    public static MultiLineTextInputDialog create(
            @NotNull Component title,
            @NotNull Component label,
            @NotNull Consumer<List<String>> callback,
            int maxLength,
            int maxLines,
            int height,
            @NotNull List<String> initial) {
        return new MultiLineTextInputDialog(title, label, callback, maxLength, maxLines, height, initial);
    }

    /**
     * Creates a multiline input with custom settings and optional cancellation handling.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer invoked with the submitted lines
     * @param maxLength the maximum total input length in characters
     * @param maxLines the maximum number of lines
     * @param height the input height in pixels, or a nonpositive value for the client default
     * @param initial the initial text lines
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     * @return the configured multiline text input dialog
     */
    public static MultiLineTextInputDialog create(
            @NotNull Component title,
            @NotNull Component label,
            @NotNull Consumer<List<String>> callback,
            int maxLength,
            int maxLines,
            int height,
            @NotNull List<String> initial,
            @Nullable Runnable cancelCallback) {
        return new MultiLineTextInputDialog(
                title, label, callback, maxLength, maxLines, height, initial, cancelCallback);
    }

    /**
     * Builds a 400-pixel-wide multiline field using the configured text and layout limits.
     *
     * @return a list containing the multiline text input
     */
    @Override
    public @NotNull List<? extends DialogInput> getInputs() {
        String init = "";
        for (String s : initial) {
            init = init.concat(s);
            if (!s.equals(initial.getLast())) {
                init = init.concat("\n");
            }
        }

        return List.of(DialogInput.text(INPUT_KEY, label)
                .width(400)
                .maxLength(maxLength)
                .initial(init)
                .multiline(TextDialogInput.MultilineOptions.create(maxLines, height > 0 ? height : null))
                .build());
    }

    /**
     * Splits the submitted text into lines while retaining trailing empty lines.
     *
     * @param drv the response containing the submitted text
     * @param audience the audience that submitted the response
     */
    @Override
    void executeCallback(DialogResponseView drv, Audience audience) {
        callback.accept(Arrays.asList(drv.getText(INPUT_KEY).split("\\R", -1)));
    }
}
