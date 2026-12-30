package com.example.dersalimauygulamasi;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;

public class ThemeManager {
    private static final String PREF_NAME = "app_theme_prefs";
    private static final String KEY_IS_NIGHT = "is_night_mode";

    public static boolean isNightMode(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_IS_NIGHT, true); // Varsayilan: Gece (Lacivert/Siyah)
    }

    public static void setNightMode(Context context, boolean isNight) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_IS_NIGHT, isNight)
                .apply();
    }

    public static void setupThemeSwitch(Context context, View trackView, ImageView thumbView, Runnable onThemeChanged) {
        updateSwitchVisual(trackView, thumbView, isNightMode(context), false);

        trackView.setOnClickListener(v -> {
            boolean nextMode = !isNightMode(context);
            setNightMode(context, nextMode);
            updateSwitchVisual(trackView, thumbView, nextMode, true);
            if (onThemeChanged != null) {
                onThemeChanged.run();
            }
        });
    }

    private static void updateSwitchVisual(View track, ImageView thumb, boolean isNight, boolean animate) {
        float density = track.getResources().getDisplayMetrics().density;
        float targetX = isNight ? (38f * density) : 0f;

        if (animate) {
            ObjectAnimator animator = ObjectAnimator.ofFloat(thumb, "translationX", targetX);
            animator.setDuration(280);
            animator.setInterpolator(new OvershootInterpolator(1.1f));
            animator.start();
        } else {
            thumb.setTranslationX(targetX);
        }

        if (isNight) {
            track.setBackgroundResource(R.drawable.bg_toggle_track_night);
            thumb.setBackgroundResource(R.drawable.bg_thumb_moon);
            thumb.setImageResource(R.drawable.ic_moon);
        } else {
            track.setBackgroundResource(R.drawable.bg_toggle_track_day);
            thumb.setBackgroundResource(R.drawable.bg_thumb_sun);
            thumb.setImageResource(R.drawable.ic_sun);
        }
    }

    public static int getBackgroundColor(Context context) {
        return isNightMode(context) ? Color.parseColor("#0F172A") : Color.parseColor("#E6EAEF");
    }

    public static int getCardColor(Context context) {
        return isNightMode(context) ? Color.parseColor("#1E293B") : Color.parseColor("#F5F7FA");
    }

    public static int getPrimaryTextColor(Context context) {
        return isNightMode(context) ? Color.parseColor("#F8FAFC") : Color.parseColor("#1E293B");
    }

    public static int getSecondaryTextColor(Context context) {
        return isNightMode(context) ? Color.parseColor("#94A3B8") : Color.parseColor("#475569");
    }
}