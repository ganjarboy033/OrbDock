package com.farmerbb.taskbar.helper;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.preference.Preference;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;

import com.farmerbb.taskbar.util.Constants;
import com.farmerbb.taskbar.util.U;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Provides full 3-language support (Indonesian, Sundanese, English) with real Android Locale
 * resource switching plus optional half-size English vocabulary subtitles for language learning.
 */
public final class LanguageHelper {

    public static final String LANG_ID = "id";
    public static final String LANG_SU = "su";
    public static final String LANG_ID_EN = "id_en";
    public static final String LANG_SU_EN = "su_en";
    public static final String LANG_EN = "en";

    private static final int SUB_COLOR_DARK = 0xFF7DD3FC;       // Crisp soft cyan
    private static final int SUB_COLOR_LIGHT = 0xFF0284C7;      // Rich sky blue
    private static final int SUB_COLOR_ACTIVE_CHIP = 0xCC0F172A; // Deep slate on cyan pill

    public static final class TextPair {
        public final String id;
        public final String su;
        public final String en;

        public TextPair(String id, String su, String en) {
            this.id = id;
            this.su = su;
            this.en = en;
        }
    }

    public static final class PrefText {
        public final TextPair title;
        public final TextPair summary;

        public PrefText(TextPair title, TextPair summary) {
            this.title = title;
            this.summary = summary;
        }
    }

    public static final class VocabEntry {
        public final String id;
        public final String su;
        public final String en;
        public final String tipId;
        public final String tipSu;

        public VocabEntry(String id, String su, String en, String tipId, String tipSu) {
            this.id = id;
            this.su = su;
            this.en = en;
            this.tipId = tipId;
            this.tipSu = tipSu;
        }
    }

    public static final VocabEntry[] VOCAB_LIST = new VocabEntry[] {
            new VocabEntry("Mengambang", "Ngambang", "Floating", "Tombol melayang di layar", "Tombol ngalayang di layar"),
            new VocabEntry("Memanjang", "Manjang", "Elongate", "Melebar saat ditekan", "Ngalébaran mun dipencét"),
            new VocabEntry("Berputar", "Muter", "Rotate", "Animasi putar halus", "Animasi muter lemes"),
            new VocabEntry("Pengaturan", "Setélan", "Settings", "Ubah preferensi OrbDock", "Robah setélan OrbDock"),
            new VocabEntry("Tampilan", "Pintonan", "Appearance", "Gaya, warna & ikon", "Gaya, kelir & ikon"),
            new VocabEntry("Layar Utama", "Layar Utama", "Home Screen", "Kembali ke beranda", "Balik ka layar awal"),
            new VocabEntry("Aplikasi Terbaru", "Aplikasi Anyar", "Recent Apps", "Daftar yang baru dibuka", "Daptar nu anyar dibuka"),
            new VocabEntry("Pemberitahuan", "Béwara", "Notification", "Notifikasi masuk", "Béwara nu asup"),
            new VocabEntry("Kembali", "Balik", "Back", "Mundur satu langkah", "Mundur saléngkah"),
            new VocabEntry("Cepat", "Gancang", "Fast", "Transisi tanpa jeda", "Transisi gancang"),
            new VocabEntry("Simpan", "Simpen", "Save", "Simpan pilihanmu", "Simpen pilihan anjeun"),
            new VocabEntry("Hapus", "Pupus", "Delete", "Bersihkan daftar data", "Beresihan daptar data"),
            new VocabEntry("Warna Aksen", "Kelir Aksen", "Accent Color", "Sorotan cahaya tombol", "Sorotan cahaya tombol"),
            new VocabEntry("Cadangkan", "Cadangkeun", "Backup", "Salin pengaturan aman", "Salin setélan aman"),
            new VocabEntry("Pulihkan", "Balikkeun", "Restore", "Kembalikan dari berkas", "Balikkeun tina file"),
            new VocabEntry("Semua Aplikasi", "Sadaya Aplikasi", "All Apps", "Buka laci aplikasi", "Buka laci aplikasi"),
            new VocabEntry("Layar Penuh", "Layar Pinuh", "Fullscreen", "Tampilan tanpa batas", "Pintonan pinuh"),
            new VocabEntry("Sembunyikan", "Sumputkeun", "Hide", "Lipat saat tidak dipakai", "Lipet mun teu dipaké")
    };

    private static final Map<String, PrefText> PREF_MAP = new HashMap<>();

