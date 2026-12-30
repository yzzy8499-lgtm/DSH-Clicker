package com.fx.relay;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

/* Recovered from the v1.7 APK and cleaned for rebuilding. */
public final class Frost {

    public interface MenuPick {
        void onPick(int i);
    }

    private Frost() {
    }

    public static SharedPreferences sp(Context context) {
        return context.getSharedPreferences("fxui", 0);
    }

    public static int frost(Context context) {
        return sp(context).getInt("frost", 50);
    }

    public static int edge(Context context) {
        return sp(context).getInt("edge", 50);
    }

    public static void setFrost(Context context, int i) {
        sp(context).edit().putInt("frost", i).apply();
    }

    public static void setEdge(Context context, int i) {
        sp(context).edit().putInt("edge", i).apply();
    }

    public static GradientDrawable cardBg(Context context, float f) {
        int iFrost = frost(context);
        int iEdge = edge(context);
        int i = ((int) (iFrost * 1.5f)) + 70;
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setCornerRadius(Env.dp(context, (int) f));
        if (Wall.dark(context)) {
            gradientDrawable.setColor(Color.argb(i, 22, 30, 46));
        } else {
            gradientDrawable.setColor(Color.argb(i, 255, 252, 247));
        }
        gradientDrawable.setStroke(Math.max(1, Env.dp(context, 1.0f)), Color.argb((int) (iEdge * 2.2f), 255, 255, 255));
        return gradientDrawable;
    }

