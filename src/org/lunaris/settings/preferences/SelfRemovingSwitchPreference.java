/*
 * SPDX-FileCopyrightText: 2016 The CyanogenMod Project
 * SPDX-FileCopyrightText: 2026 Lunaris CLO Revived
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lunaris.settings.preferences;

import android.content.Context;
import android.util.AttributeSet;

import androidx.preference.PreferenceDataStore;
import androidx.preference.SwitchPreferenceCompat;

public abstract class SelfRemovingSwitchPreference extends SwitchPreferenceCompat {

    public SelfRemovingSwitchPreference(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        setPreferenceDataStore(new DataStore());
    }

    public SelfRemovingSwitchPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        setPreferenceDataStore(new DataStore());
    }

    public SelfRemovingSwitchPreference(Context context) {
        super(context);
        setPreferenceDataStore(new DataStore());
    }

    protected abstract boolean isPersisted();
    protected abstract void putBoolean(String key, boolean value);
    protected abstract boolean getBoolean(String key, boolean defaultValue);

    @Override
    protected void onSetInitialValue(Object defaultValue) {
        final boolean checked;
        if (!isPersisted()) {
            if (defaultValue == null) {
                return;
            }
            checked = (Boolean) defaultValue;
            if (shouldPersist()) {
                persistBoolean(checked);
            }
        } else {
            checked = getBoolean(getKey(), defaultValue instanceof Boolean && (Boolean) defaultValue);
        }
        setChecked(checked);
    }

    private final class DataStore extends PreferenceDataStore {
        @Override
        public void putBoolean(String key, boolean value) {
            SelfRemovingSwitchPreference.this.putBoolean(key, value);
        }

        @Override
        public boolean getBoolean(String key, boolean defaultValue) {
            return SelfRemovingSwitchPreference.this.getBoolean(key, defaultValue);
        }
    }
}
