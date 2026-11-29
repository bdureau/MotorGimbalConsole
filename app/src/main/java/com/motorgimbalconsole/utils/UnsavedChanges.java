package com.motorgimbalconsole.utils;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.CompoundButton;
import android.widget.EditText;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.motorgimbalconsole.R;

import java.util.ArrayList;

/*
 * Common handling of the configuration screens:
 * <ul>
 * <li>the back button / back gesture goes through the AndroidX OnBackPressedDispatcher
 * (Activity.onBackPressed() is no longer called for back gestures with predictive back);</li>
 * <li>before leaving a screen whose configuration has been modified, the user is asked whether
 * to save it;</li>
 * <li>restoring the default configuration asks for a confirmation first.</li>
 * </ul>
 * The modification is detected by comparing a snapshot of the input fields (text fields,
 * drop-down lists, check boxes / switches) with the snapshot taken when the configuration was
 * loaded.
 */
public final class UnsavedChanges {

    /** Screen that can be checked for unsaved changes. */
    public interface Host {
        /** @return true if the values displayed differ from the configuration loaded */
        boolean hasUnsavedChanges();

        /**
         * Saves the configuration, then closes the screen if the save succeeds
         * (stays open with an error message otherwise).
         */
        void saveThenClose();

        /** Called before closing without saving (e.g. to revert in-memory values). */
        default void discardChanges() {
        }
    }

    private UnsavedChanges() {
    }

    /**
     * Handles the back button and the back gesture of a configuration screen with the
     * backward compatible OnBackPressedDispatcher: the user is asked to save if needed.
     *
     * @param activity the configuration screen
     * @param host     the same screen, seen as a Host
     */
    public static void install(final AppCompatActivity activity, final Host host) {
        activity.getOnBackPressedDispatcher().addCallback(activity, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                requestClose(activity, host);
            }
        });
    }

    /**
     * Closes the screen, after asking whether to save if the configuration was modified.
     * To be used by the "close" button and by the back button.
     *
     * @param activity the configuration screen
     * @param host     the same screen, seen as a Host
     */
    public static void requestClose(final Activity activity, final Host host) {
        boolean modified;
        try {
            modified = host.hasUnsavedChanges();
        } catch (RuntimeException e) {
            // A screen that cannot be checked must never prevent the user from leaving
            modified = false;
        }
        if (!modified) {
            activity.finish();
            return;
        }
        new AlertDialog.Builder(activity)
                .setTitle(R.string.unsaved_changes_title)
                .setMessage(R.string.unsaved_changes_msg)
                .setPositiveButton(R.string.unsaved_changes_save, (dialog, which) -> host.saveThenClose())
                .setNegativeButton(R.string.unsaved_changes_discard, (dialog, which) -> {
                    host.discardChanges();
                    activity.finish();
                })
                .setNeutralButton(R.string.unsaved_changes_cancel, null)
                .show();
    }

    /**
     * Asks for a confirmation before restoring the default configuration.
     *
     * @param activity  the configuration screen
     * @param onConfirm restores the default values (called only if the user confirms)
     */
    public static void confirmRestoreDefaults(Activity activity, final Runnable onConfirm) {
        new AlertDialog.Builder(activity)
                .setTitle(R.string.restore_default_title)
                .setMessage(R.string.restore_default_msg)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton(R.string.restore_default_confirm, (dialog, which) -> onConfirm.run())
                .setNegativeButton(R.string.unsaved_changes_cancel, null)
                .show();
    }

    /**
     * Takes a snapshot of every input field under a view: text of the text fields, position
     * of the drop-down lists and state of the check boxes / switches, in layout order.
     *
     * @param root view containing the fields (null gives an empty snapshot)
     * @return the snapshot, to compare with equals()
     */
    public static ArrayList<String> snapshot(View root) {
        ArrayList<String> values = new ArrayList<>();
        collect(root, values);
        return values;
    }

    private static void collect(View view, ArrayList<String> values) {
        if (view == null) return;
        if (view instanceof CompoundButton) {
            values.add(view.getId() + "=C" + ((CompoundButton) view).isChecked());
        } else if (view instanceof EditText) {
            values.add(view.getId() + "=E" + ((EditText) view).getText());
        } else if (view instanceof AdapterView) {
            values.add(view.getId() + "=S" + ((AdapterView<?>) view).getSelectedItemPosition());
            return; // the items of a list are not settings
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collect(group.getChildAt(i), values);
            }
        }
    }
}