    static {
        // Main hub screens (tb_pref_base)
        put("pref_screen_modules",
                "Fitur Modular (15 Modul)", "Fitur Modular (15 Modul)", "Modular features & toggles",
                "Aktifkan atau matikan tiap fitur sesuka hati", "Aktipkeun atawa pareuman tiap fitur", "Turn each module ON or OFF independently");
        put("pref_screen_general",
                "Pengaturan Umum", "Setélan Umum", "General settings",
                "Tata letak, posisi & perilaku dasar", "Tata letak, posisi & perilaku dasar", "Layout, position & core behavior");
        put("pref_screen_appearance",
                "Tampilan", "Pintonan", "Appearance",
                "Bahasa, orb mengambang, tema & warna", "Basa, orb ngambang, téma & kelir", "Language, floating orb, theme & colors");
        put("pref_screen_recent_apps",
                "Aplikasi Terbaru", "Aplikasi Anyar", "Recent apps",
                "Riwayat aplikasi, urutan & baki status", "Riwayat aplikasi, urutan & status", "App history, sorting & status tray");
        put("pref_screen_freeform",
                "Mode Jendela Bebas", "Mode Jandéla Bébas", "Freeform mode",
                "Buka aplikasi seperti jendela desktop", "Buka aplikasi kawas jandéla desktop", "Launch apps in desktop-style windows");
        put("pref_screen_desktop_mode",
                "Mode Desktop", "Mode Desktop", "Desktop mode",
                "Tampilan layar eksternal mirip PC", "Pintonan layar éksternal kawas PC", "External display desktop experience");
        put("pref_screen_advanced",
                "Fitur Lanjutan", "Fitur Lanjutan", "Advanced features",
                "Pintasan, widget, cadangan & data", "Pintasan, widget, cadangan & data", "Shortcuts, widgets, backup & data");

        // Appearance (tb_pref_appearance)
        put("app_language",
                "Bahasa (Indo / Sunda / Inggris)", "Basa (Indo / Sunda / Inggris)", "App language (ID / SU / EN)",
                "Pilih Indonesia, Sunda, atau Inggris (+ Sub-Inggris opsional)", "Pilih Indonesia, Sunda, atawa Inggris (+ Sub-Inggris)", "Choose Indonesian, Sundanese, or English");
        put("font_sizes_studio",
                "Ukuran Semua Huruf (Terpisah)", "Ukuran Sadaya Aksara (Misah)", "Custom Font Sizes (Each Separate)",
                "Atur ukuran judul, sub-teks, menu & tombol sendiri-sendiri", "Atur ukuran judul, sub-téks, menu & tombol masing-masing", "Customize title, subtitle, menu & button sizes independently");
        put("assistive_mode",
                "Gelembung Assistive Mengambang", "Gelembung Assistive Ngambang", "Floating AssistiveTouch bubble",
                "Orb yang berputar & memanjang berisi aplikasi", "Orb nu muter & manjang eusi aplikasi", "Spinning orb expanding into a glass capsule");
        put("assistive_direction",
                "Arah Memanjang Kapsul", "Arah Manjang Kapsul", "Capsule expand direction",
                null, null, null);
        put("assistive_spin",
                "Animasi Putar & Beruntun", "Animasi Muter & Ngéntép", "Spin & cascade animation",
                "Putar orb inti dan tebar ikon halus", "Puter orb inti jeung tebar ikon lemes", "Rotate core orb & fan out icons smoothly");
        put("theme",
                "Tema", "Téma", "Theme",
                null, null, null);
        put("icon_pack_list",
                "Paket Ikon", "Pakét Ikon", "Icon pack",
                null, null, null);
        put("background_tint_pref",
                "Warna Latar Kaca", "Kelir Tukang Kaca", "Background tint",
                null, null, null);
        put("accent_color_pref",
                "Warna Aksen", "Kelir Aksen", "Accent color",
                null, null, null);
        put("start_button_image",
                "Ikon Tombol Utama", "Ikon Tombol Utama", "Start button image",
                null, null, null);
        put("invisible_button",
                "Sembunyikan Tombol Saat Dilipat", "Sumputkeun Tombol Mun Dilipet", "Hide button when collapsed",
                "Buat layar terlihat lebih bersih", "Supaya layar katingali langkung beresih", "Keep screen clean while collapsed");
        put("shortcut_icon",
                "Tampilkan Ikon Pintasan", "Témbongkeun Ikon Pintasan", "Show shortcut icon",
                "Untuk aplikasi yang disematkan", "Pikeun aplikasi nu dipasang", "For pinned applications");
        put("visual_feedback",
                "Efek Sentuh Ikon", "Éfék Toél Ikon", "Visual feedback on tap",
                "Sorotan ringan saat ikon dipilih", "Sorotan hampang mun ikon dipilih", "Subtle highlight when selecting icons");
        put("transparent_start_menu",
                "Menu Awal Transparan", "Menu Awal Transparan", "Transparent start menu",
                "Latar kaca tembus pandang", "Latar kaca tembus pandang", "See-through glass backdrop");
        put("hide_icon_labels",
                "Sembunyikan Nama Aplikasi", "Sumputkeun Ngaran Aplikasi", "Hide app icon labels",
                "Tampilan ikon lebih minimalis", "Pintonan ikon langkung minimalis", "Cleaner icon-only grid");
        put("icon_pack_use_mask",
                "Masker Ikon Tak Bertema", "Masker Ikon Teu Batéma", "Mask unthemed icons",
                "Mungkin sedikit menurunkan performa", "Bisa rada nurunkeun performa", "May reduce performance with icon packs");
        put("reset_colors",
                "Atur Ulang Warna", "Balikkeun Kelir Awal", "Reset colors to default",
                "Kembali ke palet obsidian cyan", "Balik deui ka kelir obsidian cyan", "Restore default obsidian cyan palette");

        // General (tb_pref_general)
        put("start_menu_layout",
                "Tata Letak Menu Awal", "Tata Letak Menu Awal", "Start menu layout",
                null, null, null);
        put("position",
                "Posisi di Layar", "Posisi di Layar", "Position on screen",
                null, null, null);
        put("show_search_bar",
                "Tampilan Bilah Pencarian", "Pintonan Bilah Néangan", "Search bar visibility",
                null, null, null);
        put("blacklist",
                "Atur Aplikasi Menu Awal", "Atur Aplikasi Menu Awal", "Configure start menu apps",
                "Sembunyikan atau prioritaskan aplikasi", "Sumputkeun atawa utamakeun aplikasi", "Hide or pin top applications");
        put("scrollbar",
                "Penggulir Cepat", "Panggeser Gancang", "Fast scrollbar",
                "Tampilkan gulir cepat di menu", "Témbongkeun geser gancang di menu", "Use fast scrollbar on start menu");
        put("hide_taskbar",
                "Lipat Saat Memilih Item", "Lipet Mun Milih Item", "Collapse when selecting",
                "Tutup otomatis setelah buka aplikasi", "Tutup otomatis sanggeus muka aplikasi", "Auto-collapse after tapping an item");
        put("hide_when_keyboard_shown",
                "Lipat Saat Keyboard Muncul", "Lipet Mun Keyboard Kaluar", "Auto-collapse on keyboard",
                "Supaya tidak menutupi ketikan", "Supaya teu nutupan ketikan", "When on-screen keyboard is shown");
        put("alt_button_config",
                "Posisi Alternatif Tombol Lipat", "Posisi Alternatif Tombol Lipet", "Alternative collapse button",
                "Ubah letak tombol penutup", "Robah tempat tombol panutup", "Alternate position for collapse button");
        put("anchor",
                "Kunci Posisi Saat Rotasi", "Konci Posisi Mun Muter", "Anchor on screen rotate",
                "Tetap rapi saat layar miring", "Tetep rapih mun layar miring", "Keep position when screen rotates");
        put("start_on_boot",
                "Jalankan Saat HP Nyala", "Jalankeun Mun HP Hurung", "Launch on boot",
                "Aktif otomatis setelah restart", "Aktip otomatis sanggeus restart", "Start OrbDock automatically on boot");
        put("chrome_os_context_menu_fix",
                "Perbaikan Dock Chrome OS", "Perbaikan Dock Chrome OS", "Chrome OS dock fix",
                "Kompatibilitas bersama dock Chrome OS", "Kompatibel jeung dock Chrome OS", "Enable if used alongside Chrome OS dock");
        put("notification_settings",
                "Pengaturan Notifikasi Sistem", "Setélan Béwara Sistem", "System notification settings",
                "Atur pemberitahuan di perangkat", "Atur béwara dina alat", "Manage notification channel options");

        // Recent apps (tb_pref_recent_apps)
        put("enable_recents",
                "Izin Akses Penggunaan", "Idin Aksés Pamakéan", "Enable usage access",
                "Diperlukan agar aplikasi terbaru muncul", "Diperlukeun pikeun aplikasi anyar", "Required for recent apps to appear");
        put("refresh_frequency",
                "Frekuensi Segarkan", "Frékuénsi Nyegerkeun", "Refresh rate",
                null, null, null);
        put("recents_amount",
                "Jumlah Aplikasi Terbaru", "Jumlah Aplikasi Anyar", "Recent apps to display",
                null, null, null);
        put("sort_order",
                "Urutan Tampilan", "Urutan Pintonan", "Sort order",
                null, null, null);
        put("max_num_of_recents",
                "Batas Maksimal Aplikasi", "Wates Maksimal Aplikasi", "Max recent/pinned apps",
                null, null, null);
        put("hide_foreground",
                "Sembunyikan Aplikasi Aktif", "Sumputkeun Aplikasi Aktip", "Hide foreground app icon",
                "Dapat sedikit menurunkan performa", "Bisa rada nurunkeun performa", "May reduce performance");
        put("disable_animations",
                "Peralihan Aplikasi Cepat", "Pindahan Aplikasi Gancang", "Faster app switching",
                "Kurangi jeda animasi berpindah", "Kurangan jeda animasi pindah", "Reduce switching animations");
        put("disable_scrolling_list",
                "Matikan Daftar Gulir", "Pareuman Daptar Geser", "Disable scrolling list",
                "Tampilkan tanpa geser samping", "Témbongkeun tanpa geser gigir", "Show fixed row without scrolling");
        put("full_length",
                "Perlebar Area Kosong", "Légakeun Rohang Kosong", "Expand area with whitespace",
                "Buat dock membentang penuh", "Jieun dock manjang pinuh", "Stretch dock bar across edge");
        put("centered_icons",
                "Pusatkan Ikon Aplikasi", "Tengahkeun Ikon Aplikasi", "Centered app icons",
                "Susun ikon rapi di tengah", "Susun ikon rapih di tengah", "Center icons inside the bar");
        put("sys_tray",
                "Ikon Status & Jam", "Ikon Status & Jam", "Show status icons & clock",
                "Tampil saat posisi horizontal", "Témbong mun posisi horizontal", "Visible when bar is horizontal");
        put("notification_count",
                "Jumlah Notifikasi Status", "Jumlah Béwara Status", "Show notification count",
                "Perlu izin akses notifikasi", "Perlu idin aksés béwara", "Requires notification access");

        // Freeform (tb_pref_freeform_hack)
        put("freeform_hack",
                "Dukungan Jendela Bebas", "Dukungan Jandéla Bébas", "Freeform window support",
                "Fitur eksperimental mirip komputer", "Fitur ékspériméntal kawas komputer", "Experimental floating window mode");
        put("save_window_sizes",
                "Simpan Ukuran Jendela", "Simpen Ukuran Jandéla", "Always save window sizes",
                "Ingat ukuran tiap aplikasi", "Émut ukuran tiap aplikasi", "Remember preset size per app");
        put("force_new_window",
                "Selalu Buka Jendela Baru", "Salawasna Buka Jandéla Anyar", "Always open new windows",
                "Jika aplikasi mendukung multi-jendela", "Mun aplikasi ngarojong multi-jandéla", "If app supports multiple windows");
        put("launch_games_fullscreen",
                "Buka Gim Layar Penuh", "Buka Kaulinan Layar Pinuh", "Launch games fullscreen",
                "Cegah gim terbuka mode jendela kecil", "Cegah kaulinan dibuka leutik", "Keep games out of freeform mode");
        put("floating_orientation",
                "Orientasi Jendela Melayang", "Oriéntasi Jandéla Ngambang", "Floating window orientation",
                "Paksa Potret atau Lanskap tanpa ikut rotasi HP", "Paksa Potrét/Lanskap tanpa rotasi HP", "Force Portrait or Landscape independently");
        put("window_size",
                "Ukuran Jendela Bawaan", "Ukuran Jandéla Awal", "Default window size",
                null, null, null);
        put("window_size_portrait_compact",
                "Potret Kecil (9:16)", "Potrét Leutik (9:16)", "Portrait compact (9:16)",
                null, null, null);
        put("window_size_portrait_large",
                "Potret Besar (9:15)", "Potrét Gedé (9:15)", "Portrait large (9:15)",
                null, null, null);
        put("window_size_landscape_compact",
                "Lanskap Kecil (16:9)", "Lanskap Leutik (16:9)", "Landscape compact (16:9)",
                null, null, null);
        put("window_size_landscape_large",
                "Lanskap Besar (16:10)", "Lanskap Gedé (16:10)", "Landscape large (16:10)",
                null, null, null);
        put("add_shortcut",
                "Tambah Pintasan Beranda", "Tambah Pintasan Layar", "Add home screen shortcut",
                "Pintasan cepat mode jendela bebas", "Pintasan gancang mode bébas", "Quick shortcut for freeform mode");

        // Desktop mode (tb_pref_desktop_mode)
        put("desktop_mode",
                "Mode Desktop", "Mode Desktop", "Desktop mode",
                "Jalankan jendela di layar eksternal", "Jalankeun jandéla di layar éksternal", "Run windowed apps on external display");
        put("set_launcher_default",
                "Jadikan Beranda Utama", "Jieun Layar Utama", "Set as default home app",
                "Wajib agar mode desktop berjalan", "Wajib supaya mode desktop jalan", "Required for desktop mode");
        put("primary_launcher",
                "Peluncur Utama", "Peluncur Utama", "Primary launcher",
                null, null, null);
        put("dim_screen",
                "Redupkan Layar HP", "Redupkeun Layar HP", "Dim phone screen",
                "Hemat baterai saat mode desktop", "Hémat batré mun mode desktop", "Lock & dim screen while active");
        put("desktop_mode_ime_fix",
                "Perbaikan Keyboard Desktop", "Perbaikan Keyboard Desktop", "Input method fix",
                "Atasi tampilan keyboard Android 11+", "Bereskeun tampilan keyboard Android 11+", "Fix IME glitches on Android 11+");
        put("enable_additional_settings",
                "Aktifkan Pengaturan Tambahan", "Aktipkeun Setélan Tambahan", "Enable additional settings",
                "Ketuk untuk info cara mengaktifkan", "Ketok pikeun info cara ngaktipkeun", "Tap for setup instructions");
        put("display_density",
                "Kepadatan Layar (DPI)", "Kapadetan Layar (DPI)", "Display density",
                null, null, null);
        put("auto_hide_navbar_desktop_mode",
                "Sembunyikan Navbar di Desktop", "Sumputkeun Navbar di Desktop", "Hide navbar on desktop",
                "Layar eksternal jadi lebih lega", "Layar éksternal jadi leuwih lega", "Hide system navbar on desktop");

        // Advanced (tb_pref_advanced)
        put("launcher",
                "Ganti Layar Utama", "Ganti Layar Utama", "Replace home screen",
                "Gunakan OrbDock sebagai launcher", "Anggo OrbDock jadi launcher", "Use OrbDock as home replacement");
        put("keyboard_shortcut",
                "Pintasan Papan Ketik", "Pintasan Papan Ketik", "Keyboard shortcuts",
                "Kontrol cepat dengan tombol fisik", "Kontrol gancang ku tombol fisik", "Control OrbDock with hardware keys");
        put("dashboard",
                "Dukungan Widget", "Dukungan Widget", "Enable widget support",
                "Tambah tombol dasbor widget", "Tambah tombol dasbor widget", "Add widgets dashboard button");
        put("dashboard_grid_size",
                "Ukuran Grid Widget", "Ukuran Grid Widget", "Widget dashboard grid size",
                null, null, null);
        put("navigation_bar_buttons",
                "Tombol Navigasi", "Tombol Navigasi", "Navigation bar buttons",
                "Tombol Kembali, Utama & Terbaru", "Tombol Balik, Utama & Anyar", "Back, Home & Recents actions");
        put("tasker_enabled",
                "Integrasi Aplikasi Luar", "Integrasi Aplikasi Luar", "Third-party app integration",
                "Matikan untuk keamanan lebih baik", "Pareuman pikeun kaamanan", "Disable for improved security");
        put("secondscreen",
                "SecondScreen", "SecondScreen", "SecondScreen",
                "Atur resolusi untuk layar eksternal", "Atur résolusi layar éksternal", "Display resolution & density tool");
        put("manage_app_data",
                "Kelola Data Aplikasi", "Kokolakeun Data Aplikasi", "Manage app data",
                "Cadangkan, pulihkan atau reset", "Cadangkeun, balikkeun atawa reset", "Backup, restore or reset data");
        put("clear_pinned_apps",
                "Reset Preferensi Aplikasi", "Reset Preferénsi Aplikasi", "Reset per-app preferences",
                "Hapus daftar semat & blokir", "Pupus daptar pasang & blokir", "Clear pinned, blocked & saved data");
        put("override_freeform_unsupported",
                "Paksa Aktif Mode Bebas", "Paksa Aktip Mode Bébas", "Force-enable freeform settings",
                "Tampilkan menu walau belum didukung", "Témbongkeun menu sanajan teu acan didukung", "Show freeform settings anyway");

        // Manage App Data (tb_pref_manage_app_data)
        put("backup_settings",
                "Cadangkan Pengaturan…", "Cadangkeun Setélan…", "Backup settings to file…",
                null, null, null);
        put("restore_settings",
                "Pulihkan Pengaturan…", "Balikkeun Setélan…", "Restore settings from file…",
                null, null, null);

        // Navigation bar buttons
        put("button_back", "Kembali", "Balik", "Back", null, null, null);
        put("button_home", "Layar Utama", "Layar Utama", "Home", null, null, null);
        put("button_recents", "Aplikasi Terbaru", "Aplikasi Anyar", "Recents", null, null, null);
        put("auto_hide_navbar",
                "Atur Navbar Otomatis", "Atur Navbar Otomatis", "Auto-control navigation bar",
                "Sembunyikan saat OrbDock aktif", "Sumputkeun mun OrbDock aktip", "Hide navbar when OrbDock is active");

        // About
        put("about",
                "Tentang OrbDock", "Ngeunaan OrbDock", "About OrbDock",
                null, null, null);
        put("donate",
                "Dukung Pengembang", "Rojong Pangembang", "Support developer",
                "Dukung pengembangan OrbDock", "Rojong pamekaran OrbDock", "Support OrbDock development");

        // Modular features (tb_pref_modules)
        put("cat_mod_core",
                "Navigasi & Pintasan Cepat", "Navigasi & Pintasan Gancang", "Navigation & quick shortcuts (Core)",
                null, null, null);
        put("cat_mod_system",
                "Kontrol Sistem & Multitasking", "Kontrol Sistem & Multitasking", "System controls & multitasking",
                null, null, null);
        put("cat_mod_monitor",
                "Indikator & Monitoring", "Indikator & Monitoring", "Indicators & monitoring",
                null, null, null);
        put("cat_mod_display",
                "Tampilan, Gestur & Daya", "Pintonan, Gestur & Daya", "Appearance, gestures & power",
                null, null, null);

        put("mod_nav_buttons",
                "Tombol Navigasi Virtual", "Tombol Navigasi Virtual", "Virtual navigation buttons",
                "Back, Home & Recent Apps ramah satu tangan", "Balik, Utama & Anyar hiji leungeun", "Back, Home & Recents for one-handed use");
        put("mod_pinned_dock",
                "Pin Aplikasi Favorit", "Pin Aplikasi Favorit", "Pinned favorite apps dock",
                "Slot 3–5 aplikasi pindah cepat", "Slot 3–5 aplikasi pindah gancang", "3–5 favorite app slots for instant switching");
        put("mod_pinned_count",
                "Jumlah Slot Aplikasi Favorit", "Jumlah Slot Aplikasi Favorit", "Favorite dock slot count",
                null, null, null);
        put("mod_quick_toggles",
                "Kontrol Cepat (Quick Toggles)", "Kontrol Gancang (Quick Toggles)", "One-tap quick toggles",
                "Senter, Screenshot, Kunci Layar & Senyap", "Senter, Screenshot, Konci & Jempling", "Torch, Screenshot, Lock Screen & Mute/DND");
        put("mod_clipboard_notes",
                "Clipboard / Catatan Cepat", "Clipboard / Catetan Gancang", "Clipboard & quick notes popup",
                "Simpan teks sementara & riwayat salin", "Simpen téks & riwayat salinan", "Temporary notes & recent copy-paste history");
        put("open_mod_toggles",
                "Buka Pop-up Kontrol Cepat", "Buka Pop-up Kontrol Gancang", "Open quick toggles popup",
                "Uji Senter, Screenshot, Kunci & DND", "Coba Senter, Screenshot, Konci & DND", "Try Torch, Screenshot, Lock & DND now");
        put("open_mod_clipboard",
                "Buka Clipboard & Catatan", "Buka Clipboard & Catetan", "Open clipboard & notes popup",
                "Kelola catatan cepat & teks tersalin", "Atur catetan & téks nu disalin", "Edit notes & copy history now");

        put("mod_mini_sliders",
                "Slider Volume & Kecerahan", "Slider Volume & Caang", "Mini volume & brightness sliders",
                "Slider kecil hemat ruang saat diketuk", "Slider leutik hémat rohangan", "Compact floating sliders shown only on tap");
        put("mod_media_mini",
                "Indikator Media Mini", "Indikator Media Mini", "Now Playing mini media bar",
                "Play/Pause & Next hanya saat audio aktif", "Play/Pause & Next mun sora muter", "Play/Pause & Next only while audio plays");
        put("mod_split_freeform",
                "Pintasan Split-Screen & Melayang", "Pintasan Split-Screen & Ngambang", "Split-screen & floating window",
                "Belah layar cepat atau buka mengambang", "Beulah layar atawa buka ngambang", "Quick split-screen or freeform multitasking");
        put("mod_custom_action",
                "Trigger Otomatisasi (Custom)", "Trigger Otomatisasi (Custom)", "Custom action trigger slot",
                "Picu intent aplikasi, Bluetooth, Wi-Fi", "Picu aplikasi, Bluetooth, Wi-Fi", "Programmable button for app or system toggle");
        put("mod_custom_action_type",
                "Jenis Aksi Khusus", "Jenis Aksi Husus", "Custom action type",
                null, null, null);
        put("mod_custom_action_pkg",
                "Pilih Aplikasi Target", "Pilih Aplikasi Targét", "Target app for custom trigger",
                null, null, null);
        put("open_mod_sliders",
                "Buka Slider Volume & Kecerahan", "Buka Slider Volume & Caang", "Open volume & brightness popup",
                "Atur suara & cahaya layar cepat", "Atur sora & caang layar gancang", "Adjust media volume & brightness now");

        put("mod_sys_indicators",
                "Indikator Sistem Ringan", "Indikator Sistem Hampang", "Lightweight system indicators",
                "Baterai %, jam & kecepatan internet", "Batré %, jam & kecepatan internét", "Compact battery %, clock & live net speed");
        put("mod_debug_panel",
                "Panel Debug Mini", "Panel Debug Mini", "Toggleable mini debug panel",
                "RAM, suhu baterai & status service", "RAM, suhu batré & status service", "Real-time RAM, battery temp & service check");
        put("open_mod_debug",
                "Buka Panel Debug Mini", "Buka Panel Debug Mini", "Open mini debug monitor",
                "Lihat penggunaan RAM & suhu real-time", "Tingali RAM & suhu ayeuna", "Inspect RAM, temp, net speed & service");

        put("mod_glass_ui",
                "Glass UI / Transparansi Adaptif", "Glass UI / Transparansi Adaptif", "Glass UI / adaptive transparency",
                "Kaca gelap & opacity menyesuaikan layar", "Kaca poék & opacity adaptif", "Adaptive obsidian glass opacity & tint");
        put("mod_glass_opacity",
                "Tingkat Opacity Kaca", "Tingkat Opacity Kaca", "Glass opacity level",
                null, null, null);
        put("mod_smart_autohide",
                "Auto-Hide / Transparansi Pintar", "Auto-Hide / Transparansi Pinter", "Smart auto-hide & dim",
                "Menipis di layar penuh, gim & video", "Ipis otomatis mun layar pinuh/gim", "Dim subtly during landscape games or video");
        put("mod_gestures",
                "Gestur Geser di Orb", "Gestur Gésér di Orb", "Swipe gestures on floating orb",
                "Geser atas: laci; kiri/kanan: volume", "Gésér luhur: laci; gigir: volume", "Swipe up: drawer; swipe side: volume");
        put("mod_position_lock",
                "Pengunci Posisi (Position Lock)", "Konci Posisi (Position Lock)", "Position & accidental drag lock",
                "Cegah orb tergeser saat mengetik/gim", "Cegah orb kagésér mun ngetik/maén", "Prevent accidental dragging while gaming");
        put("mod_extreme_saver",
                "Mode Hemat Daya Ekstrem", "Mode Hémat Daya Ékstrim", "Extreme power saver (< 20%)",
                "Hentikan indikator & animasi di bawah 20%", "Pareuman indikator & animasi < 20%", "Pause live polling & spin when battery ≤ 20%");
    }

