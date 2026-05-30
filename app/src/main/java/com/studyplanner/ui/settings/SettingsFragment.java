package com.studyplanner.ui.settings;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.studyplanner.databinding.FragmentSettingsBinding;

import static android.content.Context.MODE_PRIVATE;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private SharedPreferences prefs;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup vg, @Nullable Bundle b) {
        binding = FragmentSettingsBinding.inflate(inf, vg, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle b) {
        super.onViewCreated(v, b);
        prefs = requireContext().getSharedPreferences("prefs", MODE_PRIVATE);

        // Dark mode
        binding.switchDarkMode.setChecked(prefs.getBoolean("dark_mode", false));
        binding.switchDarkMode.setOnCheckedChangeListener((btn, checked) -> {
            prefs.edit().putBoolean("dark_mode", checked).apply();
            AppCompatDelegate.setDefaultNightMode(
                    checked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        // Notifications
        binding.switchNotifications.setChecked(prefs.getBoolean("notifications", true));
        binding.switchNotifications.setOnCheckedChangeListener((btn, checked) ->
                prefs.edit().putBoolean("notifications", checked).apply());

        // Reminder lead time slider
        int reminderMins = prefs.getInt("reminder_minutes", 15);
        binding.sliderReminder.setValue(reminderMins);
        binding.tvReminderValue.setText(reminderMins + " min");
        binding.sliderReminder.addOnChangeListener((slider, val, fromUser) -> {
            int mins = (int) val;
            prefs.edit().putInt("reminder_minutes", mins).apply();
            binding.tvReminderValue.setText(mins + " min");
        });
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}
