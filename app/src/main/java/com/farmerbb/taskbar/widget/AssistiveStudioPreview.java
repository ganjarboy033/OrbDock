package com.farmerbb.taskbar.widget;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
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
import android.os.UserHandle;
import android.os.UserManager;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

import com.farmerbb.taskbar.R;
import com.farmerbb.taskbar.helper.LanguageHelper;
import com.farmerbb.taskbar.util.AppEntry;
import com.farmerbb.taskbar.util.IconCache;
import com.farmerbb.taskbar.util.U;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.farmerbb.taskbar.util.Constants.*;

/**
 * Interactive in-app live preview of the floating AssistiveTouch orb.
 * Users can tap it directly inside MainActivity to experience the spinning
 * horizontal/vertical elongation animation with real installed apps and actions.
 */
public class AssistiveStudioPreview extends FrameLayout {

    public interface OnStateChangeListener {
        void onExpandedChanged(boolean expanded);
    }

    private LinearLayout capsuleView;
    private FrameLayout orbView;
    private FrameLayout haloRing;
    private ImageView coreIcon;
    private View scrollContainer;
    private LinearLayout itemsContainer;

    private boolean isExpanded = false;
    private boolean isAnimating = false;
    private boolean currentVertical = false;
    private ValueAnimator morphAnimator;
    private OnStateChangeListener stateListener;

    private final List<AppEntry> previewApps = new ArrayList<>();
    private final int orbSizePx;
    private final int itemSizePx;
    private final int itemMarginPx;
    private final int capsulePadPx;

    public AssistiveStudioPreview(Context context) {
        this(context, null);
    }

    public AssistiveStudioPreview(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public AssistiveStudioPreview(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        orbSizePx = dp(56);
        itemSizePx = dp(44);
        itemMarginPx = dp(4);
        capsulePadPx = dp(5);

        setClipChildren(false);
        setClipToPadding(false);
        initViews();
        loadPreviewApps();
    }

    public void setOnStateChangeListener(OnStateChangeListener listener) {
        this.stateListener = listener;
    }

    public void collapseIfExpanded() {
        if(isExpanded) {
            collapse();
        }
    }

    public void previewDirectionChange(boolean vertical) {
        if(isExpanded) {
            collapseImmediate();
            currentVertical = vertical;
            expand();
        } else {
            currentVertical = vertical;
            // Subtle acknowledgment spin on direction change
            coreIcon.animate().cancel();
            coreIcon.animate()
                    .rotationBy(vertical ? 90f : -90f)
                    .setDuration(260)
                    .setInterpolator(new OvershootInterpolator(1.3f))
                    .start();
            playHaloPulse();
        }
    }

    private void initViews() {
        capsuleView = new LinearLayout(getContext());
        capsuleView.setOrientation(LinearLayout.HORIZONTAL);
        capsuleView.setGravity(Gravity.CENTER);
        capsuleView.setBackgroundResource(R.drawable.tb_assistive_capsule_bg);
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            capsuleView.setElevation(dp(10));
        }

        orbView = new FrameLayout(getContext());
        orbView.setBackgroundResource(R.drawable.tb_assistive_orb_bg);
        orbView.setContentDescription(LanguageHelper.getActionLabel(getContext(), "orb"));
        orbView.setClickable(true);
        orbView.setFocusable(true);

        haloRing = new FrameLayout(getContext());
        GradientDrawable haloGd = new GradientDrawable();
        haloGd.setShape(GradientDrawable.OVAL);
        haloGd.setColor(Color.TRANSPARENT);
        haloGd.setStroke(dp(2), ColorUtils.setAlphaComponent(0xFF38BDF8, 210));
        haloRing.setBackground(haloGd);
        haloRing.setAlpha(0f);
        orbView.addView(haloRing, new LayoutParams(orbSizePx, orbSizePx, Gravity.CENTER));

        coreIcon = new ImageView(getContext());
        coreIcon.setImageResource(R.drawable.tb_assistive_core_icon);
        orbView.addView(coreIcon, new LayoutParams(dp(30), dp(30), Gravity.CENTER));

        orbView.setOnClickListener(v -> {
            v.animate().scaleX(0.88f).scaleY(0.88f).setDuration(80)
                    .withEndAction(() -> {
                        v.animate().scaleX(1f).scaleY(1f).setDuration(180)
                                .setInterpolator(new OvershootInterpolator(1.5f)).start();
                        toggle();
                    }).start();
        });

        capsuleView.addView(orbView, new LinearLayout.LayoutParams(orbSizePx, orbSizePx));
        LayoutParams capsuleLp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        capsuleLp.gravity = Gravity.CENTER;
        addView(capsuleView, capsuleLp);
    }

