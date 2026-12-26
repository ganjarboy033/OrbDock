package com.farmerbb.taskbar.helper;

import android.content.Context;
import android.content.Intent;

import com.farmerbb.taskbar.activity.SolutionDialogActivity;

/**
 * Central error-and-solution dispatcher. Instead of showing dead-end Toasts when
 * a permission, system capability, or configuration fails, OrbDock launches a rich
 * interactive Solution Dialog with clear steps and one-tap fix buttons.
 */
public final class SolutionHelper {

    public static final String EXTRA_ISSUE_CODE = "issue_code";
    public static final String EXTRA_CUSTOM_TITLE = "custom_title";
    public static final String EXTRA_CUSTOM_MESSAGE = "custom_message";
    public static final String EXTRA_DETAIL = "detail";

    public static final String ISSUE_DND_PERMISSION = "dnd_permission";
    public static final String ISSUE_FREEFORM_REQUIRED = "freeform_required";
    public static final String ISSUE_WINDOW_BOUNDS_OEM = "window_bounds_oem";
    public static final String ISSUE_ACCESSIBILITY = "accessibility_required";
    public static final String ISSUE_ACTION_FAILED = "action_failed";
    public static final String ISSUE_TORCH_ERROR = "torch_error";
    public static final String ISSUE_WRITE_SETTINGS = "write_settings";
    public static final String ISSUE_CUSTOM_ACTION_UNSET = "custom_action_unset";
    public static final String ISSUE_DESKTOP_HOME_CONFLICT = "desktop_home_conflict";
    public static final String ISSUE_OVERLAY_PERMISSION = "overlay_permission";
    public static final String ISSUE_BACKUP_RESTORE = "backup_restore";
    public static final String ISSUE_GENERIC = "generic";

    private SolutionHelper() {}

    public static void showIssue(Context context, String issueCode) {
        showIssue(context, issueCode, null);
    }

    public static void showIssue(Context context, String issueCode, String detail) {
        if(context == null) return;
        Intent intent = new Intent(context, SolutionDialogActivity.class);
        intent.putExtra(EXTRA_ISSUE_CODE, issueCode);
        if(detail != null && !detail.isEmpty()) {
            intent.putExtra(EXTRA_DETAIL, detail);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        try {
            context.startActivity(intent);
        } catch (Exception ignored) {}
    }

    public static void showCustomIssue(Context context, String title, String message) {
        if(context == null) return;
        Intent intent = new Intent(context, SolutionDialogActivity.class);
        intent.putExtra(EXTRA_ISSUE_CODE, ISSUE_GENERIC);
        intent.putExtra(EXTRA_CUSTOM_TITLE, title);
        intent.putExtra(EXTRA_CUSTOM_MESSAGE, message);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        try {
            context.startActivity(intent);
        } catch (Exception ignored) {}
    }
}
