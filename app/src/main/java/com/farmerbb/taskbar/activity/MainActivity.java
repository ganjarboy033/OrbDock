/* Copyright 2016 Braden Farmer
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.farmerbb.taskbar.activity;

import android.annotation.TargetApi;
import android.app.AlertDialog;
import android.app.Fragment;
import android.app.FragmentTransaction;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.farmerbb.taskbar.BuildConfig;
import com.farmerbb.taskbar.R;
import com.farmerbb.taskbar.fragment.AboutFragment;
import com.farmerbb.taskbar.fragment.AdvancedFragment;
import com.farmerbb.taskbar.fragment.AppearanceFragment;
import com.farmerbb.taskbar.fragment.DesktopModeFragment;
import com.farmerbb.taskbar.fragment.FreeformModeFragment;
import com.farmerbb.taskbar.fragment.ManageAppDataFragment;
import com.farmerbb.taskbar.fragment.SettingsFragment;
import com.farmerbb.taskbar.service.DashboardService;
import com.farmerbb.taskbar.service.NotificationService;
import com.farmerbb.taskbar.service.StartMenuService;
import com.farmerbb.taskbar.service.TaskbarService;
import com.farmerbb.taskbar.helper.FontSizeHelper;
import com.farmerbb.taskbar.helper.GlobalHelper;
import com.farmerbb.taskbar.helper.FreeformHackHelper;
import com.farmerbb.taskbar.helper.LanguageHelper;
import com.farmerbb.taskbar.util.CompatUtils;
import com.farmerbb.taskbar.util.DependencyUtils;
import com.farmerbb.taskbar.helper.LauncherHelper;
import com.farmerbb.taskbar.util.U;
import com.farmerbb.taskbar.widget.AssistiveStudioPreview;
import com.google.android.material.snackbar.Snackbar;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;

import static com.farmerbb.taskbar.util.Constants.*;

public class MainActivity extends AppCompatActivity {

    private SwitchCompat theSwitch;
    private ImageView helpButton;
    private AssistiveStudioPreview studioPreview;
    private TextView studioBadge;
    private TextView studioTitle;
    private TextView studioHint;
    private TextView studioStatusPill;
    private TextView btnFontSizes;
    private TextView chipModeAssistive;
    private TextView chipModeDock;
    private TextView chipDirAuto;
    private TextView chipDirHorizontal;
    private TextView chipDirVertical;
    private TextView chipLangIdEn;
    private TextView chipLangSuEn;
    private TextView chipLangEn;
    private TextView chipSubEn;
    private View directionChipsRow;
    private View vocabFlashChip;
    private TextView vocabFlashText;
    private TextView vocabCounter;
    private int vocabIndex = 0;
    private boolean previewExpanded = false;

    private final BroadcastReceiver switchReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            updateSwitch();
        }
    };

    private boolean hasCaption = false;

    private final int latestChangelogVersion = 3;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageHelper.wrapContext(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageHelper.applyLocaleToResources(this);
        super.onCreate(savedInstanceState);
        if(U.relaunchActivityIfNeeded(this)) return;
        if(savedInstanceState != null) {
            vocabIndex = savedInstanceState.getInt("vocab_index", 0);
        }

        U.registerReceiver(this, switchReceiver, ACTION_UPDATE_SWITCH);

        final SharedPreferences pref = U.getSharedPreferences(this);
        SharedPreferences.Editor editor = pref.edit();

        if(!U.isLibrary(this)) {
            boolean isRelaunched = getIntent().hasExtra("is_relaunched");
            int lightTheme = isRelaunched ? R.style.Taskbar_Floating : R.style.Taskbar;
            int darkTheme = isRelaunched ? R.style.Taskbar_Dark_Floating : R.style.Taskbar_Dark;

            setTheme(U.isDarkTheme(this) ? darkTheme : lightTheme);
        } else {
            int theme = getIntent().getIntExtra("theme", -1);
            if(theme != -1)
                setTheme(theme);
        }

        if(pref.getBoolean(PREF_TASKBAR_ACTIVE, false) && !U.isServiceRunning(this, NotificationService.class))
            editor.putBoolean(PREF_TASKBAR_ACTIVE, false);

        // Ensure that components that should be enabled are enabled properly
        boolean launcherEnabled = (pref.getBoolean(PREF_LAUNCHER, false) && U.canDrawOverlays(this))
                || U.isLauncherPermanentlyEnabled(this);

        boolean desktopModeEnabled = U.isDesktopModeSupported(this)
                && pref.getBoolean(PREF_DESKTOP_MODE, false);

        editor.putBoolean(PREF_LAUNCHER, launcherEnabled);
        editor.putBoolean(PREF_DESKTOP_MODE, desktopModeEnabled);
        editor.apply();

        boolean isLibrary = U.isLibrary(this);
        if(!isLibrary) {
            U.setComponentEnabled(this, HomeActivity.class,
                    launcherEnabled && !U.isDelegatingHomeActivity(this));

            U.setComponentEnabled(this, KeyboardShortcutActivity.class,
                    pref.getBoolean(PREF_KEYBOARD_SHORTCUT, false));

            U.setComponentEnabled(this, ShortcutActivity.class,
                    U.enableFreeformModeShortcut(this));

            U.setComponentEnabled(this, StartTaskbarActivity.class, true);

            if(!getPackageName().equals(BuildConfig.ANDROIDX86_APPLICATION_ID)) {
                U.setComponentEnabled(this, SecondaryHomeActivity.class, desktopModeEnabled);
                U.setComponentEnabled(this, HSLActivity.class, desktopModeEnabled);
            }

            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                U.setComponentEnabled(this, KeyboardShortcutActivityLockDevice.class,
                        pref.getBoolean(PREF_KEYBOARD_SHORTCUT, false));
            }
        }

        if(!launcherEnabled && !desktopModeEnabled && !isLibrary) {
            U.sendBroadcast(this, ACTION_KILL_HOME_ACTIVITY);
        }

        // Update caption state
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && U.isChromeOs(this)) {
            getWindow().setRestrictedCaptionAreaListener(rect -> hasCaption = true);

            U.newHandler().postDelayed(() -> pref.edit().putBoolean(PREF_HAS_CAPTION, hasCaption).apply(), 500);
        }

        if(getPackageName().equals(BuildConfig.PAID_APPLICATION_ID)) {
            File file = new File(getFilesDir() + File.separator + "imported_successfully");
            if(freeVersionInstalled() && !file.exists()) {
                startActivity(new Intent(this, ImportSettingsActivity.class));
                finish();
            } else
                proceedWithAppLaunch(savedInstanceState);
        } else
            proceedWithAppLaunch(savedInstanceState);
    }

    private boolean freeVersionInstalled() {
        PackageManager pm = getPackageManager();
        try {
            PackageInfo pInfo = pm.getPackageInfo(BuildConfig.BASE_APPLICATION_ID, 0);
            return pInfo.versionCode >= 68
                    && pm.checkSignatures(BuildConfig.BASE_APPLICATION_ID, getPackageName())
                    == PackageManager.SIGNATURE_MATCH;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    @SuppressWarnings("ResultOfMethodCallIgnored")
    private void proceedWithAppLaunch(Bundle savedInstanceState) {
        try {
            setContentView(R.layout.tb_main);
        } catch (IllegalStateException e) {
            setTheme(com.google.android.material.R.style.Theme_AppCompat_Light);
            setContentView(R.layout.tb_main);
        }

        if(!U.isLibrary(this)) {
            setSupportActionBar(findViewById(R.id.toolbar));

            ActionBar actionBar = getSupportActionBar();
            if(actionBar != null) {
                actionBar.setDisplayOptions(ActionBar.DISPLAY_SHOW_TITLE);
            }
        }

        theSwitch = findViewById(R.id.the_switch);
        helpButton = findViewById(R.id.help_button);
        View fragmentContainer = findViewById(R.id.fragmentContainer);
        if(fragmentContainer != null) {
            fragmentContainer.setBackgroundResource(
                    U.isDarkTheme(this) ? R.drawable.tb_settings_panel_bg : R.drawable.tb_settings_panel_bg_light
            );
        }
        setupAssistiveStudio();

        if(theSwitch != null) {
            final SharedPreferences pref = U.getSharedPreferences(this);
            theSwitch.setChecked(pref.getBoolean(PREF_TASKBAR_ACTIVE, false));

            theSwitch.setOnCheckedChangeListener((compoundButton, b) -> {
                if(b) {
                    if(U.canDrawOverlays(this)) {
                        boolean firstRun = pref.getBoolean(PREF_FIRST_RUN, true);
                        startTaskbarService();

                        if(firstRun)
                            U.showRecentAppsDialog(this);
                    } else {
                        U.showPermissionDialog(this);
                        compoundButton.setChecked(false);
                    }
                } else
                    stopTaskbarService();

                updateStudioStatusPill();
            });
        }

        if(savedInstanceState == null) {
            U.initPrefs(this);

            File restoreInProgress = new File(getFilesDir(), "restore_in_progress");
            File restoreSuccessful = new File(getFilesDir(), "restore_successful");

            if(restoreInProgress.exists() || restoreSuccessful.exists()) {
                if(restoreInProgress.exists()) {
                    U.showToastLong(this, R.string.tb_restore_failed);
                    restoreInProgress.delete();
                }

                if(restoreSuccessful.exists()) {
                    U.showToastLong(this, R.string.tb_restore_successful);
                    restoreSuccessful.delete();
                }

                navigateTo(new ManageAppDataFragment());
            } else if(!getIntent().hasExtra("theme_change") && !getIntent().hasExtra("language_change")) {
                CompatUtils.grantNotificationPermissionIfNeeded(this);
                navigateTo(new AboutFragment());
            } else
                navigateTo(new AppearanceFragment());
        } else try {
            Fragment oldFragment = getFragmentManager().findFragmentById(R.id.fragmentContainer);
            if(oldFragment != null) {
                navigateTo(oldFragment.getClass().newInstance());
            } else {
                navigateTo(new AboutFragment());
            }
        } catch (IllegalAccessException | InstantiationException ignored) {}

        SharedPreferences pref = U.getSharedPreferences(this);
        if(!getPackageName().equals(BuildConfig.BASE_APPLICATION_ID) && freeVersionInstalled()) {
            if(!pref.getBoolean(PREF_DONT_SHOW_UNINSTALL_DIALOG, false)) {
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setTitle(R.string.tb_settings_imported_successfully)
                        .setMessage(R.string.tb_import_dialog_message)
                        .setPositiveButton(R.string.tb_action_uninstall, (dialog, which) -> {
                            pref.edit().putBoolean(PREF_UNINSTALL_DIALOG_SHOWN, true).apply();

                            try {
                                startActivity(new Intent(Intent.ACTION_DELETE, Uri.parse("package:" + BuildConfig.BASE_APPLICATION_ID)));
                            } catch (ActivityNotFoundException ignored) {}
                        });

                if(pref.getBoolean(PREF_UNINSTALL_DIALOG_SHOWN, false))
                    builder.setNegativeButton(R.string.tb_action_dont_show_again, (dialogInterface, i) -> pref.edit().putBoolean(PREF_DONT_SHOW_UNINSTALL_DIALOG, true).apply());

                AlertDialog dialog = builder.create();
                dialog.show();
                dialog.setCancelable(false);
            }

            if(!pref.getBoolean(PREF_UNINSTALL_DIALOG_SHOWN, false)) {
                if(theSwitch != null) theSwitch.setChecked(false);

                SharedPreferences.Editor editor = pref.edit();

                String iconPack = pref.getString(PREF_ICON_PACK, BuildConfig.BASE_APPLICATION_ID);
                if(iconPack.contains(BuildConfig.BASE_APPLICATION_ID)) {
                    editor.putString(PREF_ICON_PACK, getPackageName());
                } else {
                    U.refreshPinnedIcons(this);
                }

                editor.putBoolean(PREF_FIRST_RUN, true);
                editor.apply();
            }
        }

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1 && !U.isLibrary(this)) {
            ShortcutManager shortcutManager = getSystemService(ShortcutManager.class);

            if(shortcutManager.getDynamicShortcuts().size() == 0) {
                Intent intent = new Intent(Intent.ACTION_MAIN);
                intent.setClass(this, StartTaskbarActivity.class);
                intent.putExtra(EXTRA_IS_LAUNCHING_SHORTCUT, true);

                ShortcutInfo shortcut = new ShortcutInfo.Builder(this, "start_taskbar")
                        .setShortLabel(getString(R.string.tb_start_taskbar))
                        .setIcon(Icon.createWithResource(this, R.drawable.tb_shortcut_icon_start))
                        .setIntent(intent)
                        .build();

                if(U.enableFreeformModeShortcut(this)) {
                    Intent intent2 = new Intent(Intent.ACTION_MAIN);
                    intent2.setClass(this, ShortcutActivity.class);
                    intent2.putExtra(EXTRA_IS_LAUNCHING_SHORTCUT, true);

                    ShortcutInfo shortcut2 = new ShortcutInfo.Builder(this, "freeform_mode")
                            .setShortLabel(getString(R.string.tb_pref_header_freeform))
                            .setIcon(Icon.createWithResource(this, R.drawable.tb_shortcut_icon_freeform))
                            .setIntent(intent2)
                            .build();

                    shortcutManager.setDynamicShortcuts(Arrays.asList(shortcut, shortcut2));
                } else
                    shortcutManager.setDynamicShortcuts(Collections.singletonList(shortcut));
            }
        }

        if(pref.getInt("show_changelog", 0) < latestChangelogVersion
                && U.isConsumerBuild(this)) {
            Snackbar snackbar = Snackbar.make(
                    findViewById(R.id.main_activity_layout),
                    R.string.tb_see_whats_new,
                    Snackbar.LENGTH_INDEFINITE
            );

            snackbar.setAction(R.string.tb_action_view, v -> {
                pref.edit().putInt("show_changelog", latestChangelogVersion).apply();

                Uri uri = Uri.parse("https://github.com/farmerbb/Taskbar/blob/" + BuildConfig.VERSION_CODE + "/CHANGELOG.md");
                try {
                    DependencyUtils.openChromeCustomTab(this, uri);
                } catch (ActivityNotFoundException | IllegalArgumentException ignored) {}
            });

            snackbar.show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        updateSwitch();
        applyFontSizes();
    }

    @Override
    protected void onStart() {
        super.onStart();

        GlobalHelper.getInstance().setOnMainActivity(true);
    }

    @Override
    protected void onStop() {
        super.onStop();

        GlobalHelper.getInstance().setOnMainActivity(false);
    }

    @Override
    protected void onDestroy() {
        U.unregisterReceiver(this, switchReceiver);

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && U.isChromeOs(this))
            getWindow().setRestrictedCaptionAreaListener(null);

        if(isFinishing() && U.isConsumerBuild(this)) {
            SharedPreferences pref = U.getSharedPreferences(this);
            pref.edit().putInt("show_changelog", latestChangelogVersion).apply();
        }

        super.onDestroy();
    }

    @TargetApi(Build.VERSION_CODES.N)
    private void startTaskbarService() {
        SharedPreferences pref = U.getSharedPreferences(this);
        SharedPreferences.Editor editor = pref.edit();

        editor.putBoolean(PREF_IS_HIDDEN, false);

        if(pref.getBoolean(PREF_FIRST_RUN, true)) {
            editor.putBoolean(PREF_FIRST_RUN, false);
            editor.putBoolean(PREF_COLLAPSED, true);
        }

        editor.putBoolean(PREF_TASKBAR_ACTIVE, true);
        editor.putLong(PREF_TIME_OF_SERVICE_START, System.currentTimeMillis());
        editor.apply();

        if(U.hasFreeformSupport(this)
                && U.isFreeformModeEnabled(this)
                && !FreeformHackHelper.getInstance().isFreeformHackActive()
                && U.needsInvisibleActivityHacks()) {
            U.startFreeformHack(this, true);
        }

        startService(new Intent(this, TaskbarService.class));
        startService(new Intent(this, StartMenuService.class));
        startService(new Intent(this, DashboardService.class));
        startService(new Intent(this, NotificationService.class));
    }

    private void stopTaskbarService() {
        SharedPreferences pref = U.getSharedPreferences(this);
        pref.edit().putBoolean(PREF_TASKBAR_ACTIVE, false).apply();

        if(!LauncherHelper.getInstance().isOnHomeScreen(this)) {
            stopService(new Intent(this, TaskbarService.class));
            stopService(new Intent(this, StartMenuService.class));
            stopService(new Intent(this, DashboardService.class));

            U.clearCaches(this);
            U.sendBroadcast(this, ACTION_START_MENU_DISAPPEARING);
        }

        stopService(new Intent(this, NotificationService.class));
    }

    private void updateSwitch() {
        if(theSwitch != null) {
            SharedPreferences pref = U.getSharedPreferences(this);
            theSwitch.setChecked(pref.getBoolean(PREF_TASKBAR_ACTIVE, false));
        }
        updateStudioStatusPill();
        refreshStudioChips();
    }

    private void setupAssistiveStudio() {
        studioPreview = findViewById(R.id.studio_preview);
        studioBadge = findViewById(R.id.studio_badge);
        studioTitle = findViewById(R.id.studio_title);
        studioHint = findViewById(R.id.studio_hint);
        studioStatusPill = findViewById(R.id.studio_status_pill);
        btnFontSizes = findViewById(R.id.btn_font_sizes);
        chipModeAssistive = findViewById(R.id.chip_mode_assistive);
        chipModeDock = findViewById(R.id.chip_mode_dock);
        chipDirAuto = findViewById(R.id.chip_dir_auto);
        chipDirHorizontal = findViewById(R.id.chip_dir_horizontal);
        chipDirVertical = findViewById(R.id.chip_dir_vertical);
        chipLangIdEn = findViewById(R.id.chip_lang_id_en);
        chipLangSuEn = findViewById(R.id.chip_lang_su_en);
        chipLangEn = findViewById(R.id.chip_lang_en);
        chipSubEn = findViewById(R.id.chip_sub_en);
        directionChipsRow = findViewById(R.id.direction_chips_row);
        vocabFlashChip = findViewById(R.id.vocab_flash_chip);
        vocabFlashText = findViewById(R.id.vocab_flash_text);
        vocabCounter = findViewById(R.id.vocab_counter);

        if(studioPreview != null && studioHint != null) {
            studioPreview.setOnStateChangeListener(expanded -> {
                previewExpanded = expanded;
                refreshStudioHint();
            });
        }

        final SharedPreferences pref = U.getSharedPreferences(this);
        if(chipModeAssistive != null) {
            chipModeAssistive.setOnClickListener(v -> {
                pref.edit().putBoolean(PREF_ASSISTIVE_MODE, true).apply();
                refreshStudioChips();
                if(pref.getBoolean(PREF_TASKBAR_ACTIVE, false)) U.restartTaskbar(this);
            });
        }
        if(chipModeDock != null) {
            chipModeDock.setOnClickListener(v -> {
                pref.edit().putBoolean(PREF_ASSISTIVE_MODE, false).apply();
                refreshStudioChips();
                if(pref.getBoolean(PREF_TASKBAR_ACTIVE, false)) U.restartTaskbar(this);
            });
        }
        if(chipDirAuto != null) {
            chipDirAuto.setOnClickListener(v -> setAssistiveDirection("auto", false));
        }
        if(chipDirHorizontal != null) {
            chipDirHorizontal.setOnClickListener(v -> setAssistiveDirection("horizontal", false));
        }
        if(chipDirVertical != null) {
            chipDirVertical.setOnClickListener(v -> setAssistiveDirection("vertical", true));
        }

        if(chipLangIdEn != null) {
            chipLangIdEn.setOnClickListener(v -> switchBaseLanguage(LanguageHelper.LANG_ID));
        }
        if(chipLangSuEn != null) {
            chipLangSuEn.setOnClickListener(v -> switchBaseLanguage(LanguageHelper.LANG_SU));
        }
        if(chipLangEn != null) {
            chipLangEn.setOnClickListener(v -> switchBaseLanguage(LanguageHelper.LANG_EN));
        }
        if(chipSubEn != null) {
            chipSubEn.setOnClickListener(v -> toggleSubEnglish());
        }

        if(vocabFlashChip != null) {
            vocabFlashChip.setOnClickListener(v -> cycleVocabWord());
        }

        if(btnFontSizes != null) {
            btnFontSizes.setOnClickListener(v -> FontSizeHelper.showDialog(this, this::applyFontSizes));
        }

        refreshStudioTexts();
        refreshStudioChips();
        updateStudioStatusPill();
        renderVocabWord(false);
        applyFontSizes();
    }

    public void applyFontSizes() {
        float mainTitleSp = FontSizeHelper.getMainTitleSp(this);
        float chipSp = FontSizeHelper.getChipSp(this);
        float vocabSp = FontSizeHelper.getVocabSp(this);
        float hintSp = FontSizeHelper.getHintSp(this);

        if(studioTitle != null) {
            studioTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, mainTitleSp);
        }
        if(studioBadge != null) {
            studioBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, Math.max(8f, hintSp - 1f));
        }
        if(studioHint != null) {
            studioHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, hintSp);
        }
        if(vocabCounter != null) {
            vocabCounter.setTextSize(TypedValue.COMPLEX_UNIT_SP, Math.max(8f, hintSp - 1f));
        }
        if(vocabFlashText != null) {
            vocabFlashText.setTextSize(TypedValue.COMPLEX_UNIT_SP, vocabSp);
        }
        if(studioStatusPill != null) {
            studioStatusPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, Math.max(8f, chipSp - 1.5f));
        }

        TextView[] chips = new TextView[] {
                chipModeAssistive, chipModeDock,
                chipDirAuto, chipDirHorizontal, chipDirVertical,
                chipLangIdEn, chipLangSuEn, chipLangEn, chipSubEn
        };
        for(TextView chip : chips) {
            if(chip != null) {
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, chip == chipSubEn ? Math.max(8f, chipSp - 1f) : chipSp);
            }
        }

        // Refresh bilingual spans so the English subtitle ratio updates immediately
        refreshStudioTexts();
        refreshStudioChips();
        updateStudioStatusPill();
        renderVocabWord(false);

        // Refresh visible settings fragment rows immediately
        Fragment currentFragment = getFragmentManager().findFragmentById(R.id.fragmentContainer);
        if(currentFragment instanceof SettingsFragment) {
            ((SettingsFragment) currentFragment).refreshFontSizes();
        }
    }

    private void switchBaseLanguage(String baseLang) {
        String currentBase = LanguageHelper.getBaseLanguage(this);
        if(currentBase.equals(baseLang)) return;

        LanguageHelper.setBaseLanguage(this, baseLang);
        applyLanguageChange(true);
    }

    private void toggleSubEnglish() {
        String currentBase = LanguageHelper.getBaseLanguage(this);
        boolean next = !LanguageHelper.isSubEnglishEnabled(this);
        LanguageHelper.setSubEnglishEnabled(this, next);
        boolean localeChanged = LanguageHelper.LANG_EN.equals(currentBase) && next;
        applyLanguageChange(localeChanged);
    }

    private void applyLanguageChange(boolean localeChanged) {
        LanguageHelper.applyLocaleToResources(this);
        if(U.getSharedPreferences(this).getBoolean(PREF_TASKBAR_ACTIVE, false)) {
            U.restartTaskbar(this);
        }
        if(localeChanged) {
            recreate();
            return;
        }
        refreshStudioTexts();
        refreshStudioChips();
        updateStudioStatusPill();
        renderVocabWord(true);

        Fragment currentFragment = getFragmentManager().findFragmentById(R.id.fragmentContainer);
        if(currentFragment != null) {
            try {
                navigateTo(currentFragment.getClass().newInstance());
            } catch (IllegalAccessException | InstantiationException ignored) {}
        }
    }

    private void cycleVocabWord() {
        vocabIndex = (vocabIndex + 1) % LanguageHelper.VOCAB_LIST.length;
        renderVocabWord(true);
    }

    private void renderVocabWord(boolean animate) {
        if(vocabFlashText == null) return;
        LanguageHelper.VocabEntry entry = LanguageHelper.VOCAB_LIST[vocabIndex % LanguageHelper.VOCAB_LIST.length];
        if(vocabCounter != null) {
            vocabCounter.setText((vocabIndex + 1) + "/" + LanguageHelper.VOCAB_LIST.length);
        }
        if(animate) {
            vocabFlashText.animate().cancel();
            vocabFlashText.animate().alpha(0f).translationY(-6f).setDuration(110)
                    .withEndAction(() -> {
                        vocabFlashText.setText(LanguageHelper.getVocabChipText(this, entry));
                        vocabFlashText.setTranslationY(8f);
                        vocabFlashText.animate().alpha(1f).translationY(0f).setDuration(180).start();
                    }).start();
        } else {
            vocabFlashText.setText(LanguageHelper.getVocabChipText(this, entry));
        }
    }

    private void refreshStudioTexts() {
        if(studioBadge != null) {
            String mode = LanguageHelper.getMode(this);
            boolean sub = LanguageHelper.hasSubEnglish(mode);
            if(LanguageHelper.isSundanese(mode)) {
                studioBadge.setText(sub ? "ORBDOCK • SUNDA + EN" : "ORBDOCK • SUNDA");
            } else if(LanguageHelper.isIndonesian(mode)) {
                studioBadge.setText(sub ? "ORBDOCK • INDO + EN" : "ORBDOCK • INDONESIA");
            } else {
                studioBadge.setText("ORBDOCK • ENGLISH");
            }
        }
        if(studioTitle != null) {
            studioTitle.setText(LanguageHelper.formatBilingual(
                    this, "Bola Mengambang", "Bola Ngambang", "Floating Orb", true));
        }
        refreshStudioHint();
    }

    private void refreshStudioHint() {
        if(studioHint == null) return;
        if(previewExpanded) {
            studioHint.setText(LanguageHelper.formatInline(
                    this, "Ketuk lagi untuk melipat", "Ketok deui pikeun ngalipet", "Tap again to collapse", true));
        } else {
            studioHint.setText(LanguageHelper.formatInline(
                    this, "Ketuk bola untuk putar & panjang", "Ketok bola pikeun muter & manjang", "Tap orb to spin & expand", true));
        }
    }

    private void setAssistiveDirection(String direction, boolean verticalPreview) {
        SharedPreferences pref = U.getSharedPreferences(this);
        pref.edit().putString(PREF_ASSISTIVE_DIRECTION, direction).apply();
        refreshStudioChips();
        if(studioPreview != null) {
            studioPreview.previewDirectionChange(verticalPreview);
        }
        if(pref.getBoolean(PREF_TASKBAR_ACTIVE, false)) {
            U.restartTaskbar(this);
        }
    }

    private void refreshStudioChips() {
        if(chipModeAssistive == null || chipModeDock == null) return;
        SharedPreferences pref = U.getSharedPreferences(this);
        boolean assistive = pref.getBoolean(PREF_ASSISTIVE_MODE, true);
        String dir = pref.getString(PREF_ASSISTIVE_DIRECTION, "auto");
        String lang = LanguageHelper.getMode(this);

        styleChip(chipModeAssistive, assistive);
        chipModeAssistive.setText(LanguageHelper.formatChip(this, "Melayang", "Ngalayang", "Assistive", assistive));

        styleChip(chipModeDock, !assistive);
        chipModeDock.setText(LanguageHelper.formatChip(this, "Bilah", "Bilah", "Dock", !assistive));

        if(directionChipsRow != null) {
            directionChipsRow.setAlpha(assistive ? 1f : 0.45f);
        }
        boolean isAuto = "auto".equals(dir);
        boolean isHoriz = "horizontal".equals(dir);
        boolean isVert = "vertical".equals(dir);

        styleChip(chipDirAuto, isAuto);
        chipDirAuto.setText(LanguageHelper.formatChip(this, "Otomatis", "Otomatis", "Auto", isAuto));

        styleChip(chipDirHorizontal, isHoriz);
        chipDirHorizontal.setText(LanguageHelper.formatChip(this, "Mendatar", "Lempeng", "Horizontal", isHoriz));

        styleChip(chipDirVertical, isVert);
        chipDirVertical.setText(LanguageHelper.formatChip(this, "Menurun", "Nangtung", "Vertical", isVert));

        boolean isId = LanguageHelper.isIndonesian(lang);
        boolean isSu = LanguageHelper.isSundanese(lang);
        boolean isEn = LanguageHelper.isEnglish(lang);
        boolean subEn = LanguageHelper.hasSubEnglish(lang);

        styleChip(chipLangIdEn, isId);
        if(chipLangIdEn != null) {
            chipLangIdEn.setText(LanguageHelper.formatCustomSub(
                    "Indonesia",
                    (isId && subEn) ? "ID + sub EN" : "ID",
                    0.65f,
                    isId ? 0xCC0F172A : 0xFF7DD3FC));
        }
        styleChip(chipLangSuEn, isSu);
        if(chipLangSuEn != null) {
            chipLangSuEn.setText(LanguageHelper.formatCustomSub(
                    "Sunda",
                    (isSu && subEn) ? "SU + sub EN" : "SU",
                    0.65f,
                    isSu ? 0xCC0F172A : 0xFF7DD3FC));
        }
        styleChip(chipLangEn, isEn);
        if(chipLangEn != null) {
            chipLangEn.setText(LanguageHelper.formatCustomSub(
                    "Inggris",
                    "EN • English",
                    0.65f,
                    isEn ? 0xCC0F172A : 0xFF7DD3FC));
        }
        if(chipSubEn != null) {
            boolean subActive = !isEn && subEn;
            styleChip(chipSubEn, subActive);
            chipSubEn.setAlpha(isEn ? 0.55f : 1f);
            String stateLabel = subActive ? (isSu ? "AKTIP" : "AKTIF") : "OFF";
            chipSubEn.setText(LanguageHelper.formatCustomSub(
                    "Sub-EN",
                    stateLabel,
                    0.68f,
                    subActive ? 0xCC0F172A : 0xFF7DD3FC));
        }
    }

    private void styleChip(TextView chip, boolean active) {
        if(chip == null) return;
        chip.setBackgroundResource(active ? R.drawable.tb_premium_chip_active : R.drawable.tb_premium_chip_inactive);
        chip.setTextColor(active ? 0xFF090D16 : 0xFFF8FAFC);
    }

    private void updateStudioStatusPill() {
        if(studioStatusPill == null) return;
        boolean active = U.getSharedPreferences(this).getBoolean(PREF_TASKBAR_ACTIVE, false);
        studioStatusPill.setBackgroundResource(active ? R.drawable.tb_premium_chip_active : R.drawable.tb_premium_chip_inactive);
        studioStatusPill.setTextColor(active ? 0xFF090D16 : 0xFFF8FAFC);
        if(active) {
            studioStatusPill.setText(LanguageHelper.formatChip(this, "AKTIF", "AKTIP", "ACTIVE", true));
        } else {
            studioStatusPill.setText(LanguageHelper.formatChip(this, "SIAP", "SIAP", "READY", false));
        }
    }

    @Override
    public void onBackPressed() {
        Fragment oldFragment = getFragmentManager().findFragmentById(R.id.fragmentContainer);

        if(oldFragment instanceof AboutFragment)
            super.onBackPressed();
        else {
            Fragment newFragment;
            if(oldFragment instanceof ManageAppDataFragment)
                newFragment = new AdvancedFragment();
            else
                newFragment = new AboutFragment();

            getFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, newFragment, newFragment.getClass().getSimpleName())
                    .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_CLOSE)
                    .commit();
        }
    }

    public String getAboutFragmentTitle() {
        if(!U.isLibrary(this))
            return getString(R.string.tb_app_name);

        String title = getIntent().getStringExtra("title");
        return title != null ? title : getString(R.string.tb_settings);
    }

    public boolean getAboutFragmentBackArrow() {
        if(!U.isLibrary(this))
            return false;

        return getIntent().getBooleanExtra("back_arrow", false);
    }

    public void updateHelpButton(SettingsFragment fragment) {
        if(helpButton == null) return;

        if(fragment instanceof FreeformModeFragment) {
            helpButton.setVisibility(View.VISIBLE);
            helpButton.setOnClickListener(v -> showHelpDialog(R.string.tb_freeform_help_dialog_message));
        } else if(fragment instanceof DesktopModeFragment) {
            helpButton.setVisibility(View.VISIBLE);
            helpButton.setOnClickListener(v -> showHelpDialog(R.string.tb_desktop_mode_help));
        } else {
            helpButton.setVisibility(View.INVISIBLE);
            helpButton.setOnClickListener(null);
        }
    }

    private void navigateTo(Fragment fragment) {
        getFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment, fragment.getClass().getSimpleName())
                .commit();
    }

    private void showHelpDialog(int helpText) {
        View view = View.inflate(MainActivity.this, R.layout.tb_freeform_help_dialog, null);
        TextView dialogMessage = view.findViewById(R.id.dialogMessage);
        dialogMessage.setText(helpText);

        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setView(view)
                .setTitle(R.string.tb_freeform_help_dialog_title)
                .setPositiveButton(R.string.tb_action_close, null);

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("vocab_index", vocabIndex);
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        // MainActivity manually handles its own state restoration
    }
}