    private LanguageHelper() {}

    private static void put(String key, String titleId, String titleSu, String titleEn,
                            String sumId, String sumSu, String sumEn) {
        TextPair title = new TextPair(titleId, titleSu, titleEn);
        TextPair summary = sumEn != null ? new TextPair(sumId, sumSu, sumEn) : null;
        PREF_MAP.put(key, new PrefText(title, summary));
    }

    public static String getMode(Context context) {
        if(context == null) return LANG_ID_EN;
        try {
            SharedPreferences pref = U.getSharedPreferences(context);
            String mode = pref.getString(Constants.PREF_APP_LANGUAGE, LANG_ID_EN);
            if(LANG_ID.equals(mode) || LANG_SU.equals(mode)
                    || LANG_ID_EN.equals(mode) || LANG_SU_EN.equals(mode) || LANG_EN.equals(mode)) {
                return mode;
            }
        } catch (Exception ignored) {}
        return LANG_ID_EN;
    }

    public static boolean isIndonesian(String mode) {
        return LANG_ID.equals(mode) || LANG_ID_EN.equals(mode);
    }

    public static boolean isSundanese(String mode) {
        return LANG_SU.equals(mode) || LANG_SU_EN.equals(mode);
    }

    public static boolean isEnglish(String mode) {
        return LANG_EN.equals(mode);
    }

