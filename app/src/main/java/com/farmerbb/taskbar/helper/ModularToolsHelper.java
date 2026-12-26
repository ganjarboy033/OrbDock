package com.farmerbb.taskbar.helper;

import android.accessibilityservice.AccessibilityService;
import android.app.ActivityManager;
import android.app.NotificationManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.media.AudioManager;
import android.net.TrafficStats;
import android.os.BatteryManager;
import android.os.Build;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.KeyEvent;
import android.widget.Toast;

import com.farmerbb.taskbar.activity.ModularPopupActivity;
import com.farmerbb.taskbar.service.NotificationService;
import com.farmerbb.taskbar.service.TaskbarService;
import com.farmerbb.taskbar.util.U;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static com.farmerbb.taskbar.util.Constants.*;

/**
 * Encapsulates real Android SDK actions and state monitoring for OrbDock's
 * toggleable modular features: quick toggles, clipboard/notes, volume/brightness,
 * media controls, split-screen, custom actions, indicators, and power saver.
 */
public final class ModularToolsHelper {

    public static final String TAB_CLIPBOARD = "clipboard";
    public static final String TAB_SLIDERS = "sliders";
    public static final String TAB_DEBUG = "debug";
    public static final String TAB_TOGGLES = "toggles";

    private static boolean torchOn = false;
    private static long lastRxBytes = -1L;
    private static long lastRxTimeMs = -1L;

    private ModularToolsHelper() {}

    public static boolean isModuleEnabled(Context context, String key, boolean defaultVal) {
        return U.getSharedPreferences(context).getBoolean(key, defaultVal);
    }

    public static int getPinnedDockCount(Context context) {
        int val = U.getSharedPreferences(context).getInt(PREF_MOD_PINNED_COUNT, 4);
        return Math.max(3, Math.min(5, val));
    }

    public static int getGlassOpacityPct(Context context) {
        int val = U.getSharedPreferences(context).getInt(PREF_MOD_GLASS_OPACITY, 86);
        return Math.max(30, Math.min(100, val));
    }

    public static int getGlassAlpha(Context context) {
        if(!isModuleEnabled(context, PREF_MOD_GLASS_UI, true)) {
            return 245;
        }
        return Math.round(getGlassOpacityPct(context) * 2.55f);
    }

    public static int countActiveModules(Context context) {
        String[] keys = new String[] {
                PREF_MOD_NAV_BUTTONS, PREF_MOD_PINNED_DOCK, PREF_MOD_QUICK_TOGGLES,
                PREF_MOD_CLIPBOARD_NOTES, PREF_MOD_MINI_SLIDERS, PREF_MOD_MEDIA_MINI,
                PREF_MOD_SPLIT_FREEFORM, PREF_MOD_CUSTOM_ACTION, PREF_MOD_SYS_INDICATORS,
                PREF_MOD_DEBUG_PANEL, PREF_MOD_GLASS_UI, PREF_MOD_SMART_AUTOHIDE,
                PREF_MOD_GESTURES, PREF_MOD_POSITION_LOCK, PREF_MOD_EXTREME_SAVER
        };
        int count = 0;
        SharedPreferences pref = U.getSharedPreferences(context);
        for(String k : keys) {
            boolean def = !PREF_MOD_POSITION_LOCK.equals(k);
            if(pref.getBoolean(k, def)) count++;
        }
        return count;
    }

    public static void openPopup(Context context, String tab) {
        Intent intent = new Intent(context, ModularPopupActivity.class);
        intent.putExtra("tab", tab);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        try {
            context.startActivity(intent);
        } catch (Exception ignored) {}
    }

    public static void toggleTorch(Context context) {
        if(Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            SolutionHelper.showIssue(context, SolutionHelper.ISSUE_TORCH_ERROR, "Butuh Android 6+");
            return;
        }
        try {
            CameraManager cm = (CameraManager) context.getSystemService(Context.CAMERA_SERVICE);
            if(cm == null) {
                SolutionHelper.showIssue(context, SolutionHelper.ISSUE_TORCH_ERROR);
                return;
            }
            for(String id : cm.getCameraIdList()) {
                CameraCharacteristics cc = cm.getCameraCharacteristics(id);
                Boolean hasFlash = cc.get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                Integer lensFacing = cc.get(CameraCharacteristics.LENS_FACING);
                if(Boolean.TRUE.equals(hasFlash) && lensFacing != null
                        && lensFacing == CameraCharacteristics.LENS_FACING_BACK) {
                    torchOn = !torchOn;
                    cm.setTorchMode(id, torchOn);
                    showMiniToast(context, torchOn ? "Senter AKTIF • Torch ON" : "Senter MATI • Torch OFF");
                    return;
                }
            }
            SolutionHelper.showIssue(context, SolutionHelper.ISSUE_TORCH_ERROR, "Flash tidak terdeteksi");
        } catch (Exception e) {
            SolutionHelper.showIssue(context, SolutionHelper.ISSUE_TORCH_ERROR, e.getMessage());
        }
    }

