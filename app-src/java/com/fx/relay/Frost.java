package com.fx.relay;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

/** 磨砂风格设置 + 视频同款胶囊菜单（深暖棕底、金黄选中带勾）。 */
public final class Frost {
    private Frost() {}

    public static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("fxui", 0);
    }
    public static int frost(Context c) { return sp(c).getInt("frost", 50); }
    public static int edge(Context c) { return sp(c).getInt("edge", 50); }
    public static void setFrost(Context c, int v) { sp(c).edit().putInt("frost", v).apply(); }
    public static void setEdge(Context c, int v) { sp(c).edit().putInt("edge", v).apply(); }

    /** 磨砂卡片背景：半透明白 + 边缘高光描边，程度由设置控制。 */
    public static GradientDrawable cardBg(Context c, float radiusDp) {
        int f = frost(c), e = edge(c);
        // 磨砂50% -> 约55%不透明的奶白；0%更透，100%更实
        int alpha = 70 + (int) (f * 1.5f); // 70..220
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setCornerRadius(Env.dp(c, (int) radiusDp));
        if (Wall.dark(c)) g.setColor(Color.argb(alpha, 22, 30, 46));
        else g.setColor(Color.argb(alpha, 255, 252, 247));
        int strokeAlpha = (int) (e * 2.2f); // 边缘映射
        g.setStroke(Math.max(1, Env.dp(c, 1)), Color.argb(strokeAlpha, 255, 255, 255));
        return g;
    }

    public static GradientDrawable solidBg(int color, float radiusDp, Context c) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setCornerRadius(Env.dp(c, (int) radiusDp));
        g.setColor(color);
        return g;
    }

    /** 页面背景：壁纸铺满 + 磨砂层 + 深浅色配色（见 Wall）。 */
    public static void applyPage(Activity a) {
        Wall.apply(a);
    }

    public interface MenuPick { void onPick(int index); }

    /**
     * 视频样式菜单：深暖棕 #301701 大圆角20dp，内边距8dp，行高50dp，
     * 选中金黄 #F1BF26 圆角14dp + 深棕字 #4D3800 + 右侧勾，未选中奶油白 #FFE3CE。
     * selected=-1 表示无选中（纯动作菜单）。
     */
    public static void showMenu(final Activity a, View anchor, final String[] items,
                                final int selected, final MenuPick pick) {
        final LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(Env.dp(a, 8), Env.dp(a, 8), Env.dp(a, 8), Env.dp(a, 8));
        box.setBackground(solidBg(0xFF301701, 20, a));
        box.setElevation(Env.dp(a, 10));
        final PopupWindow pw = new PopupWindow(box,
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        pw.setOutsideTouchable(true);
        pw.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));

        // 长按悬停提示气泡（浅浅的，像鼠标停留提示）
        final TextView hintTv = new TextView(a);
        hintTv.setTextSize(12);
        hintTv.setTextColor(0xFFFFFFFF);
        hintTv.setGravity(Gravity.CENTER);
        hintTv.setPadding(Env.dp(a, 12), Env.dp(a, 6), Env.dp(a, 12), Env.dp(a, 6));
        hintTv.setBackground(solidBg(0xCC1B2436, 12, a));
        final PopupWindow hintPw = new PopupWindow(hintTv,
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, false);
        hintPw.setTouchable(false);
        hintPw.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));

        final LinearLayout[] rows = new LinearLayout[items.length];
        final Handler handler = new Handler(Looper.getMainLooper());
        final int[] hover = {-1};
        final boolean[] longPressed = {false};

        for (int i = 0; i < items.length; i++) {
            final int idx = i;
            LinearLayout row = new LinearLayout(a);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(Env.dp(a, 16), 0, Env.dp(a, 16), 0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    Env.dp(a, 176), Env.dp(a, 50));
            if (i > 0) lp.topMargin = Env.dp(a, 4);
            row.setLayoutParams(lp);
            boolean sel = (i == selected);
            if (sel) row.setBackground(solidBg(0xFFF1BF26, 14, a));
            TextView tv = new TextView(a);
            tv.setText(items[i]);
            tv.setTextSize(16);
            tv.setTextColor(sel ? 0xFF4D3800 : 0xFFFFE3CE);
            tv.setLayoutParams(new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(tv);
            if (sel) {
                TextView ck = new TextView(a);
                ck.setText("✓");
                ck.setTextSize(16);
                ck.setTextColor(0xFF4D3800);
                row.addView(ck);
            }
            rows[i] = row;
            box.addView(row);
        }

        // 提示气泡不能以菜单 PopupWindow 内部的 box 为父视图再弹一层 PopupWindow：
        // 嵌套弹窗的 window token 在部分 ROM/Android 版本上无效，长按 350ms 后
        // showAtLocation 抛 BadTokenException 且无人捕获，直接闪退。
        // 改锚到 Activity 的 decorView（token 恒为 Activity 窗口），并全程防护：
        // 气泡弹不出来最多没提示，绝不能带崩菜单和点选。
        final Runnable showHint = new Runnable() {
            public void run() {
                longPressed[0] = true;
                int h = hover[0];
                if (h < 0 || h >= items.length) return;
                if (a.isFinishing() || a.isDestroyed() || !pw.isShowing()) return;
                try {
                    hintTv.setText(items[h]);
                    int[] loc = new int[2];
                    rows[h].getLocationOnScreen(loc);
                    hintTv.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
                    int x = loc[0] + rows[h].getWidth() / 2 - hintTv.getMeasuredWidth() / 2;
                    int y = loc[1] - hintTv.getMeasuredHeight() - Env.dp(a, 8);
                    if (x < 0) x = 0;
                    if (y < 0) y = loc[1] + rows[h].getHeight() + Env.dp(a, 8);
                    if (hintPw.isShowing()) hintPw.update(x, y, -1, -1);
                    else hintPw.showAtLocation(a.getWindow().getDecorView(),
                            Gravity.NO_GRAVITY, x, y);
                } catch (Throwable ignored) {
                    // 气泡失败不影响菜单本身
                }
            }
        };
        final Runnable dismissHint = new Runnable() {
            public void run() {
                try {
                    if (hintPw.isShowing()) hintPw.dismiss();
                } catch (Throwable ignored) {
                }
            }
        };

        for (int i = 0; i < items.length; i++) {
            final int idx = i;
            rows[i].setOnTouchListener(new View.OnTouchListener() {
                public boolean onTouch(View v, MotionEvent ev) {
                    switch (ev.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            hover[0] = idx;
                            longPressed[0] = false;
                            handler.postDelayed(showHint, 350);
                            return true;
                        case MotionEvent.ACTION_MOVE: {
                            // 长按后拖动：手指移到哪个选项就高亮哪个；
                            // 拖出菜单外扩 32dp 的范围视为取消区：清高亮、收气泡，
                            // 拖回来恢复高亮。
                            int rawX = (int) ev.getRawX();
                            int rawY = (int) ev.getRawY();
                            boolean inside = insideExpanded(box, rawX, rawY, Env.dp(a, 32));
                            int found = -1;
                            if (inside) {
                                for (int j = 0; j < rows.length; j++) {
                                    int[] loc = new int[2];
                                    rows[j].getLocationOnScreen(loc);
                                    if (rawY >= loc[1] && rawY < loc[1] + rows[j].getHeight()) {
                                        found = j; break;
                                    }
                                }
                            }
                            // 菜单内行间缝隙/内边距上 found=-1 时保持上一个悬停，不误清
                            if (found != hover[0] && (found >= 0 || !inside)) {
                                hover[0] = found;
                                paintRows(rows, hover[0], selected, longPressed[0], a);
                                if (longPressed[0] && found >= 0) showHint.run();
                                else if (found < 0) dismissHint.run();
                            }
                            return true;
                        }
                        case MotionEvent.ACTION_UP: {
                            handler.removeCallbacks(showHint);
                            dismissHint.run();
                            // 在选项上松手直接选中该项；松手位置超出菜单外扩 32dp
                            // （拖到空白区域）视为取消/返回，不选中。
                            boolean inside = insideExpanded(box, (int) ev.getRawX(),
                                    (int) ev.getRawY(), Env.dp(a, 32));
                            int pickIdx = inside ? hover[0] : -1;
                            pw.dismiss();
                            if (pickIdx >= 0 && pickIdx < items.length) pick.onPick(pickIdx);
                            return true;
                        }
                        case MotionEvent.ACTION_CANCEL:
                            handler.removeCallbacks(showHint);
                            dismissHint.run();
                            return true;
                    }
                    return false;
                }
            });
        }
        pw.setOnDismissListener(new PopupWindow.OnDismissListener() {
            public void onDismiss() {
                handler.removeCallbacks(showHint);
                dismissHint.run();
            }
        });

        // 右边缘对齐锚点，向下展开；淡入+缩放+上移，从按钮位置长出来
        box.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        int xoff = anchor.getWidth() - box.getMeasuredWidth();
        pw.showAsDropDown(anchor, xoff, Env.dp(a, 8));
        box.setPivotX(box.getMeasuredWidth());
        box.setPivotY(0);
        box.setScaleX(0.82f); box.setScaleY(0.82f); box.setAlpha(0f);
        box.setTranslationY(-Env.dp(a, 10));
        box.animate().scaleX(1f).scaleY(1f).alpha(1f).translationY(0)
                .setDuration(260)
                .setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f))
                .start();
    }

    /** 点是否在菜单 bounds 外扩 expandPx 的范围内（长按拖动的取消阈值）。 */
    private static boolean insideExpanded(View box, int rawX, int rawY, int expandPx) {
        int[] loc = new int[2];
        box.getLocationOnScreen(loc);
        return rawX >= loc[0] - expandPx && rawX < loc[0] + box.getWidth() + expandPx
                && rawY >= loc[1] - expandPx && rawY < loc[1] + box.getHeight() + expandPx;
    }

    /** 刷新各行背景：悬停行半透金黄（仅长按后），原选中行实心金黄，其余透明。 */
    private static void paintRows(LinearLayout[] rows, int hover, int selected,
                                  boolean highlight, Activity a) {
        for (int j = 0; j < rows.length; j++) {
            if (j == hover && highlight)
                rows[j].setBackground(solidBg(0x55F1BF26, 14, a));
            else if (j == selected)
                rows[j].setBackground(solidBg(0xFFF1BF26, 14, a));
            else rows[j].setBackground(null);
        }
    }
}
