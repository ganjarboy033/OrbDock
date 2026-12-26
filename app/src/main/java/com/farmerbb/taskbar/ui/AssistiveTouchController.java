package com.farmerbb.taskbar.ui;

import android.accessibilityservice.AccessibilityService;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.LauncherActivityInfo;
import android.content.pm.LauncherApps;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Process;
import android.os.UserHandle;
import android.os.UserManager;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

import com.farmerbb.taskbar.R;
import com.farmerbb.taskbar.activity.MainActivity;
import com.farmerbb.taskbar.helper.LanguageHelper;
import com.farmerbb.taskbar.helper.ModularToolsHelper;
import com.farmerbb.taskbar.util.AppEntry;
import com.farmerbb.taskbar.util.DisplayInfo;
import com.farmerbb.taskbar.util.IconCache;
import com.farmerbb.taskbar.util.PinnedBlockedApps;
import com.farmerbb.taskbar.util.U;

import java.text.Collator;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import static com.farmerbb.taskbar.util.Constants.*;

/**
 * Draggable AssistiveTouch-style floating orb that spins and morphs into an
 * elongated horizontal or vertical glass capsule filled with apps and actions.
 */
public class AssistiveTouchController {

    private final Context context;
    private final UIHost host;
    private final Handler handler;
    private final Runnable openContextMenuAction;

    private FrameLayout rootContainer;
    private LinearLayout rootColumn;
    private FrameLayout orbTouchTarget;
    private FrameLayout haloRing;
    private ImageView coreIcon;
    private LinearLayout capsuleView;
    private TextView indicatorPill;
    private View scrollContainer;
    private LinearLayout itemsContainer;

    private ViewParams windowParams;
    private boolean isExpanded = false;
    private boolean isAnimating = false;
    private boolean currentVertical = false;
    private boolean anchoredRight = false;
    private boolean anchoredBottom = false;
    private boolean isDragging = false;
    private boolean longPressTriggered = false;
    private boolean gestureConsumed = false;
    private int lastVolumeStep = 0;

    private int orbSizePx;
    private int itemSizePx;
    private int itemMarginPx;
    private int capsulePaddingPx;
    private int edgeMarginPx;
    private int touchSlop;

    private int restingX;
    private int restingY;
    private float downRawX;
    private float downRawY;
    private int downParamX;
    private int downParamY;

    private ValueAnimator morphAnimator;
    private ValueAnimator snapAnimator;
    private final SimpleDateFormat clockFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    private final Runnable idleFadeRunnable = () -> {
        if(!isExpanded && !isDragging && rootContainer != null) {
            float targetAlpha = getIdleAlpha();
            rootContainer.animate().alpha(targetAlpha).setDuration(350).start();
        }
    };
    private final Runnable indicatorTickRunnable = new Runnable() {
        @Override
        public void run() {
            if(rootContainer == null) return;
            updateIndicatorPill();
            if(ModularToolsHelper.isModuleEnabled(context, PREF_MOD_SYS_INDICATORS, true)
                    && !ModularToolsHelper.isLowBatteryExtremeSaver(context)) {
                handler.postDelayed(this, 2000L);
            }
        }
    };
    private final Runnable longPressRunnable;

    private final List<AppEntry> cachedApps = new ArrayList<>();
    private Thread appLoaderThread;

    public AssistiveTouchController(Context context, UIHost host, Runnable openContextMenuAction) {
        this.context = context;
        this.host = host;
        this.handler = U.newHandler();
        this.openContextMenuAction = openContextMenuAction;
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();

        this.orbSizePx = dp(58);
        this.itemSizePx = dp(48);
        this.itemMarginPx = dp(4);
        this.capsulePaddingPx = dp(6);
        this.edgeMarginPx = dp(10);

        this.longPressRunnable = () -> {
            if(!isDragging) {
                longPressTriggered = true;
                if(openContextMenuAction != null) {
                    openContextMenuAction.run();
                }
            }
        };
    }

    public void show() {
        DisplayInfo display = U.getDisplayInfo(context, true);
        SharedPreferences pref = U.getSharedPreferences(context);

        int defaultX = Math.max(edgeMarginPx, display.width - orbSizePx - edgeMarginPx);
        int defaultY = Math.max(getMinY(), (int) (display.height * 0.56f));

        restingX = pref.getInt(PREF_ASSISTIVE_POS_X, defaultX);
        restingY = pref.getInt(PREF_ASSISTIVE_POS_Y, defaultY);
        clampRestingPosition(display);

        windowParams = new ViewParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.LEFT,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                restingY,
                restingX
        );

        buildViews();
        host.addView(rootContainer, windowParams);
        scheduleIdleFade();
        startIndicatorTickerIfNeeded();
        loadAppsAsync();

