package com.farmerbb.taskbar.helper;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.farmerbb.taskbar.R;
import com.farmerbb.taskbar.util.U;

import java.util.ArrayList;
import java.util.List;

import static com.farmerbb.taskbar.util.Constants.*;

/**
 * Manages 8 distinct, independently customizable font sizes across OrbDock,
 * complete with a live interactive bilingual preview dialog.
 */
public final class FontSizeHelper {

    public static final int DEFAULT_MAIN_TITLE_SP = 17;
    public static final int DEFAULT_ENGLISH_SUB_PCT = 62;
    public static final int DEFAULT_SETTING_TITLE_SP = 16;
    public static final int DEFAULT_SETTING_SUMMARY_SP = 13;
    public static final int DEFAULT_CHIP_SP = 12;
    public static final int DEFAULT_VOCAB_SP = 13;
    public static final int DEFAULT_HINT_SP = 11;
    public static final int DEFAULT_APP_LABEL_SP = 12;

    public static final int MIN_MAIN_TITLE_SP = 12;
    public static final int MAX_MAIN_TITLE_SP = 28;
    public static final int MIN_ENGLISH_SUB_PCT = 35;
    public static final int MAX_ENGLISH_SUB_PCT = 95;
    public static final int MIN_SETTING_TITLE_SP = 11;
    public static final int MAX_SETTING_TITLE_SP = 24;
    public static final int MIN_SETTING_SUMMARY_SP = 9;
    public static final int MAX_SETTING_SUMMARY_SP = 20;
    public static final int MIN_CHIP_SP = 8;
    public static final int MAX_CHIP_SP = 18;
    public static final int MIN_VOCAB_SP = 10;
    public static final int MAX_VOCAB_SP = 24;
    public static final int MIN_HINT_SP = 8;
    public static final int MAX_HINT_SP = 18;
    public static final int MIN_APP_LABEL_SP = 8;
    public static final int MAX_APP_LABEL_SP = 20;

    public interface OnFontSizesChangedListener {
        void onFontSizesChanged();
    }

    private static final class FontSpec {
        final String key;
        final String labelId;
        final String labelSu;
        final String labelEn;
        final int defaultValue;
        final int minValue;
        final int maxValue;
        final String unit;
        final int accentColor;

        FontSpec(String key, String labelId, String labelSu, String labelEn,
                 int defaultValue, int minValue, int maxValue, String unit, int accentColor) {
            this.key = key;
            this.labelId = labelId;
            this.labelSu = labelSu;
            this.labelEn = labelEn;
            this.defaultValue = defaultValue;
            this.minValue = minValue;
            this.maxValue = maxValue;
            this.unit = unit;
            this.accentColor = accentColor;
        }
    }

    private static final FontSpec[] SPECS = new FontSpec[] {
            new FontSpec(PREF_FONT_SIZE_MAIN_TITLE,
                    "Judul Utama", "Judul Utama", "Main Title",
                    DEFAULT_MAIN_TITLE_SP, MIN_MAIN_TITLE_SP, MAX_MAIN_TITLE_SP, "sp", 0xFF38BDF8),
            new FontSpec(PREF_FONT_SIZE_ENGLISH_SUB,
                    "Sub-Teks Inggris", "Sub-Téks Inggris", "English Subtitle Ratio",
                    DEFAULT_ENGLISH_SUB_PCT, MIN_ENGLISH_SUB_PCT, MAX_ENGLISH_SUB_PCT, "%", 0xFF818CF8),
            new FontSpec(PREF_FONT_SIZE_SETTING_TITLE,
                    "Judul Pengaturan", "Judul Setélan", "Settings Title",
                    DEFAULT_SETTING_TITLE_SP, MIN_SETTING_TITLE_SP, MAX_SETTING_TITLE_SP, "sp", 0xFF2DD4BF),
            new FontSpec(PREF_FONT_SIZE_SETTING_SUMMARY,
                    "Deskripsi Pengaturan", "Pedaran Setélan", "Settings Summary",
                    DEFAULT_SETTING_SUMMARY_SP, MIN_SETTING_SUMMARY_SP, MAX_SETTING_SUMMARY_SP, "sp", 0xFF34D399),
            new FontSpec(PREF_FONT_SIZE_CHIP,
                    "Tombol & Chip", "Tombol & Chip", "Buttons & Chips",
                    DEFAULT_CHIP_SP, MIN_CHIP_SP, MAX_CHIP_SP, "sp", 0xFFFBBF24),
            new FontSpec(PREF_FONT_SIZE_VOCAB,
                    "Kartu Kosakata", "Kartu Kecap", "Vocabulary Card",
                    DEFAULT_VOCAB_SP, MIN_VOCAB_SP, MAX_VOCAB_SP, "sp", 0xFFA78BFA),
            new FontSpec(PREF_FONT_SIZE_HINT,
                    "Badge & Petunjuk", "Badge & Pituduh", "Badge & Hints",
                    DEFAULT_HINT_SP, MIN_HINT_SP, MAX_HINT_SP, "sp", 0xFFF472B6),
            new FontSpec(PREF_FONT_SIZE_APP_LABEL,
                    "Label Aplikasi Menu", "Label Aplikasi Menu", "Start Menu App Labels",
                    DEFAULT_APP_LABEL_SP, MIN_APP_LABEL_SP, MAX_APP_LABEL_SP, "sp", 0xFFFB923C)
    };

