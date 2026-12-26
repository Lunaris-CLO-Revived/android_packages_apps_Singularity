/*
 * Copyright (C) 2026 Lunaris CLO
 * SPDX-License-Identifier: Apache-2.0
 */
package org.lunaris.settings.fragments.miscellaneous;

import android.content.ContentResolver;
import android.database.ContentObserver;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.UserHandle;
import android.provider.Settings;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.recyclerview.widget.RecyclerView;

import com.android.internal.logging.nano.MetricsProto;
import com.android.settings.R;
import com.android.settings.SettingsPreferenceFragment;

import org.lunaris.settings.preferences.SystemSettingSeekBarPreference;
import org.lunaris.settings.preferences.SystemSettingSwitchPreference;

public class AntiPeepingSettings extends SettingsPreferenceFragment {

    private static final String KEY_ENABLED = "anti_peep_enabled";
    private static final String KEY_OPACITY = "anti_peep_opacity";
    private static final String KEY_RESET = "anti_peep_reset";

    private SystemSettingSwitchPreference mEnabledPref;
    private SystemSettingSeekBarPreference mOpacityPref;

    private final ContentObserver mObserver = new ContentObserver(
            new Handler(Looper.getMainLooper())) {
        @Override
        public void onChange(boolean selfChange) {
            syncPreferences();
        }
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        addPreferencesFromResource(R.xml.anti_peeping_settings);

        mEnabledPref = findPreference(KEY_ENABLED);
        mOpacityPref = findPreference(KEY_OPACITY);

        Preference resetPref = findPreference(KEY_RESET);
        if (resetPref != null) {
            resetPref.setOnPreferenceClickListener(preference -> {
                ContentResolver cr = getContentResolver();
                Settings.System.putIntForUser(cr, KEY_OPACITY, 75, UserHandle.USER_CURRENT);
                Settings.System.putFloatForUser(cr, "anti_peep_top_ratio", 0.62f,
                        UserHandle.USER_CURRENT);
                Settings.System.putFloatForUser(cr, "anti_peep_bottom_ratio", 0.80f,
                        UserHandle.USER_CURRENT);
                Settings.System.putFloatForUser(cr, "anti_peep_exit_x_ratio", 0.84f,
                        UserHandle.USER_CURRENT);
                Settings.System.putFloatForUser(cr, "anti_peep_exit_y_ratio", 0.12f,
                        UserHandle.USER_CURRENT);
                if (mOpacityPref != null) {
                    mOpacityPref.setValue(75);
                }
                Toast.makeText(getContext(), R.string.anti_peeping_reset_done,
                        Toast.LENGTH_SHORT).show();
                return true;
            });
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        RecyclerView listView = getListView();
        if (listView != null) {
            final int baseBottom = listView.getPaddingBottom();
            listView.setClipToPadding(false);
            listView.setOnApplyWindowInsetsListener((v, insets) -> {
                int bottom = insets.getInsets(WindowInsets.Type.systemBars()).bottom;
                v.setPadding(v.getPaddingLeft(), v.getPaddingTop(),
                        v.getPaddingRight(), baseBottom + bottom);
                return insets;
            });
            listView.requestApplyInsets();
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        ContentResolver cr = getContentResolver();
        cr.registerContentObserver(Settings.System.getUriFor(KEY_ENABLED), false, mObserver);
        cr.registerContentObserver(Settings.System.getUriFor(KEY_OPACITY), false, mObserver);
        syncPreferences();
    }

    @Override
    public void onStop() {
        super.onStop();
        getContentResolver().unregisterContentObserver(mObserver);
    }

    private void syncPreferences() {
        ContentResolver cr = getContentResolver();
        if (mEnabledPref != null) {
            boolean enabled = Settings.System.getIntForUser(
                    cr, KEY_ENABLED, 0, UserHandle.USER_CURRENT) == 1;
            if (mEnabledPref.isChecked() != enabled) {
                mEnabledPref.setChecked(enabled);
            }
        }
        if (mOpacityPref != null) {
            int opacity = Settings.System.getIntForUser(
                    cr, KEY_OPACITY, 75, UserHandle.USER_CURRENT);
            if (mOpacityPref.getValue() != opacity) {
                mOpacityPref.setValue(opacity);
            }
        }
    }

    @Override
    public int getMetricsCategory() {
        return MetricsProto.MetricsEvent.LUNARIS;
    }
}