    public static GradientDrawable solidBg(int i, float f, Context context) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setCornerRadius(Env.dp(context, (int) f));
        gradientDrawable.setColor(i);
        return gradientDrawable;
    }

    public static void applyPage(Activity activity) {
        Wall.apply(activity);
    }

    public static void showMenu(final Activity activity, View view, final String[] strArr, final int i, final MenuPick menuPick) {
        String[] strArr2 = strArr;
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(Env.dp(activity, 8.0f), Env.dp(activity, 8.0f), Env.dp(activity, 8.0f), Env.dp(activity, 8.0f));
        linearLayout.setBackground(solidBg(-13625599, 20.0f, activity));
        linearLayout.setElevation(Env.dp(activity, 10.0f));
        final PopupWindow popupWindow = new PopupWindow((View) linearLayout, -2, -2, true);
        popupWindow.setOutsideTouchable(true);
        int i2 = 0;
        popupWindow.setBackgroundDrawable(new ColorDrawable(0));
        final TextView textView = new TextView(activity);
        textView.setTextSize(12.0f);
        textView.setTextColor(-1);
        textView.setGravity(17);
        textView.setPadding(Env.dp(activity, 12.0f), Env.dp(activity, 6.0f), Env.dp(activity, 12.0f), Env.dp(activity, 6.0f));
        textView.setBackground(solidBg(-870636490, 12.0f, activity));
        final PopupWindow popupWindow2 = new PopupWindow((View) textView, -2, -2, false);
        popupWindow2.setTouchable(false);
        popupWindow2.setBackgroundDrawable(new ColorDrawable(0));
        final LinearLayout[] linearLayoutArr = new LinearLayout[strArr2.length];
        Handler handler = new Handler(Looper.getMainLooper());
        final int[] iArr = {-1};
        final boolean[] zArr = {false};
        int i3 = 0;
        while (i3 < strArr2.length) {
            LinearLayout linearLayout2 = new LinearLayout(activity);
            linearLayout2.setOrientation(i2);
            linearLayout2.setGravity(16);
            linearLayout2.setPadding(Env.dp(activity, 16.0f), i2, Env.dp(activity, 16.0f), i2);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(Env.dp(activity, 176.0f), Env.dp(activity, 50.0f));
            if (i3 > 0) {
                layoutParams.topMargin = Env.dp(activity, 4.0f);
            }
            linearLayout2.setLayoutParams(layoutParams);
            int i4 = i3 == i ? 1 : i2;
            if (i4 != 0) {
                linearLayout2.setBackground(solidBg(-934106, 14.0f, activity));
            }
            TextView textView2 = new TextView(activity);
            textView2.setText(strArr2[i3]);
            textView2.setTextSize(16.0f);
            textView2.setTextColor(i4 != 0 ? -11716608 : -7218);
            Handler handler2 = handler;
            textView2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout2.addView(textView2);
            if (i4 != 0) {
                TextView textView3 = new TextView(activity);
                textView3.setText("✓");
                textView3.setTextSize(16.0f);
                textView3.setTextColor(-11716608);
                linearLayout2.addView(textView3);
            }
            linearLayoutArr[i3] = linearLayout2;
            linearLayout.addView(linearLayout2);
            i3++;
            i2 = 0;
            handler = handler2;
        }
        final Handler handler3 = handler;
        int i5 = i2;
        Runnable runnable = new Runnable() { // from class: com.fx.relay.Frost.1
            @Override // java.lang.Runnable
            public void run() {
                zArr[0] = true;
                int i6 = iArr[0];
                if (i6 < 0 || i6 >= strArr.length) {
                    return;
                }
                Frost.paintRows(linearLayoutArr, i6, i, true, activity);
                if (activity.isFinishing() || activity.isDestroyed() || !popupWindow.isShowing()) {
                    return;
                }
                try {
                    textView.setText(strArr[i6]);
                    int[] iArr2 = new int[2];
                    linearLayoutArr[i6].getLocationOnScreen(iArr2);
                    textView.measure(0, 0);
                    int width = (iArr2[0] + (linearLayoutArr[i6].getWidth() / 2)) - (textView.getMeasuredWidth() / 2);
                    int measuredHeight = (iArr2[1] - textView.getMeasuredHeight()) - Env.dp(activity, 8.0f);
                    if (width < 0) {
                        width = 0;
                    }
                    if (measuredHeight < 0) {
                        measuredHeight = iArr2[1] + linearLayoutArr[i6].getHeight() + Env.dp(activity, 8.0f);
                    }
                    if (popupWindow2.isShowing()) {
                        popupWindow2.update(width, measuredHeight, -1, -1);
                    } else {
                        popupWindow2.showAtLocation(activity.getWindow().getDecorView(), 0, width, measuredHeight);
                    }
                } catch (Throwable unused) {
                }
            }
        };
        Runnable runnable2 = new Runnable() { // from class: com.fx.relay.Frost.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    if (popupWindow2.isShowing()) {
                        popupWindow2.dismiss();
                    }
                } catch (Throwable unused) {
                }
            }
        };
        int i6 = i5;
        while (i6 < strArr2.length) {
            LinearLayout linearLayout3 = linearLayoutArr[i6];
            final int i7 = i6;
            final Runnable runnable3 = runnable;
            final LinearLayout linearLayout4 = linearLayout;
            final Runnable runnable4 = runnable2;
            final PopupWindow popupWindow3 = popupWindow;
            linearLayout3.setOnTouchListener(new View.OnTouchListener() { // from class: com.fx.relay.Frost.3
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view2, MotionEvent motionEvent) {
                    int actionMasked = motionEvent.getActionMasked();
                    if (actionMasked == 0) {
                        iArr[0] = i7;
                        zArr[0] = false;
                        handler3.postDelayed(runnable3, 100L);
                        return true;
                    }
                    int i8 = -1;
                    if (actionMasked == 1) {
                        handler3.removeCallbacks(runnable3);
                        runnable4.run();
                        i8 = Frost.insideExpanded(linearLayout4, (int) motionEvent.getRawX(), (int) motionEvent.getRawY(), Env.dp(activity, 32.0f)) ? iArr[0] : -1;
                        popupWindow3.dismiss();
                        if (i8 >= 0 && i8 < strArr.length) {
                            menuPick.onPick(i8);
                        }
                        return true;
                    }
                    if (actionMasked != 2) {
                        if (actionMasked != 3) {
                            return false;
                        }
                        handler3.removeCallbacks(runnable3);
                        runnable4.run();
                        return true;
                    }
                    int rawX = (int) motionEvent.getRawX();
                    int rawY = (int) motionEvent.getRawY();
                    boolean zInsideExpanded = Frost.insideExpanded(linearLayout4, rawX, rawY, Env.dp(activity, 32.0f));
                    if (zInsideExpanded) {
                        int i9 = 0;
                        while (true) {
                            LinearLayout[] linearLayoutArr2 = linearLayoutArr;
                            if (i9 >= linearLayoutArr2.length) {
                                break;
                            }
                            int[] iArr2 = new int[2];
                            linearLayoutArr2[i9].getLocationOnScreen(iArr2);
                            int i10 = iArr2[1];
                            if (rawY >= i10 && rawY < i10 + linearLayoutArr[i9].getHeight()) {
                                i8 = i9;
                                break;
                            }
                            i9++;
                        }
                    }
                    int[] iArr3 = iArr;
                    if (i8 != iArr3[0] && (i8 >= 0 || !zInsideExpanded)) {
                        iArr3[0] = i8;
                        Frost.paintRows(linearLayoutArr, i8, i, zArr[0], activity);
                        if (zArr[0] && i8 >= 0) {
                            runnable3.run();
                        } else if (i8 < 0) {
                            runnable4.run();
                        }
                    }
                    return true;
                }
            });
            i6++;
        }
        final Runnable runnable5 = runnable2;
        PopupWindow popupWindow4 = popupWindow;
        final Runnable runnable6 = runnable;
        LinearLayout linearLayout5 = linearLayout;
        popupWindow4.setOnDismissListener(new PopupWindow.OnDismissListener() { // from class: com.fx.relay.Frost.4
            @Override // android.widget.PopupWindow.OnDismissListener
            public void onDismiss() {
                handler3.removeCallbacks(runnable6);
                runnable5.run();
            }
        });
        linearLayout5.measure(0, 0);
        popupWindow4.showAsDropDown(view, view.getWidth() - linearLayout5.getMeasuredWidth(), Env.dp(activity, 8.0f));
        linearLayout5.setPivotX(linearLayout5.getMeasuredWidth());
        linearLayout5.setPivotY(0.0f);
        linearLayout5.setScaleX(0.82f);
        linearLayout5.setScaleY(0.82f);
        linearLayout5.setAlpha(0.0f);
        linearLayout5.setTranslationY(-Env.dp(activity, 10.0f));
        linearLayout5.animate().scaleX(1.0f).scaleY(1.0f).alpha(1.0f).translationY(0.0f).setDuration(260L).setInterpolator(new DecelerateInterpolator(1.6f)).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean insideExpanded(View view, int i, int i2, int i3) {
        int[] iArr = new int[2];
        view.getLocationOnScreen(iArr);
        int i4 = iArr[0];
        if (i < i4 - i3 || i >= i4 + view.getWidth() + i3) {
            return false;
        }
        int i5 = iArr[1];
        return i2 >= i5 - i3 && i2 < (i5 + view.getHeight()) + i3;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void paintRows(LinearLayout[] linearLayoutArr, int i, int i2, boolean z, Activity activity) {
        for (int i3 = 0; i3 < linearLayoutArr.length; i3++) {
            if (i3 == i && z) {
                linearLayoutArr[i3].setBackground(solidBg(1441906470, 14.0f, activity));
            } else if (i3 == i2) {
                linearLayoutArr[i3].setBackground(solidBg(-934106, 14.0f, activity));
            } else {
                linearLayoutArr[i3].setBackground(null);
            }
        }
    }
}
