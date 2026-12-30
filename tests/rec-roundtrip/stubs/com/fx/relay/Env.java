package com.fx.relay;
import android.content.Context;
public final class Env {
    public static int rotation(Context c) { return 0; }
    public static int[] realSize(Context c) { return new int[]{1080, 2404}; }
    public static int dp(Context c, float v) { return Math.round(v); }
}
