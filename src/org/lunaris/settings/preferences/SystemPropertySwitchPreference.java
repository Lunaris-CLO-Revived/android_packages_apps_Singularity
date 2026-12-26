/*
 * Copyright (C) 2022 crDroid Android Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lunaris.settings.preferences;

import android.content.Context;
import android.os.SystemProperties;
import android.util.AttributeSet;

import com.android.settingslib.development.SystemPropPoker;


public class SystemPropertySwitchPreference extends SelfRemovingSwitchPreference {

    public SystemPropertySwitchPreference(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    public SystemPropertySwitchPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public SystemPropertySwitchPreference(Context context) {
        super(context);
    }

    protected boolean isPersisted() {
        return !SystemProperties.get(getKey(), "").isEmpty();
    }

    protected void putBoolean(String key, boolean value) {
        SystemProperties.set(key, Boolean.toString(value));
        SystemPropPoker.getInstance().poke();
    }

    protected boolean getBoolean(String key, boolean defaultValue) {
        return SystemProperties.getBoolean(key, defaultValue);
    }
}
