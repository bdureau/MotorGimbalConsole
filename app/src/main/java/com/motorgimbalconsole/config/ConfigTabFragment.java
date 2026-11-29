package com.motorgimbalconsole.config;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.motorgimbalconsole.utils.UnsavedChanges;

import java.util.ArrayList;

/*
 * Tab of a configuration screen that knows whether the user has modified its fields.
 * The reference snapshot is taken once the fields have been filled with the configuration
 * (after onCreateView() and the restoration of the view state), and is kept across a
 * re-creation of the screen (rotation...).
 */
public abstract class ConfigTabFragment extends Fragment {
    private static final String KEY_BASELINE = "config_tab_baseline";

    private ArrayList<String> baseline = null;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (baseline == null && savedInstanceState != null) {
            baseline = savedInstanceState.getStringArrayList(KEY_BASELINE);
        }
        if (baseline == null) {
            // Posted: runs after the restoration of the view state and the first layout
            view.post(this::resetBaseline);
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (baseline != null) {
            outState.putStringArrayList(KEY_BASELINE, baseline);
        }
    }

    /**
     * Takes the current values as the reference: to be called when the values displayed are
     * the ones stored (after loading, or after values were written to the board, e.g. by a
     * calibration).
     */
    public void resetBaseline() {
        View view = getView();
        if (view != null) {
            baseline = UnsavedChanges.snapshot(view);
        }
    }

    /** @return true if the user has changed at least one field of this tab */
    public boolean isModified() {
        View view = getView();
        return view != null && baseline != null && !baseline.equals(UnsavedChanges.snapshot(view));
    }
}
