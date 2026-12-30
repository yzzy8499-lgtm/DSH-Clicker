package com.fx.relay;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.util.HashMap;
import java.util.Map;

/* Recovered from the v1.7 APK and cleaned for rebuilding. */
public final class Lang {
    private static final Map<String, String> MAP;
    private static volatile Boolean enCache;

    private Lang() {
    }

    public static boolean en(Context context) {
        if (context == null) {
            return enCache != null && enCache.booleanValue();
        }
        boolean z = context.getSharedPreferences("fxui", 0).getBoolean("lang_en", false);
        enCache = Boolean.valueOf(z);
        return z;
    }

    public static void setEn(Context context, boolean z) {
        context.getSharedPreferences("fxui", 0).edit().putBoolean("lang_en", z).apply();
        enCache = Boolean.valueOf(z);
    }

    public static String t(String str, String str2) {
        return en(null) ? str2 : str;
    }

    static {
        HashMap map = new HashMap();
        MAP = map;
        map.put("DSH连点器II", "DSH Clicker");
        map.put("悬浮窗管理", "Floating Windows");
        map.put("允许后台高耗电", "Allow background battery use");
        map.put("更多", "More");
        map.put("卡住停不下来？连按 3 次音量键，立刻停止并恢复触摸", "Stuck and can't stop? Press a volume key 3 times to stop and restore touch");
        map.put("自检输出", "Self-check output");
        map.put("授权 Shizuku", "Grant Shizuku");
        map.put("环境自检", "Self-check");
        map.put("开源地址 GitHub · DSH-Clicker，点我去仓库", "Open source on GitHub · DSH-Clicker, tap to visit");
        map.put("‹ 返回", "‹ Back");
        map.put("添加", "Add");
        map.put("删除", "Delete");
        map.put("窗口1", "Window 1");
        map.put("已隐藏", "Hidden");
        map.put("显示", "Show");
        map.put("隐藏", "Hide");
        map.put("设置", "Settings");
        map.put("拖动开关", "Draggable");
        map.put("全部显示", "Show All");
        map.put("全部隐藏", "Hide All");
        map.put("导入配置", "Import Config");
        map.put("窗口设置", "Window Settings");
        map.put("名称", "Name");
        map.put("给这个窗口起个名字", "Name this window");
        map.put("大小", "Size");
        map.put("宽", "W");
        map.put("高", "H");
        map.put("透明度", "Opacity");
        map.put("圆润度", "Corner radius");
        map.put("触发方式", "Trigger");
        map.put("执行内容", "Action");
        map.put("次数", "Count");
        map.put("无限", "∞");
        map.put("按住", "Hold");
        map.put("跟随手指", "Follow finger");
        map.put("间隔", "Interval");
        map.put("触点", "Points");
        map.put("--点击", "--Tap");
        map.put("--滑动", "--Swipe");
        map.put("有 bug 或建议？反馈入口", "Bug or suggestion? Feedback");
        map.put("GitHub 反馈", "GitHub Issues");
        map.put("邮件反馈", "Email feedback");
        map.put("1 个", "1");
        map.put("回放倍速", "Replay speed");
        map.put("倍（0.1 ~ 100）", "x (0.1 ~ 100)");
        map.put("暂无录制", "No recording yet");
        map.put("清除", "Clear");
        map.put("完成", "Done");
    }

    public static void apply(View view) {
        String str;
        String str2;
        if (view == null || !en(null)) {
            return;
        }
        if (view instanceof TextView) {
            TextView textView = (TextView) view;
            CharSequence text = textView.getText();
            if (text != null && (str2 = MAP.get(text.toString())) != null) {
                textView.setText(str2);
            }
            CharSequence hint = textView.getHint();
            if (hint != null && (str = MAP.get(hint.toString())) != null) {
                textView.setHint(str);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                apply(viewGroup.getChildAt(i));
            }
        }
    }
}
