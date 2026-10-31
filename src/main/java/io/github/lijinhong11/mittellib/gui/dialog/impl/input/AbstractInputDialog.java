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

import io.github.lijinhong11.mittellib.gui.dialog.impl.AbstractDialog;
import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import java.util.List;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.event.ClickEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Supplies a shared title, input label, and Done and Cancel buttons for input dialogs.
 *
 * <p>The Done button passes the response and submitting audience to
 * {@link #executeCallback(DialogResponseView, Audience)}. The Cancel button closes
 * the dialog and invokes the optional cancellation callback. Dismissing the dialog
 * with Escape does not invoke that callback.
 */
public abstract class AbstractInputDialog extends AbstractDialog {
    /**
     * Identifies the input control shared by the built-in input dialogs.
     *
     * <p>Use this key when reading submitted values from the response.
     */
    static final String INPUT_KEY = "input";

    private static final Component DONE = Component.translatable("gui.done");
    private static final Component CANCEL = Component.translatable("gui.cancel");

    private final Component title;
    /**
     * Runs when the Cancel button is clicked, or is {@code null} if no action is configured.
     *
     * <p>Retry dialogs can retain this callback when creating a replacement view.
     */
    protected final @Nullable Runnable cancelCallback;
    /**
     * Provides the label displayed beside the input control.
     *
     * <p>Subclasses use this component when constructing their inputs.
     */
    protected Component label;

    /**
     * Creates an input dialog without a cancellation callback.
     *
     * @param title the dialog title
     * @param label the input label
     */
    AbstractInputDialog(Component title, Component label) {
        this(title, label, null);
    }

    /**
     * Creates an input dialog with an optional cancellation callback.
     *
     * @param title the dialog title
     * @param label the input label
     * @param cancelCallback the action invoked by the Cancel button, or {@code null}
     */
    AbstractInputDialog(Component title, Component label, @Nullable Runnable cancelCallback) {
        this.title = title;
        this.label = label;
        this.cancelCallback = cancelCallback;
    }

    /**
     * Returns the title supplied when this input dialog was created.
     *
     * @return the dialog title
     */
    @Override
    public @NotNull Component getTitle() {
        return title;
    }

    /**
     * Uses the main dialog title when referenced from another dialog.
     *
     * @return {@code null}, indicating that there is no separate external title
     */
    @Override
    public @Nullable Component getExternalTitle() {
        return null;
    }

    /**
     * Returns the default body for input dialogs.
     *
     * @return an empty list; subclasses may provide explanatory or error messages
     */
    @Override
    public @NotNull List<? extends DialogBody> getBody() {
        return List.of();
    }

    /**
     * Creates the confirmation controls used to submit or cancel the input.
     *
     * @return Done and Cancel buttons with their configured callbacks
     */
    @Override
    public @NotNull DialogType getDialogType() {
        return DialogType.confirmation(
                ActionButton.builder(DONE)
                        .action(DialogAction.customClick(
                                this::executeCallback,
                                ClickCallback.Options.builder().build()))
                        .build(),
                ActionButton.builder(CANCEL)
                        .action(DialogAction.staticAction(ClickEvent.callback(audience -> {
                            audience.closeDialog();
                            if (cancelCallback != null) {
                                cancelCallback.run();
                            }
                        })))
                        .build());
    }

    /**
     * Handles a response submitted through the Done button.
     *
     * @param drv the submitted input values
     * @param audience the audience that submitted the response
     */
    abstract void executeCallback(DialogResponseView drv, Audience audience);
}