    public static void takeScreenshot(Context context) {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            U.sendAccessibilityAction(context, AccessibilityService.GLOBAL_ACTION_TAKE_SCREENSHOT);
        } else {
            SolutionHelper.showIssue(context, SolutionHelper.ISSUE_ACTION_FAILED, "Screenshot butuh Android 9+");
        }
    }

    public static void lockScreen(Context context) {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            U.sendAccessibilityAction(context, AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN);
        } else {
            SolutionHelper.showIssue(context, SolutionHelper.ISSUE_ACTION_FAILED, "Kunci layar butuh Android 9+");
        }
    }

    public static void toggleSplitScreen(Context context) {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            U.sendAccessibilityAction(context, AccessibilityService.GLOBAL_ACTION_TOGGLE_SPLIT_SCREEN);
        } else {
            SolutionHelper.showIssue(context, SolutionHelper.ISSUE_ACTION_FAILED, "Split-screen butuh Android 7+");
        }
    }

    public static void toggleMuteDnd(Context context) {
        try {
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if(am == null) return;

            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && nm != null && !nm.isNotificationPolicyAccessGranted()) {
                SolutionHelper.showIssue(context, SolutionHelper.ISSUE_DND_PERMISSION);
                return;
            }

            if(am.getRingerMode() == AudioManager.RINGER_MODE_NORMAL) {
                am.setRingerMode(AudioManager.RINGER_MODE_SILENT);
                showMiniToast(context, "Mode Senyap AKTIF • Mute ON");
            } else {
                am.setRingerMode(AudioManager.RINGER_MODE_NORMAL);
                showMiniToast(context, "Mode Normal • Sound ON");
            }
        } catch (Exception e) {
            SolutionHelper.showIssue(context, SolutionHelper.ISSUE_DND_PERMISSION);
        }
    }

    public static boolean isMusicActive(Context context) {
        try {
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            return am != null && am.isMusicActive();
        } catch (Exception e) {
            return false;
        }
    }

    public static void sendMediaKey(Context context, int keyCode) {
        try {
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if(am == null) return;
            long eventTime = SystemClock.uptimeMillis();
            am.dispatchMediaKeyEvent(new KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, keyCode, 0));
            am.dispatchMediaKeyEvent(new KeyEvent(eventTime, eventTime, KeyEvent.ACTION_UP, keyCode, 0));
        } catch (Exception ignored) {}
    }

    public static void adjustMediaVolume(Context context, int delta) {
        try {
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if(am == null) return;
            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
            int next = Math.max(0, Math.min(max, cur + delta));
            am.setStreamVolume(AudioManager.STREAM_MUSIC, next, 0);
        } catch (Exception ignored) {}
    }

    public static void triggerCustomAction(Context context) {
        SharedPreferences pref = U.getSharedPreferences(context);
        String type = pref.getString(PREF_MOD_CUSTOM_ACTION_TYPE, "bluetooth");
        try {
            switch(type) {
                case "wifi": {
                    Intent i = new Intent(Settings.ACTION_WIFI_SETTINGS);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(i);
                    break;
                }
                case "torch":
                    toggleTorch(context);
                    break;
                case "dnd":
                    toggleMuteDnd(context);
                    break;
                case "settings": {
                    Intent i = new Intent(Settings.ACTION_SETTINGS);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(i);
                    break;
                }
                case "custom_app": {
                    String pkg = pref.getString(PREF_MOD_CUSTOM_ACTION_PKG, "");
                    if(!pkg.isEmpty()) {
                        Intent launch = context.getPackageManager().getLaunchIntentForPackage(pkg);
                        if(launch != null) {
                            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            context.startActivity(launch);
                            return;
                        }
                    }
                    SolutionHelper.showIssue(context, SolutionHelper.ISSUE_CUSTOM_ACTION_UNSET);
                    break;
                }
                case "bluetooth":
                default: {
                    Intent i = new Intent(Settings.ACTION_BLUETOOTH_SETTINGS);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(i);
                    break;
                }
            }
        } catch (Exception e) {
            SolutionHelper.showIssue(context, SolutionHelper.ISSUE_CUSTOM_ACTION_UNSET);
        }
    }

    public static int getBatteryPercent(Context context) {
        try {
            Intent status = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if(status == null) return -1;
            int level = status.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = status.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            if(level < 0 || scale <= 0) return -1;
            return Math.round(level * 100f / scale);
        } catch (Exception e) {
            return -1;
        }
    }

    public static float getBatteryTempC(Context context) {
        try {
            Intent status = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if(status == null) return 0f;
            int tempTenths = status.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
            return tempTenths / 10f;
        } catch (Exception e) {
            return 0f;
        }
    }

    public static boolean isLowBatteryExtremeSaver(Context context) {
        if(!isModuleEnabled(context, PREF_MOD_EXTREME_SAVER, true)) return false;
        int pct = getBatteryPercent(context);
        return pct >= 0 && pct <= 20;
    }

    public static long[] getRamUsedAndTotalMb(Context context) {
        try {
            ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            if(am == null) return new long[]{0, 0};
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(mi);
            long totalMb = mi.totalMem / (1024L * 1024L);
            long availMb = mi.availMem / (1024L * 1024L);
            return new long[]{Math.max(0, totalMb - availMb), totalMb};
        } catch (Exception e) {
            return new long[]{0, 0};
        }
    }

    public static String getNetworkSpeedText() {
        long now = SystemClock.elapsedRealtime();
        long rx = TrafficStats.getTotalRxBytes();
        if(rx == TrafficStats.UNSUPPORTED) return "0B/s";
        if(lastRxBytes < 0 || lastRxTimeMs < 0 || now <= lastRxTimeMs) {
            lastRxBytes = rx;
            lastRxTimeMs = now;
            return "0K/s";
        }
        long diffBytes = Math.max(0, rx - lastRxBytes);
        long diffMs = now - lastRxTimeMs;
        lastRxBytes = rx;
        lastRxTimeMs = now;

        float kbps = (diffBytes / 1024f) / (diffMs / 1000f);
        if(kbps >= 1024f) {
            return String.format(Locale.US, "%.1fM/s", kbps / 1024f);
        }
        return String.format(Locale.US, "%.0fK/s", kbps);
    }

    public static boolean isOrbServiceRunning(Context context) {
        return U.isServiceRunning(context, TaskbarService.class)
                || U.isServiceRunning(context, NotificationService.class);
    }

    public static String getQuickNote(Context context) {
        return U.getSharedPreferences(context).getString(PREF_QUICK_NOTES_TEXT, "");
    }

    public static void saveQuickNote(Context context, String text) {
        U.getSharedPreferences(context).edit().putString(PREF_QUICK_NOTES_TEXT, text == null ? "" : text).apply();
    }

    public static void captureClipboardHistory(Context context) {
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if(cm == null || !cm.hasPrimaryClip()) return;
            ClipData clip = cm.getPrimaryClip();
            if(clip == null || clip.getItemCount() == 0) return;
            CharSequence cs = clip.getItemAt(0).coerceToText(context);
            if(cs == null) return;
            String text = cs.toString().trim();
            if(text.isEmpty()) return;
            if(text.length() > 300) text = text.substring(0, 300);

            List<String> list = getClipboardHistory(context);
            list.remove(text);
            list.add(0, text);
            while(list.size() > 6) list.remove(list.size() - 1);

            JSONArray arr = new JSONArray();
            for(String s : list) arr.put(s);
            U.getSharedPreferences(context).edit().putString(PREF_CLIPBOARD_HISTORY, arr.toString()).apply();
        } catch (Exception ignored) {}
    }

    public static List<String> getClipboardHistory(Context context) {
        List<String> result = new ArrayList<>();
        String raw = U.getSharedPreferences(context).getString(PREF_CLIPBOARD_HISTORY, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for(int i = 0; i < arr.length(); i++) {
                String s = arr.optString(i, "");
                if(!s.isEmpty()) result.add(s);
            }
        } catch (Exception ignored) {}
        return result;
    }

    public static void copyToClipboard(Context context, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if(cm == null) return;
            cm.setPrimaryClip(ClipData.newPlainText("OrbDock", text));
            showMiniToast(context, "Disalin • Copied!");
        } catch (Exception ignored) {}
    }

    public static String getCustomActionLabel(Context context) {
        String type = U.getSharedPreferences(context).getString(PREF_MOD_CUSTOM_ACTION_TYPE, "bluetooth");
        switch(type) {
            case "wifi": return "Wi-Fi";
            case "torch": return "Senter / Torch";
            case "dnd": return "Senyap / DND";
            case "settings": return "Pengaturan Sistem";
            case "custom_app": {
                String pkg = U.getSharedPreferences(context).getString(PREF_MOD_CUSTOM_ACTION_PKG, "");
                return pkg.isEmpty() ? "Aplikasi Pilihan (Belum dipilih)" : pkg;
            }
            case "bluetooth":
            default: return "Bluetooth";
        }
    }

    public static void showMiniToast(Context context, String msg) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
    }
}
