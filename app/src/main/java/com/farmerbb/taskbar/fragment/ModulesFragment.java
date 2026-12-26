package com.farmerbb.taskbar.fragment;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.preference.Preference;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.farmerbb.taskbar.R;
import com.farmerbb.taskbar.helper.LanguageHelper;
import com.farmerbb.taskbar.helper.ModularToolsHelper;
import com.farmerbb.taskbar.util.U;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.farmerbb.taskbar.util.Constants.*;

/**
 * Modular feature hub allowing users to independently enable/disable each of
 * OrbDock's 15 core, multitasking, monitoring, and efficiency modules.
 */
public class ModulesFragment extends SettingsFragment {

    private static final String[] TOGGLE_KEYS = new String[] {
            PREF_MOD_NAV_BUTTONS, PREF_MOD_PINNED_DOCK, PREF_MOD_QUICK_TOGGLES,
            PREF_MOD_CLIPBOARD_NOTES, PREF_MOD_MINI_SLIDERS, PREF_MOD_MEDIA_MINI,
            PREF_MOD_SPLIT_FREEFORM, PREF_MOD_CUSTOM_ACTION, PREF_MOD_SYS_INDICATORS,
            PREF_MOD_DEBUG_PANEL, PREF_MOD_GLASS_UI, PREF_MOD_SMART_AUTOHIDE,
            PREF_MOD_GESTURES, PREF_MOD_POSITION_LOCK, PREF_MOD_EXTREME_SAVER
    };

    @Override
    protected void loadPrefs() {
        addPreferencesFromResource(R.xml.tb_pref_modules);

        for(String key : TOGGLE_KEYS) {
            Preference p = findPreference(key);
            if(p != null) {
                p.setOnPreferenceChangeListener((pref, newValue) -> {
                    if(getActivity() != null) {
                        U.newHandler().post(() -> {
                            if(getActivity() != null) {
                                U.restartTaskbar(getActivity());
                            }
                        });
                    }
                    return true;
                });
            }
        }

        Preference floatOrient = findPreference(PREF_FLOATING_ORIENTATION);
        if(floatOrient != null) {
            bindPreferenceSummaryToValue(floatOrient);
        }

        Preference customType = findPreference(PREF_MOD_CUSTOM_ACTION_TYPE);
        if(customType != null) {
            bindPreferenceSummaryToValue(customType);
        }

        Preference pinnedCount = findPreference(PREF_MOD_PINNED_COUNT);
        if(pinnedCount != null) pinnedCount.setOnPreferenceClickListener(this);

        Preference glassOpacity = findPreference(PREF_MOD_GLASS_OPACITY);
        if(glassOpacity != null) glassOpacity.setOnPreferenceClickListener(this);

        Preference customPkg = findPreference(PREF_MOD_CUSTOM_ACTION_PKG);
        if(customPkg != null) customPkg.setOnPreferenceClickListener(this);

        Preference openToggles = findPreference("open_mod_toggles");
        if(openToggles != null) openToggles.setOnPreferenceClickListener(this);

        Preference openClipboard = findPreference("open_mod_clipboard");
        if(openClipboard != null) openClipboard.setOnPreferenceClickListener(this);

        Preference openSliders = findPreference("open_mod_sliders");
        if(openSliders != null) openSliders.setOnPreferenceClickListener(this);

        Preference openDebug = findPreference("open_mod_debug");
        if(openDebug != null) openDebug.setOnPreferenceClickListener(this);
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        AppCompatActivity activity = (AppCompatActivity) getActivity();
        if(activity != null) {
            activity.setTitle(LanguageHelper.getSectionTitle(activity, PREF_PREF_SCREEN_MODULES));
            ActionBar actionBar = activity.getSupportActionBar();
            if(actionBar != null) {
                actionBar.setDisplayHomeAsUpEnabled(true);
            }
        }
    }

    @Override
    public boolean onPreferenceClick(Preference p) {
        Activity activity = getActivity();
        if(activity == null) return true;

        String key = p.getKey();
        if(PREF_MOD_PINNED_COUNT.equals(key)) {
            showPinnedCountDialog(activity);
            return true;
        } else if(PREF_MOD_GLASS_OPACITY.equals(key)) {
            showGlassOpacityDialog(activity);
            return true;
        } else if(PREF_MOD_CUSTOM_ACTION_PKG.equals(key)) {
            showAppPickerDialog(activity);
            return true;
        } else if("open_mod_toggles".equals(key)) {
            ModularToolsHelper.openPopup(activity, ModularToolsHelper.TAB_TOGGLES);
            return true;
        } else if("open_mod_clipboard".equals(key)) {
            ModularToolsHelper.openPopup(activity, ModularToolsHelper.TAB_CLIPBOARD);
            return true;
        } else if("open_mod_sliders".equals(key)) {
            ModularToolsHelper.openPopup(activity, ModularToolsHelper.TAB_SLIDERS);
            return true;
        } else if("open_mod_debug".equals(key)) {
            ModularToolsHelper.openPopup(activity, ModularToolsHelper.TAB_DEBUG);
            return true;
        }

        return super.onPreferenceClick(p);
    }

