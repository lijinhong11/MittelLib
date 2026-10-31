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
package io.github.lijinhong11.mittellib.gui.dialog.impl;

import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import java.util.List;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A simple notice dialog with a message and a close button.
 *
 * <p>The message is displayed in the body. The close button dismisses the dialog
 * without collecting input.
 */
public final class NotificationDialog extends AbstractDialog {
    private static final Component CLOSE = Component.translatable("gui.close");

    private final Component message;
    private final Component title;

    /**
     * Creates a notice containing the supplied message.
     *
     * @param title the dialog title
     * @param message the message displayed in the body
     */
    private NotificationDialog(@NotNull Component title, @NotNull Component message) {
        this.title = title;
        this.message = message;
    }

    /**
     * Creates a notification dialog with a single close button.
     *
     * @param title the dialog title
     * @param message the message displayed in the body
     * @return the configured notification dialog
     */
    public static @NotNull NotificationDialog create(@NotNull Component title, @NotNull Component message) {
        return new NotificationDialog(title, message);
    }

    /**
     * Returns the title supplied when the notification was created.
     *
     * @return the notification title
     */
    @Override
    public @NotNull Component getTitle() {
        return title;
    }

    /**
     * Uses the notification title when referenced from another dialog.
     *
     * @return {@code null}, indicating that there is no separate external title
     */
    @Override
    public @Nullable Component getExternalTitle() {
        return null;
    }

    /**
     * Creates a notice with a button that closes the dialog.
     *
     * @return the notice controls
     */
    @Override
    public @NotNull DialogType getDialogType() {
        ActionButton close = ActionButton.builder(CLOSE)
                .action(DialogAction.staticAction(ClickEvent.callback(Audience::closeDialog)))
                .build();
        return DialogType.notice(close);
    }

    /**
     * Wraps the notification message in a plain message body element.
     *
     * @return a list containing the notification message
     */
    @Override
    public @NotNull List<? extends DialogBody> getBody() {
        return List.of(DialogBody.plainMessage(message));
    }

    /**
     * Returns the input controls for this notification.
     *
     * @return an empty list because notifications do not collect input
     */
    @Override
    public @NotNull List<? extends DialogInput> getInputs() {
        return List.of();
    }
}