    public static boolean hasSubEnglish(String mode) {
        return LANG_ID_EN.equals(mode) || LANG_SU_EN.equals(mode);
    }

    public static boolean isSubEnglishEnabled(Context context) {
        return hasSubEnglish(getMode(context));
    }

    public static String getBaseLanguage(Context context) {
        String mode = getMode(context);
        if(isSundanese(mode)) return LANG_SU;
        if(isEnglish(mode)) return LANG_EN;
        return LANG_ID;
    }

    public static void setMode(Context context, String mode) {
        SharedPreferences pref = U.getSharedPreferences(context);
        SharedPreferences.Editor ed = pref.edit().putString(Constants.PREF_APP_LANGUAGE, mode);
        if(LANG_ID.equals(mode) || LANG_SU.equals(mode)) {
            ed.putBoolean(Constants.PREF_SUB_EN_ENABLED, false);
        } else if(LANG_ID_EN.equals(mode) || LANG_SU_EN.equals(mode)) {
            ed.putBoolean(Constants.PREF_SUB_EN_ENABLED, true);
        }
        ed.apply();
    }

    public static void setBaseLanguage(Context context, String baseLang) {
        SharedPreferences pref = U.getSharedPreferences(context);
        boolean subEn = pref.getBoolean(Constants.PREF_SUB_EN_ENABLED, true);
        if(LANG_EN.equals(baseLang)) {
            pref.edit().putString(Constants.PREF_APP_LANGUAGE, LANG_EN).apply();
        } else if(LANG_SU.equals(baseLang)) {
            pref.edit().putString(Constants.PREF_APP_LANGUAGE, subEn ? LANG_SU_EN : LANG_SU).apply();
        } else {
            pref.edit().putString(Constants.PREF_APP_LANGUAGE, subEn ? LANG_ID_EN : LANG_ID).apply();
        }
    }

