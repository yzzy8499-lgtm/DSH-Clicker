package com.fx.relay;

import android.content.Context;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.WindowManager;

/* Recovered from the v1.7 APK and cleaned for rebuilding. */
public final class Env {
    private Env() {
    }

    public static Display display(Context context) {
        return ((WindowManager) context.getSystemService("window")).getDefaultDisplay();
    }

    public static int[] realSize(Context context) {
        WindowManager windowManager = (WindowManager) context.getSystemService("window");
        if (Build.VERSION.SDK_INT >= 30 && windowManager != null) {
            Rect bounds = windowManager.getCurrentWindowMetrics().getBounds();
            if (bounds.width() > 0 && bounds.height() > 0) {
                return new int[]{bounds.width(), bounds.height()};
            }
        }
        Point point = new Point();
        display(context).getRealSize(point);
        if (point.x <= 0 || point.y <= 0) {
            DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
            point.x = displayMetrics.widthPixels;
            point.y = displayMetrics.heightPixels;
        }
        return new int[]{point.x, point.y};
    }

    public static int rotation(Context context) {
        return display(context).getRotation();
    }

    public static int dp(Context context, float f) {
        return Math.round(context.getResources().getDisplayMetrics().density * f);
    }
}
