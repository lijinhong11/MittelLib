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

import io.github.lijinhong11.mittellib.gui.dialog.MittelDialog;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.DialogBase;
import net.kyori.adventure.audience.Audience;

/**
 * Builds and caches a Paper dialog from the components supplied by subclasses.
 *
 * <p>The dialog is built on its first display. Later calls reuse the same Paper
 * dialog, so changing component methods after that display does not rebuild it.
 */
public abstract class AbstractDialog implements MittelDialog {
    private Dialog dialog = null;

    /**
     * Collects the current dialog components and creates the cached Paper dialog.
     *
     * <p>Called when the dialog is displayed for the first time.
     */
    private void build() {
        DialogBase base = DialogBase.builder(getTitle())
                .canCloseWithEscape(canCloseWithEsc())
                .inputs(getInputs())
                .afterAction(getAfterAction())
                .body(getBody())
                .externalTitle(getExternalTitle())
                .build();

        dialog = Dialog.create(b -> b.empty().base(base).type(getDialogType()));
    }

    /**
     * Displays the cached dialog, building it first if necessary.
     *
     * @param audience the audience that should receive the dialog
     */
    @Override
    public void show(Audience audience) {
        if (dialog == null) {
            build();
        }

        audience.showDialog(dialog);
    }
}
