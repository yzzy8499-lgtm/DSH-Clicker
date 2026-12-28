package com.fx.relay;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.util.HashMap;
import java.util.Map;

/**
 * 中英切换（v1.4）：默认中文，选择存 SharedPreferences "fxui"/"lang_en"，重启保留。
 * 代码文案用 t("中文", "English")；布局 XML 里的固定文案在 setContentView 后
 * 用 apply(root) 按下表替换（仅英文模式）。配置 JSON 字段名、Documents 文件夹名
 * 不走这里，保持兼容。
 */
public final class Lang {
    private static volatile Boolean enCache;

    private Lang() {
    }

    /** 读取并缓存当前语言；每个 Activity/Service 入口先调一次。 */
    public static boolean en(Context c) {
        if (c != null) {
            boolean v = c.getSharedPreferences("fxui", 0).getBoolean("lang_en", false);
            enCache = Boolean.valueOf(v);
            return v;
        }
        return enCache != null && enCache.booleanValue();
    }

    public static void setEn(Context c, boolean v) {
        c.getSharedPreferences("fxui", 0).edit().putBoolean("lang_en", v).apply();
        enCache = Boolean.valueOf(v);
    }

    public static String t(String zh, String en) {
        return en(null) ? en : zh;
    }

    /** 布局固定文案（activity_main / activity_float_manager / activity_win_cfg2 /
     *  overlay_win / strings.xml 引用）中文 -> 英文。 */
    private static final Map<String, String> MAP = new HashMap<String, String>();

    static {
        // 主界面
        MAP.put("DSH连点器II", "DSH Clicker");
        MAP.put("悬浮窗管理", "Floating Windows");
        MAP.put("允许后台高耗电", "Allow background battery use");
        MAP.put("配置分享", "Share Configs");
        MAP.put("更多", "More");
        MAP.put("卡住停不下来？连按 3 次音量键，立刻停止并恢复触摸",
                "Stuck and can't stop? Press a volume key 3 times to stop and restore touch");
        MAP.put("自检输出", "Self-check output");
        MAP.put("授权 Shizuku", "Grant Shizuku");
        MAP.put("环境自检", "Self-check");
        MAP.put("开源地址 GitHub · DSH-Clicker，点我去仓库",
                "Open source on GitHub · DSH-Clicker, tap to visit");
        // 悬浮窗管理
        MAP.put("‹ 返回", "‹ Back");
        MAP.put("添加", "Add");
        MAP.put("删除", "Delete");
        MAP.put("窗口1", "Window 1");
        MAP.put("已隐藏", "Hidden");
        MAP.put("显示", "Show");
        MAP.put("隐藏", "Hide");
        MAP.put("设置", "Settings");
        MAP.put("拖动开关", "Draggable");
        MAP.put("全部显示", "Show All");
        MAP.put("全部隐藏", "Hide All");
        // 窗口设置
        MAP.put("窗口设置", "Window Settings");
        MAP.put("名称", "Name");
        MAP.put("给这个窗口起个名字", "Name this window");
        MAP.put("大小", "Size");
        MAP.put("宽", "W");
        MAP.put("高", "H");
        MAP.put("透明度", "Opacity");
        MAP.put("圆润度", "Corner radius");
        MAP.put("触发方式", "Trigger");
        MAP.put("执行内容", "Action");
        MAP.put("次数", "Count");
        MAP.put("无限", "∞");
        MAP.put("按住", "Hold");
        MAP.put("跟随手指", "Follow finger");
        MAP.put("间隔", "Interval");
        MAP.put("触点", "Points");
        MAP.put("1 个", "1");
        MAP.put("回放倍速", "Replay speed");
        MAP.put("倍（0.1 ~ 100）", "x (0.1 ~ 100)");
        MAP.put("暂无录制", "No recording yet");
        MAP.put("清除", "Clear");
        MAP.put("完成", "Done");
    }

    /** 英文模式下把布局里的固定中文 text/hint 换成英文；中文模式不动。 */
    public static void apply(View root) {
        if (root == null || !en(null)) {
            return;
        }
        if (root instanceof TextView) {
            TextView tv = (TextView) root;
            CharSequence text = tv.getText();
            if (text != null) {
                String en = MAP.get(text.toString());
                if (en != null) {
                    tv.setText(en);
                }
            }
            CharSequence hint = tv.getHint();
            if (hint != null) {
                String en = MAP.get(hint.toString());
                if (en != null) {
                    tv.setHint(en);
                }
            }
        }
        if (root instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) root;
            for (int i = 0; i < g.getChildCount(); i++) {
                apply(g.getChildAt(i));
            }
        }
    }
}