    private void toggle() {
        if(isAnimating) return;
        if(isExpanded) {
            collapse();
        } else {
            expand();
        }
    }

    private void expand() {
        isExpanded = true;
        isAnimating = true;
        if(stateListener != null) stateListener.onExpandedChanged(true);

        SharedPreferences pref = U.getSharedPreferences(getContext());
        String dir = pref.getString(PREF_ASSISTIVE_DIRECTION, "auto");
        currentVertical = "vertical".equals(dir);
        boolean spinEnabled = pref.getBoolean(PREF_ASSISTIVE_SPIN, true);

        capsuleView.removeAllViews();
        capsuleView.setOrientation(currentVertical ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        capsuleView.setBackgroundResource(R.drawable.tb_assistive_capsule_bg);

        itemsContainer = new LinearLayout(getContext());
        itemsContainer.setOrientation(currentVertical ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        itemsContainer.setGravity(Gravity.CENTER);
        itemsContainer.setPadding(capsulePadPx, capsulePadPx, capsulePadPx, capsulePadPx);

        List<View> items = buildPreviewItems();
        for(View item : items) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(itemSizePx, itemSizePx);
            if(currentVertical) {
                lp.setMargins(0, itemMarginPx, 0, itemMarginPx);
            } else {
                lp.setMargins(itemMarginPx, 0, itemMarginPx, 0);
            }
            itemsContainer.addView(item, lp);
        }

        if(currentVertical) {
            ScrollView sv = new ScrollView(getContext());
            sv.setVerticalScrollBarEnabled(false);
            sv.setOverScrollMode(OVER_SCROLL_NEVER);
            sv.addView(itemsContainer, new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            scrollContainer = sv;
        } else {
            HorizontalScrollView hsv = new HorizontalScrollView(getContext());
            hsv.setHorizontalScrollBarEnabled(false);
            hsv.setOverScrollMode(OVER_SCROLL_NEVER);
            hsv.addView(itemsContainer, new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            scrollContainer = hsv;
        }

        int singleSpan = itemSizePx + itemMarginPx * 2;
        int fullContent = items.size() * singleSpan + capsulePadPx * 2;
        int stageWidth = getWidth() > 0 ? getWidth() - dp(24) : dp(300);
        int stageMaxHeight = dp(176);

        final int scrollTargetSpan = currentVertical
                ? Math.min(stageMaxHeight - orbSizePx, fullContent)
                : Math.min(Math.max(dp(120), stageWidth - orbSizePx), fullContent);

        capsuleView.addView(orbView, new LinearLayout.LayoutParams(orbSizePx, orbSizePx));
        LinearLayout.LayoutParams scrollLp = currentVertical
                ? new LinearLayout.LayoutParams(orbSizePx, 0)
                : new LinearLayout.LayoutParams(0, orbSizePx);
        capsuleView.addView(scrollContainer, scrollLp);

        // Animate stage height smoothly for vertical preview expansion
        final int startHeight = getHeight() > 0 ? getHeight() : dp(96);
        final int targetHeight = currentVertical ? dp(200) : dp(96);

        if(spinEnabled) {
            coreIcon.animate().cancel();
            coreIcon.animate()
                    .rotationBy(360f)
                    .setDuration(460)
                    .setInterpolator(new OvershootInterpolator(1.1f))
                    .start();
        }
        playHaloPulse();

        for(View item : items) {
            item.setAlpha(0f);
            item.setScaleX(0.2f);
            item.setScaleY(0.2f);
            if(spinEnabled) {
                item.setRotation(-115f);
                if(currentVertical) {
                    item.setTranslationY(-dp(20));
                } else {
                    item.setTranslationX(-dp(20));
                }
            }
        }

        if(morphAnimator != null) morphAnimator.cancel();
        morphAnimator = ValueAnimator.ofFloat(0f, 1f);
        morphAnimator.setDuration(380);
        morphAnimator.setInterpolator(new OvershootInterpolator(0.85f));
        morphAnimator.addUpdateListener(anim -> {
            float f = (float) anim.getAnimatedValue();
            if(scrollContainer != null) {
                ViewGroup.LayoutParams slp = scrollContainer.getLayoutParams();
                int span = Math.max(0, Math.round(scrollTargetSpan * f));
                if(currentVertical) slp.height = span;
                else slp.width = span;
                scrollContainer.setLayoutParams(slp);
            }
            ViewGroup.LayoutParams selfLp = getLayoutParams();
            if(selfLp != null && targetHeight != startHeight) {
                selfLp.height = Math.max(dp(96), Math.round(startHeight + (targetHeight - startHeight) * f));
                setLayoutParams(selfLp);
            }
        });
        morphAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                isAnimating = false;
            }
        });
        morphAnimator.start();

        for(int i = 0; i < items.size(); i++) {
            View item = items.get(i);
            item.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .rotation(0f)
                    .translationX(0f)
                    .translationY(0f)
                    .setStartDelay(Math.min(i * 32L, 280L))
                    .setDuration(300)
                    .setInterpolator(new OvershootInterpolator(1.3f))
                    .start();
        }
    }

