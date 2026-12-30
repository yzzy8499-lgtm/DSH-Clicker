package com.fx.relay;

import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Insets;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/* Recovered from the v1.7 APK and cleaned for rebuilding. */
public final class FloatWin {
    private static final int BOX_DP = 96;
    private static final int[] DOT_COLORS = {-14776091, -13730510, -1684967, -9823334, -16743537};
    private static final int FORM_DP = 238;
    private static final int MARKER_DP = 31;
    private static final int POINT_PAGE_DP = 208;
    WinCfg cfg;
    private boolean dragging;
    private boolean expanded;
    private View face;
    private ScrollView form;
    private boolean formBinding;
    private LinearLayout formBox;
    private boolean held;
    final int id;
    private View lineView;
    private WindowManager.LayoutParams lp;
    private TextView name;
    private View ptForm;
    private TextView recFab;
    private WindowManager.LayoutParams recFabLp;
    private View root;
    private final RelayService svc;
    private final WindowManager wm;
    private int ptFormIdx = -1;
    private final float[] downRaw = new float[2];
    private final int[] dragStart = new int[2];
    private int lastRot = -1;
    private int offX = 0;
    private int offY = 0;
    private long lastExclPush = 0;
    private final List<View> dots = new ArrayList();
    private final List<WindowManager.LayoutParams> dotLps = new ArrayList();
    private final List<View> endDots = new ArrayList();
    private final List<WindowManager.LayoutParams> endLps = new ArrayList();
    private boolean recSwitchOn = false;
    private final Handler recHandler = new Handler(Looper.getMainLooper());
    private boolean recBlinkOn = false;
    private final Runnable recBlink = new Runnable() { // from class: com.fx.relay.FloatWin.1
        @Override // java.lang.Runnable
        public void run() {
            if (FloatWin.this.recFab == null) {
                return;
            }
            if (FloatWin.this.svc.recWin() != FloatWin.this.id) {
                FloatWin.this.recFab.setAlpha(1.0f);
                return;
            }
            FloatWin floatWin = FloatWin.this;
            floatWin.recBlinkOn = !floatWin.recBlinkOn;
            FloatWin.this.recFab.setAlpha(FloatWin.this.recBlinkOn ? 1.0f : 0.35f);
            FloatWin.this.recHandler.postDelayed(this, 450L);
        }
    };

    interface IntSink {
        void on(int i);
    }

    public FloatWin(RelayService relayService, int i) {
        Lang.en(relayService);
        this.svc = relayService;
        this.id = i;
        this.wm = (WindowManager) relayService.getSystemService("window");
        this.cfg = WinStore.get(relayService, i);
    }

    public void rebuildLang() {
        closePointForm();
        rebuildDots();
        if (this.expanded) {
            buildForm();
        }
        syncRecFab();
    }

    public boolean isShown() {
        return this.root != null;
    }

    public int dotColor() {
        int[] iArr = DOT_COLORS;
        return iArr[this.id % iArr.length];
    }

    public int dp(float f) {
        return Env.dp(this.svc, f);
    }

    private int boxW() {
        return this.cfg.wPx > 0 ? this.cfg.wPx : dp(this.cfg.scale * 96.0f);
    }

    private int boxH() {
        return this.cfg.hPx > 0 ? this.cfg.hPx : dp(this.cfg.scale * 96.0f);
    }

    private WindowManager.LayoutParams baseLp(int i, int i2) {
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(i, i2, 2038, 8389160, -3);
        layoutParams.gravity = 8388659;
        return layoutParams;
    }

    public void show() {
        if (this.root != null) {
            return;
        }
        this.cfg = WinStore.get(this.svc, this.id);
        try {
            View viewInflate = LayoutInflater.from(this.svc).inflate(R.layout.overlay_win, (ViewGroup) null);
            this.root = viewInflate;
            this.face = viewInflate.findViewById(R.id.winFace);
            this.form = (ScrollView) this.root.findViewById(R.id.winForm);
            this.formBox = (LinearLayout) this.root.findViewById(R.id.winFormBox);
            this.lp = baseLp(boxW(), boxH());
            int[] iArrRealSize = Env.realSize(this.svc);
            if (this.cfg.x == Integer.MIN_VALUE) {
                this.lp.x = dp(8.0f);
                this.lp.y = Math.max(dp(24.0f), iArrRealSize[1] / 8) + ((this.id % 5) * dp(108.0f));
            } else {
                this.lp.x = this.cfg.x;
                this.lp.y = this.cfg.y;
            }
            this.wm.addView(this.root, this.lp);
            bind();
            applyStyle();
            measureOffset();
            layoutSelf();
            rebuildDots();
            this.lastRot = Env.rotation(this.svc);
            refresh();
            this.svc.pushExcl();
        } catch (Throwable th) {
            this.root = null;
            SysToast.show(this.svc, Lang.t("无法显示悬浮窗: ", "Can't show floating window: ") + th.getMessage(), 1);
        }
    }

    public void hide() {
        hideRecFab();
        this.recSwitchOn = false;
        closePointForm();
        try {
            Iterator<View> it = this.dots.iterator();
            while (it.hasNext()) {
                this.wm.removeView(it.next());
            }
        } catch (Throwable unused) {
        }
        this.dots.clear();
        this.dotLps.clear();
        removeEndsAndLine();
        try {
            View view = this.root;
            if (view != null) {
                this.wm.removeView(view);
            }
        } catch (Throwable unused2) {
        }
        this.root = null;
        this.lp = null;
        this.held = false;
        this.expanded = false;
    }

