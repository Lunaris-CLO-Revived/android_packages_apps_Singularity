/*
 * Copyright (C) 2026 Lunaris AOSP
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lunaris.settings.fragments.themes;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.Context;
import android.database.ContentObserver;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemProperties;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.preference.PreferenceCategory;

import com.android.internal.graphics.drawable.AxBlurCustomization;
import com.android.internal.logging.nano.MetricsProto.MetricsEvent;
import com.android.settings.R;
import com.android.settings.SettingsPreferenceFragment;
import com.android.settings.search.BaseSearchIndexProvider;
import com.android.settingslib.search.SearchIndexable;
import com.android.settingslib.widget.LayoutPreference;
import com.android.settingslib.widget.SelectorWithWidgetPreference;

import org.lunaris.settings.preferences.GlobalSettingMainSwitchPreference;

import org.lunaris.settings.utils.PinnedPreview;

import java.util.Locale;

@SearchIndexable
public class SystemBlurSettings extends SettingsPreferenceFragment {
    private static final String KEY_PREVIEW = "system_blur_preview";
    private static final String KEY_PRESET_CATEGORY = "system_blur_preset_category";
    private static final String KEY_SYSTEM_BLUR_RADIUS = "system_blur_radius";
    private static final String STATE_LIGHT_BACKDROP = "system_blur_light_backdrop";
    private static final float MAX_SYSTEM_BLUR_RADIUS_DP = 34f;

    private enum GlassPreset {
        REALISTIC(
                "system_blur_preset_realistic",
                R.string.glass_effect_realistic_title,
                14f,
                AxBlurCustomization.RIM_STYLE_LIQUID_GLASS,
                100,
                AxBlurCustomization.DEFAULT_RIM_TOP_ALPHA,
                AxBlurCustomization.DEFAULT_RIM_BOTTOM_ALPHA,
                AxBlurCustomization.DEFAULT_RIM_SIDE_ALPHA,
                AxBlurCustomization.DEFAULT_RIM_EDGE_WIDTH_TENTHS,
                AxBlurCustomization.DEFAULT_RIM_GLOW_DEPTH_TENTHS,
                AxBlurCustomization.DEFAULT_RIM_GLOW_ALPHA,
                AxBlurCustomization.DEFAULT_RIM_CORNER_WIDTH_SCALE,
                AxBlurCustomization.DEFAULT_RIM_CORNER_ALPHA_SCALE,
                AxBlurCustomization.DEFAULT_RIM_CORNER_TAPER_POWER_TENTHS,
                131,
                210,
                145,
                60,
                90,
                32,
                135,
                210,
                35),
        NATURAL(
                "system_blur_preset_natural",
                R.string.glass_effect_natural_title,
                24f,
                AxBlurCustomization.RIM_STYLE_LIQUID_GLASS,
                88,
                AxBlurCustomization.DEFAULT_RIM_TOP_ALPHA,
                AxBlurCustomization.DEFAULT_RIM_BOTTOM_ALPHA,
                AxBlurCustomization.DEFAULT_RIM_SIDE_ALPHA,
                AxBlurCustomization.DEFAULT_RIM_EDGE_WIDTH_TENTHS,
                AxBlurCustomization.DEFAULT_RIM_GLOW_DEPTH_TENTHS,
                AxBlurCustomization.DEFAULT_RIM_GLOW_ALPHA,
                AxBlurCustomization.DEFAULT_RIM_CORNER_WIDTH_SCALE,
                AxBlurCustomization.DEFAULT_RIM_CORNER_ALPHA_SCALE,
                AxBlurCustomization.DEFAULT_RIM_CORNER_TAPER_POWER_TENTHS,
                131,
                160,
                100,
                72,
                70,
                26,
                55,
                140,
                0),
        SOFT(
                "system_blur_preset_soft",
                R.string.glass_effect_soft_title,
                36f,
                AxBlurCustomization.RIM_STYLE_CLASSIC,
                75,
                22,
                36,
                14,
                7,
                140,
                26,
                100,
                88,
                45,
                AxBlurCustomization.DEFAULT_RIM_LIGHT_ANGLE,
                AxBlurCustomization.DEFAULT_RIM_LIGHT_INTENSITY,
                AxBlurCustomization.DEFAULT_RIM_OPPOSITE_INTENSITY,
                AxBlurCustomization.DEFAULT_RIM_LIGHT_ANGLE_RANGE,
                AxBlurCustomization.DEFAULT_RIM_GLASS_EDGE_WIDTH_TENTHS,
                AxBlurCustomization.DEFAULT_RIM_GLASS_EDGE_POW_TENTHS,
                AxBlurCustomization.DEFAULT_RIM_LIQUID_REFRACTION,
                AxBlurCustomization.DEFAULT_RIM_LIQUID_BEVEL_WIDTH_TENTHS,
                AxBlurCustomization.DEFAULT_RIM_LIQUID_CHROMA);

        final String prefKey;
        @StringRes final int titleRes;
        final float radiusDp;
        final int rimStyle;
        final int strength;
        final int topAlpha;
        final int bottomAlpha;
        final int sideAlpha;
        final int edgeWidth;
        final int glowDepth;
        final int glowAlpha;
        final int cornerWidthScale;
        final int cornerAlphaScale;
        final int cornerTaperPower;
        final int lightAngle;
        final int lightIntensity;
        final int oppositeIntensity;
        final int lightAngleRange;
        final int glassEdgeWidth;
        final int glassEdgePow;
        final int liquidRefraction;
        final int liquidBevelWidth;
        final int liquidChroma;

        GlassPreset(
                String prefKey,
                @StringRes int titleRes,
                float radiusDp,
                int rimStyle,
                int strength,
                int topAlpha,
                int bottomAlpha,
                int sideAlpha,
                int edgeWidth,
                int glowDepth,
                int glowAlpha,
                int cornerWidthScale,
                int cornerAlphaScale,
                int cornerTaperPower,
                int lightAngle,
                int lightIntensity,
                int oppositeIntensity,
                int lightAngleRange,
                int glassEdgeWidth,
                int glassEdgePow,
                int liquidRefraction,
                int liquidBevelWidth,
                int liquidChroma) {
            this.prefKey = prefKey;
            this.titleRes = titleRes;
            this.radiusDp = radiusDp;
            this.rimStyle = rimStyle;
            this.strength = strength;
            this.topAlpha = topAlpha;
            this.bottomAlpha = bottomAlpha;
            this.sideAlpha = sideAlpha;
            this.edgeWidth = edgeWidth;
            this.glowDepth = glowDepth;
            this.glowAlpha = glowAlpha;
            this.cornerWidthScale = cornerWidthScale;
            this.cornerAlphaScale = cornerAlphaScale;
            this.cornerTaperPower = cornerTaperPower;
            this.lightAngle = lightAngle;
            this.lightIntensity = lightIntensity;
            this.oppositeIntensity = oppositeIntensity;
            this.lightAngleRange = lightAngleRange;
            this.glassEdgeWidth = glassEdgeWidth;
            this.glassEdgePow = glassEdgePow;
            this.liquidRefraction = liquidRefraction;
            this.liquidBevelWidth = liquidBevelWidth;
            this.liquidChroma = liquidChroma;
        }
    }

    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private final Runnable mCustomizationListener = this::refreshPreview;
    private final ContentObserver mExtraSettingsObserver = new ContentObserver(mHandler) {
        @Override
        public void onChange(boolean selfChange) {
            refreshPreview();
        }
    };

    private AxBlurCustomization mCustomization;
    private GlobalSettingMainSwitchPreference mMasterSwitch;
    private PreferenceCategory mPresetCategory;
    private SystemBlurPreviewView mPreviewView;
    private TextView mHeaderSummary;
    private TextView mValuesSummary;
    private Button mBackdropToggle;
    private AlertDialog mValuesDialog;
    private boolean mLightBackdrop;
    private boolean mObserving;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            mLightBackdrop = savedInstanceState.getBoolean(STATE_LIGHT_BACKDROP, false);
        }
        mCustomization = AxBlurCustomization.getInstance(requireContext());
        addPreferencesFromResource(R.xml.system_blur_settings);

        mMasterSwitch = findPreference(AxBlurCustomization.RIM_ENABLED);
        mPresetCategory = findPreference(KEY_PRESET_CATEGORY);
        if (mMasterSwitch != null) {
            mMasterSwitch.setOnPreferenceChangeListener((preference, newValue) -> {
                final boolean enabled = Boolean.TRUE.equals(newValue);
                final ContentResolver resolver = requireContext().getContentResolver();
                if (enabled) {
                    if (Settings.Global.getString(resolver, AxBlurCustomization.RIM_STYLE) == null) {
                        applyPreset(resolver, GlassPreset.NATURAL);
                    } else {
                        Settings.Global.putInt(resolver, AxBlurCustomization.RADIUS_ENABLED, 1);
                        Settings.Global.putInt(resolver, AxBlurCustomization.TINT_ENABLED, 0);
                        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_ENABLED, 1);
                    }
                } else {
                    disableGlassEffect(resolver);
                }
                updatePresetVisibilityAndRadios(resolver, enabled);
                return true;
            });
        }

        for (GlassPreset preset : GlassPreset.values()) {
            final SelectorWithWidgetPreference pref = findPreference(preset.prefKey);
            if (pref != null) {
                pref.setOnClickListener(emiter -> {
                    final ContentResolver resolver = requireContext().getContentResolver();
                    applyPreset(resolver, preset);
                    updatePresetVisibilityAndRadios(resolver, true);
                });
            }
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        View previewContainer =
                PinnedPreview.pinPreview(this, KEY_PREVIEW, R.layout.system_blur_preview);
        super.onViewCreated(view, savedInstanceState);
        if (previewContainer == null) {
            final LayoutPreference preference = findPreference(KEY_PREVIEW);
            previewContainer = preference.findViewById(R.id.system_blur_preview_container);
        }
        mPreviewView = previewContainer.findViewById(R.id.system_blur_preview_view);
        mHeaderSummary = previewContainer.findViewById(R.id.system_blur_preview_header_summary);
        mValuesSummary = previewContainer.findViewById(R.id.system_blur_preview_values);
        mBackdropToggle = previewContainer.findViewById(R.id.system_blur_preview_backdrop_toggle);
        final View detailsButton = previewContainer.findViewById(R.id.system_blur_preview_details);

        mPreviewView.setLightBackdrop(mLightBackdrop);
        updateBackdropToggleLabel();

        mBackdropToggle.setOnClickListener(v -> {
            mLightBackdrop = !mLightBackdrop;
            if (mPreviewView != null) {
                mPreviewView.setLightBackdrop(mLightBackdrop);
            }
            updateBackdropToggleLabel();
        });
        mPreviewView.setOnClickListener(v -> showValuesDialog());
        detailsButton.setOnClickListener(v -> showValuesDialog());

        refreshPreview();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_LIGHT_BACKDROP, mLightBackdrop);
    }

    @Override
    public void onStart() {
        super.onStart();
        if (!mObserving) {
            mObserving = true;
            mCustomization.addListener(mCustomizationListener);
            final ContentResolver resolver = requireContext().getContentResolver();
            resolver.registerContentObserver(
                    Settings.Global.getUriFor(Settings.Global.DISABLE_WINDOW_BLURS),
                    false, mExtraSettingsObserver);
            resolver.registerContentObserver(
                    Settings.Secure.getUriFor(KEY_SYSTEM_BLUR_RADIUS),
                    false, mExtraSettingsObserver);
            resolver.registerContentObserver(
                    Settings.System.getUriFor(Settings.System.DIALOG_BLUR_ENABLED),
                    false, mExtraSettingsObserver);
            resolver.registerContentObserver(
                    Settings.System.getUriFor(Settings.System.TOAST_BLUR_ENABLED),
                    false, mExtraSettingsObserver);
            resolver.registerContentObserver(
                    Settings.System.getUriFor(Settings.System.POWER_MENU_BLUR_ENABLED),
                    false, mExtraSettingsObserver);
        }
        refreshPreview();
    }

    @Override
    public void onStop() {
        if (mObserving) {
            mObserving = false;
            mCustomization.removeListener(mCustomizationListener);
            requireContext().getContentResolver().unregisterContentObserver(mExtraSettingsObserver);
        }
        super.onStop();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshPreview();
    }

    @Override
    public void onDestroyView() {
        if (mValuesDialog != null) {
            mValuesDialog.dismiss();
            mValuesDialog = null;
        }
        mPreviewView = null;
        mHeaderSummary = null;
        mValuesSummary = null;
        mBackdropToggle = null;
        super.onDestroyView();
    }

    private void applyPreset(ContentResolver resolver, GlassPreset preset) {
        Settings.Global.putInt(resolver, AxBlurCustomization.TINT_ENABLED, 0);
        Settings.Global.putInt(resolver, AxBlurCustomization.RADIUS_ENABLED, 1);
        Settings.Global.putFloat(resolver, AxBlurCustomization.RADIUS_DP, preset.radiusDp);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_COLOR,
                AxBlurCustomization.DEFAULT_RIM_COLOR);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_STYLE, preset.rimStyle);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_STRENGTH, preset.strength);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_TOP_ALPHA, preset.topAlpha);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_BOTTOM_ALPHA, preset.bottomAlpha);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_SIDE_ALPHA, preset.sideAlpha);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_EDGE_WIDTH, preset.edgeWidth);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_GLOW_DEPTH, preset.glowDepth);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_GLOW_ALPHA, preset.glowAlpha);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_CORNER_WIDTH_SCALE,
                preset.cornerWidthScale);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_CORNER_ALPHA_SCALE,
                preset.cornerAlphaScale);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_CORNER_TAPER_POWER,
                preset.cornerTaperPower);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_LIGHT_ANGLE, preset.lightAngle);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_LIGHT_INTENSITY,
                preset.lightIntensity);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_OPPOSITE_INTENSITY,
                preset.oppositeIntensity);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_LIGHT_ANGLE_RANGE,
                preset.lightAngleRange);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_GLASS_EDGE_WIDTH,
                preset.glassEdgeWidth);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_GLASS_EDGE_POW,
                preset.glassEdgePow);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_LIQUID_REFRACTION,
                preset.liquidRefraction);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_LIQUID_BEVEL_WIDTH,
                preset.liquidBevelWidth);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_LIQUID_CHROMA,
                preset.liquidChroma);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_ENABLED, 1);
    }

    private void disableGlassEffect(ContentResolver resolver) {
        Settings.Global.putInt(resolver, AxBlurCustomization.TINT_ENABLED, 0);
        Settings.Global.putInt(resolver, AxBlurCustomization.RADIUS_ENABLED, 0);
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_ENABLED, 0);
    }

    @Nullable
    private GlassPreset detectPreset(ContentResolver resolver) {
        final int style = Settings.Global.getInt(resolver,
                AxBlurCustomization.RIM_STYLE, AxBlurCustomization.DEFAULT_RIM_STYLE);
        final int strength = Settings.Global.getInt(resolver,
                AxBlurCustomization.RIM_STRENGTH, AxBlurCustomization.DEFAULT_RIM_STRENGTH);
        final int color = Settings.Global.getInt(resolver,
                AxBlurCustomization.RIM_COLOR, AxBlurCustomization.DEFAULT_RIM_COLOR);
        final float radiusDp = Settings.Global.getFloat(resolver,
                AxBlurCustomization.RADIUS_DP, -1f);
        if (color != AxBlurCustomization.DEFAULT_RIM_COLOR) {
            return null;
        }
        for (GlassPreset preset : GlassPreset.values()) {
            if (preset.rimStyle != style || preset.strength != strength) {
                continue;
            }
            if (radiusDp >= 0f && Math.abs(radiusDp - preset.radiusDp) > 0.5f) {
                continue;
            }
            if (style == AxBlurCustomization.RIM_STYLE_LIQUID_GLASS) {
                final int refr = Settings.Global.getInt(resolver,
                        AxBlurCustomization.RIM_LIQUID_REFRACTION,
                        AxBlurCustomization.DEFAULT_RIM_LIQUID_REFRACTION);
                final int bevel = Settings.Global.getInt(resolver,
                        AxBlurCustomization.RIM_LIQUID_BEVEL_WIDTH,
                        AxBlurCustomization.DEFAULT_RIM_LIQUID_BEVEL_WIDTH_TENTHS);
                final int chroma = Settings.Global.getInt(resolver,
                        AxBlurCustomization.RIM_LIQUID_CHROMA,
                        AxBlurCustomization.DEFAULT_RIM_LIQUID_CHROMA);
                final int light = Settings.Global.getInt(resolver,
                        AxBlurCustomization.RIM_LIGHT_INTENSITY,
                        AxBlurCustomization.DEFAULT_RIM_LIGHT_INTENSITY);
                if (refr == preset.liquidRefraction && bevel == preset.liquidBevelWidth
                        && chroma == preset.liquidChroma && light == preset.lightIntensity) {
                    return preset;
                }
            } else {
                final int top = Settings.Global.getInt(resolver,
                        AxBlurCustomization.RIM_TOP_ALPHA, AxBlurCustomization.DEFAULT_RIM_TOP_ALPHA);
                final int bottom = Settings.Global.getInt(resolver,
                        AxBlurCustomization.RIM_BOTTOM_ALPHA,
                        AxBlurCustomization.DEFAULT_RIM_BOTTOM_ALPHA);
                final int glow = Settings.Global.getInt(resolver,
                        AxBlurCustomization.RIM_GLOW_ALPHA,
                        AxBlurCustomization.DEFAULT_RIM_GLOW_ALPHA);
                if (top == preset.topAlpha && bottom == preset.bottomAlpha
                        && glow == preset.glowAlpha) {
                    return preset;
                }
            }
        }
        return null;
    }

    private void updatePresetVisibilityAndRadios(ContentResolver resolver, boolean enabled) {
        if (mPresetCategory != null) {
            mPresetCategory.setVisible(enabled);
        }
        final GlassPreset active = enabled ? detectPreset(resolver) : null;
        for (GlassPreset preset : GlassPreset.values()) {
            final SelectorWithWidgetPreference pref = findPreference(preset.prefKey);
            if (pref != null) {
                pref.setChecked(preset == active);
            }
        }
    }

    private void updateBackdropToggleLabel() {
        if (mBackdropToggle == null) return;
        mBackdropToggle.setText(mLightBackdrop
                ? R.string.system_blur_preview_use_dark_backdrop
                : R.string.system_blur_preview_use_light_backdrop);
    }

    private void refreshPreview() {
        if (!isAdded() || mPreviewView == null || mHeaderSummary == null || mValuesSummary == null) {
            return;
        }
        final Context context = requireContext();
        final ContentResolver resolver = context.getContentResolver();
        final AxBlurCustomization.State state = mCustomization.getState();
        final boolean blurDisabled = isGlobalWindowBlurDisabled(context);
        final float defaultRadiusPx = readDefaultSystemBlurRadiusPx(context);
        final float effectiveRadiusPx = blurDisabled
                ? 0f : state.resolveRadius(context, defaultRadiusPx);

        if (mMasterSwitch != null && mMasterSwitch.isChecked() != state.rim.enabled) {
            mMasterSwitch.setChecked(state.rim.enabled);
        }
        updatePresetVisibilityAndRadios(resolver, state.rim.enabled);
        mPreviewView.setPreviewState(state, effectiveRadiusPx);
        mHeaderSummary.setText(buildHeaderSummary(context, state, effectiveRadiusPx, blurDisabled));
        mValuesSummary.setText(buildValuesSummary(resolver, state));
    }

    private boolean isGlobalWindowBlurDisabled(Context context) {
        final int defaultDisabled =
                SystemProperties.getBoolean("ro.custom.blur.enable", true) ? 0 : 1;
        return Settings.Global.getInt(context.getContentResolver(),
                Settings.Global.DISABLE_WINDOW_BLURS, defaultDisabled) != 0;
    }

    private float readDefaultSystemBlurRadiusPx(Context context) {
        final float density = context.getResources().getDisplayMetrics().density;
        final float maxRadius = MAX_SYSTEM_BLUR_RADIUS_DP * density;
        final float radius = Settings.Secure.getFloat(context.getContentResolver(),
                KEY_SYSTEM_BLUR_RADIUS, maxRadius);
        return Float.isFinite(radius) ? Math.max(0f, Math.min(radius, maxRadius)) : maxRadius;
    }

    private String buildHeaderSummary(Context context, AxBlurCustomization.State state,
            float effectiveRadiusPx, boolean blurDisabled) {
        final float density = context.getResources().getDisplayMetrics().density;
        final String blurText;
        if (blurDisabled) {
            blurText = getString(R.string.system_blur_preview_disabled_label);
        } else {
            final float dp = effectiveRadiusPx / density;
            blurText = state.radiusEnabled
                    ? formatDecimal(dp) + " dp"
                    : Math.round(dp) + " dp";
        }
        return getString(R.string.system_blur_radius_title) + " " + blurText;
    }

    private String buildValuesSummary(ContentResolver resolver, AxBlurCustomization.State state) {
        if (!state.rim.enabled) {
            return getString(R.string.glass_effect_enable_title) + ": "
                    + getString(R.string.system_blur_preview_state_off);
        }
        final GlassPreset preset = detectPreset(resolver);
        final String styleName = preset != null
                ? getString(preset.titleRes)
                : getString(R.string.glass_effect_custom_label);
        return getString(R.string.glass_effect_style_title) + ": " + styleName;
    }

    private String buildDetailedValuesText(Context context) {
        final ContentResolver resolver = context.getContentResolver();
        final AxBlurCustomization.State state = mCustomization.getState();
        final boolean dialogBlur = Settings.System.getInt(
                resolver, Settings.System.DIALOG_BLUR_ENABLED, 1) != 0;
        final boolean toastBlur = Settings.System.getInt(
                resolver, Settings.System.TOAST_BLUR_ENABLED, 1) != 0;
        final boolean powerMenuBlur = Settings.System.getInt(
                resolver, Settings.System.POWER_MENU_BLUR_ENABLED, 1) != 0;
        final boolean blurDisabled = isGlobalWindowBlurDisabled(context);
        final float density = context.getResources().getDisplayMetrics().density;
        final float defaultRadiusDp = readDefaultSystemBlurRadiusPx(context) / density;
        final String on = getString(R.string.system_blur_preview_state_on);
        final String off = getString(R.string.system_blur_preview_state_off);

        final StringBuilder sb = new StringBuilder();
        sb.append(getString(R.string.glass_effect_enable_title)).append(": ")
                .append(state.rim.enabled ? on : off).append('\n');
        if (state.rim.enabled) {
            final GlassPreset preset = detectPreset(resolver);
            sb.append(getString(R.string.glass_effect_style_title)).append(": ")
                    .append(preset != null
                            ? getString(preset.titleRes)
                            : getString(R.string.glass_effect_custom_label))
                    .append('\n');
        }
        sb.append(getString(R.string.system_blur_radius_title)).append(": ");
        if (blurDisabled) {
            sb.append(getString(R.string.system_blur_preview_disabled_label));
        } else if (state.radiusEnabled) {
            sb.append(formatDecimal(state.getRadiusDp())).append(" dp");
        } else {
            sb.append(getString(R.string.system_blur_preview_default_label))
                    .append(" (").append(formatDecimal(defaultRadiusDp)).append(" dp)");
        }
        sb.append("\n\n");
        sb.append(getString(R.string.dialog_blur_title)).append(": ")
                .append(dialogBlur ? on : off).append('\n');
        sb.append(getString(R.string.toast_blur_title)).append(": ")
                .append(toastBlur ? on : off).append('\n');
        sb.append(getString(R.string.power_menu_blur_title)).append(": ")
                .append(powerMenuBlur ? on : off);
        return sb.toString();
    }

    private void showValuesDialog() {
        if (!isAdded()) return;
        final Context context = requireContext();
        final String details = buildDetailedValuesText(context);
        if (mValuesDialog != null) {
            mValuesDialog.dismiss();
        }
        mValuesDialog = new AlertDialog.Builder(context)
                .setTitle(R.string.system_blur_preview_dialog_title)
                .setMessage(details)
                .setPositiveButton(android.R.string.ok, null)
                .setNeutralButton(R.string.system_blur_preview_copy, (dialog, which) -> {
                    final ClipboardManager clipboard =
                            context.getSystemService(ClipboardManager.class);
                    if (clipboard != null) {
                        clipboard.setPrimaryClip(ClipData.newPlainText("Glass effect", details));
                        Toast.makeText(context, R.string.system_blur_preview_copied,
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.system_blur_preview_reset_rim, (dialog, which) ->
                        resetGlassDefaults())
                .show();
    }

    private void resetGlassDefaults() {
        if (!isAdded()) return;
        final Context context = requireContext();
        final ContentResolver resolver = context.getContentResolver();
        Settings.Global.putInt(resolver, AxBlurCustomization.RIM_COLOR,
                AxBlurCustomization.DEFAULT_RIM_COLOR);
        disableGlassEffect(resolver);
        updatePresetVisibilityAndRadios(resolver, false);
        Toast.makeText(context, R.string.system_blur_preview_rim_reset_done,
                Toast.LENGTH_SHORT).show();
    }

    private static String formatDecimal(float value) {
        return String.format(Locale.US, "%.1f", value);
    }

    @Override
    public int getMetricsCategory() {
        return MetricsEvent.LUNARIS;
    }

    public static final BaseSearchIndexProvider SEARCH_INDEX_DATA_PROVIDER =
            new BaseSearchIndexProvider(R.xml.system_blur_settings);
}
