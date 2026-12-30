package com.fx.relay;

import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

/* Recovered from the v1.7 APK and cleaned for rebuilding. */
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
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            view.setAlpha(0.55f);
            return false;
        }
        if (actionMasked != 1 && actionMasked != 3) {
            return false;
        }
        view.setAlpha(1.0f);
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
