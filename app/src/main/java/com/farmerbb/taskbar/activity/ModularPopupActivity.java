package com.farmerbb.taskbar.activity;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.farmerbb.taskbar.R;
import com.farmerbb.taskbar.helper.FontSizeHelper;
import com.farmerbb.taskbar.helper.LanguageHelper;
import com.farmerbb.taskbar.helper.ModularToolsHelper;
import com.farmerbb.taskbar.helper.SolutionHelper;
import com.farmerbb.taskbar.util.U;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Lightweight obsidian glass floating popup hosting OrbDock's modular tools:
 * Quick Toggles, Clipboard & Quick Notes, Mini Volume/Brightness Sliders, and Mini Debug Monitor.
 */
public class ModularPopupActivity extends AppCompatActivity {

    private LinearLayout contentContainer;
    private String currentTab = ModularToolsHelper.TAB_TOGGLES;
    private final Handler handler = new Handler();
    private Runnable debugTickRunnable;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageHelper.wrapContext(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageHelper.applyLocaleToResources(this);
        super.onCreate(savedInstanceState);
        setTheme(U.isDarkTheme(this) ? R.style.Taskbar_Dialog_FullWidth_Dark : R.style.Taskbar_Dialog_FullWidth);

        String tab = getIntent().getStringExtra("tab");
        if(tab != null && !tab.isEmpty()) {
            currentTab = tab;
        }

        ModularToolsHelper.captureClipboardHistory(this);
        buildUi();
    }

    @Override
    protected void onDestroy() {
        stopDebugTicker();
        super.onDestroy();
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xF00E1422);
        bg.setCornerRadius(dp(20));
        bg.setStroke(dp(1), 0x5538BDF8);
        root.setBackground(bg);

        // Header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(header);