    public static void setSubEnglishEnabled(Context context, boolean enabled) {
        SharedPreferences pref = U.getSharedPreferences(context);
        String base = getBaseLanguage(context);
        String nextMode;
        if(LANG_SU.equals(base)) {
            nextMode = enabled ? LANG_SU_EN : LANG_SU;
        } else if(LANG_ID.equals(base)) {
            nextMode = enabled ? LANG_ID_EN : LANG_ID;
        } else {
            nextMode = enabled ? LANG_ID_EN : LANG_EN;
        }
        pref.edit()
                .putBoolean(Constants.PREF_SUB_EN_ENABLED, enabled)
                .putString(Constants.PREF_APP_LANGUAGE, nextMode)
                .apply();
    }

    public static Locale getLocale(Context context) {
        String mode = getMode(context);
        if(isSundanese(mode)) {
            return new Locale("su", "ID");
        }
        if(isIndonesian(mode)) {
            return new Locale("in", "ID");
        }
        return Locale.ENGLISH;
    }

    public static Context wrapContext(Context base) {
        if(base == null) return null;
        Locale locale = getLocale(base);
        Locale.setDefault(locale);
        Resources res = base.getResources();
        Configuration config = new Configuration(res.getConfiguration());
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocale(locale);
            config.setLayoutDirection(locale);
            return base.createConfigurationContext(config);
        } else {
            config.locale = locale;
            res.updateConfiguration(config, res.getDisplayMetrics());
            return base;
        }
    }

    @SuppressWarnings("deprecation")
    public static void applyLocaleToResources(Context context) {
        if(context == null) return;
        Locale locale = getLocale(context);
        Locale.setDefault(locale);
        Resources res = context.getResources();
        Configuration config = new Configuration(res.getConfiguration());
        config.setLocale(locale);
        config.setLayoutDirection(locale);
        res.updateConfiguration(config, res.getDisplayMetrics());
    }

    public static CharSequence formatBilingual(Context context, String idText, String suText, String enText, boolean onDark) {
        String mode = getMode(context);
        if(LANG_EN.equals(mode)) {
            return enText;
        }
        String primary = isSundanese(mode) ? suText : idText;
        if(!hasSubEnglish(mode)) {
            return primary;
        }
        float scale = FontSizeHelper.getEnglishSubScale(context);
        return buildTwoLineSpan(primary, enText, scale, onDark ? SUB_COLOR_DARK : SUB_COLOR_LIGHT);
    }

    public static CharSequence formatBilingual(Context context, TextPair pair, boolean onDark) {
        return formatBilingual(context, pair.id, pair.su, pair.en, onDark);
    }

    public static CharSequence formatChip(Context context, String idText, String suText, String enText, boolean active) {
        String mode = getMode(context);
        if(LANG_EN.equals(mode)) {
            return enText;
        }
        String primary = isSundanese(mode) ? suText : idText;
        if(!hasSubEnglish(mode)) {
            return primary;
        }
        int subColor = active ? SUB_COLOR_ACTIVE_CHIP : SUB_COLOR_DARK;
        float scale = Math.min(0.95f, FontSizeHelper.getEnglishSubScale(context) + 0.04f);
        return buildTwoLineSpan(primary, enText, scale, subColor);
    }

    public static CharSequence formatInline(Context context, String idText, String suText, String enText, boolean onDark) {
        String mode = getMode(context);
        if(LANG_EN.equals(mode)) {
            return enText;
        }
        String primary = isSundanese(mode) ? suText : idText;
        if(!hasSubEnglish(mode)) {
            return primary;
        }
        float scale = FontSizeHelper.getEnglishSubScale(context);
        SpannableStringBuilder sb = new SpannableStringBuilder(primary);
        int start = sb.length();
        sb.append("  ").append(enText);
        sb.setSpan(new RelativeSizeSpan(scale), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.setSpan(new ForegroundColorSpan(onDark ? SUB_COLOR_DARK : SUB_COLOR_LIGHT), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return sb;
    }

    public static CharSequence formatCustomSub(String primaryText, String smallSubText, float scale, int subColor) {
        return buildTwoLineSpan(primaryText, smallSubText, scale, subColor);
    }

    private static CharSequence buildTwoLineSpan(String primary, String sub, float scale, int subColor) {
        SpannableStringBuilder sb = new SpannableStringBuilder(primary);
        sb.append('\n');
        int start = sb.length();
        sb.append(sub);
        sb.setSpan(new RelativeSizeSpan(scale), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.setSpan(new ForegroundColorSpan(subColor), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return sb;
    }

    public static void applyBilingualToPreferenceScreen(Context context, PreferenceScreen screen) {
        if(context == null || screen == null) return;
        boolean onDark = U.isDarkTheme(context);
        String mode = getMode(context);
        applyGroup(context, screen, onDark, mode);
    }

    private static void applyGroup(Context context, PreferenceGroup group, boolean onDark, String mode) {
        for(int i = 0; i < group.getPreferenceCount(); i++) {
            Preference pref = group.getPreference(i);
            String key = pref.getKey();
            if(key != null && PREF_MAP.containsKey(key)) {
                PrefText pt = PREF_MAP.get(key);
                if(pt != null) {
                    pref.setTitle(formatBilingual(context, pt.title, onDark));
                    if(Constants.PREF_FONT_SIZES_STUDIO.equals(key)) {
                        String live = FontSizeHelper.getSummaryText(context);
                        String sub = LANG_EN.equals(mode) ? "Tap to customize each text size"
                                : (isSundanese(mode) ? "Ketok pikeun ngatur masing-masing" : "Ketuk untuk atur masing-masing");
                        pref.setSummary(hasSubEnglish(mode) || LANG_EN.equals(mode)
                                ? buildTwoLineSpan(live, hasSubEnglish(mode) ? "Tap to customize each text size" : sub,
                                        FontSizeHelper.getEnglishSubScale(context), onDark ? SUB_COLOR_DARK : SUB_COLOR_LIGHT)
                                : live + " • " + sub);
                    } else if(Constants.PREF_PREF_SCREEN_MODULES.equals(key)) {
                        int active = ModularToolsHelper.countActiveModules(context);
                        String primary = LANG_EN.equals(mode) ? (active + "/15 modules active")
                                : (isSundanese(mode) ? (active + "/15 modul aktip • Atur tiap fitur")
                                : (active + "/15 modul aktif • Atur tiap fitur"));
                        pref.setSummary(hasSubEnglish(mode)
                                ? buildTwoLineSpan(primary, "Toggle Core, Multitasking, Monitor & Power Saver",
                                        FontSizeHelper.getEnglishSubScale(context), onDark ? SUB_COLOR_DARK : SUB_COLOR_LIGHT)
                                : primary);
                    } else if(Constants.PREF_MOD_PINNED_COUNT.equals(key)) {
                        int slots = ModularToolsHelper.getPinnedDockCount(context);
                        String primary = slots + (LANG_EN.equals(mode) ? " apps" : " aplikasi");
                        pref.setSummary(hasSubEnglish(mode)
                                ? buildTwoLineSpan(primary, "Favorite dock slots",
                                        FontSizeHelper.getEnglishSubScale(context), onDark ? SUB_COLOR_DARK : SUB_COLOR_LIGHT)
                                : primary);
                    } else if(Constants.PREF_MOD_GLASS_OPACITY.equals(key)) {
                        int pct = ModularToolsHelper.getGlassOpacityPct(context);
                        pref.setSummary(hasSubEnglish(mode)
                                ? buildTwoLineSpan(pct + "%", "Tap to adjust glass opacity (30%–100%)",
                                        FontSizeHelper.getEnglishSubScale(context), onDark ? SUB_COLOR_DARK : SUB_COLOR_LIGHT)
                                : pct + "%");
                    } else if(Constants.PREF_FLOATING_ORIENTATION.equals(key)) {
                        String orient = U.getSharedPreferences(context).getString(Constants.PREF_FLOATING_ORIENTATION, "auto");
                        String label;
                        if("portrait".equals(orient)) {
                            label = LANG_EN.equals(mode) ? "Always Portrait" : (isSundanese(mode) ? "Salawasna Potrét" : "Selalu Potret");
                        } else if("landscape".equals(orient)) {
                            label = LANG_EN.equals(mode) ? "Always Landscape" : (isSundanese(mode) ? "Salawasna Lanskap" : "Selalu Lanskap");
                        } else {
                            label = LANG_EN.equals(mode) ? "Auto (match app)" : (isSundanese(mode) ? "Otomatis (luyu aplikasi)" : "Otomatis (sesuai aplikasi)");
                        }
                        pref.setSummary(hasSubEnglish(mode)
                                ? buildTwoLineSpan(label, "Independent of device rotation",
                                        FontSizeHelper.getEnglishSubScale(context), onDark ? SUB_COLOR_DARK : SUB_COLOR_LIGHT)
                                : label);
                    } else if(Constants.PREF_MOD_CUSTOM_ACTION_PKG.equals(key)) {
                        String label = ModularToolsHelper.getCustomActionLabel(context);
                        pref.setSummary(hasSubEnglish(mode)
                                ? buildTwoLineSpan(label, "Tap to select target app",
                                        FontSizeHelper.getEnglishSubScale(context), onDark ? SUB_COLOR_DARK : SUB_COLOR_LIGHT)
                                : label);
                    } else if(pt.summary != null) {
                        pref.setSummary(formatBilingual(context, pt.summary, onDark));
                    } else if(hasSubEnglish(mode)) {
                        CharSequence existing = pref.getSummary();
                        if(existing != null && existing.length() > 0 && existing.toString().indexOf('\n') == -1) {
                            String raw = existing.toString();
                            String label = isSundanese(mode) ? "Pilihan ayeuna" : "Saat ini";
                            pref.setSummary(buildTwoLineSpan(raw, label, 0.72f, onDark ? SUB_COLOR_DARK : SUB_COLOR_LIGHT));
                        }
                    }
                }
            }
            if(pref instanceof PreferenceGroup) {
                applyGroup(context, (PreferenceGroup) pref, onDark, mode);
            }
        }
    }

    public static CharSequence getAboutSummary(Context context, int year) {
        String mode = getMode(context);
        if(LANG_EN.equals(mode)) {
            return "Floating Assistive Launcher & Trilingual Studio\n© " + year + " OrbDock";
        }
        String primary = isSundanese(mode)
                ? "Peluncur Ngambang & Studio Tilu Basa\n© " + year + " OrbDock"
                : "Peluncur Mengambang & Studio Tiga Bahasa\n© " + year + " OrbDock";
        if(!hasSubEnglish(mode)) {
            return primary;
        }
        String sub = "Floating Assistive Launcher & Trilingual Studio";
        float scale = FontSizeHelper.getEnglishSubScale(context);
        return buildTwoLineSpan(primary, sub, scale, U.isDarkTheme(context) ? SUB_COLOR_DARK : SUB_COLOR_LIGHT);
    }

    public static CharSequence getVocabChipText(Context context, VocabEntry entry) {
        String mode = getMode(context);
        float subScale = FontSizeHelper.getEnglishSubScale(context);
        if(LANG_EN.equals(mode)) {
            return buildTwoLineSpan(entry.en, "ID: " + entry.id + " • SU: " + entry.su, Math.min(0.95f, subScale + 0.03f), SUB_COLOR_DARK);
        }
        String primary = isSundanese(mode) ? entry.su : entry.id;
        String tip = isSundanese(mode) ? entry.tipSu : entry.tipId;
        SpannableStringBuilder sb = new SpannableStringBuilder(primary);
        sb.append("  ");
        int enStart = sb.length();
        sb.append(entry.en);
        sb.setSpan(new RelativeSizeSpan(Math.min(0.95f, subScale + 0.08f)), enStart, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.setSpan(new ForegroundColorSpan(SUB_COLOR_DARK), enStart, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        sb.append('\n');
        int tipStart = sb.length();
        sb.append(tip);
        sb.setSpan(new RelativeSizeSpan(Math.min(0.95f, subScale + 0.04f)), tipStart, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.setSpan(new ForegroundColorSpan(0xFF94A3B8), tipStart, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return sb;
    }

    public static String getActionLabel(Context context, String actionKey) {
        String mode = getMode(context);
        boolean su = isSundanese(mode);
        boolean id = isIndonesian(mode);
        boolean enSub = hasSubEnglish(mode);
        switch(actionKey) {
            case "orb":
                if(su) return enSub ? "Tombol aplikasi ngambang (Floating orb)" : "Tombol aplikasi ngambang";
                if(id) return enSub ? "Tombol aplikasi mengambang (Floating orb)" : "Tombol aplikasi mengambang";
                return "Floating apps button, tap to expand or drag to move";
            case "all_apps":
                if(su) return enSub ? "Sadaya Aplikasi (All apps)" : "Sadaya Aplikasi";
                if(id) return enSub ? "Semua Aplikasi (All apps)" : "Semua Aplikasi";
                return "All apps";
            case "home":
                if(LANG_EN.equals(mode)) return "Home";
                if(su) return enSub ? "Layar Utama (Home)" : "Layar Utama";
                return enSub ? "Layar Utama (Home)" : "Layar Utama";
            case "back":
                if(su) return enSub ? "Balik (Back)" : "Balik";
                if(id) return enSub ? "Kembali (Back)" : "Kembali";
                return "Back";
            case "recents":
                if(su) return enSub ? "Aplikasi Anyar (Recents)" : "Aplikasi Anyar";
                if(id) return enSub ? "Aplikasi Terbaru (Recents)" : "Aplikasi Terbaru";
                return "Recent apps";
            case "dashboard":
                if(LANG_EN.equals(mode)) return "Widgets dashboard";
                return enSub ? "Dasbor Widget (Widgets)" : "Dasbor Widget";
            case "notifications":
                if(su) return enSub ? "Béwara (Notifications)" : "Béwara";
                if(id) return enSub ? "Pemberitahuan (Notifications)" : "Pemberitahuan";
                return "Notifications";
            case "settings":
                if(su) return enSub ? "Setélan OrbDock (Settings)" : "Setélan OrbDock";
                if(id) return enSub ? "Pengaturan OrbDock (Settings)" : "Pengaturan OrbDock";
                return "OrbDock settings";
            case "toggles":
                if(LANG_EN.equals(mode)) return "Quick toggles";
                if(su) return enSub ? "Kontrol Gancang (Quick toggles)" : "Kontrol Gancang";
                return enSub ? "Kontrol Cepat (Quick toggles)" : "Kontrol Cepat";
            case "clipboard":
                if(LANG_EN.equals(mode)) return "Clipboard & notes";
                if(su) return enSub ? "Clipboard & Catetan (Notes)" : "Clipboard & Catetan";
                return enSub ? "Clipboard & Catatan (Notes)" : "Clipboard & Catatan";
            case "sliders":
                if(LANG_EN.equals(mode)) return "Volume & brightness";
                if(su) return enSub ? "Volume & Caang (Sliders)" : "Volume & Caang";
                return enSub ? "Volume & Kecerahan (Sliders)" : "Volume & Kecerahan";
            case "media_play":
                return "Play / Pause";
            case "media_next":
                return LANG_EN.equals(mode) ? "Next track" : (su ? "Lagu Salajengna" : "Lagu Berikutnya");
            case "split":
                return LANG_EN.equals(mode) ? "Split-Screen" : (su ? "Beulah Layar" : "Layar Terpisah");
            case "custom_action":
                if(LANG_EN.equals(mode)) return "Custom action";
                if(su) return enSub ? "Aksi Husus (Custom action)" : "Aksi Husus";
                return enSub ? "Aksi Khusus (Custom action)" : "Aksi Khusus";
            case "debug":
                if(LANG_EN.equals(mode)) return "Mini debug monitor";
                return enSub ? "Panel Debug Mini (Monitor)" : "Panel Debug Mini";
            default:
                return actionKey;
        }
    }

    public static CharSequence getSectionTitle(Context context, String sectionKey) {
        if(PREF_MAP.containsKey(sectionKey)) {
            PrefText pt = PREF_MAP.get(sectionKey);
            if(pt != null) {
                return formatInline(context, pt.title.id, pt.title.su, pt.title.en, true);
            }
        }
        return "OrbDock";
    }
}
