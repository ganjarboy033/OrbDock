package com.farmerbb.taskbar.activity;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.farmerbb.taskbar.R;
import com.farmerbb.taskbar.helper.FontSizeHelper;
import com.farmerbb.taskbar.helper.FreeformHackHelper;
import com.farmerbb.taskbar.helper.LanguageHelper;
import com.farmerbb.taskbar.helper.ModularToolsHelper;
import com.farmerbb.taskbar.helper.SolutionHelper;
import com.farmerbb.taskbar.util.U;

import static com.farmerbb.taskbar.util.Constants.*;

/**
 * Interactive obsidian-glass Problem & Instant Solution dialog.
 * Explains what went wrong, provides clear steps, and offers one-tap fix buttons
 * so users never hit a dead-end Toast.
 */
public class SolutionDialogActivity extends AppCompatActivity {

    private LinearLayout buttonsContainer;

    @Override
    protected void attachBaseContext(android.content.Context newBase) {
        super.attachBaseContext(LanguageHelper.wrapContext(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageHelper.applyLocaleToResources(this);
        super.onCreate(savedInstanceState);
        setTheme(U.isDarkTheme(this) ? R.style.Taskbar_Dialog_FullWidth_Dark : R.style.Taskbar_Dialog_FullWidth);
        renderDialog();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        renderDialog();
    }

    private void renderDialog() {
        String code = getIntent().getStringExtra(SolutionHelper.EXTRA_ISSUE_CODE);
        if(code == null) code = SolutionHelper.ISSUE_GENERIC;
        String detail = getIntent().getStringExtra(SolutionHelper.EXTRA_DETAIL);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(16), dp(18), dp(16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xF50B111E);
        bg.setCornerRadius(dp(22));
        bg.setStroke(dp(1), 0x77F59E0B);
        root.setBackground(bg);

        // Badge + Close row
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(header);

        TextView badge = new TextView(this);
        badge.setText(LanguageHelper.formatInline(this, "DIAGNOSIS & SOLUSI", "DIAGNOSIS & SOLUSI", "TROUBLESHOOTER", true));
        badge.setTextColor(0xFFFBBF24);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, Math.max(10f, FontSizeHelper.getHintSp(this)));
        badge.setTypeface(null, android.graphics.Typeface.BOLD);
        badge.setPadding(dp(10), dp(5), dp(10), dp(5));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(0x28F59E0B);
        badgeBg.setCornerRadius(dp(99));
        badgeBg.setStroke(dp(1), 0x66FBBF24);
        badge.setBackground(badgeBg);
        header.addView(badge, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView closeBtn = makeActionChip("✕", false);
        closeBtn.setContentDescription("Tutup • Close");
        closeBtn.setOnClickListener(v -> finish());
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(dp(48), dp(48));
        closeLp.leftMargin = dp(8);
        header.addView(closeBtn, closeLp);

        ScrollView scroll = new ScrollView(this);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollLp.topMargin = dp(12);
        root.addView(scroll, scrollLp);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(body);

        TextView titleView = new TextView(this);
        titleView.setTextColor(0xFFF8FAFC);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, Math.max(15f, FontSizeHelper.getMainTitleSp(this) - 1f));
        titleView.setTypeface(null, android.graphics.Typeface.BOLD);
        body.addView(titleView);

        TextView problemCard = new TextView(this);
        problemCard.setTextColor(0xFFE2E8F0);
        problemCard.setTextSize(TypedValue.COMPLEX_UNIT_SP, FontSizeHelper.getSettingSummarySp(this));
        problemCard.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(0x1CFFFFFF);
        cardBg.setCornerRadius(dp(14));
        cardBg.setStroke(dp(1), 0x3338BDF8);
        problemCard.setBackground(cardBg);
        LinearLayout.LayoutParams pcLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pcLp.topMargin = dp(10);
        body.addView(problemCard, pcLp);

        TextView actionLabel = new TextView(this);
        actionLabel.setText(LanguageHelper.formatInline(this, "Tombol Perbaikan Cepat:", "Tombol Perbaikan Gancang:", "One-tap fix actions:", true));
        actionLabel.setTextColor(0xFF38BDF8);
        actionLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        actionLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, FontSizeHelper.getSettingSummarySp(this));
        LinearLayout.LayoutParams alLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alLp.topMargin = dp(14);
        alLp.bottomMargin = dp(8);
        body.addView(actionLabel, alLp);

        buttonsContainer = new LinearLayout(this);
        buttonsContainer.setOrientation(LinearLayout.VERTICAL);
        body.addView(buttonsContainer);

        populateForIssue(code, detail, titleView, problemCard);

        setContentView(root);
    }