        TextView title = new TextView(this);
        title.setText(LanguageHelper.formatBilingual(this, "OrbDock • Alat Cepat", "OrbDock • Pakakas Gancang", "OrbDock • Quick Tools", true));
        title.setTextColor(0xFFF8FAFC);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, Math.max(14f, FontSizeHelper.getMainTitleSp(this) - 1f));
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView closeBtn = makeChip("✕", false);
        closeBtn.setContentDescription("Tutup • Close");
        closeBtn.setOnClickListener(v -> finish());
        header.addView(closeBtn, new LinearLayout.LayoutParams(dp(48), dp(48)));

        // Tab Row
        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams tabsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tabsLp.topMargin = dp(10);
        root.addView(tabs, tabsLp);

        addTabButton(tabs, ModularToolsHelper.TAB_TOGGLES, "Kontrol", "Kontrol", "Toggles");
        addTabButton(tabs, ModularToolsHelper.TAB_SLIDERS, "Slider", "Slider", "Sliders");
        addTabButton(tabs, ModularToolsHelper.TAB_CLIPBOARD, "Catatan", "Catetan", "Notes");
        addTabButton(tabs, ModularToolsHelper.TAB_DEBUG, "Debug", "Debug", "Monitor");

        ScrollView scroll = new ScrollView(this);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollLp.topMargin = dp(12);
        root.addView(scroll, scrollLp);

        contentContainer = new LinearLayout(this);
        contentContainer.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(contentContainer);

        setContentView(root);
        renderTab(currentTab);
    }

    private void addTabButton(LinearLayout parent, String tabKey, String id, String su, String en) {
        boolean active = tabKey.equals(currentTab);
        TextView btn = makeChip("", active);
        btn.setText(LanguageHelper.formatChip(this, id, su, en, active));
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, Math.max(9f, FontSizeHelper.getChipSp(this) - 1f));
        btn.setMinHeight(dp(48));
        btn.setPadding(dp(4), dp(4), dp(4), dp(4));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(48), 1f);
        lp.rightMargin = dp(4);
        btn.setOnClickListener(v -> {
            currentTab = tabKey;
            buildUi();
        });
        parent.addView(btn, lp);
    }

    private void renderTab(String tab) {
        stopDebugTicker();
        contentContainer.removeAllViews();

        switch(tab) {
            case ModularToolsHelper.TAB_SLIDERS:
                renderSlidersTab();
                break;
            case ModularToolsHelper.TAB_CLIPBOARD:
                renderClipboardNotesTab();
                break;
            case ModularToolsHelper.TAB_DEBUG:
                renderDebugTab();
                break;
            case ModularToolsHelper.TAB_TOGGLES:
            default:
                renderTogglesTab();
                break;
        }
    }

    private void renderTogglesTab() {
        LinearLayout row1 = makeRow();
        addToggleTile(row1, "Senter", "Senter", "Torch", () -> ModularToolsHelper.toggleTorch(this));
        addToggleTile(row1, "Tangkap Layar", "Foto Layar", "Screenshot", () -> {
            ModularToolsHelper.takeScreenshot(this);
            finish();
        });
        contentContainer.addView(row1);

        LinearLayout row2 = makeRow();
        addToggleTile(row2, "Kunci Layar", "Konci Layar", "Lock Screen", () -> {
            ModularToolsHelper.lockScreen(this);
            finish();
        });
        addToggleTile(row2, "Mode Senyap", "Mode Jempling", "Mute / DND", () -> ModularToolsHelper.toggleMuteDnd(this));
        contentContainer.addView(row2);

        LinearLayout row3 = makeRow();
        addToggleTile(row3, "Split Screen", "Belah Layar", "Split-Screen", () -> {
            ModularToolsHelper.toggleSplitScreen(this);
            finish();
        });
        addToggleTile(row3, "Aksi Kustom", "Aksi Husus", ModularToolsHelper.getCustomActionLabel(this),
                () -> ModularToolsHelper.triggerCustomAction(this));
        contentContainer.addView(row3);

        // Media quick row if active
        LinearLayout mediaRow = makeRow();
        addToggleTile(mediaRow, "Sebelumnya", "Saméméhna", "Prev Track",
                () -> ModularToolsHelper.sendMediaKey(this, android.view.KeyEvent.KEYCODE_MEDIA_PREVIOUS));
        addToggleTile(mediaRow, "Putar / Jeda", "Puter / Eureun", "Play / Pause",
                () -> ModularToolsHelper.sendMediaKey(this, android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
        addToggleTile(mediaRow, "Berikutnya", "Salajengna", "Next Track",
                () -> ModularToolsHelper.sendMediaKey(this, android.view.KeyEvent.KEYCODE_MEDIA_NEXT));
        contentContainer.addView(mediaRow);
    }

    private void renderSlidersTab() {
        AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        int maxVol = am != null ? am.getStreamMaxVolume(AudioManager.STREAM_MUSIC) : 15;
        int curVol = am != null ? am.getStreamVolume(AudioManager.STREAM_MUSIC) : 8;

        addSliderCard("Volume Media", "Volume Média", "Media Volume", maxVol, curVol, 0xFF38BDF8, progress -> {
            if(am != null) am.setStreamVolume(AudioManager.STREAM_MUSIC, progress, 0);
        });

        int curBrightness = 128;
        try {
            curBrightness = Settings.System.getInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS);
        } catch (Exception ignored) {}

        final boolean canWrite = Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.System.canWrite(this);
        addSliderCard("Kecerahan Layar", "Caangna Layar", "Screen Brightness", 255, curBrightness, 0xFFFBBF24, progress -> {
            if(canWrite) {
                try {
                    Settings.System.putInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, Math.max(10, progress));
                } catch (Exception ignored) {}
            } else {
                android.view.WindowManager.LayoutParams lp = getWindow().getAttributes();
                lp.screenBrightness = Math.max(0.05f, progress / 255f);
                getWindow().setAttributes(lp);
            }
        });

        if(!canWrite && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            TextView grantBtn = makeChip("", true);
            grantBtn.setText(LanguageHelper.formatChip(this, "Kendala Izin Kecerahan • Lihat Solusi", "Masalah Idin Caang • Tingali Solusi", "Fix brightness permission", true));
            grantBtn.setMinHeight(dp(48));
            grantBtn.setPadding(dp(12), dp(8), dp(12), dp(8));
            grantBtn.setOnClickListener(v -> SolutionHelper.showIssue(this, SolutionHelper.ISSUE_WRITE_SETTINGS));
            contentContainer.addView(grantBtn);
        }
    }

    private void renderClipboardNotesTab() {
        TextView noteLabel = new TextView(this);
        noteLabel.setText(LanguageHelper.formatBilingual(this, "Catatan Cepat", "Catetan Gancang", "Quick Note", true));
        noteLabel.setTextColor(0xFF38BDF8);
        noteLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        noteLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, FontSizeHelper.getSettingTitleSp(this));
        contentContainer.addView(noteLabel);

        EditText noteInput = new EditText(this);
        noteInput.setHint("Tulis catatan sementara di sini…");
        noteInput.setHintTextColor(0xFF64748B);
        noteInput.setTextColor(0xFFF8FAFC);
        noteInput.setMinLines(3);
        noteInput.setGravity(Gravity.TOP | Gravity.START);
        noteInput.setText(ModularToolsHelper.getQuickNote(this));
        noteInput.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(0x22FFFFFF);
        inputBg.setCornerRadius(dp(12));
        inputBg.setStroke(dp(1), 0x4438BDF8);
        noteInput.setBackground(inputBg);
        LinearLayout.LayoutParams inLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inLp.topMargin = dp(6);
        contentContainer.addView(noteInput, inLp);

        LinearLayout actionRow = makeRow();
        TextView saveBtn = makeChip("", true);
        saveBtn.setText(LanguageHelper.formatChip(this, "Simpan Catatan", "Simpen Catetan", "Save Note", true));
        saveBtn.setOnClickListener(v -> {
            ModularToolsHelper.saveQuickNote(this, noteInput.getText().toString());
            ModularToolsHelper.showMiniToast(this, "Catatan tersimpan • Saved");
        });
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(0, dp(48), 1f);
        sLp.rightMargin = dp(6);
        actionRow.addView(saveBtn, sLp);

        TextView copyNoteBtn = makeChip("", false);
        copyNoteBtn.setText(LanguageHelper.formatChip(this, "Salin Catatan", "Salin Catetan", "Copy Note", false));
        copyNoteBtn.setOnClickListener(v -> ModularToolsHelper.copyToClipboard(this, noteInput.getText().toString()));
        actionRow.addView(copyNoteBtn, new LinearLayout.LayoutParams(0, dp(48), 1f));
        contentContainer.addView(actionRow);

        TextView clipLabel = new TextView(this);
        clipLabel.setText(LanguageHelper.formatBilingual(this, "Riwayat Clipboard Terakhir", "Riwayat Clipboard Anyar", "Recent Clipboard History", true));
        clipLabel.setTextColor(0xFF818CF8);
        clipLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams clLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clLp.topMargin = dp(12);
        clLp.bottomMargin = dp(6);
        contentContainer.addView(clipLabel, clLp);

        List<String> history = ModularToolsHelper.getClipboardHistory(this);
        if(history.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(LanguageHelper.formatBilingual(this, "Belum ada teks tersalin", "Teu acan aya téks disalin", "No copied text yet", true));
            empty.setTextColor(0xFF94A3B8);
            contentContainer.addView(empty);
        } else {
            for(String item : history) {
                TextView tv = new TextView(this);
                tv.setText(item);
                tv.setTextColor(0xFFF1F5F9);
                tv.setMaxLines(2);
                tv.setPadding(dp(12), dp(10), dp(12), dp(10));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(0x18FFFFFF);
                bg.setCornerRadius(dp(10));
                tv.setBackground(bg);
                tv.setMinimumHeight(dp(48));
                tv.setGravity(Gravity.CENTER_VERTICAL);
                tv.setOnClickListener(v -> ModularToolsHelper.copyToClipboard(this, item));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = dp(6);
                contentContainer.addView(tv, lp);
            }
        }
    }

    private void renderDebugTab() {
        TextView statsView = new TextView(this);
        statsView.setTextColor(0xFFF8FAFC);
        statsView.setTextSize(TypedValue.COMPLEX_UNIT_SP, FontSizeHelper.getSettingTitleSp(this));
        statsView.setLineSpacing(dp(4), 1.0f);
        statsView.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(0x22FFFFFF);
        cardBg.setCornerRadius(dp(14));
        cardBg.setStroke(dp(1), 0x442DD4BF);
        statsView.setBackground(cardBg);
        contentContainer.addView(statsView);

        ProgressBar ramBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        ramBar.setMax(100);
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            ramBar.setProgressTintList(ColorStateList.valueOf(0xFF38BDF8));
        }
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(10));
        barLp.topMargin = dp(10);
        contentContainer.addView(ramBar, barLp);

        debugTickRunnable = new Runnable() {
            @Override
            public void run() {
                long[] ram = ModularToolsHelper.getRamUsedAndTotalMb(ModularPopupActivity.this);
                int ramPct = ram[1] > 0 ? Math.round(ram[0] * 100f / ram[1]) : 0;
                int batt = ModularToolsHelper.getBatteryPercent(ModularPopupActivity.this);
                float temp = ModularToolsHelper.getBatteryTempC(ModularPopupActivity.this);
                String net = ModularToolsHelper.getNetworkSpeedText();
                String clock = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
                boolean svc = ModularToolsHelper.isOrbServiceRunning(ModularPopupActivity.this);
                int mods = ModularToolsHelper.countActiveModules(ModularPopupActivity.this);
                boolean saver = ModularToolsHelper.isLowBatteryExtremeSaver(ModularPopupActivity.this);

                String summary = String.format(Locale.US,
                        "RAM        : %d / %d MB (%d%%)\n" +
                        "Baterai    : %d%%  (%.1f °C)\n" +
                        "Internet   : %s\n" +
                        "Jam        : %s\n" +
                        "Service    : %s\n" +
                        "Modul Aktif: %d / 15\n" +
                        "Hemat Daya : %s",
                        ram[0], ram[1], ramPct,
                        batt, temp,
                        net,
                        clock,
                        svc ? "AKTIF (Running)" : "SIAP (Standby)",
                        mods,
                        saver ? "MODE EKSTREM (<=20%)" : "Normal");

                statsView.setText(summary);
                ramBar.setProgress(ramPct);
                handler.postDelayed(this, 1000L);
            }
        };
        handler.post(debugTickRunnable);
    }

    private void stopDebugTicker() {
        if(debugTickRunnable != null) {
            handler.removeCallbacks(debugTickRunnable);
            debugTickRunnable = null;
        }
    }

    private void addSliderCard(String id, String su, String en, int max, int cur, int accent, IntConsumer onChange) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x18FFFFFF);
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        contentContainer.addView(card, lp);

        TextView label = new TextView(this);
        label.setText(LanguageHelper.formatBilingual(this, id, su, en, true));
        label.setTextColor(0xFFF8FAFC);
        label.setTypeface(null, android.graphics.Typeface.BOLD);
        card.addView(label);

        SeekBar sb = new SeekBar(this);
        sb.setMax(max);
        sb.setProgress(cur);
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            ColorStateList csl = ColorStateList.valueOf(accent);
            sb.setThumbTintList(csl);
            sb.setProgressTintList(csl);
        }
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if(fromUser) onChange.accept(progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        card.addView(sb);
    }

    private interface IntConsumer {
        void accept(int value);
    }

    private LinearLayout makeRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        row.setLayoutParams(lp);
        return row;
    }

    private void addToggleTile(LinearLayout row, String id, String su, String en, Runnable action) {
        TextView tile = makeChip("", false);
        tile.setText(LanguageHelper.formatChip(this, id, su, en, false));
        tile.setMinHeight(dp(56));
        tile.setPadding(dp(8), dp(8), dp(8), dp(8));
        tile.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.rightMargin = dp(6);
        row.addView(tile, lp);
    }

    private TextView makeChip(String text, boolean active) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextColor(active ? 0xFF090D16 : 0xFFF8FAFC);
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        tv.setBackgroundResource(active ? R.drawable.tb_premium_chip_active : R.drawable.tb_premium_chip_inactive);
        tv.setClickable(true);
        tv.setFocusable(true);
        return tv;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
