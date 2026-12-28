package com.fx.relay;

import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.VisibleForTesting;

/* loaded from: classes.dex */
public final class Ui {
    private Ui() {
    }

    public static void pressable(View view) {
        if (view == null) {
            return;
        }
        view.setOnTouchListener(new View.OnTouchListener() { // from class: com.fx.relay.Ui.1
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view2, MotionEvent motionEvent) {
                return Ui.lambda$pressable$0(view2, motionEvent);
            }
        });
    }

    static boolean lambda$pressable$0(View view, MotionEvent motionEvent) {
        switch (motionEvent.getActionMasked()) {
            case WinCfg.ACT_SIMUL /* 0 */:
                view.setAlpha(0.55f);
                break;
            case 1:
            case VisibleForTesting.PACKAGE_PRIVATE /* 3 */:
                view.setAlpha(1.0f);
                break;
        }
        return false;
    }

    public static void pressableAll(View view) {
        if (view == null) {
            return;
        }
        if (view.isClickable()) {
            pressable(view);
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                pressableAll(viewGroup.getChildAt(i));
            }
        }
    }
}
