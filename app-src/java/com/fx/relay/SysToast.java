package com.fx.relay;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

/* Recovered from the v1.7 APK and cleaned for rebuilding. */
public final class SysToast {
    private static TextView cur;
    private static WindowManager curWm;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Runnable DISMISS = new Runnable() { // from class: com.fx.relay.SysToast.1
        @Override // java.lang.Runnable
        public void run() {
            SysToast.dismissNow();
        }
    };

    private SysToast() {
    }

    public static void show(final Context context, final CharSequence charSequence, final int i) {
        if (context == null || charSequence == null) {
            return;
        }
        MAIN.post(new Runnable() { // from class: com.fx.relay.SysToast.2
            @Override // java.lang.Runnable
            public void run() {
                SysToast.showNow(context.getApplicationContext(), charSequence, i);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void showNow(Context context, CharSequence charSequence, int i) {
        if (!Settings.canDrawOverlays(context)) {
            Toast.makeText(context, charSequence, i).show();
            return;
        }
        try {
            try {
                dismissNow();
                TextView textView = new TextView(context);
                textView.setText(charSequence);
                textView.setTextSize(14.0f);
                textView.setTextColor(-1);
                textView.setGravity(17);
                textView.setPadding(Env.dp(context, 18.0f), Env.dp(context, 10.0f), Env.dp(context, 18.0f), Env.dp(context, 10.0f));
                textView.setMaxWidth(Env.dp(context, 320.0f));
                GradientDrawable gradientDrawable = new GradientDrawable();
                gradientDrawable.setShape(0);
                gradientDrawable.setCornerRadius(Env.dp(context, 24.0f));
                gradientDrawable.setColor(-434428874);
                textView.setBackground(gradientDrawable);
                textView.setElevation(Env.dp(context, 8.0f));
                WindowManager windowManager = (WindowManager) context.getSystemService("window");
                WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(-2, -2, 2038, 280, -3);
                layoutParams.gravity = 81;
                layoutParams.y = Env.dp(context, 96.0f);
                windowManager.addView(textView, layoutParams);
                cur = textView;
                curWm = windowManager;
                Handler handler = MAIN;
                Runnable runnable = DISMISS;
                handler.removeCallbacks(runnable);
                handler.postDelayed(runnable, i == 1 ? 3500L : 2000L);
            } catch (Throwable unused) {
                Toast.makeText(context, charSequence, i).show();
            }
        } catch (Throwable unused2) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void dismissNow() {
        WindowManager windowManager;
        TextView textView = cur;
        if (textView != null && (windowManager = curWm) != null) {
            try {
                windowManager.removeView(textView);
            } catch (Throwable unused) {
            }
        }
        cur = null;
        curWm = null;
    }
}