    private void press(View view, final Runnable runnable) {
        view.setOnTouchListener(new View.OnTouchListener() { // from class: com.fx.relay.FloatWin.2
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view2, MotionEvent motionEvent) {
                return FloatWin.lambda$press$0(runnable, view2, motionEvent);
            }
        });
    }

    static boolean lambda$press$0(Runnable runnable, View view, MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            view.setAlpha(0.5f);
            runnable.run();
        } else if (actionMasked == 1 || actionMasked == 3) {
            view.setAlpha(1.0f);
        }
        return true;
    }

    private void bindGear() {
        final float[] fArr = new float[2];
        final int[] iArr = new int[2];
        final boolean[] zArr = {false};
        ((TextView) this.root.findViewById(R.id.winCfg)).setOnTouchListener(new View.OnTouchListener() { // from class: com.fx.relay.FloatWin.3
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return FloatWin.this.lambda$bindGear$1(fArr, iArr, zArr, view, motionEvent);
            }
        });
    }

    public boolean lambda$bindGear$1(float[] fArr, int[] iArr, boolean[] zArr, View view, MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            fArr[0] = motionEvent.getRawX();
            fArr[1] = motionEvent.getRawY();
            iArr[0] = this.lp.x;
            iArr[1] = this.lp.y;
            zArr[0] = false;
            view.setAlpha(0.5f);
            return true;
        }
        if (actionMasked == 1) {
            view.setAlpha(1.0f);
            if (zArr[0]) {
                savePos();
                this.svc.pushExcl();
            } else {
                if (this.svc.isRunning(this.id) || this.svc.recWin() == this.id) {
                    this.svc.stopWin(this.id);
                }
                setExpanded(true);
            }
            return true;
        }
        if (actionMasked != 2) {
            if (actionMasked != 3) {
                return true;
            }
            view.setAlpha(1.0f);
            if (zArr[0]) {
                savePos();
                this.svc.pushExcl();
            }
            return true;
        }
        if (!zArr[0]) {
            float scaledTouchSlop = ViewConfiguration.get(this.svc).getScaledTouchSlop();
            zArr[0] = Math.abs(motionEvent.getRawX() - fArr[0]) > scaledTouchSlop || Math.abs(motionEvent.getRawY() - fArr[1]) > scaledTouchSlop;
        }
        if (zArr[0]) {
            this.lp.x = (int) (iArr[0] + (motionEvent.getRawX() - fArr[0]));
            this.lp.y = (int) (iArr[1] + (motionEvent.getRawY() - fArr[1]));
            clampLp();
            try {
                this.wm.updateViewLayout(this.root, this.lp);
            } catch (Throwable unused) {
            }
            pushExclMoving();
        }
        return true;
    }

    private void bind() {
        this.name = (TextView) this.root.findViewById(R.id.winName);
        bindGear();
        this.face.setOnTouchListener(new View.OnTouchListener() { // from class: com.fx.relay.FloatWin.4
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return FloatWin.this.lambda$bind$3(view, motionEvent);
            }
        });
        final float[] fArr = new float[2];
        final int[] iArr = new int[2];
        this.root.findViewById(R.id.winGrip).setOnTouchListener(new View.OnTouchListener() { // from class: com.fx.relay.FloatWin.5
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return FloatWin.this.lambda$bind$4(fArr, iArr, view, motionEvent);
            }
        });
    }

    public void lambda$bind$2() {
        this.svc.toggleWin(this.id);
    }

    /* JADX WARN: Code duplicated, block: B:48:0x00eb  */
    public boolean lambda$bind$3(View view, MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            this.downRaw[0] = motionEvent.getRawX();
            this.downRaw[1] = motionEvent.getRawY();
            this.dragStart[0] = this.lp.x;
            this.dragStart[1] = this.lp.y;
            this.dragging = false;
            view.setAlpha(0.8f);
            if (this.cfg.trigger == 1) {
                this.held = true;
                if (this.cfg.action == 2) {
                    this.svc.playWin(this.id, true);
                } else {
                    this.svc.startWin(this.id);
                }
            }
            return true;
        }
        if (actionMasked == 1) {
            view.setAlpha(1.0f);
            if (this.dragging) {
                this.dragging = false;
                savePos();
                this.svc.pushExcl();
                if (this.held) {
                    this.held = false;
                    this.svc.stopWin(this.id);
                }
            } else if (this.cfg.trigger == 1) {
                if (this.held) {
                    this.held = false;
                    this.svc.stopWin(this.id);
                }
            } else if (this.cfg.action == 2) {
                if (this.svc.isRunning(this.id)) {
                    this.svc.stopWin(this.id);
                } else {
                    int iRecWin = this.svc.recWin();
                    int i = this.id;
                    if (iRecWin == i) {
                        this.svc.stopWin(this.id);
                    } else {
                        this.svc.playWin(i);
                    }
                }
            } else {
                this.svc.toggleWin(this.id);
            }
            return true;
        }
        if (actionMasked != 2) {
            if (actionMasked != 3) {
                return true;
            }
            view.setAlpha(1.0f);
            if (this.dragging) {
                this.dragging = false;
                savePos();
            }
            this.held = false;
            return true;
        }
        if (!this.dragging) {
            float fAbs = Math.abs(motionEvent.getRawX() - this.downRaw[0]);
            float fAbs2 = Math.abs(motionEvent.getRawY() - this.downRaw[1]);
            float scaledTouchSlop = ViewConfiguration.get(this.svc).getScaledTouchSlop();
            if (fAbs > scaledTouchSlop || fAbs2 > scaledTouchSlop) {
                this.dragging = true;
            }
        }
        if (this.dragging && this.cfg.drag) {
            this.lp.x = (int) (this.dragStart[0] + (motionEvent.getRawX() - this.downRaw[0]));
            this.lp.y = (int) (this.dragStart[1] + (motionEvent.getRawY() - this.downRaw[1]));
            clampLp();
            try {
                this.wm.updateViewLayout(this.root, this.lp);
            } catch (Throwable unused) {
            }
            pushExclMoving();
        }
        return true;
    }

    public boolean lambda$bind$4(float[] fArr, int[] iArr, View view, MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            fArr[0] = motionEvent.getRawX();
            fArr[1] = motionEvent.getRawY();
            iArr[0] = this.lp.x;
            iArr[1] = this.lp.y;
            return true;
        }
        if (actionMasked != 1) {
            if (actionMasked == 2) {
                this.lp.x = (int) (iArr[0] + (motionEvent.getRawX() - fArr[0]));
                this.lp.y = (int) (iArr[1] + (motionEvent.getRawY() - fArr[1]));
                clampLp();
                try {
                    this.wm.updateViewLayout(this.root, this.lp);
                } catch (Throwable unused) {
                }
                return true;
            }
            if (actionMasked != 3) {
                return true;
            }
        }
        savePos();
        this.svc.pushExcl();
        return true;
    }

    public boolean dragTouch(View view, MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            this.downRaw[0] = motionEvent.getRawX();
            this.downRaw[1] = motionEvent.getRawY();
            this.dragStart[0] = this.lp.x;
            this.dragStart[1] = this.lp.y;
            return true;
        }
        if (actionMasked != 1) {
            if (actionMasked == 2) {
                this.lp.x = (int) (this.dragStart[0] + (motionEvent.getRawX() - this.downRaw[0]));
                this.lp.y = (int) (this.dragStart[1] + (motionEvent.getRawY() - this.downRaw[1]));
                clampLp();
                try {
                    this.wm.updateViewLayout(this.root, this.lp);
                } catch (Throwable unused) {
                }
                return true;
            }
            if (actionMasked != 3) {
                return true;
            }
        }
        savePos();
        this.svc.pushExcl();
        return true;
    }

    private void clampLp() {
        int[] iArrRealSize = Env.realSize(this.svc);
        int width = this.root.getWidth();
        int height = this.root.getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        WindowManager.LayoutParams layoutParams = this.lp;
        int i = this.offX;
        layoutParams.x = Math.max(-i, Math.min((iArrRealSize[0] - width) - i, layoutParams.x));
        WindowManager.LayoutParams layoutParams2 = this.lp;
        int i2 = this.offY;
        layoutParams2.y = Math.max(-i2, Math.min((iArrRealSize[1] - height) - i2, layoutParams2.y));
    }

    public void layoutSelf() {
        if (this.root == null) {
            return;
        }
        int[] iArrRealSize = Env.realSize(this.svc);
        int width = this.root.getWidth();
        int height = this.root.getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        int iMin = Math.min(Math.max(0, this.lp.x + this.offX), Math.max(0, iArrRealSize[0] - width));
        int iMin2 = Math.min(Math.max(0, this.lp.y + this.offY), Math.max(0, iArrRealSize[1] - height));
        this.lp.x = iMin - this.offX;
        this.lp.y = iMin2 - this.offY;
        try {
            this.wm.updateViewLayout(this.root, this.lp);
        } catch (Throwable unused) {
        }
    }

    private void pushExclMoving() {
        long jUptimeMillis = SystemClock.uptimeMillis();
        if (jUptimeMillis - this.lastExclPush < 60) {
            return;
        }
        this.lastExclPush = jUptimeMillis;
        this.svc.pushExcl();
    }

    private void savePos() {
        View view = this.root;
        if (view == null) {
            return;
        }
        int[] iArr = new int[2];
        view.getLocationOnScreen(iArr);
        this.cfg.x = iArr[0] - this.offX;
        this.cfg.y = iArr[1] - this.offY;
        WinStore.save(this.svc, this.cfg);
    }

    private void measureOffset() {
        View view = this.root;
        if (view == null || this.lp == null || view.getWidth() <= 0) {
            return;
        }
        int[] iArr = new int[2];
        this.root.getLocationOnScreen(iArr);
        this.offX = iArr[0] - this.lp.x;
        this.offY = iArr[1] - this.lp.y;
        WindowInsets rootWindowInsets = this.root.getRootWindowInsets();
        if (rootWindowInsets != null) {
            Insets insets = rootWindowInsets.getInsets(WindowInsets.Type.systemBars());
            if (this.offY == 0 && insets.top > 0) {
                this.offY = insets.top;
            }
            if (this.offX != 0 || insets.left <= 0) {
                return;
            }
            this.offX = insets.left;
        }
    }

    private GradientDrawable round(int i, float f) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(dp(f));
        gradientDrawable.setColor(i);
        return gradientDrawable;
    }

    private void applyStyle() {
        if (this.root == null) {
            return;
        }
        float f = this.cfg.scale;
        if (this.expanded) {
            GradientDrawable gradientDrawableRound = round(-1, this.cfg.radiusDp);
            gradientDrawableRound.setStroke(dp(2.0f), -2564378);
            this.root.setBackground(gradientDrawableRound);
            this.root.setAlpha(1.0f);
        } else {
            GradientDrawable gradientDrawableRound2 = round(-233629920, this.cfg.radiusDp);
            gradientDrawableRound2.setStroke(dp(2.0f), -1);
            this.root.setBackground(gradientDrawableRound2);
            this.root.setAlpha(this.cfg.opacity / 100.0f);
        }
        this.name.setTextColor(this.expanded ? -15723496 : nameColor());
        TextView textView = (TextView) this.root.findViewById(R.id.winCfg);
        textView.setTextColor(-1);
        textView.setVisibility(this.expanded ? 8 : 0);
        TextView textView2 = (TextView) this.root.findViewById(R.id.winRec);
        if (textView2 != null) {
            textView2.setVisibility(8);
        }
        WindowManager.LayoutParams layoutParams = this.lp;
        if (layoutParams != null) {
            if (this.expanded) {
                layoutParams.width = dp(f * 238.0f);
                this.lp.height = -2;
            } else {
                layoutParams.width = boxW();
                this.lp.height = boxH();
            }
            try {
                this.wm.updateViewLayout(this.root, this.lp);
            } catch (Throwable unused) {
            }
        }
    }

    private TextView tv(String str, float f, int i, boolean z) {
        TextView textView = new TextView(this.svc);
        textView.setText(str);
        textView.setTextSize(2, this.cfg.scale * f);
        textView.setTextColor(i);
        textView.setGravity(16);
        if (z) {
            textView.getPaint().setFakeBoldText(true);
        }
        return textView;
    }

    private TextView chip(String str, boolean z, float f) {
        TextView textView = new TextView(this.svc);
        textView.setText(str);
        textView.setTextSize(2, this.cfg.scale * f);
        textView.setGravity(17);
        textView.setBackground(round(z ? -14326805 : -1183242, 8.0f));
        textView.setTextColor(z ? -1 : -15723496);
        return textView;
    }

    private TextView chipGray(String str, float f) {
        TextView textView = new TextView(this.svc);
        textView.setText(str);
        textView.setTextSize(2, this.cfg.scale * f);
        textView.setGravity(17);
        textView.setBackground(round(-1644049, 8.0f));
        textView.setTextColor(-15723496);
        return textView;
    }

    private void addRow(View view, int i) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(i);
        this.formBox.addView(view, layoutParams);
    }

    private LinearLayout chipRow(String[] strArr, int i, int[] iArr, final int i2) {
        final LinearLayout linearLayout = new LinearLayout(this.svc);
        linearLayout.setOrientation(0);
        int i3 = 0;
        while (i3 < strArr.length) {
            final int i4 = iArr[i3];
            TextView textViewChip = chip(strArr[i3], i == i4, 10.0f);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, dp(28.0f), 1.0f);
            layoutParams.setMarginStart(i3 == 0 ? 0 : dp(3.0f));
            textViewChip.setLayoutParams(layoutParams);
            final int i5 = i3;
            textViewChip.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.6
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    FloatWin.this.lambda$chipRow$5(i2, i4, linearLayout, i5, view);
                }
            });
            linearLayout.addView(textViewChip);
            i3++;
        }
        return linearLayout;
    }

    public void lambda$chipRow$5(int i, int i2, LinearLayout linearLayout, int i3, View view) {
        setChipValue(i, i2);
        int i4 = 0;
        while (i4 < linearLayout.getChildCount()) {
            TextView textView = (TextView) linearLayout.getChildAt(i4);
            boolean z = i4 == i3;
            textView.setBackground(round(z ? -14326805 : -1183242, 8.0f));
            textView.setTextColor(z ? -1 : -15723496);
            i4++;
        }
    }

    private void setChipValue(int i, int i2) {
        if (i == 0) {
            this.cfg.action = i2;
        } else {
            this.cfg.trigger = i2;
        }
        commit();
    }

    private void stepper(String str, String str2, final Runnable runnable, final Runnable runnable2, final Runnable runnable3) {
        LinearLayout linearLayout = new LinearLayout(this.svc);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        TextView textViewTv = tv(str, 10.0f, -10853262, false);
        textViewTv.setLayoutParams(new LinearLayout.LayoutParams(dp(44.0f), dp(28.0f)));
        linearLayout.addView(textViewTv);
        TextView textViewChip = chip("−", false, 13.0f);
        textViewChip.setLayoutParams(new LinearLayout.LayoutParams(dp(30.0f), dp(28.0f)));
        textViewChip.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                runnable.run();
            }
        });
        linearLayout.addView(textViewChip);
        TextView textViewTv2 = tv(str2, 10.0f, -15723496, true);
        textViewTv2.setGravity(17);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, dp(28.0f), 1.0f);
        layoutParams.setMarginStart(dp(3.0f));
        layoutParams.setMarginEnd(dp(3.0f));
        textViewTv2.setLayoutParams(layoutParams);
        if (runnable3 != null) {
            textViewTv2.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.8
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    runnable3.run();
                }
            });
        }
        linearLayout.addView(textViewTv2);
        TextView textViewChip2 = chip("＋", false, 13.0f);
        textViewChip2.setLayoutParams(new LinearLayout.LayoutParams(dp(30.0f), dp(28.0f)));
        textViewChip2.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.9
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                runnable2.run();
            }
        });
        linearLayout.addView(textViewChip2);
        addRow(linearLayout, 4);
    }

    private EditText numField(String str, int i, int i2, final IntSink intSink) {
        EditText editText = new EditText(this.svc);
        editText.setText(str);
        editText.setTextSize(2, this.cfg.scale * 10.0f);
        editText.setInputType(2);
        editText.setGravity(17);
        editText.setBackground(round(-1183242, 8.0f));
        editText.setTextColor(-15723496);
        editText.setPadding(0, 0, 0, 0);
        editText.setSingleLine(true);
        editText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(i2)});
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(i), dp(28.0f));
        layoutParams.setMarginStart(dp(2.0f));
        editText.setLayoutParams(layoutParams);
        editText.addTextChangedListener(new TextWatcher() { // from class: com.fx.relay.FloatWin.10
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i3, int i4, int i5) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i3, int i4, int i5) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                if (FloatWin.this.formBinding || editable.length() == 0) {
                    return;
                }
                try {
                    intSink.on(Integer.parseInt(editable.toString()));
                } catch (Exception unused) {
                }
            }
        });
        return editText;
    }

    private EditText speedField() {
        EditText editText = new EditText(this.svc);
        editText.setText(speedText());
        editText.setTextSize(2, this.cfg.scale * 10.0f);
        editText.setInputType(8194);
        editText.setGravity(17);
        editText.setBackground(round(-1183242, 8.0f));
        editText.setTextColor(-15723496);
        editText.setPadding(0, 0, 0, 0);
        editText.setSingleLine(true);
        editText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(6)});
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(62.0f), dp(28.0f));
        layoutParams.setMarginStart(dp(2.0f));
        editText.setLayoutParams(layoutParams);
        editText.addTextChangedListener(new TextWatcher() { // from class: com.fx.relay.FloatWin.11
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                if (FloatWin.this.formBinding || editable.length() == 0) {
                    return;
                }
                try {
                    FloatWin.this.cfg.speed = Float.parseFloat(editable.toString());
                    FloatWin.this.commitQuiet();
                } catch (Exception unused) {
                }
            }
        });
        return editText;
    }

    private LinearLayout fieldRow(String str, View view, String str2, View view2, int i) {
        LinearLayout linearLayout = new LinearLayout(this.svc);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        TextView textViewTv = tv(str, 10.0f, -10853262, false);
        textViewTv.setLayoutParams(new LinearLayout.LayoutParams(dp(44.0f), dp(28.0f)));
        linearLayout.addView(textViewTv);
        linearLayout.addView(view);
        if (str2 != null) {
            TextView textViewTv2 = tv(str2, 9.0f, -7695456, false);
            textViewTv2.setLayoutParams(new LinearLayout.LayoutParams(dp(16.0f), dp(28.0f)));
            textViewTv2.setGravity(17);
            linearLayout.addView(textViewTv2);
        }
        if (view2 != null) {
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(i > 0 ? dp(i) : -2, dp(28.0f));
            layoutParams.setMarginStart(dp(2.0f));
            view2.setLayoutParams(layoutParams);
            linearLayout.addView(view2);
        }
        return linearLayout;
    }

    private CheckBox smallCheck(String str, boolean z) {
        CheckBox checkBox = new CheckBox(this.svc);
        checkBox.setText(str);
        checkBox.setTextSize(2, this.cfg.scale * 9.0f);
        checkBox.setTextColor(-10853262);
        checkBox.setButtonTintList(ColorStateList.valueOf(-15723496));
        checkBox.setChecked(z);
        checkBox.setPadding(0, 0, 0, 0);
        return checkBox;
    }

    private void buildForm() {
        String str;
        String str2;
        String str3;
        String str4;
        String str5;
        String str6;
        LinearLayout linearLayout = this.formBox;
        if (linearLayout != null) {
            this.formBinding = true;
            linearLayout.removeAllViews();
            LinearLayout linearLayout2 = new LinearLayout(this.svc);
            linearLayout2.setOrientation(0);
            linearLayout2.setGravity(16);
            linearLayout2.setOnTouchListener(new View.OnTouchListener() { // from class: com.fx.relay.FloatWin.12
                @Override // android.view.View.OnTouchListener
                public final boolean onTouch(View view, MotionEvent motionEvent) {
                    return FloatWin.this.dragTouch(view, motionEvent);
                }
            });
            TextView textViewTv = tv(this.cfg.name, 11.0f, -15723496, true);
            textViewTv.setLayoutParams(new LinearLayout.LayoutParams(0, dp(30.0f), 1.0f));
            linearLayout2.addView(textViewTv);
            TextView textViewChipGray = chipGray(Lang.t("收起", "Close"), 10.0f);
            textViewChipGray.setLayoutParams(new LinearLayout.LayoutParams(dp(52.0f), dp(30.0f)));
            textViewChipGray.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.13
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    FloatWin.this.lambda$buildForm$9(view);
                }
            });
            linearLayout2.addView(textViewChipGray);
            this.formBox.addView(linearLayout2);
            addRow(chipRow(new String[]{Lang.t("点击", "Tap"), Lang.t("按住", "Hold")}, this.cfg.trigger, new int[]{0, 1}, 1), 6);
            addRow(chipRow(new String[]{Lang.t("同时", "Together"), Lang.t("顺序", "In order"), Lang.t("录制", "Recording")}, this.cfg.action, new int[]{0, 1, 2}, 0), 4);
            final boolean z = this.cfg.action == 2;
            WinCfg winCfg = this.cfg;
            int i = z ? winCfg.recCount : winCfg.count;
            boolean z2 = i <= 0;
            EditText editTextNumField = numField(i <= 0 ? "0" : String.valueOf(i), 58, 7, new IntSink() { // from class: com.fx.relay.FloatWin.14
                @Override // com.fx.relay.FloatWin.IntSink
                public final void on(int i2) {
                    FloatWin.this.lambda$buildForm$10(z, i2);
                }
            });
            editTextNumField.setEnabled(!z2);
            editTextNumField.setAlpha(z2 ? 0.4f : 1.0f);
            CheckBox checkBoxSmallCheck = smallCheck(Lang.t("无限", "∞"), z2);
            checkBoxSmallCheck.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.fx.relay.FloatWin.15
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public final void onCheckedChanged(CompoundButton compoundButton, boolean z3) {
                    FloatWin.this.lambda$buildForm$11(z, compoundButton, z3);
                }
            });
            addRow(fieldRow(Lang.t("次数", "Count"), editTextNumField, null, checkBoxSmallCheck, 0), 4);
            if (this.cfg.action != 2) {
                LinearLayout linearLayout3 = new LinearLayout(this.svc);
                linearLayout3.setOrientation(0);
                linearLayout3.setGravity(16);
                TextView textViewTv2 = tv(Lang.t("触点 ", "Points ") + (WinStore.points(this.svc, this.id).length / 2), 10.0f, -10853262, false);
                textViewTv2.setLayoutParams(new LinearLayout.LayoutParams(dp(44.0f), dp(28.0f)));
                linearLayout3.addView(textViewTv2);
                TextView textViewChip = chip("−", false, 12.0f);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(28.0f), dp(28.0f));
                layoutParams.setMarginStart(dp(3.0f));
                textViewChip.setLayoutParams(layoutParams);
                textViewChip.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.16
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        FloatWin.this.lambda$buildForm$13(view);
                    }
                });
                linearLayout3.addView(textViewChip);
                if (this.cfg.dots) {
                    str5 = "显示";
                    str6 = "Show";
                } else {
                    str5 = "隐藏";
                    str6 = "Hide";
                }
                TextView textViewChip2 = chip(Lang.t(str5, str6), this.cfg.dots, 10.0f);
                LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(dp(52.0f), dp(28.0f));
                layoutParams2.setMarginStart(dp(3.0f));
                textViewChip2.setLayoutParams(layoutParams2);
                textViewChip2.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.17
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        FloatWin.this.lambda$buildForm$14(view);
                    }
                });
                linearLayout3.addView(textViewChip2);
                addRow(linearLayout3, 4);
                addRow(addPointRow(Lang.t("--点击", "--Tap"), 0), 2);
                addRow(addPointRow(Lang.t("--滑动", "--Swipe"), 1), 2);
            }
            LinearLayout linearLayout4 = new LinearLayout(this.svc);
            linearLayout4.setOrientation(0);
            linearLayout4.setGravity(16);
            TextView textViewTv3 = tv(Lang.t("拖动", "Drag"), 10.0f, -10853262, false);
            textViewTv3.setLayoutParams(new LinearLayout.LayoutParams(dp(44.0f), dp(28.0f)));
            linearLayout4.addView(textViewTv3);
            TextView textViewChip3 = chip(Lang.t("开", "On"), this.cfg.drag, 10.0f);
            LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(dp(28.0f), dp(28.0f));
            layoutParams3.setMarginStart(dp(2.0f));
            textViewChip3.setLayoutParams(layoutParams3);
            textViewChip3.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.18
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    FloatWin.this.lambda$buildForm$15(view);
                }
            });
            linearLayout4.addView(textViewChip3);
            TextView textViewChip4 = chip(Lang.t("关", "Off"), !this.cfg.drag, 10.0f);
            LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(dp(28.0f), dp(28.0f));
            layoutParams4.setMarginStart(dp(2.0f));
            textViewChip4.setLayoutParams(layoutParams4);
            textViewChip4.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.19
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    FloatWin.this.lambda$buildForm$16(view);
                }
            });
            linearLayout4.addView(textViewChip4);
            addRow(linearLayout4, 4);
            if (this.cfg.action == 2) {
                addRow(fieldRow(Lang.t("倍速", "Speed"), speedField(), "x", null, 0), 4);
                LinearLayout linearLayout5 = new LinearLayout(this.svc);
                linearLayout5.setOrientation(0);
                linearLayout5.setGravity(16);
                TextView textViewTv4 = tv(Lang.t("录制开关", "Rec btn"), 10.0f, -10853262, false);
                textViewTv4.setLayoutParams(new LinearLayout.LayoutParams(dp(58.0f), dp(28.0f)));
                linearLayout5.addView(textViewTv4);
                TextView textViewChip5 = chip(Lang.t("开", "On"), this.recSwitchOn, 10.0f);
                LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(dp(28.0f), dp(28.0f));
                layoutParams5.setMarginStart(dp(2.0f));
                textViewChip5.setLayoutParams(layoutParams5);
                textViewChip5.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.20
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        FloatWin.this.setRecSwitch(true);
                    }
                });
                linearLayout5.addView(textViewChip5);
                TextView textViewChip6 = chip(Lang.t("关", "Off"), !this.recSwitchOn, 10.0f);
                LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(dp(28.0f), dp(28.0f));
                layoutParams6.setMarginStart(dp(2.0f));
                textViewChip6.setLayoutParams(layoutParams6);
                textViewChip6.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.21
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        FloatWin.this.setRecSwitch(false);
                    }
                });
                linearLayout5.addView(textViewChip6);
                if (this.recSwitchOn) {
                    str = "录制按钮已显示";
                    str2 = "Record button shown";
                } else {
                    str = "打开才显示录制按钮";
                    str2 = "Turn on to show record button";
                }
                TextView textViewTv5 = tv(Lang.t(str, str2), 9.0f, -10853262, false);
                LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(0, dp(28.0f), 1.0f);
                layoutParams7.setMarginStart(dp(6.0f));
                textViewTv5.setLayoutParams(layoutParams7);
                linearLayout5.addView(textViewTv5);
                addRow(linearLayout5, 4);
                LinearLayout linearLayout6 = new LinearLayout(this.svc);
                linearLayout6.setOrientation(0);
                linearLayout6.setGravity(16);
                if (this.cfg.hasRec) {
                    str3 = "已录制";
                    str4 = "Recorded";
                } else {
                    str3 = "还没录制";
                    str4 = "Not recorded";
                }
                TextView textViewTv6 = tv(Lang.t(str3, str4), 10.0f, -10853262, false);
                textViewTv6.setLayoutParams(new LinearLayout.LayoutParams(0, dp(28.0f), 1.0f));
                linearLayout6.addView(textViewTv6);
                TextView textViewChip7 = chip(Lang.t("清除", "Clear"), false, 10.0f);
                LinearLayout.LayoutParams layoutParams8 = new LinearLayout.LayoutParams(dp(46.0f), dp(28.0f));
                layoutParams8.setMarginStart(dp(3.0f));
                textViewChip7.setLayoutParams(layoutParams8);
                textViewChip7.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.22
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        FloatWin.this.lambda$buildForm$17(view);
                    }
                });
                linearLayout6.addView(textViewChip7);
                addRow(linearLayout6, 4);
            }
            this.formBinding = false;
            Ui.pressableAll(this.formBox);
        }
    }

    private LinearLayout addPointRow(String str, final int i) {
        LinearLayout linearLayout = new LinearLayout(this.svc);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        TextView textViewTv = tv(str, 10.0f, -10853262, false);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, dp(28.0f), 1.0f);
        layoutParams.setMarginStart(dp(18.0f));
        textViewTv.setLayoutParams(layoutParams);
        linearLayout.addView(textViewTv);
        TextView textViewChip = chip(Lang.t("添加", "Add"), false, 10.0f);
        textViewChip.setLayoutParams(new LinearLayout.LayoutParams(dp(52.0f), dp(28.0f)));
        textViewChip.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.23
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (!WinStore.addPoint(FloatWin.this.svc, FloatWin.this.id, i)) {
                    SysToast.show(FloatWin.this.svc, Lang.t("最多 20 个触点", "Max 20 points"), 0);
                } else {
                    FloatWin.this.rebuildDots();
                    FloatWin.this.commit();
                }
            }
        });
        linearLayout.addView(textViewChip);
        return linearLayout;
    }

    public void lambda$buildForm$9(View view) {
        setExpanded(false);
    }

    public void lambda$buildForm$10(boolean z, int i) {
        if (z) {
            this.cfg.recCount = i;
        } else {
            this.cfg.count = i;
        }
        commitQuiet();
    }

    public void lambda$buildForm$11(boolean z, CompoundButton compoundButton, boolean z2) {
        if (this.formBinding) {
            return;
        }
        if (z) {
            this.cfg.recCount = z2 ? 0 : 10;
        } else {
            this.cfg.count = z2 ? 0 : 10;
        }
        commit();
    }

    public void lambda$buildForm$12(View view) {
        if (!WinStore.addPoint(this.svc, this.id)) {
            SysToast.show(this.svc, Lang.t("最多 20 个触点", "Max 20 points"), 0);
        } else {
            rebuildDots();
            commit();
        }
    }

    public void lambda$buildForm$13(View view) {
        if (!WinStore.delPoint(this.svc, this.id)) {
            SysToast.show(this.svc, Lang.t("已经没有触点了", "No points left"), 0);
        } else {
            rebuildDots();
            commit();
        }
    }

    public void lambda$buildForm$14(View view) {
        WinCfg winCfg = this.cfg;
        winCfg.dots = !winCfg.dots;
        commit();
    }

    public void lambda$buildForm$15(View view) {
        this.cfg.drag = true;
        commit();
    }

    public void lambda$buildForm$16(View view) {
        this.cfg.drag = false;
        commit();
    }

    public void lambda$buildForm$17(View view) {
        this.cfg.hasRec = false;
        WinStore.save(this.svc, this.cfg);
        this.svc.clearRec(this.id);
        commit();
    }

    private String speedText() {
        return String.format(Locale.US, this.cfg.speed < 10.0f ? "%.1f" : "%.0f", Float.valueOf(this.cfg.speed));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void commit() {
        this.cfg.clamp();
        WinStore.save(this.svc, this.cfg);
        applyStyle();
        buildForm();
        refresh();
        this.svc.pushExcl();
        WinSettingsActivity.notifyChanged(this.id);
    }

    public void commitQuiet() {
        this.cfg.clamp();
        WinStore.save(this.svc, this.cfg);
        refresh();
        this.svc.pushExcl();
        WinSettingsActivity.notifyChanged(this.id);
    }

    public void setExpanded(boolean z) {
        if (this.root == null) {
            return;
        }
        this.expanded = z;
        this.face.setVisibility(z ? 8 : 0);
        this.form.setVisibility(z ? 0 : 8);
        View viewFindViewById = this.root.findViewById(R.id.winGrip);
        if (viewFindViewById != null) {
            viewFindViewById.setVisibility(z ? 8 : 0);
        }
        if (z) {
            buildForm();
        } else {
            hideKeyboard();
        }
        applyStyle();
        WindowManager.LayoutParams layoutParams = this.lp;
        if (layoutParams != null) {
            if (z) {
                layoutParams.flags &= -9;
                this.lp.softInputMode = 32;
                this.lp.width = dp(this.cfg.scale * 238.0f);
                this.lp.height = -2;
            } else {
                layoutParams.flags |= 8;
                this.lp.softInputMode = 0;
                this.lp.width = boxW();
                this.lp.height = boxH();
            }
            try {
                this.wm.updateViewLayout(this.root, this.lp);
            } catch (Throwable unused) {
            }
        }
        layoutSelf();
        View view = this.root;
        if (view != null) {
            view.post(new Runnable() { // from class: com.fx.relay.FloatWin.24
                @Override // java.lang.Runnable
                public final void run() {
                    FloatWin.this.layoutSelf();
                }
            });
        }
        applyDotVisibility();
        this.svc.pushExcl();
    }

    private void hideKeyboard() {
        View view;
        try {
            InputMethodManager inputMethodManager = (InputMethodManager) this.svc.getSystemService("input_method");
            if (inputMethodManager == null || (view = this.root) == null) {
                return;
            }
            inputMethodManager.hideSoftInputFromWindow(view.getWindowToken(), 0);
        } catch (Throwable unused) {
        }
    }

    public void applyCfg() {
        if (this.root == null) {
            return;
        }
        this.cfg = WinStore.get(this.svc, this.id);
        applyStyle();
        layoutSelf();
        rebuildDots();
        if (this.expanded) {
            buildForm();
        }
        refresh();
    }

    private void labelMarker(TextView textView, int i, float f, float f2) {
        textView.setText(String.valueOf(i + 1));
    }

    private void removeEndsAndLine() {
        try {
            Iterator<View> it = this.endDots.iterator();
            while (it.hasNext()) {
                this.wm.removeView(it.next());
            }
        } catch (Throwable unused) {
        }
        this.endDots.clear();
        this.endLps.clear();
        View view = this.lineView;
        if (view != null) {
            try {
                this.wm.removeView(view);
            } catch (Throwable unused2) {
            }
            this.lineView = null;
        }
    }

    private final class SwipeLineView extends View {
        private final Paint paint;

        SwipeLineView() {
            super(FloatWin.this.svc);
            Paint paint = new Paint(1);
            this.paint = paint;
            paint.setColor(-14326805);
            paint.setStrokeWidth(FloatWin.this.dp(2.0f));
            paint.setPathEffect(new DashPathEffect(new float[]{FloatWin.this.dp(7.0f), FloatWin.this.dp(6.0f)}, 0.0f));
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int[][] iArrSwipeData = WinStore.swipeData(FloatWin.this.svc, FloatWin.this.id);
            int iDp = FloatWin.this.dp(31.0f) / 2;
            for (int i = 0; i < FloatWin.this.dotLps.size() && i < iArrSwipeData.length; i++) {
                if (iArrSwipeData[i][0] == 1) {
                    WindowManager.LayoutParams layoutParams = (WindowManager.LayoutParams) FloatWin.this.dotLps.get(i);
                    float f = layoutParams.x + FloatWin.this.offX + iDp;
                    float f2 = layoutParams.y + FloatWin.this.offY + iDp;
                    int[] iArr = iArrSwipeData[i];
                    float f3 = iArr[1];
                    float f4 = iArr[2];
                    float f5 = f3;
                    for (int i2 = 0; i2 < FloatWin.this.endDots.size(); i2++) {
                        Object tag = ((View) FloatWin.this.endDots.get(i2)).getTag();
                        if ((tag instanceof Integer) && ((Integer) tag).intValue() == i) {
                            WindowManager.LayoutParams layoutParams2 = (WindowManager.LayoutParams) FloatWin.this.endLps.get(i2);
                            f5 = layoutParams2.x + FloatWin.this.offX + iDp;
                            f4 = layoutParams2.y + FloatWin.this.offY + iDp;
                        }
                    }
                    canvas.drawLine(f, f2, f5, f4, this.paint);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void rebuildDots() {
        int i;
        char c;
        int i2;
        closePointForm();
        try {
            Iterator<View> it = this.dots.iterator();
            while (it.hasNext()) {
                this.wm.removeView(it.next());
            }
        } catch (Throwable unused) {
        }
        this.dots.clear();
        this.dotLps.clear();
        removeEndsAndLine();
        if (this.root == null) {
            return;
        }
        float[] fArrPoints = WinStore.points(this.svc, this.id);
        int[][] iArrSwipeData = WinStore.swipeData(this.svc, this.id);
        final int iDp = dp(31.0f);
        int length = iArrSwipeData.length;
        int i3 = 0;
        boolean z = false;
        while (true) {
            i = 1;
            if (i3 >= length) {
                break;
            }
            if (iArrSwipeData[i3][0] == 1) {
                z = true;
            }
            i3++;
        }
        ViewGroup viewGroup = null;
        if (z) {
            try {
                int[] iArrRealSize = Env.realSize(this.svc);
                WindowManager.LayoutParams layoutParamsBaseLp = baseLp(iArrRealSize[0], iArrRealSize[1]);
                layoutParamsBaseLp.flags |= 16;
                layoutParamsBaseLp.x = -this.offX;
                layoutParamsBaseLp.y = -this.offY;
                SwipeLineView swipeLineView = new SwipeLineView();
                this.lineView = swipeLineView;
                this.wm.addView(swipeLineView, layoutParamsBaseLp);
            } catch (Throwable unused2) {
                this.lineView = null;
            }
        }
        int i4 = 0;
        while (true) {
            int i5 = i4 + 1;
            if (i5 < fArrPoints.length) {
                final int i6 = i4 / 2;
                View viewInflate = LayoutInflater.from(this.svc).inflate(R.layout.overlay_dot, viewGroup);
                final TextView textView = (TextView) viewInflate.findViewById(R.id.dotLabel);
                labelMarker(textView, i6, fArrPoints[i4], fArrPoints[i5]);
                GradientDrawable gradientDrawable = new GradientDrawable();
                gradientDrawable.setShape(i);
                gradientDrawable.setColor((dotColor() & 16777215) | (-872415232));
                gradientDrawable.setStroke(dp(1.0f), -1);
                viewInflate.setBackground(gradientDrawable);
                final WindowManager.LayoutParams layoutParamsBaseLp2 = baseLp(iDp, iDp);
                int i7 = iDp / 2;
                layoutParamsBaseLp2.x = (((int) fArrPoints[i4]) - i7) - this.offX;
                layoutParamsBaseLp2.y = (((int) fArrPoints[i5]) - i7) - this.offY;
                final float[] fArr = new float[2];
                final int[] iArr = new int[2];
                viewInflate.setOnTouchListener(new View.OnTouchListener() { // from class: com.fx.relay.FloatWin.25
                    @Override // android.view.View.OnTouchListener
                    public final boolean onTouch(View view, MotionEvent motionEvent) {
                        return FloatWin.this.lambda$rebuildDots$18(i6, fArr, iArr, iDp, textView, view, motionEvent);
                    }
                });
                viewInflate.findViewById(R.id.dotCfg).setOnTouchListener(new View.OnTouchListener() { // from class: com.fx.relay.FloatWin.26
                    @Override // android.view.View.OnTouchListener
                    public final boolean onTouch(View view, MotionEvent motionEvent) {
                        return FloatWin.this.lambda$rebuildDots$19(i6, layoutParamsBaseLp2, view, motionEvent);
                    }
                });
                try {
                    this.wm.addView(viewInflate, layoutParamsBaseLp2);
                    this.dots.add(viewInflate);
                    this.dotLps.add(layoutParamsBaseLp2);
                    c = 0;
                } catch (Throwable th) {
                    c = 0;
                    SysToast.show(this.svc, Lang.t("添加点位失败: ", "Failed to add point: ") + th.getMessage(), 0);
                }
                if (i6 < iArrSwipeData.length) {
                    int[] iArr2 = iArrSwipeData[i6];
                    i2 = 1;
                    if (iArr2[c] == 1) {
                        addEndMarker(i6, iArr2[1], iArr2[2], iDp);
                    }
                } else {
                    i2 = 1;
                }
                i4 += 2;
                i = i2;
                viewGroup = null;
            } else {
                applyDotVisibility();
                return;
            }
        }
    }

    /* JADX WARN: Type inference incomplete: some casts might be missing */
    private void addEndMarker(final int i, int i2, int i3, final int i4) {
        TextView textView = new TextView(this.svc);
        textView.setText(Lang.t("终", "End"));
        textView.setTextSize(2, Lang.en(null) ? 9.0f : 13.0f);
        textView.setTextColor(-1);
        textView.setGravity(17);
        textView.setIncludeFontPadding(false);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(1);
        gradientDrawable.setColor(-856318453);
        gradientDrawable.setStroke(dp(1.0f), -1);
        textView.setBackground(gradientDrawable);
        textView.setTag(Integer.valueOf(i));
        final WindowManager.LayoutParams layoutParamsBaseLp = baseLp(i4, i4);
        int i5 = i4 / 2;
        layoutParamsBaseLp.x = (i2 - i5) - this.offX;
        layoutParamsBaseLp.y = (i3 - i5) - this.offY;
        final float[] fArr = new float[2];
        final int[] iArr = new int[2];
        textView.setOnTouchListener(new View.OnTouchListener() { // from class: com.fx.relay.FloatWin.27
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                int actionMasked = motionEvent.getActionMasked();
                if (actionMasked == 0) {
                    fArr[0] = motionEvent.getRawX();
                    fArr[1] = motionEvent.getRawY();
                    iArr[0] = layoutParamsBaseLp.x;
                    iArr[1] = layoutParamsBaseLp.y;
                    view.setAlpha(0.7f);
                    return true;
                }
                if (actionMasked != 1) {
                    if (actionMasked == 2) {
                        int[] iArrRealSize = Env.realSize(FloatWin.this.svc);
                        layoutParamsBaseLp.x = Math.max(-FloatWin.this.offX, Math.min((iArrRealSize[0] - i4) - FloatWin.this.offX, (int) ((iArr[0] + motionEvent.getRawX()) - fArr[0])));
                        layoutParamsBaseLp.y = Math.max(-FloatWin.this.offY, Math.min((iArrRealSize[1] - i4) - FloatWin.this.offY, (int) ((iArr[1] + motionEvent.getRawY()) - fArr[1])));
                        try {
                            FloatWin.this.wm.updateViewLayout(view, layoutParamsBaseLp);
                        } catch (Throwable unused) {
                        }
                        if (FloatWin.this.lineView != null) {
                            FloatWin.this.lineView.invalidate();
                        }
                        return true;
                    }
                    if (actionMasked != 3) {
                        return true;
                    }
                }
                view.setAlpha(1.0f);
                int[][] iArrSwipeData = WinStore.swipeData(FloatWin.this.svc, FloatWin.this.id);
                int i6 = i;
                if (i6 < iArrSwipeData.length) {
                    iArrSwipeData[i6][1] = layoutParamsBaseLp.x + FloatWin.this.offX + (i4 / 2);
                    iArrSwipeData[i][2] = layoutParamsBaseLp.y + FloatWin.this.offY + (i4 / 2);
                    WinStore.setSwipeData(FloatWin.this.svc, FloatWin.this.id, iArrSwipeData);
                }
                if (FloatWin.this.lineView != null) {
                    FloatWin.this.lineView.invalidate();
                }
                return true;
            }
        });
        try {
            this.wm.addView(textView, layoutParamsBaseLp);
            this.endDots.add(textView);
            this.endLps.add(layoutParamsBaseLp);
        } catch (Throwable unused) {
        }
    }

    public boolean lambda$rebuildDots$18(int i, float[] fArr, int[] iArr, int i2, TextView textView, View view, MotionEvent motionEvent) {
        WindowManager.LayoutParams layoutParams = this.dotLps.get(i);
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            fArr[0] = motionEvent.getRawX();
            fArr[1] = motionEvent.getRawY();
            iArr[0] = layoutParams.x;
            iArr[1] = layoutParams.y;
            view.setAlpha(0.7f);
            return true;
        }
        if (actionMasked != 1) {
            if (actionMasked == 2) {
                int[] iArrRealSize = Env.realSize(this.svc);
                layoutParams.x = (int) (iArr[0] + (motionEvent.getRawX() - fArr[0]));
                layoutParams.y = (int) (iArr[1] + (motionEvent.getRawY() - fArr[1]));
                int i3 = this.offX;
                layoutParams.x = Math.max(-i3, Math.min((iArrRealSize[0] - i2) - i3, layoutParams.x));
                int i4 = this.offY;
                layoutParams.y = Math.max(-i4, Math.min((iArrRealSize[1] - i2) - i4, layoutParams.y));
                try {
                    this.wm.updateViewLayout(view, layoutParams);
                } catch (Throwable unused) {
                }
                float f = i2 / 2.0f;
                labelMarker(textView, i, layoutParams.x + this.offX + f, layoutParams.y + this.offY + f);
                View view2 = this.lineView;
                if (view2 != null) {
                    view2.invalidate();
                }
                return true;
            }
            if (actionMasked != 3) {
                return true;
            }
        }
        view.setAlpha(1.0f);
        syncPoints(i2);
        refresh();
        return true;
    }

    public boolean lambda$rebuildDots$19(int i, WindowManager.LayoutParams layoutParams, View view, MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            view.setAlpha(0.5f);
        } else if (actionMasked == 1) {
            view.setAlpha(1.0f);
            showPointForm(i, layoutParams);
        } else if (actionMasked == 3) {
            view.setAlpha(1.0f);
        }
        return true;
    }

    private void showPointForm(final int i, WindowManager.LayoutParams layoutParams) {
        closePointForm();
        int[] iArrPointParams = WinStore.pointParams(this.svc, this.id, i);
        LinearLayout linearLayout = new LinearLayout(this.svc);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(10.0f), dp(8.0f), dp(10.0f), dp(10.0f));
        linearLayout.setBackground(round(-1, 10.0f));
        LinearLayout linearLayout2 = new LinearLayout(this.svc);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        TextView textViewTv = tv(Lang.t("触点 ", "Point ") + (i + 1), 11.0f, -15723496, true);
        textViewTv.setLayoutParams(new LinearLayout.LayoutParams(0, dp(26.0f), 1.0f));
        linearLayout2.addView(textViewTv);
        TextView textViewChipGray = chipGray(Lang.t("收起", "Close"), 10.0f);
        textViewChipGray.setLayoutParams(new LinearLayout.LayoutParams(dp(46.0f), dp(26.0f)));
        textViewChipGray.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.28
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FloatWin.this.lambda$showPointForm$20(view);
            }
        });
        linearLayout2.addView(textViewChipGray);
        linearLayout.addView(linearLayout2);
        LinearLayout linearLayout3 = new LinearLayout(this.svc);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(16);
        linearLayout3.setPadding(0, dp(5.0f), 0, 0);
        TextView textViewTv2 = tv(Lang.t("次数", "Count"), 10.0f, -10853262, false);
        textViewTv2.setLayoutParams(new LinearLayout.LayoutParams(dp(40.0f), dp(28.0f)));
        linearLayout3.addView(textViewTv2);
        int i2 = iArrPointParams[0];
        if (i2 <= 0) {
            i2 = 1;
        }
        final EditText editTextNumField = numField(String.valueOf(i2), 52, 7, new IntSink() { // from class: com.fx.relay.FloatWin.29
            @Override // com.fx.relay.FloatWin.IntSink
            public final void on(int i3) {
                FloatWin.this.lambda$showPointForm$21(i, i3);
            }
        });
        editTextNumField.setEnabled(iArrPointParams[0] > 0);
        linearLayout3.addView(editTextNumField);
        CheckBox checkBoxSmallCheck = smallCheck(Lang.t("无限", "∞"), iArrPointParams[0] <= 0);
        checkBoxSmallCheck.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.fx.relay.FloatWin.30
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                FloatWin.this.lambda$showPointForm$22(i, editTextNumField, compoundButton, z);
            }
        });
        linearLayout3.addView(checkBoxSmallCheck);
        linearLayout.addView(linearLayout3);
        LinearLayout linearLayout4 = new LinearLayout(this.svc);
        linearLayout4.setOrientation(0);
        linearLayout4.setGravity(16);
        linearLayout4.setPadding(0, dp(4.0f), 0, 0);
        TextView textViewTv3 = tv(Lang.t("按住", "Hold"), 10.0f, -10853262, false);
        textViewTv3.setLayoutParams(new LinearLayout.LayoutParams(dp(40.0f), dp(28.0f)));
        linearLayout4.addView(textViewTv3);
        int i3 = iArrPointParams[1];
        if (i3 < 0) {
            i3 = 100;
        }
        final EditText editTextNumField2 = numField(String.valueOf(i3), 52, 4, new IntSink() { // from class: com.fx.relay.FloatWin.31
            @Override // com.fx.relay.FloatWin.IntSink
            public final void on(int i4) {
                FloatWin.this.lambda$showPointForm$23(i, i4);
            }
        });
        editTextNumField2.setEnabled(iArrPointParams[1] >= 0);
        linearLayout4.addView(editTextNumField2);
        linearLayout4.addView(tv("ms", 9.0f, -7695456, false));
        CheckBox checkBoxSmallCheck2 = smallCheck(Lang.t("跟随手指", "Follow finger"), iArrPointParams[1] < 0);
        checkBoxSmallCheck2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.fx.relay.FloatWin.32
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                FloatWin.this.lambda$showPointForm$24(i, editTextNumField2, compoundButton, z);
            }
        });
        linearLayout4.addView(checkBoxSmallCheck2);
        linearLayout.addView(linearLayout4);
        LinearLayout linearLayout5 = new LinearLayout(this.svc);
        linearLayout5.setOrientation(0);
        linearLayout5.setGravity(16);
        linearLayout5.setPadding(0, dp(4.0f), 0, 0);
        TextView textViewTv4 = tv(Lang.t("间隔", "Interval"), 10.0f, -10853262, false);
        textViewTv4.setLayoutParams(new LinearLayout.LayoutParams(dp(40.0f), dp(28.0f)));
        linearLayout5.addView(textViewTv4);
        linearLayout5.addView(numField(String.valueOf(iArrPointParams[2]), 52, 5, new IntSink() { // from class: com.fx.relay.FloatWin.33
            @Override // com.fx.relay.FloatWin.IntSink
            public final void on(int i4) {
                FloatWin.this.lambda$showPointForm$25(i, i4);
            }
        }));
        linearLayout5.addView(tv("ms", 9.0f, -7695456, false));
        TextView textViewChip = chip(Lang.t("删除", "Delete"), false, 10.0f);
        textViewChip.setBackground(round(-65536, 8.0f));
        textViewChip.setTextColor(-1);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(dp(52.0f), dp(28.0f));
        layoutParams2.setMarginStart(dp(8.0f));
        textViewChip.setLayoutParams(layoutParams2);
        textViewChip.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.34
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (WinStore.delPointAt(FloatWin.this.svc, FloatWin.this.id, i)) {
                    FloatWin.this.closePointForm();
                    FloatWin.this.rebuildDots();
                    FloatWin.this.commit();
                }
            }
        });
        linearLayout5.addView(textViewChip);
        linearLayout.addView(linearLayout5);
        int[][] iArrSwipeData = WinStore.swipeData(this.svc, this.id);
        if (i < iArrSwipeData.length && iArrSwipeData[i][0] == 1) {
            LinearLayout linearLayout6 = new LinearLayout(this.svc);
            linearLayout6.setOrientation(0);
            linearLayout6.setGravity(16);
            linearLayout6.setPadding(0, dp(4.0f), 0, 0);
            TextView textViewTv5 = tv(Lang.t("滑动时长", "Swipe ms"), 10.0f, -10853262, false);
            textViewTv5.setLayoutParams(new LinearLayout.LayoutParams(dp(52.0f), dp(28.0f)));
            linearLayout6.addView(textViewTv5);
            linearLayout6.addView(numField(String.valueOf(iArrSwipeData[i][3]), 52, 4, new IntSink() { // from class: com.fx.relay.FloatWin.35
                @Override // com.fx.relay.FloatWin.IntSink
                public final void on(int i4) {
                    int[][] iArrSwipeData2 = WinStore.swipeData(FloatWin.this.svc, FloatWin.this.id);
                    int i5 = i;
                    if (i5 < iArrSwipeData2.length) {
                        iArrSwipeData2[i5][3] = Math.max(50, Math.min(5000, i4));
                        WinStore.setSwipeData(FloatWin.this.svc, FloatWin.this.id, iArrSwipeData2);
                    }
                }
            }));
            linearLayout6.addView(tv("ms", 9.0f, -7695456, false));
            linearLayout.addView(linearLayout6);
        }
        WindowManager.LayoutParams layoutParamsBaseLp = baseLp(dp(208.0f), -2);
        layoutParamsBaseLp.flags &= -9;
        layoutParamsBaseLp.softInputMode = 32;
        int[] iArrRealSize = Env.realSize(this.svc);
        layoutParamsBaseLp.x = Math.max(0, Math.min(iArrRealSize[0] - dp(208.0f), layoutParams.x - (dp(208.0f) / 3)));
        layoutParamsBaseLp.y = Math.max(0, Math.min(iArrRealSize[1] - dp(200.0f), layoutParams.y + dp(31.0f) + dp(6.0f)));
        try {
            this.wm.addView(linearLayout, layoutParamsBaseLp);
            this.ptForm = linearLayout;
            this.ptFormIdx = i;
        } catch (Throwable th) {
            SysToast.show(this.svc, Lang.t("打开触点设置失败: ", "Can't open point settings: ") + th.getMessage(), 0);
        }
    }

    public void lambda$showPointForm$20(View view) {
        closePointForm();
    }

    public void lambda$showPointForm$21(int i, int i2) {
        int[] iArrPointParams = WinStore.pointParams(this.svc, this.id, i);
        WinStore.setPointParams(this.svc, this.id, i, i2, iArrPointParams[1], iArrPointParams[2]);
    }

    public void lambda$showPointForm$22(int i, EditText editText, CompoundButton compoundButton, boolean z) {
        int[] iArrPointParams = WinStore.pointParams(this.svc, this.id, i);
        WinStore.setPointParams(this.svc, this.id, i, !z ? 1 : 0, iArrPointParams[1], iArrPointParams[2]);
        editText.setEnabled(!z);
        editText.setAlpha(z ? 0.4f : 1.0f);
    }

    public void lambda$showPointForm$23(int i, int i2) {
        int[] iArrPointParams = WinStore.pointParams(this.svc, this.id, i);
        WinStore.setPointParams(this.svc, this.id, i, iArrPointParams[0], i2, iArrPointParams[2]);
    }

    public void lambda$showPointForm$24(int i, EditText editText, CompoundButton compoundButton, boolean z) {
        int[] iArrPointParams = WinStore.pointParams(this.svc, this.id, i);
        WinStore.setPointParams(this.svc, this.id, i, iArrPointParams[0], z ? -1 : 100, iArrPointParams[2]);
        editText.setEnabled(!z);
        editText.setAlpha(z ? 0.4f : 1.0f);
    }

    public void lambda$showPointForm$25(int i, int i2) {
        int[] iArrPointParams = WinStore.pointParams(this.svc, this.id, i);
        WinStore.setPointParams(this.svc, this.id, i, iArrPointParams[0], iArrPointParams[1], i2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void closePointForm() {
        View view = this.ptForm;
        if (view == null) {
            return;
        }
        try {
            this.wm.removeView(view);
        } catch (Throwable unused) {
        }
        this.ptForm = null;
        this.ptFormIdx = -1;
    }

    private void repositionDots() {
        int iIntValue;
        int i;
        int i2;
        float[] fArrPoints = WinStore.points(this.svc, this.id);
        int iDp = dp(31.0f);
        for (int i3 = 0; i3 < this.dots.size() && (i2 = (i = i3 * 2) + 1) < fArrPoints.length; i3++) {
            WindowManager.LayoutParams layoutParams = this.dotLps.get(i3);
            int i4 = iDp / 2;
            layoutParams.x = (((int) fArrPoints[i]) - i4) - this.offX;
            layoutParams.y = (((int) fArrPoints[i2]) - i4) - this.offY;
            try {
                this.wm.updateViewLayout(this.dots.get(i3), layoutParams);
            } catch (Throwable unused) {
            }
            TextView textView = (TextView) this.dots.get(i3).findViewById(R.id.dotLabel);
            if (textView != null) {
                labelMarker(textView, i3, fArrPoints[i], fArrPoints[i2]);
            }
        }
        int[][] iArrSwipeData = WinStore.swipeData(this.svc, this.id);
        for (int i5 = 0; i5 < this.endDots.size(); i5++) {
            Object tag = this.endDots.get(i5).getTag();
            if ((tag instanceof Integer) && (iIntValue = ((Integer) tag).intValue()) < iArrSwipeData.length) {
                WindowManager.LayoutParams layoutParams2 = this.endLps.get(i5);
                int i6 = iDp / 2;
                layoutParams2.x = (iArrSwipeData[iIntValue][1] - i6) - this.offX;
                layoutParams2.y = (iArrSwipeData[iIntValue][2] - i6) - this.offY;
                try {
                    this.wm.updateViewLayout(this.endDots.get(i5), layoutParams2);
                } catch (Throwable unused2) {
                }
            }
        }
        View view = this.lineView;
        if (view != null) {
            view.invalidate();
        }
    }

    public void hideDotsNow() {
        Iterator<View> it = this.dots.iterator();
        while (it.hasNext()) {
            it.next().setVisibility(8);
        }
        Iterator<View> it2 = this.endDots.iterator();
        while (it2.hasNext()) {
            it2.next().setVisibility(8);
        }
        View view = this.lineView;
        if (view != null) {
            view.setVisibility(8);
        }
    }

    private void applyDotVisibility() {
        int i = (!this.cfg.dots || isBusy() || this.cfg.action == 2) ? 8 : 0;
        Iterator<View> it = this.dots.iterator();
        while (it.hasNext()) {
            it.next().setVisibility(i);
        }
        Iterator<View> it2 = this.endDots.iterator();
        while (it2.hasNext()) {
            it2.next().setVisibility(i);
        }
        View view = this.lineView;
        if (view != null) {
            view.setVisibility(i);
            if (i == 0) {
                this.lineView.invalidate();
            }
        }
    }

    private void syncPoints(int i) {
        float[] fArr = new float[this.dots.size() * 2];
        for (int i2 = 0; i2 < this.dots.size(); i2++) {
            WindowManager.LayoutParams layoutParams = this.dotLps.get(i2);
            int i3 = i2 * 2;
            float f = i / 2.0f;
            fArr[i3] = layoutParams.x + this.offX + f;
            fArr[i3 + 1] = layoutParams.y + this.offY + f;
        }
        WinStore.setPoints(this.svc, this.id, fArr);
    }

    public boolean isBusy() {
        return this.svc.isRunning(this.id) || this.svc.recWin() == this.id;
    }

    public int[] screenRect() {
        View view = this.root;
        if (view == null || view.getWidth() <= 0 || this.root.getHeight() <= 0) {
            return null;
        }
        int[] iArr = new int[2];
        this.root.getLocationOnScreen(iArr);
        int i = iArr[0];
        return new int[]{i, iArr[1], this.root.getWidth() + i, iArr[1] + this.root.getHeight()};
    }

    public boolean isExpanded() {
        return this.expanded;
    }

    public void refresh() {
        if (this.root == null || this.lp == null) {
            return;
        }
        this.cfg = WinStore.get(this.svc, this.id);
        int iRotation = Env.rotation(this.svc);
        int i = this.lastRot;
        if (iRotation != i) {
            boolean z = i < 0;
            this.lastRot = iRotation;
            if (!z) {
                rebuildDots();
                layoutSelf();
            }
        }
        int i2 = this.offX;
        int i3 = this.offY;
        measureOffset();
        if (i2 != this.offX || i3 != this.offY) {
            layoutSelf();
            repositionDots();
        }
        applyDotVisibility();
        this.name.setText(this.cfg.name);
        TextView textView = (TextView) this.root.findViewById(R.id.winRec);
        if (textView != null) {
            textView.setVisibility(8);
        }
        syncRecFab();
        this.name.setTextColor(this.expanded ? -15723496 : nameColor());
        if (this.expanded || this.root.getAlpha() == this.cfg.opacity / 100.0f) {
            return;
        }
        this.root.setAlpha(this.cfg.opacity / 100.0f);
    }

    private int nameColor() {
        boolean zIsRunning = this.svc.isRunning(this.id);
        boolean z = this.svc.recWin() == this.id;
        if (!Relay.get().isRunning() || z) {
            return -38037;
        }
        return zIsRunning ? -12723068 : -1;
    }

    public void setRecSwitch(boolean z) {
        this.recSwitchOn = z;
        if (z) {
            showRecFab();
        } else {
            int iRecWin = this.svc.recWin();
            int i = this.id;
            if (iRecWin == i) {
                this.svc.stopWin(i);
            }
            hideRecFab();
        }
        buildForm();
        this.svc.pushExcl();
    }

    private void showRecFab() {
        if (this.recFab != null || this.root == null) {
            syncRecFab();
            return;
        }
        TextView textView = new TextView(this.svc);
        textView.setText(Lang.t("●\n录制", "●\nREC"));
        textView.setTextSize(2, 11.0f);
        textView.setTextColor(-1);
        textView.setGravity(17);
        textView.setIncludeFontPadding(false);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(1);
        gradientDrawable.setColor(-872415232);
        gradientDrawable.setStroke(dp(2.0f), -1);
        textView.setBackground(gradientDrawable);
        int iDp = dp(56.0f);
        this.recFabLp = baseLp(iDp, iDp);
        int[] iArrRealSize = Env.realSize(this.svc);
        WindowManager.LayoutParams layoutParams = this.recFabLp;
        int i = iArrRealSize[0] - iDp;
        WindowManager.LayoutParams layoutParams2 = this.lp;
        layoutParams.x = Math.max(0, Math.min(i, (layoutParams2 != null ? layoutParams2.x : dp(8.0f)) + boxW() + dp(12.0f)));
        WindowManager.LayoutParams layoutParams3 = this.recFabLp;
        int i2 = iArrRealSize[1] - iDp;
        WindowManager.LayoutParams layoutParams4 = this.lp;
        layoutParams3.y = Math.max(0, Math.min(i2, layoutParams4 != null ? layoutParams4.y : dp(80.0f)));
        final float[] fArr = new float[2];
        final int[] iArr = new int[2];
        final boolean[] zArr = {false};
        textView.setOnTouchListener(new View.OnTouchListener() { // from class: com.fx.relay.FloatWin.36
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                int actionMasked = motionEvent.getActionMasked();
                if (actionMasked == 0) {
                    fArr[0] = motionEvent.getRawX();
                    fArr[1] = motionEvent.getRawY();
                    iArr[0] = FloatWin.this.recFabLp.x;
                    iArr[1] = FloatWin.this.recFabLp.y;
                    zArr[0] = false;
                    return true;
                }
                if (actionMasked == 1) {
                    if (zArr[0]) {
                        FloatWin.this.svc.pushExcl();
                    } else {
                        FloatWin.this.svc.toggleWin(FloatWin.this.id);
                        FloatWin.this.syncRecFab();
                        FloatWin.this.svc.pushExcl();
                    }
                    return true;
                }
                if (actionMasked == 2) {
                    if (Math.abs(motionEvent.getRawX() - fArr[0]) > FloatWin.this.dp(6.0f) || Math.abs(motionEvent.getRawY() - fArr[1]) > FloatWin.this.dp(6.0f)) {
                        zArr[0] = true;
                    }
                    if (zArr[0]) {
                        FloatWin.this.recFabLp.x = (int) (iArr[0] + (motionEvent.getRawX() - fArr[0]));
                        FloatWin.this.recFabLp.y = (int) (iArr[1] + (motionEvent.getRawY() - fArr[1]));
                        try {
                            FloatWin.this.wm.updateViewLayout(FloatWin.this.recFab, FloatWin.this.recFabLp);
                        } catch (Throwable unused) {
                        }
                    }
                    return true;
                }
                if (actionMasked == 3 && zArr[0]) {
                    FloatWin.this.svc.pushExcl();
                }
                return true;
            }
        });
        this.recFab = textView;
        try {
            this.wm.addView(textView, this.recFabLp);
            syncRecFab();
            this.svc.pushExcl();
        } catch (Throwable th) {
            this.recFab = null;
            SysToast.show(this.svc, Lang.t("录制按钮显示失败: ", "Can't show record button: ") + th.getMessage(), 0);
        }
    }

    private void hideRecFab() {
        this.recHandler.removeCallbacks(this.recBlink);
        TextView textView = this.recFab;
        if (textView != null) {
            try {
                this.wm.removeView(textView);
            } catch (Throwable unused) {
            }
            this.recFab = null;
            this.recFabLp = null;
        }
    }

    public void syncRecFab() {
        String str;
        String str2;
        if (!this.recSwitchOn) {
            if (this.recFab != null) {
                hideRecFab();
                return;
            }
            return;
        }
        if (this.recFab == null) {
            if (this.root != null) {
                showRecFab();
                return;
            }
            return;
        }
        boolean z = this.svc.recWin() == this.id;
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(1);
        gradientDrawable.setColor(z ? -65536 : -872415232);
        gradientDrawable.setStroke(dp(2.0f), -1);
        this.recFab.setBackground(gradientDrawable);
        TextView textView = this.recFab;
        if (z) {
            str = "■\n停止";
            str2 = "■\nSTOP";
        } else {
            str = "●\n录制";
            str2 = "●\nREC";
        }
        textView.setText(Lang.t(str, str2));
        this.recHandler.removeCallbacks(this.recBlink);
        if (!z) {
            this.recFab.setAlpha(1.0f);
            return;
        }
        this.recBlinkOn = true;
        this.recFab.setAlpha(1.0f);
        this.recHandler.postDelayed(this.recBlink, 450L);
    }

    public int[] recFabRect() {
        TextView textView = this.recFab;
        if (textView == null || textView.getWidth() <= 0) {
            return null;
        }
        int[] iArr = new int[2];
        this.recFab.getLocationOnScreen(iArr);
        float[] fArrCurrentAffine = RelayService.currentAffine(this.svc);
        if (fArrCurrentAffine == null) {
            return null;
        }
        int width = this.recFab.getWidth();
        int height = this.recFab.getHeight();
        float fApplyX = Affine.applyX(fArrCurrentAffine, iArr[0], iArr[1]);
        float fApplyY = Affine.applyY(fArrCurrentAffine, iArr[0], iArr[1]);
        float fApplyX2 = Affine.applyX(fArrCurrentAffine, iArr[0] + width, iArr[1] + height);
        float fApplyY2 = Affine.applyY(fArrCurrentAffine, iArr[0] + width, iArr[1] + height);
        return new int[]{Math.round(Math.min(fApplyX, fApplyX2)), Math.round(Math.min(fApplyY, fApplyY2)), Math.round(Math.max(fApplyX, fApplyX2)), Math.round(Math.max(fApplyY, fApplyY2))};
    }

    public int[] exclRect() {
        View view = this.root;
        if (view == null || view.getWidth() <= 0 || this.root.getHeight() <= 0) {
            return null;
        }
        int[] iArr = new int[2];
        this.root.getLocationOnScreen(iArr);
        float[] fArrCurrentAffine = RelayService.currentAffine(this.svc);
        if (fArrCurrentAffine == null) {
            return null;
        }
        int width = this.root.getWidth();
        int height = this.root.getHeight();
        float fApplyX = Affine.applyX(fArrCurrentAffine, iArr[0], iArr[1]);
        float fApplyY = Affine.applyY(fArrCurrentAffine, iArr[0], iArr[1]);
        float fApplyX2 = Affine.applyX(fArrCurrentAffine, iArr[0] + width, iArr[1] + height);
        float fApplyY2 = Affine.applyY(fArrCurrentAffine, iArr[0] + width, iArr[1] + height);
        return new int[]{Math.round(Math.min(fApplyX, fApplyX2)), Math.round(Math.min(fApplyY, fApplyY2)), Math.round(Math.max(fApplyX, fApplyX2)), Math.round(Math.max(fApplyY, fApplyY2))};
    }
}