    private FontSizeHelper() {}

    public static int getMainTitleSp(Context context) {
        return getClamped(context, PREF_FONT_SIZE_MAIN_TITLE, DEFAULT_MAIN_TITLE_SP, MIN_MAIN_TITLE_SP, MAX_MAIN_TITLE_SP);
    }

    public static int getEnglishSubPct(Context context) {
        return getClamped(context, PREF_FONT_SIZE_ENGLISH_SUB, DEFAULT_ENGLISH_SUB_PCT, MIN_ENGLISH_SUB_PCT, MAX_ENGLISH_SUB_PCT);
    }

    public static float getEnglishSubScale(Context context) {
        return getEnglishSubPct(context) / 100f;
    }

    public static int getSettingTitleSp(Context context) {
        return getClamped(context, PREF_FONT_SIZE_SETTING_TITLE, DEFAULT_SETTING_TITLE_SP, MIN_SETTING_TITLE_SP, MAX_SETTING_TITLE_SP);
    }

    public static int getSettingSummarySp(Context context) {
        return getClamped(context, PREF_FONT_SIZE_SETTING_SUMMARY, DEFAULT_SETTING_SUMMARY_SP, MIN_SETTING_SUMMARY_SP, MAX_SETTING_SUMMARY_SP);
    }

    public static int getChipSp(Context context) {
        return getClamped(context, PREF_FONT_SIZE_CHIP, DEFAULT_CHIP_SP, MIN_CHIP_SP, MAX_CHIP_SP);
    }

    public static int getVocabSp(Context context) {
        return getClamped(context, PREF_FONT_SIZE_VOCAB, DEFAULT_VOCAB_SP, MIN_VOCAB_SP, MAX_VOCAB_SP);
    }

    public static int getHintSp(Context context) {
        return getClamped(context, PREF_FONT_SIZE_HINT, DEFAULT_HINT_SP, MIN_HINT_SP, MAX_HINT_SP);
    }

    public static int getAppLabelSp(Context context) {
        return getClamped(context, PREF_FONT_SIZE_APP_LABEL, DEFAULT_APP_LABEL_SP, MIN_APP_LABEL_SP, MAX_APP_LABEL_SP);
    }

    private static int getClamped(Context context, String key, int def, int min, int max) {
        if(context == null) return def;
        int val = U.getSharedPreferences(context).getInt(key, def);
        return Math.max(min, Math.min(max, val));
    }

    public static String getSummaryText(Context context) {
        String mode = LanguageHelper.getMode(context);
        int main = getMainTitleSp(context);
        int sub = getEnglishSubPct(context);
        int set = getSettingTitleSp(context);
        int sum = getSettingSummarySp(context);
        if(LanguageHelper.LANG_EN.equals(mode)) {
            return "Title " + main + "sp • EN " + sub + "% • Menu " + set + "/" + sum + "sp";
        }
        String primary = "Judul " + main + "sp • " + (LanguageHelper.hasSubEnglish(mode) ? ("EN " + sub + "% • ") : "") + "Menu " + set + "/" + sum + "sp";
        String subText = LanguageHelper.isSundanese(mode)
                ? "Setél masing-masing ukuran aksara"
                : "Atur masing-masing ukuran huruf";
        return primary + " (" + subText + ")";
    }