    private void collapse() {
        if(!isExpanded) return;
        isAnimating = true;
        if(stateListener != null) stateListener.onExpandedChanged(false);

        boolean spinEnabled = U.getSharedPreferences(getContext()).getBoolean(PREF_ASSISTIVE_SPIN, true);
        if(spinEnabled) {
            coreIcon.animate().cancel();
            coreIcon.animate()
                    .rotationBy(-360f)
                    .setDuration(300)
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
                        .setDuration(130)
                        .start();
            }
        }

        final int startSpan = scrollContainer != null
                ? (currentVertical ? scrollContainer.getLayoutParams().height : scrollContainer.getLayoutParams().width)
                : 0;
        final int startHeight = getHeight() > 0 ? getHeight() : dp(96);
        final int targetHeight = dp(96);

        if(morphAnimator != null) morphAnimator.cancel();
        morphAnimator = ValueAnimator.ofFloat(1f, 0f);
        morphAnimator.setDuration(250);
        morphAnimator.setInterpolator(new DecelerateInterpolator(1.5f));
        morphAnimator.addUpdateListener(anim -> {
            float f = (float) anim.getAnimatedValue();
            if(scrollContainer != null) {
                ViewGroup.LayoutParams slp = scrollContainer.getLayoutParams();
                int span = Math.max(0, Math.round(startSpan * f));
                if(currentVertical) slp.height = span;
                else slp.width = span;
                scrollContainer.setLayoutParams(slp);
            }
            ViewGroup.LayoutParams selfLp = getLayoutParams();
            if(selfLp != null && startHeight != targetHeight) {
                selfLp.height = Math.max(targetHeight, Math.round(targetHeight + (startHeight - targetHeight) * f));
                setLayoutParams(selfLp);
            }
        });
        morphAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                collapseImmediate();
            }
        });
        morphAnimator.start();
    }

    private void collapseImmediate() {
        isExpanded = false;
        isAnimating = false;
        capsuleView.removeAllViews();
        capsuleView.addView(orbView, new LinearLayout.LayoutParams(orbSizePx, orbSizePx));
        scrollContainer = null;
        itemsContainer = null;
        ViewGroup.LayoutParams selfLp = getLayoutParams();
        if(selfLp != null) {
            selfLp.height = dp(96);
            setLayoutParams(selfLp);
        }
    }

    private void playHaloPulse() {
        haloRing.animate().cancel();
        haloRing.setScaleX(0.95f);
        haloRing.setScaleY(0.95f);
        haloRing.setAlpha(0.9f);
        haloRing.animate()
                .scaleX(1.6f)
                .scaleY(1.6f)
                .alpha(0f)
                .setDuration(420)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private List<View> buildPreviewItems() {
        List<View> views = new ArrayList<>();
        int cyan = 0xFF38BDF8;
        int indigo = 0xFF818CF8;

        views.add(createActionOrb(R.drawable.tb_action_grid, cyan, "all_apps",
                () -> U.sendBroadcast(getContext(), ACTION_TOGGLE_START_MENU)));
        views.add(createActionOrb(R.drawable.tb_action_home, Color.WHITE, "home", null));
        views.add(createActionOrb(R.drawable.tb_action_back, Color.WHITE, "back", null));
        views.add(createActionOrb(R.drawable.tb_action_recents, indigo, "recents", null));

        synchronized(previewApps) {
            for(AppEntry app : previewApps) {
                views.add(createAppOrb(app));
            }
        }

        views.add(createActionOrb(R.drawable.tb_action_dashboard, cyan, "dashboard", null));
        views.add(createActionOrb(R.drawable.tb_action_notifications, Color.WHITE, "notifications", null));
        views.add(createActionOrb(R.drawable.tb_action_settings, indigo, "settings", null));
        return views;
    }

    private View createActionOrb(int iconRes, int tint, String actionKey, @Nullable Runnable action) {
        FrameLayout frame = new FrameLayout(getContext());
        frame.setBackgroundResource(R.drawable.tb_assistive_item_bg);
        frame.setContentDescription(LanguageHelper.getActionLabel(getContext(), actionKey));
        frame.setClickable(true);
        frame.setFocusable(true);

        ImageView iv = new ImageView(getContext());
        Drawable d = ContextCompat.getDrawable(getContext(), iconRes);
        if(d != null) {
            d = d.mutate();
            d.setTint(tint);
            iv.setImageDrawable(d);
        }
        frame.addView(iv, new LayoutParams(dp(20), dp(20), Gravity.CENTER));
        frame.setOnClickListener(v -> {
            v.animate().rotationBy(360f).setDuration(320).start();
            if(action != null) action.run();
        });
        return frame;
    }

    private View createAppOrb(final AppEntry entry) {
        FrameLayout frame = new FrameLayout(getContext());
        frame.setBackgroundResource(R.drawable.tb_assistive_item_bg);
        frame.setContentDescription(entry.getLabel());
        frame.setClickable(true);
        frame.setFocusable(true);

        ImageView iv = new ImageView(getContext());
        iv.setImageDrawable(entry.getIcon(getContext()));
        frame.addView(iv, new LayoutParams(dp(28), dp(28), Gravity.CENTER));
        frame.setOnClickListener(v -> {
            v.animate().scaleX(0.82f).scaleY(0.82f).setDuration(70).withEndAction(() -> {
                v.animate().scaleX(1f).scaleY(1f).setDuration(140).start();
                try {
                    Intent launch = getContext().getPackageManager().getLaunchIntentForPackage(entry.getPackageName());
                    if(launch != null) {
                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        getContext().startActivity(launch);
                    }
                } catch (Exception ignored) {}
            }).start();
        });
        return frame;
    }

    private void loadPreviewApps() {
        new Thread(() -> {
            List<AppEntry> loaded = new ArrayList<>();
            PackageManager pm = getContext().getPackageManager();
            UserManager um = (UserManager) getContext().getSystemService(Context.USER_SERVICE);
            LauncherApps la = (LauncherApps) getContext().getSystemService(Context.LAUNCHER_APPS_SERVICE);
            List<LauncherActivityInfo> activities = new ArrayList<>();
            for(UserHandle uh : um.getUserProfiles()) {
                try {
                    activities.addAll(la.getActivityList(null, uh));
                } catch (Exception ignored) {}
            }
            Collator collator = Collator.getInstance();
            Collections.sort(activities, (a, b) -> {
                String l1 = a.getLabel() != null ? a.getLabel().toString() : "";
                String l2 = b.getLabel() != null ? b.getLabel().toString() : "";
                return collator.compare(l1, l2);
            });
            for(LauncherActivityInfo info : activities) {
                if(loaded.size() >= 8) break;
                String pkg = info.getApplicationInfo().packageName;
                if(pkg.equals(getContext().getPackageName())) continue;
                Drawable icon;
                try {
                    icon = IconCache.getInstance(getContext()).getIcon(getContext(), pm, info);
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
                loaded.add(entry);
            }
            synchronized(previewApps) {
                previewApps.clear();
                previewApps.addAll(loaded);
            }
        }).start();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
