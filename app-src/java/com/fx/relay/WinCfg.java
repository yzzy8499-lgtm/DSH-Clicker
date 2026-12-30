package com.fx.relay;

import java.util.Locale;
import org.json.JSONObject;

/* Recovered from the v1.7 APK and cleaned for rebuilding. */
public final class WinCfg {
    public static final int ACT_RECORD = 2;
    public static final int ACT_SEQ = 1;
    public static final int ACT_SIMUL = 0;
    public static final int N = 30;
    public static final int TRIG_HOLD = 1;
    public static final int TRIG_TAP = 0;
    public int id;
    public String name;
    public boolean visible;
    public boolean assigned = false;
    public int x = Integer.MIN_VALUE;
    public int y = Integer.MIN_VALUE;
    public float scale = 1.0f;
    public int wPx = 200;
    public int hPx = 200;
    public int opacity = 20;
    public int radiusDp = 10;
    public boolean dots = true;
    public boolean drag = true;
    public int trigger = 0;
    public int action = 1;
    public int count = 0;
    public int recCount = 1;
    public int holdMs = 100;
    public int intervalMs = 100;
    public float speed = 1.0f;
    public boolean hasRec = false;

    public WinCfg(int i) {
        this.id = i;
        this.name = Lang.t("窗口", "Window ") + (i + 1);
    }

    public String modeName() {
        return this.action == 0 ? "multi" : "seq";
    }

    public String actionName() {
        int i = this.action;
        if (i == 0) {
            return Lang.t("同时", "Together");
        }
        if (i != 2) {
            return Lang.t("顺序", "In order");
        }
        return Lang.t("录制", "Recording");
    }

    public String triggerName() {
        String str;
        String str2;
        if (this.trigger == 1) {
            str = "按住";
            str2 = "Hold";
        } else {
            str = "点击";
            str2 = "Tap";
        }
        return Lang.t(str, str2);
    }

    public String countName() {
        if (this.count <= 0) {
            return Lang.t("无限", "∞");
        }
        return this.count + Lang.t(" 次", "x");
    }

    public String sizeName() {
        if (this.wPx > 0 && this.hPx > 0) {
            return this.wPx + "×" + this.hPx;
        }
        return Math.round(this.scale * 96.0f) + "dp";
    }

    public String holdName() {
        if (this.holdMs < 0) {
            return Lang.t("跟随", "Follow");
        }
        return this.holdMs + "ms";
    }

    public String summary() {
        if (this.action == 2) {
            StringBuilder sb = new StringBuilder();
            sb.append(countName());
            sb.append(" · ");
            sb.append(String.format(Locale.US, "%.1fx", Float.valueOf(this.speed)));
            sb.append(this.hasRec ? "" : Lang.t(" · 无录制", " · No recording"));
            return sb.toString();
        }
        return this.intervalMs + "ms · " + countName() + " · " + actionName();
    }

    public JSONObject toJson() {
        JSONObject jSONObject = new JSONObject();
        try {
            jSONObject.put("id", this.id);
            jSONObject.put("name", this.name);
            jSONObject.put("vis", this.visible);
            jSONObject.put("x", this.x);
            jSONObject.put("y", this.y);
            jSONObject.put("scale", this.scale);
            jSONObject.put("w", this.wPx);
            jSONObject.put("h", this.hPx);
            jSONObject.put("opacity", this.opacity);
            jSONObject.put("radius", this.radiusDp);
            jSONObject.put("dots", this.dots);
            jSONObject.put("drag", this.drag);
            jSONObject.put("trigger", this.trigger);
            jSONObject.put("action", this.action);
            jSONObject.put("count", this.count);
            jSONObject.put("recCount", this.recCount);
            jSONObject.put("hold", this.holdMs);
            jSONObject.put("interval", this.intervalMs);
            jSONObject.put("speed", this.speed);
            jSONObject.put("hasRec", this.hasRec);
        } catch (Exception unused) {
        }
        return jSONObject;
    }

    public static WinCfg fromJson(int i, String str) {
        WinCfg winCfg = new WinCfg(i);
        if (str != null && !str.isEmpty()) {
            try {
                JSONObject jSONObject = new JSONObject(str);
                winCfg.name = jSONObject.optString("name", winCfg.name);
                winCfg.visible = jSONObject.optBoolean("vis", false);
                winCfg.x = jSONObject.optInt("x", Integer.MIN_VALUE);
                winCfg.y = jSONObject.optInt("y", Integer.MIN_VALUE);
                winCfg.scale = (float) jSONObject.optDouble("scale", 1.0d);
                winCfg.wPx = jSONObject.optInt("w", 200);
                winCfg.hPx = jSONObject.optInt("h", 200);
                winCfg.opacity = jSONObject.optInt("opacity", 20);
                winCfg.radiusDp = jSONObject.optInt("radius", 10);
                winCfg.dots = jSONObject.optBoolean("dots", true);
                winCfg.drag = jSONObject.optBoolean("drag", true);
                winCfg.trigger = jSONObject.optInt("trigger", 0);
                winCfg.action = jSONObject.optInt("action", 1);
                winCfg.count = jSONObject.optInt("count", 0);
                winCfg.recCount = jSONObject.optInt("recCount", 1);
                winCfg.holdMs = jSONObject.optInt("hold", 100);
                winCfg.intervalMs = jSONObject.optInt("interval", 100);
                winCfg.speed = (float) jSONObject.optDouble("speed", 1.0d);
                winCfg.hasRec = jSONObject.optBoolean("hasRec", false);
            } catch (Exception unused) {
            }
            winCfg.clamp();
        }
        return winCfg;
    }

    public void clamp() {
        this.scale = Math.max(0.6f, Math.min(1.6f, this.scale));
        this.wPx = Math.max(0, Math.min(4000, this.wPx));
        int iMax = Math.max(0, Math.min(4000, this.hPx));
        this.hPx = iMax;
        int i = this.wPx;
        if (i > 0 && i < 48) {
            this.wPx = 48;
        }
        if (iMax > 0 && iMax < 48) {
            this.hPx = 48;
        }
        this.opacity = Math.max(10, Math.min(100, this.opacity));
        this.radiusDp = Math.max(0, Math.min(48, this.radiusDp));
        this.trigger = this.trigger == 1 ? 1 : 0;
        int i2 = this.action;
        if (i2 < 0 || i2 > 2) {
            this.action = 1;
        }
        this.count = Math.max(0, Math.min(1000000, this.count));
        this.recCount = Math.max(0, Math.min(1000000, this.recCount));
        int i3 = this.holdMs;
        if (i3 < 0) {
            this.holdMs = -1;
        } else {
            this.holdMs = Math.max(1, Math.min(2000, i3));
        }
        this.intervalMs = Math.max(1, Math.min(60000, this.intervalMs));
        this.speed = Math.max(0.1f, Math.min(100.0f, this.speed));
        String str = this.name;
        if (str == null || str.trim().isEmpty()) {
            this.name = Lang.t("窗口", "Window ") + (this.id + 1);
        }
    }
}