    public static void applyToPreferenceRow(Context context, View rowView) {
        if(context == null || rowView == null) return;
        float titleSp = getSettingTitleSp(context);
        float summarySp = getSettingSummarySp(context);

        View titleView = rowView.findViewById(android.R.id.title);
        if(titleView instanceof TextView) {
            ((TextView) titleView).setTextSize(TypedValue.COMPLEX_UNIT_SP, titleSp);
        }
        View summaryView = rowView.findViewById(android.R.id.summary);
        if(summaryView instanceof TextView) {
            ((TextView) summaryView).setTextSize(TypedValue.COMPLEX_UNIT_SP, summarySp);
        }
    }

    public static void applyToListView(Context context, ViewGroup listView) {
        if(context == null || listView == null) return;
        for(int i = 0; i < listView.getChildCount(); i++) {
            applyToPreferenceRow(context, listView.getChildAt(i));
        }
    }

    public static void resetAll(Context context) {
        SharedPreferences.Editor editor = U.getSharedPreferences(context).edit();
        for(FontSpec spec : SPECS) {
            editor.remove(spec.key);
        }
        editor.apply();
    }

    public static void showDialog(Context context, OnFontSizesChangedListener listener) {
        boolean isDark = U.isDarkTheme(context);
        String mode = LanguageHelper.getMode(context);

        // Snapshot original values so Cancel cleanly reverts
        final int[] originalValues = new int[SPECS.length];
        final int[] workingValues = new int[SPECS.length];
        SharedPreferences pref = U.getSharedPreferences(context);
        for(int i = 0; i < SPECS.length; i++) {
            originalValues[i] = getClamped(context, SPECS[i].key, SPECS[i].defaultValue, SPECS[i].minValue, SPECS[i].maxValue);
            workingValues[i] = originalValues[i];
        }

        ScrollView scrollView = new ScrollView(context);
        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(context, 18);
        container.setPadding(pad, dp(context, 12), pad, dp(context, 12));
        scrollView.addView(container);

        // Live Preview Obsidian Card
        LinearLayout previewCard = new LinearLayout(context);
        previewCard.setOrientation(LinearLayout.VERTICAL);
        previewCard.setPadding(dp(context, 14), dp(context, 12), dp(context, 14), dp(context, 12));
        GradientDrawable previewBg = new GradientDrawable();
        previewBg.setColor(isDark ? 0xFF0F172A : 0xFF1E293B);
        previewBg.setCornerRadius(dp(context, 16));
        previewBg.setStroke(dp(context, 1), 0x6638BDF8);
        previewCard.setBackground(previewBg);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.bottomMargin = dp(context, 14);
        container.addView(previewCard, cardLp);

        TextView pvBadge = new TextView(context);
        pvBadge.setTextColor(0xFF38BDF8);
        pvBadge.setLetterSpacing(0.12f);
        pvBadge.setTypeface(null, android.graphics.Typeface.BOLD);
        previewCard.addView(pvBadge);

        TextView pvMainTitle = new TextView(context);
        pvMainTitle.setTextColor(0xFFF8FAFC);
        pvMainTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams lpTop = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpTop.topMargin = dp(context, 2);
        previewCard.addView(pvMainTitle, lpTop);

        LinearLayout pvRow = new LinearLayout(context);
        pvRow.setOrientation(LinearLayout.HORIZONTAL);
        pvRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = dp(context, 8);
        previewCard.addView(pvRow, rowLp);

        TextView pvChip = new TextView(context);
        pvChip.setTextColor(0xFF090D16);
        pvChip.setTypeface(null, android.graphics.Typeface.BOLD);
        pvChip.setGravity(Gravity.CENTER);
        pvChip.setPadding(dp(context, 10), dp(context, 5), dp(context, 10), dp(context, 5));
        GradientDrawable chipBg = new GradientDrawable();
        chipBg.setColor(0xFF38BDF8);
        chipBg.setCornerRadius(dp(context, 10));
        pvChip.setBackground(chipBg);
        pvRow.addView(pvChip);

        TextView pvVocab = new TextView(context);
        pvVocab.setTextColor(0xFFF8FAFC);
        pvVocab.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams vocabLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        vocabLp.leftMargin = dp(context, 10);
        pvRow.addView(pvVocab, vocabLp);

        TextView pvSettingTitle = new TextView(context);
        pvSettingTitle.setTextColor(0xFFF1F5F9);
        pvSettingTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stLp.topMargin = dp(context, 8);
        previewCard.addView(pvSettingTitle, stLp);

        TextView pvSettingSummary = new TextView(context);
        pvSettingSummary.setTextColor(0xFFCBD5E1);
        LinearLayout.LayoutParams ssLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ssLp.topMargin = dp(context, 2);
        previewCard.addView(pvSettingSummary, ssLp);

        TextView pvAppLabel = new TextView(context);
        pvAppLabel.setTextColor(0xFFFB923C);
        LinearLayout.LayoutParams alLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alLp.topMargin = dp(context, 6);
        previewCard.addView(pvAppLabel, alLp);

        final List<SeekBar> seekBars = new ArrayList<>();
        final List<TextView> valueLabels = new ArrayList<>();

        final Runnable updatePreview = () -> {
            float mainSp = workingValues[0];
            float subScale = workingValues[1] / 100f;
            float setTitleSp = workingValues[2];
            float setSummarySp = workingValues[3];
            float chipSp = workingValues[4];
            float vocabSp = workingValues[5];
            float hintSp = workingValues[6];
            float appSp = workingValues[7];

            pvBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, Math.max(8f, hintSp - 1f));
            pvBadge.setText(LanguageHelper.LANG_EN.equals(mode) ? "LIVE PREVIEW"
                    : (LanguageHelper.hasSubEnglish(mode) ? "PRATINJAU LANGSUNG • LIVE"
                    : (LanguageHelper.isSundanese(mode) ? "PRATINJAU LANGSUNG" : "PRATINJAU LANGSUNG")));

            pvMainTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, mainSp);
            pvMainTitle.setText(LanguageHelper.formatBilingual(context, "Bola Mengambang", "Bola Ngambang", "Floating Orb", true));

            pvChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, chipSp);
            pvChip.setText(LanguageHelper.formatChip(context, "Melayang", "Ngalayang", "Assistive", true));

            pvVocab.setTextSize(TypedValue.COMPLEX_UNIT_SP, vocabSp);
            pvVocab.setText(LanguageHelper.formatBilingual(context, "Memanjang", "Manjang", "Elongate", true));

            pvSettingTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, setTitleSp);
            pvSettingTitle.setText(LanguageHelper.formatBilingual(context, "Pengaturan", "Setélan", "Settings", true));

            pvSettingSummary.setTextSize(TypedValue.COMPLEX_UNIT_SP, setSummarySp);
            pvSettingSummary.setText(LanguageHelper.formatBilingual(context, "Deskripsi menu tampil rapi", "Pedaran menu katingali rapih", "Clean menu description text", true));

            pvAppLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, appSp);
            String appPrefix = LanguageHelper.LANG_EN.equals(mode) ? "Menu App Label: Camera"
                    : (LanguageHelper.hasSubEnglish(mode) ? "Label Aplikasi Menu: Kamera • Camera"
                    : "Label Aplikasi Menu: Kamera");
            pvAppLabel.setText(appPrefix + " (" + Math.round(appSp) + "sp • EN " + Math.round(subScale * 100) + "%)");
        };

        // Build 8 distinct color-coded sliders
        for(int i = 0; i < SPECS.length; i++) {
            final int index = i;
            final FontSpec spec = SPECS[i];

            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 8));
            GradientDrawable rowBg = new GradientDrawable();
            rowBg.setColor(isDark ? 0x1AFFFFFF : 0x0A0F172A);
            rowBg.setCornerRadius(dp(context, 12));
            rowBg.setStroke(dp(context, 1), isDark ? 0x22FFFFFF : 0x180F172A);
            row.setBackground(rowBg);
            LinearLayout.LayoutParams itemLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            itemLp.bottomMargin = dp(context, 8);
            container.addView(row, itemLp);

            LinearLayout header = new LinearLayout(context);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            row.addView(header);

            // Color indicator dot for visual differentiation
            View dot = new View(context);
            GradientDrawable dotBg = new GradientDrawable();
            dotBg.setShape(GradientDrawable.OVAL);
            dotBg.setColor(spec.accentColor);
            dot.setBackground(dotBg);
            LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(context, 10), dp(context, 10));
            dotLp.rightMargin = dp(context, 8);
            header.addView(dot, dotLp);

            TextView labelTv = new TextView(context);
            labelTv.setText(LanguageHelper.formatBilingual(context, spec.labelId, spec.labelSu, spec.labelEn, isDark));
            labelTv.setTextColor(isDark ? 0xFFF8FAFC : 0xFF0F172A);
            labelTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            labelTv.setTypeface(null, android.graphics.Typeface.BOLD);
            header.addView(labelTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView valueTv = new TextView(context);
            valueTv.setText(workingValues[index] + spec.unit);
            valueTv.setTextColor(isDark ? spec.accentColor : 0xFF0F172A);
            valueTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            valueTv.setTypeface(null, android.graphics.Typeface.BOLD);
            valueTv.setPadding(dp(context, 8), dp(context, 3), dp(context, 8), dp(context, 3));
            GradientDrawable pillBg = new GradientDrawable();
            pillBg.setColor((spec.accentColor & 0x00FFFFFF) | 0x26000000);
            pillBg.setCornerRadius(dp(context, 8));
            valueTv.setBackground(pillBg);
            header.addView(valueTv);
            valueLabels.add(valueTv);

            SeekBar seekBar = new SeekBar(context);
            seekBar.setMax(spec.maxValue - spec.minValue);
            seekBar.setProgress(workingValues[index] - spec.minValue);
            seekBar.setContentDescription(spec.labelId + " " + spec.labelEn);
            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                ColorStateList tint = ColorStateList.valueOf(spec.accentColor);
                seekBar.setThumbTintList(tint);
                seekBar.setProgressTintList(tint);
            }
            LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sbLp.topMargin = dp(context, 4);
            row.addView(seekBar, sbLp);
            seekBars.add(seekBar);

            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                    int val = spec.minValue + progress;
                    workingValues[index] = val;
                    valueTv.setText(val + spec.unit);
                    if(fromUser) {
                        pref.edit().putInt(spec.key, val).apply();
                        updatePreview.run();
                        if(listener != null) listener.onFontSizesChanged();
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar sb) {}

                @Override
                public void onStopTrackingTouch(SeekBar sb) {}
            });
        }

        updatePreview.run();

        CharSequence title = LanguageHelper.formatBilingual(
                context, "Kustomisasi Ukuran Huruf", "Atur Ukuran Aksara", "Customize Font Sizes", isDark);
        String okLabel = LanguageHelper.LANG_EN.equals(mode) ? "Save" : (LanguageHelper.isSundanese(mode) ? "Simpen" : "Simpan");
        String resetLabel = LanguageHelper.LANG_EN.equals(mode) ? "Reset All" : "Reset";
        String cancelLabel = LanguageHelper.LANG_EN.equals(mode) ? "Cancel" : "Batal";

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(title)
                .setView(scrollView)
                .setPositiveButton(okLabel, (d, which) -> {
                    SharedPreferences.Editor ed = pref.edit();
                    for(int i = 0; i < SPECS.length; i++) {
                        ed.putInt(SPECS[i].key, workingValues[i]);
                    }
                    ed.apply();
                    if(listener != null) listener.onFontSizesChanged();
                })
                .setNeutralButton(resetLabel, null)
                .setNegativeButton(cancelLabel, (d, which) -> {
                    SharedPreferences.Editor ed = pref.edit();
                    for(int i = 0; i < SPECS.length; i++) {
                        ed.putInt(SPECS[i].key, originalValues[i]);
                    }
                    ed.apply();
                    if(listener != null) listener.onFontSizesChanged();
                })
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> {
                resetAll(context);
                for(int i = 0; i < SPECS.length; i++) {
                    workingValues[i] = SPECS[i].defaultValue;
                    seekBars.get(i).setProgress(SPECS[i].defaultValue - SPECS[i].minValue);
                    valueLabels.get(i).setText(SPECS[i].defaultValue + SPECS[i].unit);
                }
                updatePreview.run();
                if(listener != null) listener.onFontSizesChanged();
            });
        });

        dialog.show();
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
