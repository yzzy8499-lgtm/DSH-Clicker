package com.fx.relay;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

/* loaded from: classes.dex */
public final class LastScreen {
    private static final String KEY = "last";
    private static final String PREF = "fxui";

    private LastScreen() {
    }

    public static void remember(Context context, String str) {
        try {
            context.getSharedPreferences(PREF, 0).edit().putString(KEY, str).apply();
        } catch (Throwable th) {
        }
    }

    public static void reopen(Activity activity) {
        Intent intent;
        try {
            String string = activity.getSharedPreferences(PREF, 0).getString(KEY, "");
            if (string != null && !string.isEmpty()) {
                remember(activity, "");
                try {
                    if (string.startsWith("settings:")) {
                        intent = new Intent(activity, (Class<?>) WinSettingsActivity.class);
                        intent.putExtra(WinSettingsActivity.EXTRA_WIN, Integer.parseInt(string.substring("settings:".length())));
                    } else if (!"manager".equals(string)) {
                        intent = null;
                    } else {
                        intent = new Intent(activity, (Class<?>) FloatManagerActivity.class);
                    }
                    if (intent == null) {
                        return;
                    }
                    try {
                        activity.startActivity(intent);
                    } catch (Throwable th) {
                    }
                } catch (Throwable th2) {
                }
            }
        } catch (Throwable th3) {
        }
    }
}
