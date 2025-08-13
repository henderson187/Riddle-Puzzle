package com.schoolkitug.riddlegame;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Switch;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class SettingsFragment extends Fragment {

    private Switch themeSwitch;
    private Button resetDataButton;
    private SharedPreferences preferences;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        preferences = getActivity().getSharedPreferences("app_preferences", Context.MODE_PRIVATE);

        initViews(view);
        loadCurrentSettings();
        setupClickListeners();

        return view;
    }

    private void initViews(View view) {
        themeSwitch = view.findViewById(R.id.theme_switch);
        resetDataButton = view.findViewById(R.id.reset_data_button);
    }

    private void loadCurrentSettings() {
        boolean isDarkMode = getCurrentSettings();
        themeSwitch.setChecked(isDarkMode);
    }

    private boolean getCurrentSettings() {
        return preferences.getBoolean("dark_theme", false);
    }

    private void setupClickListeners() {
        themeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            toggleTheme(isChecked);
        });

        resetDataButton.setOnClickListener(v -> showResetConfirmationDialog());
    }

    private void toggleTheme(boolean isDarkMode) {
        preferences.edit().putBoolean("dark_theme", isDarkMode).apply();

        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }

    private void showResetConfirmationDialog() {
        new MaterialAlertDialogBuilder(getContext())
                .setTitle("Reset App Data")
                .setMessage("This will permanently delete all your progress and scores. Are you sure?")
                .setPositiveButton("Reset", (dialog, which) -> resetAppData())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void resetAppData() {
        ProgressTracker.resetAllProgress(getContext());
        Toast.makeText(getContext(), "App data has been reset", Toast.LENGTH_SHORT).show();
    }
}