    private void showPinnedCountDialog(Activity activity) {
        final int[] values = new int[] {3, 4, 5};
        final CharSequence[] items = new CharSequence[] {"3 aplikasi (slots)", "4 aplikasi (slots)", "5 aplikasi (slots)"};
        int current = ModularToolsHelper.getPinnedDockCount(activity);
        int checked = Math.max(0, Math.min(2, current - 3));

        new AlertDialog.Builder(activity)
                .setTitle(LanguageHelper.formatInline(activity, "Slot Aplikasi Favorit", "Slot Aplikasi Favorit", "Favorite dock slots", U.isDarkTheme(activity)))
                .setSingleChoiceItems(items, checked, (dialog, which) -> {
                    U.getSharedPreferences(activity).edit()
                            .putInt(PREF_MOD_PINNED_COUNT, values[which])
                            .apply();
                    dialog.dismiss();
                    refreshFontSizes();
                    U.restartTaskbar(activity);
                })
                .setNegativeButton(R.string.tb_action_cancel, null)
                .show();
    }

    private void showGlassOpacityDialog(Activity activity) {
        final int initialPct = ModularToolsHelper.getGlassOpacityPct(activity);
        int pad = Math.round(20 * activity.getResources().getDisplayMetrics().density);

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(pad, pad / 2, pad, pad / 2);

        TextView valueLabel = new TextView(activity);
        valueLabel.setGravity(Gravity.CENTER);
        valueLabel.setTextSize(18f);
        valueLabel.setText(initialPct + "%");
        container.addView(valueLabel);

        SeekBar seekBar = new SeekBar(activity);
        seekBar.setMax(70); // 30% to 100%
        seekBar.setProgress(Math.max(0, Math.min(70, initialPct - 30)));
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                valueLabel.setText((progress + 30) + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        container.addView(seekBar);

        new AlertDialog.Builder(activity)
                .setTitle(LanguageHelper.formatInline(activity, "Opacity Kaca", "Opacity Kaca", "Glass opacity", U.isDarkTheme(activity)))
                .setView(container)
                .setPositiveButton(R.string.tb_action_ok, (dialog, which) -> {
                    int pct = seekBar.getProgress() + 30;
                    U.getSharedPreferences(activity).edit()
                            .putInt(PREF_MOD_GLASS_OPACITY, pct)
                            .apply();
                    refreshFontSizes();
                    U.restartTaskbar(activity);
                })
                .setNegativeButton(R.string.tb_action_cancel, null)
                .show();
    }

    private void showAppPickerDialog(Activity activity) {
        PackageManager pm = activity.getPackageManager();
        Intent mainIntent = new Intent(Intent.ACTION_MAIN);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<String> labels = new ArrayList<>();
        List<String> pkgs = new ArrayList<>();
        List<android.content.pm.ResolveInfo> infos = pm.queryIntentActivities(mainIntent, 0);

        Collator collator = Collator.getInstance();
        Collections.sort(infos, (a, b) -> {
            String l1 = a.loadLabel(pm).toString();
            String l2 = b.loadLabel(pm).toString();
            return collator.compare(l1, l2);
        });

        for(android.content.pm.ResolveInfo info : infos) {
            ApplicationInfo ai = info.activityInfo.applicationInfo;
            if(ai == null || pkgs.contains(ai.packageName) || ai.packageName.equals(activity.getPackageName())) continue;
            labels.add(info.loadLabel(pm).toString());
            pkgs.add(ai.packageName);
        }

        if(labels.isEmpty()) {
            com.farmerbb.taskbar.helper.SolutionHelper.showCustomIssue(activity,
                    "Tidak Ada Aplikasi Ditemukan • No Apps Found",
                    "Kendala: Daftar aplikasi peluncur kosong atau terblokir izin QUERY_ALL_PACKAGES.\n\nSolusi: Periksa izin aplikasi di Pengaturan Sistem atau gunakan aksi Senter/Bluetooth/Wi-Fi.");
            return;
        }

        CharSequence[] items = labels.toArray(new CharSequence[0]);
        new AlertDialog.Builder(activity)
                .setTitle(LanguageHelper.formatInline(activity, "Pilih Aplikasi Target", "Pilih Aplikasi Targét", "Pick target app", U.isDarkTheme(activity)))
                .setItems(items, (dialog, which) -> {
                    SharedPreferences pref = U.getSharedPreferences(activity);
                    pref.edit()
                            .putString(PREF_MOD_CUSTOM_ACTION_PKG, pkgs.get(which))
                            .putString(PREF_MOD_CUSTOM_ACTION_TYPE, "custom_app")
                            .apply();
                    refreshFontSizes();
                    U.restartTaskbar(activity);
                    ModularToolsHelper.showMiniToast(activity, "Target: " + labels.get(which));
                })
                .setNegativeButton(R.string.tb_action_cancel, null)
                .show();
    }
}
