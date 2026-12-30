package com.fx.relay;

import android.app.Activity;
import android.util.Log;
import java.lang.reflect.Method;
import rikka.shizuku.Shizuku;

/* Recovered from the v1.7 APK and cleaned for rebuilding. */
public final class ShizukuEx {
    private static final String TAG = "fxrelay";

    private ShizukuEx() {
    }

    public static boolean binderAlive() {
        try {
            return Shizuku.pingBinder();
        } catch (Throwable unused) {
            return false;
        }
    }

    public static boolean granted() {
        try {
            return Shizuku.checkSelfPermission() == 0;
        } catch (Throwable unused) {
            return false;
        }
    }

    public static boolean ready() {
        return binderAlive() && granted();
    }

    public static void request(Activity activity) {
        try {
            Shizuku.requestPermission(0);
        } catch (Throwable th) {
            Log.w(TAG, "requestPermission failed", th);
        }
    }

    public static Process newProcess(String[] strArr) throws Exception {
        Method declaredMethod = Shizuku.class.getDeclaredMethod("newProcess", String[].class, String[].class, String.class);
        declaredMethod.setAccessible(true);
        return (Process) declaredMethod.invoke(null, strArr, null, null);
    }

    public static String versionText() {
        try {
            return "v" + Shizuku.getVersion() + " uid=" + Shizuku.getUid();
        } catch (Throwable unused) {
            return "—";
        }
    }
}
