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

import io.github.lijinhong11.mittellib.MittelLib;
import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.util.List;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Collects a boolean value through a toggle input.
 *
 * <p>Option text can be supplied explicitly or loaded from MittelLib's
 * {@code common.enabled} and {@code common.disabled} translations at construction.
 * The selected value is delivered when the Done button is clicked.
 */
public final class BooleanInputDialog extends AbstractInputDialog {
    private final boolean initial;
    private final String onTrue;
    private final String onFalse;
    private final BooleanConsumer callback;

    /**
     * Creates a toggle with custom option text and no cancellation callback.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer of the submitted boolean
     * @param initial whether the toggle is initially enabled
     * @param onTrue the text for the enabled state
     * @param onFalse the text for the disabled state
     */
    BooleanInputDialog(
            Component title,
            Component label,
            BooleanConsumer callback,
            boolean initial,
            String onTrue,
            String onFalse) {
        this(title, label, callback, initial, onTrue, onFalse, null);
    }

    /**
     * Creates a toggle with custom option text and optional cancellation handling.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer of the submitted boolean
     * @param initial whether the toggle is initially enabled
     * @param onTrue the text for the enabled state
     * @param onFalse the text for the disabled state
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     */
    BooleanInputDialog(
            Component title,
            Component label,
            BooleanConsumer callback,
            boolean initial,
            String onTrue,
            String onFalse,
            @Nullable Runnable cancelCallback) {
        super(title, label, cancelCallback);

        this.callback = callback;
        this.initial = initial;
        this.onTrue = onTrue;
        this.onFalse = onFalse;
    }

    /**
     * Creates a toggle with translated option text and no cancellation callback.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer of the submitted boolean
     * @param initial whether the toggle is initially enabled
     */
    BooleanInputDialog(Component title, Component label, BooleanConsumer callback, boolean initial) {
        this(title, label, callback, initial, null);
    }

    /**
     * Creates a toggle using the language manager's default-language option text.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer of the submitted boolean
     * @param initial whether the toggle is initially enabled
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     */
    BooleanInputDialog(
            Component title,
            Component label,
            BooleanConsumer callback,
            boolean initial,
            @Nullable Runnable cancelCallback) {
        super(title, label, cancelCallback);

        this.callback = callback;
        this.initial = initial;
        this.onTrue = MittelLib.getInstance().getLanguageManager().getMsg(null, "common.enabled");
        this.onFalse = MittelLib.getInstance().getLanguageManager().getMsg(null, "common.disabled");
    }

    /**
     * Creates a toggle using translated enabled and disabled option text.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer invoked when the value is submitted
     * @param initial whether the toggle is initially enabled
     * @return the configured boolean input dialog
     */
    public static BooleanInputDialog create(
            @NotNull Component title, @NotNull Component label, @NotNull BooleanConsumer callback, boolean initial) {
        return new BooleanInputDialog(title, label, callback, initial);
    }

    /**
     * Creates a toggle using custom text for its two states.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer invoked when the value is submitted
     * @param initial whether the toggle is initially enabled
     * @param onTrue the text for the enabled state
     * @param onFalse the text for the disabled state
     * @return the configured boolean input dialog
     */
    public static BooleanInputDialog create(
            @NotNull Component title,
            @NotNull Component label,
            @NotNull BooleanConsumer callback,
            boolean initial,
            @NotNull String onTrue,
            @NotNull String onFalse) {
        return new BooleanInputDialog(title, label, callback, initial, onTrue, onFalse);
    }

    /**
     * Creates a toggle with translated option text and optional cancellation handling.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer invoked when the value is submitted
     * @param initial whether the toggle is initially enabled
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     * @return the configured boolean input dialog
     */
    public static BooleanInputDialog create(
            @NotNull Component title,
            @NotNull Component label,
            @NotNull BooleanConsumer callback,
            boolean initial,
            @Nullable Runnable cancelCallback) {
        return new BooleanInputDialog(title, label, callback, initial, cancelCallback);
    }

    /**
     * Creates a toggle with custom option text and optional cancellation handling.
     *
     * @param title the dialog title
     * @param label the input label
     * @param callback the consumer invoked when the value is submitted
     * @param initial whether the toggle is initially enabled
     * @param onTrue the text for the enabled state
     * @param onFalse the text for the disabled state
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     * @return the configured boolean input dialog
     */
    public static BooleanInputDialog create(
            @NotNull Component title,
            @NotNull Component label,
            @NotNull BooleanConsumer callback,
            boolean initial,
            @NotNull String onTrue,
            @NotNull String onFalse,
            @Nullable Runnable cancelCallback) {
        return new BooleanInputDialog(title, label, callback, initial, onTrue, onFalse, cancelCallback);
    }

    /**
     * Builds the toggle with its initial state and configured option text.
     *
     * @return a list containing the boolean input control
     */
    @Override
    public @NotNull List<? extends DialogInput> getInputs() {
        return List.of(DialogInput.bool(INPUT_KEY, label, initial, onTrue, onFalse));
    }

    /**
     * Delivers the submitted toggle state to the boolean consumer.
     *
     * @param drv the response containing the toggle state
     * @param audience the audience that submitted the response
     */
    @Override
    void executeCallback(DialogResponseView drv, Audience audience) {
        callback.accept(drv.getBoolean(INPUT_KEY).booleanValue());
    }
}
