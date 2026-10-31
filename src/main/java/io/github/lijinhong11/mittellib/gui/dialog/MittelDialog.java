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
package io.github.lijinhong11.mittellib.gui.dialog;

import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import java.util.List;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Describes the content, controls, and display behavior of a Paper dialog.
 *
 * <p>Implementations provide the dialog components and define how they are shown
 * to an audience that supports dialogs.
 */
public interface MittelDialog {
    /**
     * Indicates whether the audience may dismiss the dialog with the Escape key.
     *
     * @return {@code true} by default
     */
    default boolean canCloseWithEsc() {
        return true;
    }

    /**
     * Returns the client behavior after a dialog action is performed.
     *
     * @return {@link DialogBase.DialogAfterAction#CLOSE} by default
     */
    default @NotNull DialogBase.DialogAfterAction getAfterAction() {
        return DialogBase.DialogAfterAction.CLOSE;
    }

    /**
     * Returns the title displayed inside the dialog.
     *
     * @return the dialog title
     */
    @NotNull Component getTitle();

    /**
     * Returns the title used when this dialog is referenced by another dialog.
     *
     * @return the external title, or {@code null} to use the main title
     */
    @Nullable Component getExternalTitle();

    /**
     * Returns the dialog type, including its action buttons and their callbacks.
     *
     * @return the dialog controls
     */
    @NotNull DialogType getDialogType();

    /**
     * Returns the body elements shown above the input controls.
     *
     * @return the body elements in display order, possibly empty
     */
    @NotNull List<? extends DialogBody> getBody();

    /**
     * Returns the controls used to collect input from the audience.
     *
     * @return the input controls in display order, possibly empty
     */
    @NotNull List<? extends DialogInput> getInputs();

    /**
     * Displays this dialog to the given audience.
     *
     * @param audience the audience that should receive the dialog
     */
    void show(Audience audience);
}