    private void populateForIssue(String code, String detail, TextView titleView, TextView problemCard) {
        switch(code) {
            case SolutionHelper.ISSUE_DND_PERMISSION:
                titleView.setText(LanguageHelper.formatBilingual(this,
                        "Izin Mode Senyap (DND) Diperlukan",
                        "Idin Mode Jempling (DND) Diperlukeun",
                        "Do Not Disturb Permission Needed", true));
                problemCard.setText(LanguageHelper.formatBilingual(this,
                        "Kendala: Android menolak ubah mode dering karena izin Jangan Ganggu belum aktif.\n\nSolusi: Ketuk tombol di bawah untuk mengizinkan OrbDock, atau gunakan tombol Senyap Media instan tanpa izin.",
                        "Masalah: Android nolak ngarobah mode sora sabab idin DND teu acan aktip.\n\nSolusi: Pencét tombol di handap pikeun ngidinan OrbDock, atawa paké tombol Jempling Média langsung.",
                        "Grant DND access for OrbDock, or mute media volume directly with zero extra permissions.", true));
                addFixButton("Berikan Izin DND Sekarang", "Pasihan Idin DND Ayeuna", "Open DND Access", true, () ->
                        safeStart(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)));
                addFixButton("Bisukan Volume Media Instan (0)", "Jemplingkeun Volume Média (0)", "Mute Media Volume Now", false, () -> {
                    AudioManager am = (AudioManager) getSystemService(AUDIO_SERVICE);
                    if(am != null) am.setStreamVolume(AudioManager.STREAM_MUSIC, 0, AudioManager.FLAG_SHOW_UI);
                    finish();
                });
                addFixButton("Buka Slider Volume & Kecerahan", "Buka Slider Volume & Caang", "Open Sliders Popup", false, () -> {
                    ModularToolsHelper.openPopup(this, ModularToolsHelper.TAB_SLIDERS);
                    finish();
                });
                break;

            case SolutionHelper.ISSUE_FREEFORM_REQUIRED:
                titleView.setText(LanguageHelper.formatBilingual(this,
                        "Mode Jendela Bebas Belum Aktif",
                        "Mode Jandéla Bébas Teu Acan Aktip",
                        "Freeform Floating Mode Not Enabled", true));
                problemCard.setText(LanguageHelper.formatBilingual(this,
                        "Kendala: Untuk membuka aplikasi dalam jendela melayang Potret/Lanskap, Mode Jendela Bebas harus diaktifkan terlebih dahulu.\n\nSolusi: Ketuk 'Aktifkan Mode Bebas' atau nyalakan di Opsi Pengembang Android, lalu restart perangkat jika diminta.",
                        "Masalah: Pikeun muka aplikasi ngambang Potrét/Lanskap, Mode Jandéla Bébas kudu aktip heula.\n\nSolusi: Pencét 'Aktipkeun Mode Bébas' atawa hurungkeun di Opsi Pangembang Android.",
                        "Enable Freeform Window Support in Android Developer Options, or use Split-Screen right away.", true));
                addFixButton("Aktifkan Mode Jendela Bebas", "Aktipkeun Mode Jandéla Bébas", "Enable Freeform Now", true, this::tryAutoEnableFreeform);
                addFixButton("Buka Opsi Pengembang", "Buka Opsi Pangembang", "Open Developer Options", false, this::openDeveloperOptions);
                addFixButton("Gunakan Split-Screen Sekarang", "Anggo Split-Screen Ayeuna", "Launch Split-Screen", false, () -> {
                    finish();
                    ModularToolsHelper.toggleSplitScreen(this);
                });
                break;

            case SolutionHelper.ISSUE_WINDOW_BOUNDS_OEM:
                titleView.setText(LanguageHelper.formatBilingual(this,
                        "Batasan Ukuran Jendela Sistem",
                        "Watesan Ukuran Jandéla Sistem",
                        "Device Window Sizing Limitation", true));
                problemCard.setText(LanguageHelper.formatBilingual(this,
                        "Kendala: Sistem Android/ROM di perangkat ini membatasi pengaturan ukuran & posisi jendela secara paksa.\n\nSolusi: Pastikan 'Paksa aktivitas dapat diubah ukurannya' & 'Aktifkan jendela bebas' menyala di Opsi Pengembang, lalu restart HP.",
                        "Masalah: Sistem Android/ROM di alat ieu ngawatesan ukuran & posisi jandéla.\n\nSolusi: Pastikeun 'Enable freeform windows' & 'Force activities to be resizable' aktip di Opsi Pangembang.",
                        "Enable 'Enable freeform windows' & 'Force activities to be resizable' in Developer Options and reboot.", true));
                addFixButton("Buka Opsi Pengembang", "Buka Opsi Pangembang", "Open Developer Options", true, this::openDeveloperOptions);
                addFixButton("Buka Pengaturan Jendela Bebas", "Buka Setélan Jandéla Bébas", "Open Freeform Settings", false, () -> {
                    Intent i = new Intent(this, MainActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    safeStart(i);
                    finish();
                });
                addFixButton("Pakai Mode Split-Screen", "Anggo Mode Split-Screen", "Use Split-Screen", false, () -> {
                    finish();
                    ModularToolsHelper.toggleSplitScreen(this);
                });
                break;

            case SolutionHelper.ISSUE_ACCESSIBILITY:
                titleView.setText(LanguageHelper.formatBilingual(this,
                        "Layanan Aksesibilitas Nonaktif",
                        "Layanan Aksésibilitas Teu Aktip",
                        "Accessibility Service Required", true));
                problemCard.setText(LanguageHelper.formatBilingual(this,
                        "Kendala: Tombol Kembali, Home, Terbaru, Screenshot, Kunci Layar, dan Split-Screen memerlukan Layanan Aksesibilitas OrbDock.\n\nSolusi: Ketuk tombol di bawah, pilih 'OrbDock' lalu aktifkan saklarnya.",
                        "Masalah: Tombol Balik, Home, Anyar, Screenshot, Konci Layar & Split-Screen butuh Layanan Aksésibilitas OrbDock.\n\nSolusi: Ketok tombol di handap, pilih 'OrbDock' tuluy aktipkeun.",
                        "Tap below, select OrbDock in Accessibility Settings, and turn the service ON.", true));
                addFixButton("Aktifkan Aksesibilitas OrbDock", "Aktipkeun Aksésibilitas OrbDock", "Open Accessibility Settings", true, () ->
                        safeStart(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
                addFixButton("Buka Alat Tanpa Aksesibilitas", "Buka Pakakas Tanpa Aksésibilitas", "Open Quick Tools Popup", false, () -> {
                    ModularToolsHelper.openPopup(this, ModularToolsHelper.TAB_TOGGLES);
                    finish();
                });
                break;

            case SolutionHelper.ISSUE_ACTION_FAILED:
                titleView.setText(LanguageHelper.formatBilingual(this,
                        "Aksi Sistem Tidak Merespons",
                        "Aksi Sistem Teu Ngawaler",
                        "System Action Unavailable", true));
                problemCard.setText(LanguageHelper.formatBilingual(this,
                        "Kendala: Perintah sistem gagal dijalankan" + (detail != null ? " (" + detail + ")" : "") + ".\n\nSolusi: Periksa apakah Layanan Aksesibilitas OrbDock masih aktif atau buka Pengaturan Sistem secara manual.",
                        "Masalah: Paréntah sistem gagal dijalankeun" + (detail != null ? " (" + detail + ")" : "") + ".\n\nSolusi: Pariksa Layanan Aksésibilitas OrbDock atanapi buka Setélan Sistem.",
                        "Re-enable OrbDock Accessibility Service or check device compatibility in Debug Monitor.", true));
                addFixButton("Cek & Aktifkan Aksesibilitas", "Pariksa & Aktipkeun Aksésibilitas", "Check Accessibility", true, () ->
                        safeStart(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
                addFixButton("Buka Pengaturan Sistem", "Buka Setélan Sistem", "Open System Settings", false, () ->
                        safeStart(new Intent(Settings.ACTION_SETTINGS)));
                addFixButton("Buka Panel Debug Mini", "Buka Panel Debug Mini", "Open Debug Monitor", false, () -> {
                    ModularToolsHelper.openPopup(this, ModularToolsHelper.TAB_DEBUG);
                    finish();
                });
                break;

            case SolutionHelper.ISSUE_TORCH_ERROR:
                titleView.setText(LanguageHelper.formatBilingual(this,
                        "Senter / Flash Tidak Dapat Dipakai",
                        "Senter / Flash Teu Bisa Dipaké",
                        "Camera Flash / Torch Unavailable", true));
                problemCard.setText(LanguageHelper.formatBilingual(this,
                        "Kendala: Lampu flash kamera tidak ditemukan atau sedang dipakai aplikasi lain" + (detail != null ? " (" + detail + ")" : "") + ".\n\nSolusi: Tutup aplikasi kamera lain, atau gunakan cahaya layar maksimum sebagai senter darurat.",
                        "Masalah: Lampu flash teu kapanggih atawa keur dipaké aplikasi séjén.\n\nSolusi: Tutup aplikasi kaméra séjén, atawa paké caang layar maksimal jadi senter darurat.",
                        "Close other camera apps using the flash, or boost screen brightness as an emergency light.", true));
                addFixButton("Naikkan Kecerahan Layar Maksimal", "Naékkeun Caang Layar Maksimal", "Open Brightness Slider", true, () -> {
                    ModularToolsHelper.openPopup(this, ModularToolsHelper.TAB_SLIDERS);
                    finish();
                });
                addFixButton("Buka Info Aplikasi OrbDock", "Buka Info Aplikasi OrbDock", "App Permissions & Info", false, () -> {
                    Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:" + getPackageName()));
                    safeStart(i);
                });
                break;

            case SolutionHelper.ISSUE_WRITE_SETTINGS:
                titleView.setText(LanguageHelper.formatBilingual(this,
                        "Izin Ubah Pengaturan Diperlukan",
                        "Idin Robah Setélan Diperlukeun",
                        "Modify System Settings Required", true));
                problemCard.setText(LanguageHelper.formatBilingual(this,
                        "Kendala: Slider kecerahan belum bisa mengubah cahaya sistem secara permanen.\n\nSolusi: Ketuk tombol di bawah lalu aktifkan 'Izinkan mengubah pengaturan sistem' untuk OrbDock.",
                        "Masalah: Slider caang teu acan bisa ngarobah caang sistem permanén.\n\nSolusi: Ketok tombol di handap tuluy aktipkeun 'Idinan robah setélan sistem'.",
                        "Allow 'Modify system settings' so brightness changes apply system-wide.", true));
                addFixButton("Izinkan Ubah Pengaturan Sistem", "Idinan Robah Setélan Sistem", "Grant Write Settings", true, () -> {
                    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        safeStart(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,
                                Uri.parse("package:" + getPackageName())));
                    } else {
                        safeStart(new Intent(Settings.ACTION_DISPLAY_SETTINGS));
                    }
                });
                addFixButton("Buka Pengaturan Layar", "Buka Setélan Layar", "Display Settings", false, () ->
                        safeStart(new Intent(Settings.ACTION_DISPLAY_SETTINGS)));
                break;

            case SolutionHelper.ISSUE_CUSTOM_ACTION_UNSET:
                titleView.setText(LanguageHelper.formatBilingual(this,
                        "Aksi Khusus Belum Siap",
                        "Aksi Husus Teu Acan Siap",
                        "Custom Action Target Needed", true));
                problemCard.setText(LanguageHelper.formatBilingual(this,
                        "Kendala: Slot Aksi Khusus (ikon petir) belum memiliki aplikasi target yang valid.\n\nSolusi: Pilih aksi instan di bawah (ubah ke Senter / Bluetooth / Wi-Fi) atau buka Pengaturan Modul untuk memilih aplikasi.",
                        "Masalah: Slot Aksi Husus teu acan boga aplikasi targét anu valid.\n\nSolusi: Pilih aksi gancang di handap (Senter / Bluetooth / Wi-Fi) atawa atur di Fitur Modular.",
                        "Switch quick trigger to Torch/Bluetooth now, or open OrbDock settings to pick an app.", true));
                addFixButton("Setel ke Senter Cepat & Uji", "Setél ka Senter Gancang & Coba", "Set to Torch & Test", true, () -> {
                    U.getSharedPreferences(this).edit().putString(PREF_MOD_CUSTOM_ACTION_TYPE, "torch").apply();
                    U.restartTaskbar(this);
                    ModularToolsHelper.toggleTorch(this);
                    finish();
                });
                addFixButton("Setel ke Bluetooth", "Setél ka Bluetooth", "Set to Bluetooth", false, () -> {
                    U.getSharedPreferences(this).edit().putString(PREF_MOD_CUSTOM_ACTION_TYPE, "bluetooth").apply();
                    U.restartTaskbar(this);
                    safeStart(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));
                    finish();
                });
                addFixButton("Buka Pengaturan OrbDock", "Buka Setélan OrbDock", "Open OrbDock Settings", false, () -> {
                    safeStart(new Intent(this, MainActivity.class));
                    finish();
                });
                break;

            case SolutionHelper.ISSUE_DESKTOP_HOME_CONFLICT:
                titleView.setText(LanguageHelper.formatBilingual(this,
                        "Bentrok Mode Desktop & Layar Utama",
                        "Béntrok Mode Desktop & Layar Utama",
                        "Desktop Mode vs Home Replacement", true));
                problemCard.setText(LanguageHelper.formatBilingual(this,
                        "Kendala: Mode Desktop tidak bisa aktif selama fitur 'Ganti Layar Utama' menyala.\n\nSolusi: Ketuk tombol di bawah untuk langsung menonaktifkan 'Ganti Layar Utama' dan membuka kembali Pengaturan.",
                        "Masalah: Mode Desktop teu bisa aktip mun 'Ganti Layar Utama' masih hurung.\n\nSolusi: Ketok tombol di handap pikeun mareuman 'Ganti Layar Utama' ayeuna kénéh.",
                        "Turn off 'Replace Home Screen' in one tap so Desktop Mode becomes unlocked.", true));
                addFixButton("Matikan Ganti Layar Utama Sekarang", "Pareuman Ganti Layar Utama Ayeuna", "Disable Home Replacement", true, () -> {
                    SharedPreferences pref = U.getSharedPreferences(this);
                    pref.edit().putBoolean(PREF_LAUNCHER, false).apply();
                    U.setComponentEnabled(this, HomeActivity.class, false);
                    U.restartTaskbar(this);
                    Intent i = new Intent(this, MainActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    safeStart(i);
                    finish();
                });
                break;

            case SolutionHelper.ISSUE_OVERLAY_PERMISSION:
                titleView.setText(LanguageHelper.formatBilingual(this,
                        "Izin Tampil di Atas Aplikasi Diperlukan",
                        "Idin Témbong di Luhur Aplikasi",
                        "Draw Over Other Apps Needed", true));
                problemCard.setText(LanguageHelper.formatBilingual(this,
                        "Kendala: OrbDock belum diizinkan tampil di atas aplikasi lain.\n\nSolusi: Ketuk tombol di bawah, cari OrbDock, lalu aktifkan saklar 'Izinkan tampil di atas aplikasi lain'.",
                        "Masalah: OrbDock teu acan diidinan némbong di luhureun aplikasi séjén.\n\nSolusi: Ketok tombol di handap, pilari OrbDock, tuluy aktipkeun idinna.",
                        "Enable 'Display over other apps' for OrbDock so the floating orb can appear.", true));
                addFixButton("Berikan Izin Overlay Sekarang", "Pasihan Idin Overlay Ayeuna", "Grant Overlay Permission", true, () -> {
                    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        safeStart(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:" + getPackageName())));
                    } else {
                        safeStart(new Intent(Settings.ACTION_SETTINGS));
                    }
                });
                break;

            case SolutionHelper.ISSUE_BACKUP_RESTORE:
                titleView.setText(LanguageHelper.formatBilingual(this,
                        "Pemilih Berkas Sistem Tidak Tersedia",
                        "Pamilih Berkas Sistem Teu Aya",
                        "Document Picker Unavailable", true));
                problemCard.setText(LanguageHelper.formatBilingual(this,
                        "Kendala: Sistem tidak memiliki aplikasi Documents/Files bawaan untuk menyimpan atau memilih cadangan.\n\nSolusi: Buka Pengaturan Penyimpanan atau gunakan menu Reset Data jika ingin mengatur ulang preferensi.",
                        "Masalah: Sistem teu ngagaduhan aplikasi Files bawaan pikeun nyimpen cadangan.\n\nSolusi: Buka Setélan Panyimpenan atawa anggo menu Reset Data.",
                        "Open Storage settings or Clear Data preferences instead.", true));
                addFixButton("Buka Pengaturan Penyimpanan", "Buka Setélan Panyimpenan", "Storage Settings", true, () ->
                        safeStart(new Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)));
                addFixButton("Buka Reset Data Aplikasi", "Buka Reset Data Aplikasi", "Open Clear Data", false, () -> {
                    safeStart(U.getThemedIntent(this, ClearDataActivity.class));
                    finish();
                });
                break;

            case SolutionHelper.ISSUE_GENERIC:
            default:
                String cTitle = getIntent().getStringExtra(SolutionHelper.EXTRA_CUSTOM_TITLE);
                String cMsg = getIntent().getStringExtra(SolutionHelper.EXTRA_CUSTOM_MESSAGE);
                titleView.setText(cTitle != null && !cTitle.isEmpty()
                        ? cTitle
                        : LanguageHelper.formatBilingual(this, "Kendala Terdeteksi", "Aya Masalah", "Issue Detected", true));
                problemCard.setText(cMsg != null && !cMsg.isEmpty()
                        ? cMsg
                        : LanguageHelper.formatBilingual(this,
                                "Terjadi kendala saat menjalankan fitur. Periksa izin aplikasi, layanan aksesibilitas, atau status sistem melalui tombol solusi di bawah.",
                                "Aya masalah waktu ngajalankeun fitur. Pariksa idin aplikasi atawa status sistem dina tombol di handap.",
                                "Check permissions, accessibility service, or live status below.", true));
                addFixButton("Buka Pengaturan OrbDock", "Buka Setélan OrbDock", "Open OrbDock Settings", true, () -> {
                    safeStart(new Intent(this, MainActivity.class));
                    finish();
                });
                addFixButton("Buka Panel Debug Mini", "Buka Panel Debug Mini", "Open Debug Monitor", false, () -> {
                    ModularToolsHelper.openPopup(this, ModularToolsHelper.TAB_DEBUG);
                    finish();
                });
                addFixButton("Buka Pengaturan Sistem", "Buka Setélan Sistem", "System Settings", false, () ->
                        safeStart(new Intent(Settings.ACTION_SETTINGS)));
                break;
        }
    }

    private void tryAutoEnableFreeform() {
        try {
            Settings.Global.putInt(getContentResolver(), "enable_freeform_support", 1);
            U.getSharedPreferences(this).edit().putBoolean(PREF_FREEFORM_HACK, true).apply();
            if(U.getSharedPreferences(this).getBoolean(PREF_TASKBAR_ACTIVE, false)
                    && !FreeformHackHelper.getInstance().isFreeformHackActive()) {
                U.startFreeformHack(this, true);
            }
            U.restartNotificationService(this);
            U.sendBroadcast(this, ACTION_UPDATE_FREEFORM_CHECKBOX);
            U.showToastLong(this, R.string.tb_reboot_required);
            finish();
        } catch (Exception e) {
            openDeveloperOptions();
        }
    }

    private void openDeveloperOptions() {
        try {
            startActivity(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
        } catch (ActivityNotFoundException e) {
            try {
                startActivity(new Intent(Settings.ACTION_DEVICE_INFO_SETTINGS));
            } catch (ActivityNotFoundException ignored) {
                safeStart(new Intent(Settings.ACTION_SETTINGS));
            }
        }
    }

    private void safeStart(Intent intent) {
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Exception ignored) {
            try {
                Intent fallback = new Intent(Settings.ACTION_SETTINGS);
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(fallback);
            } catch (Exception ignored2) {}
        }
    }

    private void addFixButton(String id, String su, String en, boolean primary, Runnable onClick) {
        TextView btn = makeActionChip("", primary);
        btn.setText(LanguageHelper.formatChip(this, id, su, en, primary));
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, Math.max(11f, FontSizeHelper.getChipSp(this)));
        btn.setPadding(dp(14), dp(10), dp(14), dp(10));
        btn.setMinHeight(dp(48));
        btn.setOnClickListener(v -> onClick.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        buttonsContainer.addView(btn, lp);
    }

    private TextView makeActionChip(String text, boolean active) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextColor(active ? 0xFF090D16 : Color.WHITE);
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