        // Entrance pop-in animation
        if(ModularToolsHelper.isLowBatteryExtremeSaver(context)) {
            rootContainer.setAlpha(1f);
        } else {
            rootContainer.setScaleX(0.5f);
            rootContainer.setScaleY(0.5f);
            rootContainer.setAlpha(0f);
            rootContainer.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .alpha(1f)
                    .setDuration(320)
                    .setInterpolator(new OvershootInterpolator(1.4f))
                    .start();
        }
    }

    public void destroy() {
        handler.removeCallbacks(idleFadeRunnable);
        handler.removeCallbacks(longPressRunnable);
        handler.removeCallbacks(indicatorTickRunnable);
        if(morphAnimator != null) morphAnimator.cancel();
        if(snapAnimator != null) snapAnimator.cancel();
        if(appLoaderThread != null) appLoaderThread.interrupt();

        if(rootContainer != null) {
            try {
                host.removeView(rootContainer);
            } catch (IllegalArgumentException ignored) {}
            rootContainer = null;
        }
    }

    public void collapseIfExpanded() {
        if(isExpanded) {
            collapse();
        }
    }

    public boolean isExpanded() {
        return isExpanded;
    }

    @SuppressLint("ClickableViewAccessibility")
    private void buildViews() {
        rootContainer = new FrameLayout(context);
        rootContainer.setClipChildren(false);
        rootContainer.setClipToPadding(false);

        rootColumn = new LinearLayout(context);
        rootColumn.setOrientation(LinearLayout.VERTICAL);
        rootColumn.setGravity(Gravity.CENTER_HORIZONTAL);
        rootColumn.setClipChildren(false);
        rootColumn.setClipToPadding(false);

        // Elongating glass capsule container (holds orb + scrollable items)
        capsuleView = new LinearLayout(context);
        capsuleView.setOrientation(LinearLayout.HORIZONTAL);
        capsuleView.setGravity(Gravity.CENTER);
        capsuleView.setBackground(createCapsuleBackground(true));
        capsuleView.setPadding(0, 0, 0, 0);
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            capsuleView.setElevation(dp(12));
        }

        // Core AssistiveTouch orb touch target (58dp >= 48dp accessibility minimum)
        orbTouchTarget = new FrameLayout(context);
        orbTouchTarget.setContentDescription(LanguageHelper.getActionLabel(context, "orb"));
        orbTouchTarget.setBackgroundResource(R.drawable.tb_assistive_orb_bg);
        orbTouchTarget.setClickable(true);
        orbTouchTarget.setFocusable(true);

        haloRing = new FrameLayout(context);
        GradientDrawable haloDrawable = new GradientDrawable();
        haloDrawable.setShape(GradientDrawable.OVAL);
        haloDrawable.setColor(Color.TRANSPARENT);
        haloDrawable.setStroke(dp(2), ColorUtils.setAlphaComponent(getAccentColorSafe(), 200));
        haloRing.setBackground(haloDrawable);
        haloRing.setAlpha(0f);
        FrameLayout.LayoutParams haloParams = new FrameLayout.LayoutParams(orbSizePx, orbSizePx, Gravity.CENTER);
        orbTouchTarget.addView(haloRing, haloParams);

        coreIcon = new ImageView(context);
        configureCoreIcon();
        int iconSize = dp(32);
        FrameLayout.LayoutParams coreParams = new FrameLayout.LayoutParams(iconSize, iconSize, Gravity.CENTER);
        orbTouchTarget.addView(coreIcon, coreParams);

        orbTouchTarget.setOnTouchListener(this::handleOrbTouch);

        LinearLayout.LayoutParams orbLayoutParams = new LinearLayout.LayoutParams(orbSizePx, orbSizePx);
        capsuleView.addView(orbTouchTarget, orbLayoutParams);

        rootContainer.addView(rootColumn, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        rootColumn.addView(capsuleView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        if(ModularToolsHelper.isModuleEnabled(context, PREF_MOD_SYS_INDICATORS, true)) {
            indicatorPill = new TextView(context);
            indicatorPill.setTextColor(0xFFE2E8F0);
            indicatorPill.setTextSize(9.5f);
            indicatorPill.setSingleLine(true);
            indicatorPill.setPadding(dp(7), dp(2), dp(7), dp(2));
            GradientDrawable pillBg = new GradientDrawable();
            pillBg.setColor(ColorUtils.setAlphaComponent(0xFF0A101E, Math.max(120, ModularToolsHelper.getGlassAlpha(context))));
            pillBg.setCornerRadius(dp(99));
            pillBg.setStroke(dp(1), ColorUtils.setAlphaComponent(getAccentColorSafe(), 90));
            indicatorPill.setBackground(pillBg);
            LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            pillLp.topMargin = dp(4);
            pillLp.gravity = Gravity.CENTER_HORIZONTAL;
            rootColumn.addView(indicatorPill, pillLp);
            updateIndicatorPill();
        }
    }

    private void configureCoreIcon() {
        SharedPreferences pref = U.getSharedPreferences(context);
        String imagePref = pref.getString(PREF_START_BUTTON_IMAGE, U.getDefaultStartButtonImage(context));
        Drawable fallback = ContextCompat.getDrawable(context, R.drawable.tb_assistive_core_icon);

        if(PREF_START_BUTTON_IMAGE_CUSTOM.equals(imagePref)) {
            U.applyCustomImage(context, "custom_image", coreIcon, fallback);
        } else if(PREF_START_BUTTON_IMAGE_APP_LOGO.equals(imagePref)) {
            try {
                LauncherApps launcherApps = (LauncherApps) context.getSystemService(Context.LAUNCHER_APPS_SERVICE);
                List<LauncherActivityInfo> list = launcherApps.getActivityList(context.getPackageName(), Process.myUserHandle());
                if(!list.isEmpty()) {
                    Drawable logo = IconCache.getInstance(context).getIcon(context, context.getPackageManager(), list.get(0));
                    coreIcon.setImageDrawable(logo);
                    return;
                }
            } catch (Exception ignored) {}
            coreIcon.setImageDrawable(fallback);
        } else {
            coreIcon.setImageDrawable(fallback);
        }
    }

    private boolean handleOrbTouch(View v, MotionEvent event) {
        boolean positionLocked = ModularToolsHelper.isModuleEnabled(context, PREF_MOD_POSITION_LOCK, false);
        boolean gesturesEnabled = ModularToolsHelper.isModuleEnabled(context, PREF_MOD_GESTURES, true);

        switch(event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                handler.removeCallbacks(idleFadeRunnable);
                if(snapAnimator != null) snapAnimator.cancel();
                rootContainer.animate().alpha(1f).setDuration(120).start();

                downRawX = event.getRawX();
                downRawY = event.getRawY();
                downParamX = windowParams.xOffset;
                downParamY = windowParams.bottomMargin;
                isDragging = false;
                longPressTriggered = false;
                gestureConsumed = false;
                lastVolumeStep = 0;

                orbTouchTarget.animate().scaleX(0.88f).scaleY(0.88f).setDuration(100).start();
                handler.postDelayed(longPressRunnable, ViewConfiguration.getLongPressTimeout());
                return true;

            case MotionEvent.ACTION_MOVE: {
                float dx = event.getRawX() - downRawX;
                float dy = event.getRawY() - downRawY;

                // Gestures when locked OR quick vertical swipe-up drawer gesture
                if(gesturesEnabled && (positionLocked || (isExpanded && Math.abs(dx) > Math.abs(dy) * 1.4f))) {
                    if(dy < -dp(36) && Math.abs(dy) > Math.abs(dx) * 1.3f && !gestureConsumed) {
                        gestureConsumed = true;
                        handler.removeCallbacks(longPressRunnable);
                        collapseIfExpanded();
                        U.sendBroadcast(context, ACTION_TOGGLE_START_MENU);
                        return true;
                    }
                    int step = Math.round(dx / dp(28));
                    if(step != lastVolumeStep && Math.abs(dx) > dp(24)) {
                        gestureConsumed = true;
                        handler.removeCallbacks(longPressRunnable);
                        ModularToolsHelper.adjustMediaVolume(context, step > lastVolumeStep ? 1 : -1);
                        lastVolumeStep = step;
                        return true;
                    }
                    return true;
                }

                if(!positionLocked) {
                    if(!isDragging && (Math.abs(dx) > touchSlop || Math.abs(dy) > touchSlop)) {
                        isDragging = true;
                        handler.removeCallbacks(longPressRunnable);
                        if(isExpanded) {
                            collapseImmediate();
                        }
                    }
                    if(isDragging) {
                        DisplayInfo display = U.getDisplayInfo(context, true);
                        int nextX = Math.max(edgeMarginPx, Math.min(display.width - orbSizePx - edgeMarginPx,
                                Math.round(downParamX + dx)));
                        int nextY = Math.max(getMinY(), Math.min(getMaxY(display),
                                Math.round(downParamY + dy)));
                        restingX = nextX;
                        restingY = nextY;
                        windowParams = windowParams.updatePosition(nextX, nextY);
                        safeUpdateLayout();
                    }
                }
                return true;
            }

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                handler.removeCallbacks(longPressRunnable);
                orbTouchTarget.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(180)
                        .setInterpolator(new OvershootInterpolator(1.6f))
                        .start();

                if(isDragging) {
                    snapToNearestEdge();
                } else if(gestureConsumed) {
                    scheduleIdleFade();
                } else if(!longPressTriggered && event.getActionMasked() == MotionEvent.ACTION_UP) {
                    float dy = event.getRawY() - downRawY;
                    float dx = event.getRawX() - downRawX;
                    if(gesturesEnabled && dy < -dp(36) && Math.abs(dy) > Math.abs(dx)) {
                        U.sendBroadcast(context, ACTION_TOGGLE_START_MENU);
                        scheduleIdleFade();
                    } else {
                        toggleExpand();
                    }
                } else {
                    scheduleIdleFade();
                }
                isDragging = false;
                gestureConsumed = false;
                return true;
        }
        return false;
    }

    private void snapToNearestEdge() {
        DisplayInfo display = U.getDisplayInfo(context, true);
        int centerX = restingX + orbSizePx / 2;
        int targetX = (centerX < display.width / 2)
                ? edgeMarginPx
                : Math.max(edgeMarginPx, display.width - orbSizePx - edgeMarginPx);
        final int startX = restingX;
        final int clampedY = Math.max(getMinY(), Math.min(getMaxY(display), restingY));

        if(snapAnimator != null) snapAnimator.cancel();
        snapAnimator = ValueAnimator.ofFloat(0f, 1f);
        snapAnimator.setDuration(260);
        snapAnimator.setInterpolator(new OvershootInterpolator(0.75f));
        snapAnimator.addUpdateListener(anim -> {
            float f = (float) anim.getAnimatedValue();
            int curX = Math.round(startX + (targetX - startX) * f);
            windowParams = windowParams.updatePosition(curX, clampedY);
            safeUpdateLayout();
        });
        snapAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                restingX = targetX;
                restingY = clampedY;
                U.getSharedPreferences(context).edit()
                        .putInt(PREF_ASSISTIVE_POS_X, restingX)
                        .putInt(PREF_ASSISTIVE_POS_Y, restingY)
                        .apply();
                scheduleIdleFade();
            }
        });
        snapAnimator.start();
    }

    private void toggleExpand() {
        if(isAnimating) return;
        if(isExpanded) {
            collapse();
        } else {
            expand();
        }
    }

    private boolean shouldExpandVertical(DisplayInfo display) {
        String dir = U.getSharedPreferences(context).getString(PREF_ASSISTIVE_DIRECTION, "auto");
        if("vertical".equals(dir)) return true;
        if("horizontal".equals(dir)) return false;

        // Auto: if orb rests near top or bottom 22% of screen, elongate horizontally like a sleek dock.
        // Otherwise (side edge), elongate vertically like a floating command rail!
        int centerY = restingY + orbSizePx / 2;
        float ratio = display.height > 0 ? (float) centerY / display.height : 0.5f;
        return ratio >= 0.22f && ratio <= 0.78f;
    }

    private void expand() {
        isExpanded = true;
        isAnimating = true;
        handler.removeCallbacks(idleFadeRunnable);
        rootContainer.animate().alpha(1f).setDuration(100).start();

        DisplayInfo display = U.getDisplayInfo(context, true);
        currentVertical = shouldExpandVertical(display);
        anchoredRight = (restingX + orbSizePx / 2) > display.width / 2;
        anchoredBottom = (restingY + orbSizePx / 2) > display.height / 2;

        boolean extremeSaver = ModularToolsHelper.isLowBatteryExtremeSaver(context);
        boolean spinEnabled = !extremeSaver && U.getSharedPreferences(context).getBoolean(PREF_ASSISTIVE_SPIN, true);
        if(indicatorPill != null) indicatorPill.setVisibility(View.GONE);

        // Rebuild capsule layout oriented horizontally or vertically
        capsuleView.removeAllViews();
        capsuleView.setOrientation(currentVertical ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        capsuleView.setBackground(createCapsuleBackground(false));

        // Build scrollable items list with quick actions + real installed/recent apps
        itemsContainer = new LinearLayout(context);
        itemsContainer.setOrientation(currentVertical ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        itemsContainer.setGravity(Gravity.CENTER);
        itemsContainer.setPadding(capsulePaddingPx, capsulePaddingPx, capsulePaddingPx, capsulePaddingPx);

        List<View> itemViews = buildCapsuleItems();
        for(View item : itemViews) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(itemSizePx, itemSizePx);
            if(currentVertical) {
                lp.setMargins(0, itemMarginPx, 0, itemMarginPx);
            } else {
                lp.setMargins(itemMarginPx, 0, itemMarginPx, 0);
            }
            itemsContainer.addView(item, lp);
        }

        if(currentVertical) {
            ScrollView sv = new ScrollView(context);
            sv.setVerticalScrollBarEnabled(false);
            sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
            sv.addView(itemsContainer, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            scrollContainer = sv;
        } else {
            HorizontalScrollView hsv = new HorizontalScrollView(context);
            hsv.setHorizontalScrollBarEnabled(false);
            hsv.setOverScrollMode(View.OVER_SCROLL_NEVER);
            hsv.addView(itemsContainer, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            scrollContainer = hsv;
        }

        // Compute target capsule length
        int singleItemSpan = itemSizePx + itemMarginPx * 2;
        int contentLength = itemViews.size() * singleItemSpan + capsulePaddingPx * 2;
        int maxLength = currentVertical
                ? Math.max(orbSizePx * 3, (int) (display.height * 0.68f))
                : Math.max(orbSizePx * 3, display.width - edgeMarginPx * 2);
        final int targetLength = Math.min(maxLength, orbSizePx + contentLength + dp(6));
        final int scrollTargetSpan = Math.max(0, targetLength - orbSizePx - dp(4));

        // Add orb at anchor side so capsule elongates smoothly away from screen edge
        LinearLayout.LayoutParams orbLp = new LinearLayout.LayoutParams(orbSizePx, orbSizePx);
        LinearLayout.LayoutParams scrollLp = currentVertical
                ? new LinearLayout.LayoutParams(orbSizePx, 0)
                : new LinearLayout.LayoutParams(0, orbSizePx);

        boolean orbAtEnd = (currentVertical && anchoredBottom) || (!currentVertical && anchoredRight);
        if(orbAtEnd) {
            capsuleView.addView(scrollContainer, scrollLp);
            capsuleView.addView(orbTouchTarget, orbLp);
        } else {
            capsuleView.addView(orbTouchTarget, orbLp);
            capsuleView.addView(scrollContainer, scrollLp);
        }

        // Spin + halo pulse on the core orb (paused during extreme power saver)
        if(spinEnabled) {
            coreIcon.animate().cancel();
            coreIcon.animate()
                    .rotationBy(360f)
                    .setDuration(460)
                    .setInterpolator(new OvershootInterpolator(1.1f))
                    .start();
            playHaloPulse();
        }

        // Prepare staggered spinning entrance on all items
        for(int i = 0; i < itemViews.size(); i++) {
            View item = itemViews.get(i);
            item.setAlpha(0f);
            item.setScaleX(0.2f);
            item.setScaleY(0.2f);
            if(spinEnabled) {
                item.setRotation(orbAtEnd ? 110f : -110f);
                if(currentVertical) {
                    item.setTranslationY(orbAtEnd ? dp(24) : -dp(24));
                } else {
                    item.setTranslationX(orbAtEnd ? dp(24) : -dp(24));
                }
            }
        }

        final int startX = restingX;
        final int startY = restingY;
        final int endX = (!currentVertical && anchoredRight)
                ? Math.max(edgeMarginPx, startX - (targetLength - orbSizePx))
                : Math.min(startX, Math.max(edgeMarginPx, display.width - targetLength - edgeMarginPx));
        final int endY = (currentVertical && anchoredBottom)
                ? Math.max(getMinY(), startY - (targetLength - orbSizePx))
                : Math.min(startY, Math.max(getMinY(), display.height - targetLength - edgeMarginPx));

        if(morphAnimator != null) morphAnimator.cancel();
        morphAnimator = ValueAnimator.ofFloat(0f, 1f);
        morphAnimator.setDuration(380);
        morphAnimator.setInterpolator(new OvershootInterpolator(0.8f));
        morphAnimator.addUpdateListener(anim -> {
            float f = (float) anim.getAnimatedValue();
            int span = Math.max(0, Math.round(scrollTargetSpan * f));
            ViewGroup.LayoutParams lp = scrollContainer.getLayoutParams();
            if(currentVertical) {
                lp.height = span;
                int curY = Math.round(startY + (endY - startY) * f);
                windowParams = windowParams.updatePosition(startX, curY);
            } else {
                lp.width = span;
                int curX = Math.round(startX + (endX - startX) * f);
                windowParams = windowParams.updatePosition(curX, startY);
            }
            scrollContainer.setLayoutParams(lp);
            safeUpdateLayout();
        });
        morphAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                isAnimating = false;
            }
        });
        morphAnimator.start();

        // Trigger staggered spin-out pop for each icon
        for(int i = 0; i < itemViews.size(); i++) {
            int orderIndex = orbAtEnd ? (itemViews.size() - 1 - i) : i;
            View item = itemViews.get(i);
            item.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .rotation(0f)
                    .translationX(0f)
                    .translationY(0f)
                    .setStartDelay(Math.min(orderIndex * 28L, 280L))
                    .setDuration(300)
                    .setInterpolator(new OvershootInterpolator(1.25f))
                    .start();
        }
    }

    private void collapse() {
        if(!isExpanded) return;
        isAnimating = true;
        boolean spinEnabled = !ModularToolsHelper.isLowBatteryExtremeSaver(context)
                && U.getSharedPreferences(context).getBoolean(PREF_ASSISTIVE_SPIN, true);

        if(spinEnabled) {
            coreIcon.animate().cancel();
            coreIcon.animate()
                    .rotationBy(-360f)
                    .setDuration(320)
                    .setInterpolator(new AccelerateDecelerateInterpolator())
                    .start();
        }

        if(itemsContainer != null) {
            for(int i = 0; i < itemsContainer.getChildCount(); i++) {
                View child = itemsContainer.getChildAt(i);
                child.animate().cancel();
                child.animate()
                        .alpha(0f)
                        .scaleX(0.25f)
                        .scaleY(0.25f)
                        .rotation(spinEnabled ? -90f : 0f)
                        .setStartDelay(0)
                        .setDuration(140)
                        .start();
            }
        }

        final int currentX = windowParams.xOffset;
        final int currentY = windowParams.bottomMargin;
        final int startSpan = scrollContainer != null
                ? (currentVertical ? scrollContainer.getLayoutParams().height : scrollContainer.getLayoutParams().width)
                : 0;

        if(morphAnimator != null) morphAnimator.cancel();
        morphAnimator = ValueAnimator.ofFloat(1f, 0f);
        morphAnimator.setDuration(260);
        morphAnimator.setInterpolator(new DecelerateInterpolator(1.6f));
        morphAnimator.addUpdateListener(anim -> {
            float f = (float) anim.getAnimatedValue();
            if(scrollContainer != null) {
                ViewGroup.LayoutParams lp = scrollContainer.getLayoutParams();
                if(currentVertical) {
                    lp.height = Math.max(0, Math.round(startSpan * f));
                    int curY = Math.round(restingY + (currentY - restingY) * f);
                    windowParams = windowParams.updatePosition(restingX, curY);
                } else {
                    lp.width = Math.max(0, Math.round(startSpan * f));
                    int curX = Math.round(restingX + (currentX - restingX) * f);
                    windowParams = windowParams.updatePosition(curX, restingY);
                }
                scrollContainer.setLayoutParams(lp);
                safeUpdateLayout();
            }
        });
        morphAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                finishCollapse();
            }
        });
        morphAnimator.start();
    }

    private void collapseImmediate() {
        if(morphAnimator != null) morphAnimator.cancel();
        finishCollapse();
    }

    private void finishCollapse() {
        isExpanded = false;
        isAnimating = false;
        if(capsuleView != null && orbTouchTarget != null) {
            capsuleView.removeAllViews();
            capsuleView.setBackground(createCapsuleBackground(true));
            capsuleView.addView(orbTouchTarget, new LinearLayout.LayoutParams(orbSizePx, orbSizePx));
        }
        scrollContainer = null;
        itemsContainer = null;
        if(indicatorPill != null && ModularToolsHelper.isModuleEnabled(context, PREF_MOD_SYS_INDICATORS, true)) {
            indicatorPill.setVisibility(View.VISIBLE);
            updateIndicatorPill();
        }
        windowParams = windowParams.updatePosition(restingX, restingY);
        safeUpdateLayout();
        scheduleIdleFade();
    }

    private void playHaloPulse() {
        if(haloRing == null) return;
        haloRing.animate().cancel();
        haloRing.setScaleX(0.95f);
        haloRing.setScaleY(0.95f);
        haloRing.setAlpha(0.9f);
        haloRing.animate()
                .scaleX(1.55f)
                .scaleY(1.55f)
                .alpha(0f)
                .setDuration(420)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private List<View> buildCapsuleItems() {
        List<View> items = new ArrayList<>();
        int accent = getAccentColorSafe();

        // Core: All Apps drawer
        items.add(createActionOrb(R.drawable.tb_action_grid, accent, "all_apps", v -> {
            collapse();
            U.sendBroadcast(context, ACTION_TOGGLE_START_MENU);
        }));

        // Module 1: Virtual Navigation Buttons (Back / Home / Recents)
        if(ModularToolsHelper.isModuleEnabled(context, PREF_MOD_NAV_BUTTONS, true)) {
            items.add(createActionOrb(R.drawable.tb_action_home, Color.WHITE, "home", v -> {
                U.sendAccessibilityAction(context, AccessibilityService.GLOBAL_ACTION_HOME);
                collapse();
            }));
            items.add(createActionOrb(R.drawable.tb_action_back, Color.WHITE, "back", v -> {
                U.sendAccessibilityAction(context, AccessibilityService.GLOBAL_ACTION_BACK);
                collapse();
            }));
            items.add(createActionOrb(R.drawable.tb_action_recents, Color.WHITE, "recents", v -> {
                U.sendAccessibilityAction(context, AccessibilityService.GLOBAL_ACTION_RECENTS);
                collapse();
            }));
        }

        // Module 2: Pinned Favorite Apps Dock (3-5 slots)
        if(ModularToolsHelper.isModuleEnabled(context, PREF_MOD_PINNED_DOCK, true)) {
            int maxSlots = ModularToolsHelper.getPinnedDockCount(context);
            synchronized(cachedApps) {
                int added = 0;
                for(AppEntry entry : cachedApps) {
                    if(added >= maxSlots) break;
                    items.add(createAppOrb(entry));
                    added++;
                }
            }
        }

        // Module 3: Quick Toggles (Torch, Screenshot, Lock, Mute/DND)
        if(ModularToolsHelper.isModuleEnabled(context, PREF_MOD_QUICK_TOGGLES, true)) {
            items.add(createActionOrb(R.drawable.tb_mod_torch, 0xFFFDE047, "toggles", v -> {
                ModularToolsHelper.toggleTorch(context);
            }));
            items.add(createActionOrb(R.drawable.tb_mod_screenshot, Color.WHITE, "toggles", v -> {
                collapse();
                handler.postDelayed(() -> ModularToolsHelper.takeScreenshot(context), 220L);
            }));
            items.add(createActionOrb(R.drawable.tb_mod_lock, Color.WHITE, "toggles", v -> {
                collapse();
                ModularToolsHelper.lockScreen(context);
            }));
            items.add(createActionOrb(R.drawable.tb_mod_mute, Color.WHITE, "toggles", v -> {
                ModularToolsHelper.toggleMuteDnd(context);
                collapse();
            }));
        }

        // Module 4: Clipboard / Quick Notes Popup
        if(ModularToolsHelper.isModuleEnabled(context, PREF_MOD_CLIPBOARD_NOTES, true)) {
            items.add(createActionOrb(R.drawable.tb_mod_clipboard, accent, "clipboard", v -> {
                collapse();
                ModularToolsHelper.openPopup(context, ModularToolsHelper.TAB_CLIPBOARD);
            }));
        }

        // Module 5: Mini Volume & Brightness Sliders Popup
        if(ModularToolsHelper.isModuleEnabled(context, PREF_MOD_MINI_SLIDERS, true)) {
            items.add(createActionOrb(R.drawable.tb_mod_sliders, accent, "sliders", v -> {
                collapse();
                ModularToolsHelper.openPopup(context, ModularToolsHelper.TAB_SLIDERS);
            }));
        }

        // Module 6: Conditional Now Playing Mini Media Controls
        if(ModularToolsHelper.isModuleEnabled(context, PREF_MOD_MEDIA_MINI, true)
                && ModularToolsHelper.isMusicActive(context)) {
            items.add(createActionOrb(R.drawable.tb_mod_play_pause, 0xFF4ADE80, "media_play", v -> {
                ModularToolsHelper.sendMediaKey(context, android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
            }));
            items.add(createActionOrb(R.drawable.tb_mod_next, 0xFF4ADE80, "media_next", v -> {
                ModularToolsHelper.sendMediaKey(context, android.view.KeyEvent.KEYCODE_MEDIA_NEXT);
            }));
        }

        // Module 7: Split-Screen & Floating Window Shortcut
        if(ModularToolsHelper.isModuleEnabled(context, PREF_MOD_SPLIT_FREEFORM, true)) {
            items.add(createActionOrb(R.drawable.tb_mod_split, accent, "split", v -> {
                collapse();
                ModularToolsHelper.toggleSplitScreen(context);
            }));
        }

        // Module 8: Custom Action Trigger
        if(ModularToolsHelper.isModuleEnabled(context, PREF_MOD_CUSTOM_ACTION, true)) {
            items.add(createActionOrb(R.drawable.tb_mod_bolt, 0xFF38BDF8, "custom_action", v -> {
                collapse();
                ModularToolsHelper.triggerCustomAction(context);
            }));
        }

        // Module 10: Mini Debug Panel
        if(ModularToolsHelper.isModuleEnabled(context, PREF_MOD_DEBUG_PANEL, true)) {
            items.add(createActionOrb(R.drawable.tb_mod_debug, 0xFFFCA5A5, "debug", v -> {
                collapse();
                ModularToolsHelper.openPopup(context, ModularToolsHelper.TAB_DEBUG);
            }));
        }

        if(U.getBooleanPrefWithDefault(context, PREF_DASHBOARD)) {
            items.add(createActionOrb(R.drawable.tb_action_dashboard, accent, "dashboard", v -> {
                collapse();
                U.sendBroadcast(context, ACTION_TOGGLE_DASHBOARD);
            }));
        }

        // Notifications & Settings at the tail
        items.add(createActionOrb(R.drawable.tb_action_notifications, Color.WHITE, "notifications", v -> {
            U.sendAccessibilityAction(context, AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS);
            collapse();
        }));

        items.add(createActionOrb(R.drawable.tb_action_settings, accent, "settings", v -> {
            collapse();
            Intent intent = new Intent(context, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        }));

        return items;
    }

    private View createActionOrb(int iconRes, int tint, String actionKey, View.OnClickListener clickListener) {
        FrameLayout frame = new FrameLayout(context);
        frame.setBackgroundResource(R.drawable.tb_assistive_item_bg);
        frame.setContentDescription(LanguageHelper.getActionLabel(context, actionKey));
        frame.setClickable(true);
        frame.setFocusable(true);

        ImageView iv = new ImageView(context);
        Drawable drawable = ContextCompat.getDrawable(context, iconRes);
        if(drawable != null) {
            drawable = drawable.mutate();
            drawable.setTint(tint);
            iv.setImageDrawable(drawable);
        }
        int size = dp(22);
        frame.addView(iv, new FrameLayout.LayoutParams(size, size, Gravity.CENTER));
        frame.setOnClickListener(v -> {
            v.animate().scaleX(0.84f).scaleY(0.84f).setDuration(70)
                    .withEndAction(() -> {
                        v.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
                        clickListener.onClick(v);
                    }).start();
        });
        return frame;
    }

    private View createAppOrb(final AppEntry entry) {
        FrameLayout frame = new FrameLayout(context);
        frame.setBackgroundResource(R.drawable.tb_assistive_item_bg);
        frame.setContentDescription(entry.getLabel());
        frame.setClickable(true);
        frame.setFocusable(true);

        ImageView iv = new ImageView(context);
        iv.setImageDrawable(entry.getIcon(context));
        int size = dp(32);
        frame.addView(iv, new FrameLayout.LayoutParams(size, size, Gravity.CENTER));

        frame.setOnClickListener(v -> {
            v.animate().scaleX(0.84f).scaleY(0.84f).setDuration(70)
                    .withEndAction(() -> {
                        v.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
                        U.launchApp(context, entry, null, true, false, v);
                        collapse();
                    }).start();
        });

        frame.setOnLongClickListener(v -> {
            int[] location = new int[2];
            v.getLocationOnScreen(location);
            Bundle args = new Bundle();
            args.putSerializable("app_entry", entry);
            args.putInt("x", location[0]);
            args.putInt("y", location[1]);
            U.startContextMenuActivity(context, args);
            return true;
        });

        return frame;
    }

    private void loadAppsAsync() {
        appLoaderThread = new Thread(() -> {
            List<AppEntry> loaded = new ArrayList<>();
            PackageManager pm = context.getPackageManager();
            UserManager userManager = (UserManager) context.getSystemService(Context.USER_SERVICE);
            LauncherApps launcherApps = (LauncherApps) context.getSystemService(Context.LAUNCHER_APPS_SERVICE);

            // Include pinned apps first
            PinnedBlockedApps pba = PinnedBlockedApps.getInstance(context);
            List<AppEntry> pinned = pba.getPinnedApps();
            List<String> addedPackages = new ArrayList<>();

            synchronized(pinned) {
                for(AppEntry entry : pinned) {
                    if(!addedPackages.contains(entry.getPackageName())) {
                        loaded.add(entry);
                        addedPackages.add(entry.getPackageName());
                    }
                }
            }

            // Fill with installed launchable apps so the capsule always fans out richly
            List<LauncherActivityInfo> activities = new ArrayList<>();
            for(UserHandle handle : userManager.getUserProfiles()) {
                try {
                    activities.addAll(launcherApps.getActivityList(null, handle));
                } catch (Exception ignored) {}
            }

            Collator collator = Collator.getInstance();
            Collections.sort(activities, (a, b) -> {
                String l1 = a.getLabel() != null ? a.getLabel().toString() : "";
                String l2 = b.getLabel() != null ? b.getLabel().toString() : "";
                return collator.compare(l1, l2);
            });

            int maxApps = 14;
            for(LauncherActivityInfo info : activities) {
                if(loaded.size() >= maxApps) break;
                String pkg = info.getApplicationInfo().packageName;
                if(pkg.equals(context.getPackageName()) || addedPackages.contains(pkg)) continue;

                Drawable icon;
                try {
                    icon = IconCache.getInstance(context).getIcon(context, pm, info);
                } catch (Throwable t) {
                    icon = pm.getDefaultActivityIcon();
                }

                AppEntry entry = new AppEntry(
                        pkg,
                        info.getComponentName().flattenToString(),
                        info.getLabel() != null ? info.getLabel().toString() : pkg,
                        icon,
                        false
                );
                entry.setUserId(userManager.getSerialNumberForUser(info.getUser()));
                loaded.add(entry);
                addedPackages.add(pkg);
            }

            synchronized(cachedApps) {
                cachedApps.clear();
                cachedApps.addAll(loaded);
            }
        });
        appLoaderThread.start();
    }

    private Drawable createCapsuleBackground(boolean collapsed) {
        int glassAlpha = ModularToolsHelper.getGlassAlpha(context);
        if(collapsed) {
            Drawable base = ContextCompat.getDrawable(context, R.drawable.tb_assistive_capsule_bg);
            if(base != null) {
                base = base.mutate();
                base.setAlpha(glassAlpha);
                return base;
            }
            return null;
        }
        int tint = U.getBackgroundTint(context);
        int accent = getAccentColorSafe();
        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{
                        ColorUtils.setAlphaComponent(ColorUtils.blendARGB(tint, Color.BLACK, 0.1f), glassAlpha),
                        ColorUtils.setAlphaComponent(ColorUtils.blendARGB(tint, 0xFF0A101E, 0.25f), glassAlpha)
                }
        );
        gd.setCornerRadius(orbSizePx / 2f);
        gd.setStroke(dp(1), ColorUtils.setAlphaComponent(accent, 110));
        return gd;
    }

    private float getIdleAlpha() {
        boolean smartAutoHide = ModularToolsHelper.isModuleEnabled(context, PREF_MOD_SMART_AUTOHIDE, true);
        if(smartAutoHide) {
            DisplayInfo display = U.getDisplayInfo(context, true);
            if(display.width > display.height) {
                return 0.36f; // Landscape fullscreen game/video auto-dim
            }
        }
        return 0.76f;
    }

    private void startIndicatorTickerIfNeeded() {
        handler.removeCallbacks(indicatorTickRunnable);
        if(indicatorPill != null
                && ModularToolsHelper.isModuleEnabled(context, PREF_MOD_SYS_INDICATORS, true)
                && !ModularToolsHelper.isLowBatteryExtremeSaver(context)) {
            handler.post(indicatorTickRunnable);
        } else if(indicatorPill != null) {
            updateIndicatorPill();
        }
    }

    private void updateIndicatorPill() {
        if(indicatorPill == null) return;
        String time = clockFormat.format(new Date());
        int bat = ModularToolsHelper.getBatteryPercent(context);
        String batStr = bat >= 0 ? (bat + "%") : "--%";
        if(ModularToolsHelper.isLowBatteryExtremeSaver(context)) {
            indicatorPill.setText(time + " • " + batStr + " • ECO");
            indicatorPill.setTextColor(0xFFFDE047);
        } else {
            String speed = ModularToolsHelper.getNetworkSpeedText();
            indicatorPill.setText(time + " • " + batStr + " • " + speed);
            indicatorPill.setTextColor(0xFFE2E8F0);
        }
    }

    private int getAccentColorSafe() {
        return U.getAccentColor(context);
    }

    private void clampRestingPosition(DisplayInfo display) {
        restingX = Math.max(edgeMarginPx, Math.min(display.width - orbSizePx - edgeMarginPx, restingX));
        restingY = Math.max(getMinY(), Math.min(getMaxY(display), restingY));
    }

    private int getMinY() {
        return Math.max(edgeMarginPx, U.getStatusBarHeight(context) + dp(8));
    }

    private int getMaxY(DisplayInfo display) {
        return Math.max(getMinY(), display.height - orbSizePx - dp(24));
    }

    private void scheduleIdleFade() {
        handler.removeCallbacks(idleFadeRunnable);
        handler.postDelayed(idleFadeRunnable, 2600);
    }

    private void safeUpdateLayout() {
        if(rootContainer != null) {
            try {
                host.updateViewLayout(rootContainer, windowParams);
            } catch (IllegalArgumentException ignored) {}
        }
    }

    private int dp(int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
