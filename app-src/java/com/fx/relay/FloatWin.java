package com.fx.relay;

import android.content.res.ColorStateList;
import android.graphics.Insets;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Editable;
import android.text.InputFilter;
import android.text.SpannableString;
import android.text.TextWatcher;
import android.text.style.RelativeSizeSpan;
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
import android.widget.Toast;
import androidx.annotation.VisibleForTesting;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/* loaded from: classes.dex */
public final class FloatWin {
    private static final int BOX_DP = 96;
    private static final int[] DOT_COLORS = {-14776091, -13730510, -1684967, -9823334, -16743537};
    private static final int FORM_DP = 238;
    private static final int MARKER_DP = 62;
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
    private boolean recSwitchOn = false;
    private final Handler recHandler = new Handler(Looper.getMainLooper());
    private boolean recBlinkOn = false;
    private final Runnable recBlink = new Runnable() { // from class: com.fx.relay.FloatWin.1
        @Override // java.lang.Runnable
        public void run() {
            if (FloatWin.this.recFab == null) {
                return;
            }
            if (FloatWin.this.svc.recWin() == FloatWin.this.id) {
                FloatWin.this.recBlinkOn = !FloatWin.this.recBlinkOn;
                FloatWin.this.recFab.setAlpha(FloatWin.this.recBlinkOn ? 1.0f : 0.35f);
                FloatWin.this.recHandler.postDelayed(this, 450L);
                return;
            }
            FloatWin.this.recFab.setAlpha(1.0f);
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

    /** 语言切换后刷新已显示悬浮窗的文案（展开表单重建，录制按钮同步）。 */
    public void rebuildLang() {
        closePointForm();
        if (this.expanded) {
            buildForm();
        }
        syncRecFab();
    }

    public boolean isShown() {
        return this.root != null;
    }

    public int dotColor() {
        return DOT_COLORS[this.id % DOT_COLORS.length];
    }

    /* JADX INFO: Access modifiers changed from: private */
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
            this.root = LayoutInflater.from(this.svc).inflate(R.layout.overlay_win, (ViewGroup) null);
            this.face = this.root.findViewById(R.id.winFace);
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
            Toast.makeText(this.svc, Lang.t("无法显示悬浮窗: ", "Can't show floating window: ") + th.getMessage(), 1).show();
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
        } catch (Throwable th) {
        }
        this.dots.clear();
        this.dotLps.clear();
        try {
            if (this.root != null) {
                this.wm.removeView(this.root);
            }
        } catch (Throwable th2) {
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
        switch (motionEvent.getActionMasked()) {
            case WinCfg.ACT_SIMUL /* 0 */:
                view.setAlpha(0.5f);
                runnable.run();
                break;
            case 1:
            case VisibleForTesting.PACKAGE_PRIVATE /* 3 */:
                view.setAlpha(1.0f);
                break;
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

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public boolean lambda$bindGear$1(float[] fArr, int[] iArr, boolean[] zArr, View view, MotionEvent motionEvent) {
        switch (motionEvent.getActionMasked()) {
            case WinCfg.ACT_SIMUL /* 0 */:
                fArr[0] = motionEvent.getRawX();
                fArr[1] = motionEvent.getRawY();
                iArr[0] = this.lp.x;
                iArr[1] = this.lp.y;
                zArr[0] = false;
                view.setAlpha(0.5f);
                return true;
            case 1:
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
            case 2:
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
                    } catch (Throwable th) {
                    }
                    pushExclMoving();
                }
                return true;
            case VisibleForTesting.PACKAGE_PRIVATE /* 3 */:
                view.setAlpha(1.0f);
                if (zArr[0]) {
                    savePos();
                    this.svc.pushExcl();
                }
                return true;
            default:
                return true;
        }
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

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public boolean lambda$bind$3(View view, MotionEvent motionEvent) {
        switch (motionEvent.getActionMasked()) {
            case WinCfg.ACT_SIMUL /* 0 */:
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
            case 1:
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
                    if (this.svc.isRunning(this.id) || this.svc.recWin() == this.id) {
                        this.svc.stopWin(this.id);
                    } else {
                        this.svc.playWin(this.id);
                    }
                } else {
                    this.svc.toggleWin(this.id);
                }
                return true;
            case 2:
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
                    } catch (Throwable th) {
                    }
                    pushExclMoving();
                }
                return true;
            case VisibleForTesting.PACKAGE_PRIVATE /* 3 */:
                view.setAlpha(1.0f);
                if (this.dragging) {
                    this.dragging = false;
                    savePos();
                }
                this.held = false;
                return true;
            default:
                return true;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public boolean lambda$bind$4(float[] fArr, int[] iArr, View view, MotionEvent motionEvent) {
        switch (motionEvent.getActionMasked()) {
            case WinCfg.ACT_SIMUL /* 0 */:
                fArr[0] = motionEvent.getRawX();
                fArr[1] = motionEvent.getRawY();
                iArr[0] = this.lp.x;
                iArr[1] = this.lp.y;
                return true;
            case 1:
            case VisibleForTesting.PACKAGE_PRIVATE /* 3 */:
                savePos();
                this.svc.pushExcl();
                return true;
            case 2:
                this.lp.x = (int) (iArr[0] + (motionEvent.getRawX() - fArr[0]));
                this.lp.y = (int) (iArr[1] + (motionEvent.getRawY() - fArr[1]));
                clampLp();
                try {
                    this.wm.updateViewLayout(this.root, this.lp);
                } catch (Throwable th) {
                }
                return true;
            default:
                return true;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public boolean dragTouch(View view, MotionEvent motionEvent) {
        switch (motionEvent.getActionMasked()) {
            case WinCfg.ACT_SIMUL /* 0 */:
                this.downRaw[0] = motionEvent.getRawX();
                this.downRaw[1] = motionEvent.getRawY();
                this.dragStart[0] = this.lp.x;
                this.dragStart[1] = this.lp.y;
                return true;
            case 1:
            case VisibleForTesting.PACKAGE_PRIVATE /* 3 */:
                savePos();
                this.svc.pushExcl();
                return true;
            case 2:
                this.lp.x = (int) (this.dragStart[0] + (motionEvent.getRawX() - this.downRaw[0]));
                this.lp.y = (int) (this.dragStart[1] + (motionEvent.getRawY() - this.downRaw[1]));
                clampLp();
                try {
                    this.wm.updateViewLayout(this.root, this.lp);
                } catch (Throwable th) {
                }
                return true;
            default:
                return true;
        }
    }

    private void clampLp() {
        int[] iArrRealSize = Env.realSize(this.svc);
        int width = this.root.getWidth();
        int height = this.root.getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        this.lp.x = Math.max(-this.offX, Math.min((iArrRealSize[0] - width) - this.offX, this.lp.x));
        this.lp.y = Math.max(-this.offY, Math.min((iArrRealSize[1] - height) - this.offY, this.lp.y));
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
        } catch (Throwable th) {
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
        if (this.root == null) {
            return;
        }
        int[] iArr = new int[2];
        this.root.getLocationOnScreen(iArr);
        this.cfg.x = iArr[0] - this.offX;
        this.cfg.y = iArr[1] - this.offY;
        WinStore.save(this.svc, this.cfg);
    }

    private void measureOffset() {
        if (this.root == null || this.lp == null || this.root.getWidth() <= 0) {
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
            if (this.offX == 0 && insets.left > 0) {
                this.offX = insets.left;
            }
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
        if (this.lp != null) {
            if (this.expanded) {
                this.lp.width = dp(f * 238.0f);
                this.lp.height = -2;
            } else {
                this.lp.width = boxW();
                this.lp.height = boxH();
            }
            try {
                this.wm.updateViewLayout(this.root, this.lp);
            } catch (Throwable th) {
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
                } catch (Exception e) {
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
                } catch (Exception e) {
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
        final boolean z;
        boolean z2;
        boolean z3;
        if (this.formBox != null) {
            this.formBinding = true;
            this.formBox.removeAllViews();
            LinearLayout linearLayout = new LinearLayout(this.svc);
            linearLayout.setOrientation(0);
            linearLayout.setGravity(16);
            linearLayout.setOnTouchListener(new View.OnTouchListener() { // from class: com.fx.relay.FloatWin.12
                @Override // android.view.View.OnTouchListener
                public final boolean onTouch(View view, MotionEvent motionEvent) {
                    return FloatWin.this.dragTouch(view, motionEvent);
                }
            });
            TextView textViewTv = tv(this.cfg.name, 11.0f, -15723496, true);
            textViewTv.setLayoutParams(new LinearLayout.LayoutParams(0, dp(30.0f), 1.0f));
            linearLayout.addView(textViewTv);
            TextView textViewChipGray = chipGray(Lang.t("收起", "Close"), 10.0f);
            textViewChipGray.setLayoutParams(new LinearLayout.LayoutParams(dp(52.0f), dp(30.0f)));
            textViewChipGray.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.13
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    FloatWin.this.lambda$buildForm$9(view);
                }
            });
            linearLayout.addView(textViewChipGray);
            this.formBox.addView(linearLayout);
            addRow(chipRow(new String[]{Lang.t("点击", "Tap"), Lang.t("按住", "Hold")}, this.cfg.trigger, new int[]{0, 1}, 1), 6);
            addRow(chipRow(new String[]{Lang.t("同时", "Together"), Lang.t("顺序", "In order"), Lang.t("录制", "Recording")}, this.cfg.action, new int[]{0, 1, 2}, 0), 4);
            if (this.cfg.action == 2) {
                z = true;
            } else {
                z = false;
            }
            WinCfg winCfg = this.cfg;
            int i = z ? winCfg.recCount : winCfg.count;
            if (i <= 0) {
                z2 = true;
            } else {
                z2 = false;
            }
            EditText editTextNumField = numField(i <= 0 ? "0" : String.valueOf(i), 58, 7, new IntSink() { // from class: com.fx.relay.FloatWin.14
                @Override // com.fx.relay.FloatWin.IntSink
                public final void on(int i2) {
                    FloatWin.this.lambda$buildForm$10(z, i2);
                }
            });
            if (!z2) {
                z3 = true;
            } else {
                z3 = false;
            }
            editTextNumField.setEnabled(z3);
            editTextNumField.setAlpha(z2 ? 0.4f : 1.0f);
            CheckBox checkBoxSmallCheck = smallCheck(Lang.t("无限", "∞"), z2);
            checkBoxSmallCheck.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.fx.relay.FloatWin.15
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public final void onCheckedChanged(CompoundButton compoundButton, boolean z4) {
                    FloatWin.this.lambda$buildForm$11(z, compoundButton, z4);
                }
            });
            addRow(fieldRow(Lang.t("次数", "Count"), editTextNumField, null, checkBoxSmallCheck, 0), 4);
            if (this.cfg.action != 2) {
                LinearLayout linearLayout2 = new LinearLayout(this.svc);
                linearLayout2.setOrientation(0);
                linearLayout2.setGravity(16);
                TextView textViewTv2 = tv(Lang.t("触点 ", "Points ") + (WinStore.points(this.svc, this.id).length / 2), 10.0f, -10853262, false);
                textViewTv2.setLayoutParams(new LinearLayout.LayoutParams(dp(44.0f), dp(28.0f)));
                linearLayout2.addView(textViewTv2);
                TextView textViewChip = chip("＋", false, 12.0f);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(28.0f), dp(28.0f));
                layoutParams.setMarginStart(dp(2.0f));
                textViewChip.setLayoutParams(layoutParams);
                textViewChip.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.16
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        FloatWin.this.lambda$buildForm$12(view);
                    }
                });
                linearLayout2.addView(textViewChip);
                TextView textViewChip2 = chip("−", false, 12.0f);
                LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(dp(28.0f), dp(28.0f));
                layoutParams2.setMarginStart(dp(3.0f));
                textViewChip2.setLayoutParams(layoutParams2);
                textViewChip2.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.17
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        FloatWin.this.lambda$buildForm$13(view);
                    }
                });
                linearLayout2.addView(textViewChip2);
                TextView textViewChip3 = chip(this.cfg.dots ? Lang.t("显示", "Show") : Lang.t("隐藏", "Hide"), this.cfg.dots, 10.0f);
                LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(dp(52.0f), dp(28.0f));
                layoutParams3.setMarginStart(dp(3.0f));
                textViewChip3.setLayoutParams(layoutParams3);
                textViewChip3.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.18
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        FloatWin.this.lambda$buildForm$14(view);
                    }
                });
                linearLayout2.addView(textViewChip3);
                addRow(linearLayout2, 4);
            }
            LinearLayout linearLayout3 = new LinearLayout(this.svc);
            linearLayout3.setOrientation(0);
            linearLayout3.setGravity(16);
            TextView textViewTv3 = tv(Lang.t("拖动", "Drag"), 10.0f, -10853262, false);
            textViewTv3.setLayoutParams(new LinearLayout.LayoutParams(dp(44.0f), dp(28.0f)));
            linearLayout3.addView(textViewTv3);
            TextView textViewChip4 = chip(Lang.t("开", "On"), this.cfg.drag, 10.0f);
            LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(dp(28.0f), dp(28.0f));
            layoutParams4.setMarginStart(dp(2.0f));
            textViewChip4.setLayoutParams(layoutParams4);
            textViewChip4.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.19
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    FloatWin.this.lambda$buildForm$15(view);
                }
            });
            linearLayout3.addView(textViewChip4);
            TextView textViewChip5 = chip(Lang.t("关", "Off"), !this.cfg.drag, 10.0f);
            LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(dp(28.0f), dp(28.0f));
            layoutParams5.setMarginStart(dp(2.0f));
            textViewChip5.setLayoutParams(layoutParams5);
            textViewChip5.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.20
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    FloatWin.this.lambda$buildForm$16(view);
                }
            });
            linearLayout3.addView(textViewChip5);
            addRow(linearLayout3, 4);
            if (this.cfg.action == 2) {
                addRow(fieldRow(Lang.t("倍速", "Speed"), speedField(), "x", null, 0), 4);
                LinearLayout linearLayout4 = new LinearLayout(this.svc);
                linearLayout4.setOrientation(0);
                linearLayout4.setGravity(16);
                TextView textViewTv4 = tv(Lang.t("录制开关", "Rec btn"), 10.0f, -10853262, false);
                textViewTv4.setLayoutParams(new LinearLayout.LayoutParams(dp(58.0f), dp(28.0f)));
                linearLayout4.addView(textViewTv4);
                TextView textViewChip6 = chip(Lang.t("开", "On"), this.recSwitchOn, 10.0f);
                LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(dp(28.0f), dp(28.0f));
                layoutParams6.setMarginStart(dp(2.0f));
                textViewChip6.setLayoutParams(layoutParams6);
                textViewChip6.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.21
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        FloatWin.this.setRecSwitch(true);
                    }
                });
                linearLayout4.addView(textViewChip6);
                TextView textViewChip7 = chip(Lang.t("关", "Off"), !this.recSwitchOn, 10.0f);
                LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(dp(28.0f), dp(28.0f));
                layoutParams7.setMarginStart(dp(2.0f));
                textViewChip7.setLayoutParams(layoutParams7);
                textViewChip7.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.22
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        FloatWin.this.setRecSwitch(false);
                    }
                });
                linearLayout4.addView(textViewChip7);
                TextView textViewTv5 = tv(this.recSwitchOn ? Lang.t("录制按钮已显示", "Record button shown") : Lang.t("打开才显示录制按钮", "Turn on to show record button"), 9.0f, -10853262, false);
                LinearLayout.LayoutParams layoutParams8 = new LinearLayout.LayoutParams(0, dp(28.0f), 1.0f);
                layoutParams8.setMarginStart(dp(6.0f));
                textViewTv5.setLayoutParams(layoutParams8);
                linearLayout4.addView(textViewTv5);
                addRow(linearLayout4, 4);
                LinearLayout linearLayout5 = new LinearLayout(this.svc);
                linearLayout5.setOrientation(0);
                linearLayout5.setGravity(16);
                TextView textViewTv6 = tv(this.cfg.hasRec ? Lang.t("已录制", "Recorded") : Lang.t("还没录制", "Not recorded"), 10.0f, -10853262, false);
                textViewTv6.setLayoutParams(new LinearLayout.LayoutParams(0, dp(28.0f), 1.0f));
                linearLayout5.addView(textViewTv6);
                TextView textViewChip8 = chip(Lang.t("清除", "Clear"), false, 10.0f);
                LinearLayout.LayoutParams layoutParams9 = new LinearLayout.LayoutParams(dp(46.0f), dp(28.0f));
                layoutParams9.setMarginStart(dp(3.0f));
                textViewChip8.setLayoutParams(layoutParams9);
                textViewChip8.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.23
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        FloatWin.this.lambda$buildForm$17(view);
                    }
                });
                linearLayout5.addView(textViewChip8);
                addRow(linearLayout5, 4);
            }
            this.formBinding = false;
            Ui.pressableAll(this.formBox);
        }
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
            Toast.makeText(this.svc, Lang.t("最多 20 个触点", "Max 20 points"), 0).show();
        } else {
            rebuildDots();
            commit();
        }
    }

    public void lambda$buildForm$13(View view) {
        if (!WinStore.delPoint(this.svc, this.id)) {
            Toast.makeText(this.svc, Lang.t("至少保留 1 个触点", "Keep at least 1 point"), 0).show();
        } else {
            rebuildDots();
            commit();
        }
    }

    public void lambda$buildForm$14(View view) {
        this.cfg.dots = !this.cfg.dots;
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

    private void commit() {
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
        if (this.lp != null) {
            if (z) {
                this.lp.flags &= -9;
                this.lp.softInputMode = 32;
                this.lp.width = dp(this.cfg.scale * 238.0f);
                this.lp.height = -2;
            } else {
                this.lp.flags |= 8;
                this.lp.softInputMode = 0;
                this.lp.width = boxW();
                this.lp.height = boxH();
            }
            try {
                this.wm.updateViewLayout(this.root, this.lp);
            } catch (Throwable th) {
            }
        }
        layoutSelf();
        if (this.root != null) {
            this.root.post(new Runnable() { // from class: com.fx.relay.FloatWin.24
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
        try {
            InputMethodManager inputMethodManager = (InputMethodManager) this.svc.getSystemService("input_method");
            if (inputMethodManager != null && this.root != null) {
                inputMethodManager.hideSoftInputFromWindow(this.root.getWindowToken(), 0);
            }
        } catch (Throwable th) {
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
        String strValueOf = String.valueOf(i + 1);
        SpannableString spannableString = new SpannableString(strValueOf + ("\n" + Math.round(f) + "," + Math.round(f2)));
        spannableString.setSpan(new RelativeSizeSpan(0.62f), strValueOf.length(), spannableString.length(), 33);
        textView.setText(spannableString);
    }

    private void rebuildDots() {
        closePointForm();
        try {
            Iterator<View> it = this.dots.iterator();
            while (it.hasNext()) {
                this.wm.removeView(it.next());
            }
        } catch (Throwable th) {
        }
        this.dots.clear();
        this.dotLps.clear();
        if (this.root != null) {
            float[] fArrPoints = WinStore.points(this.svc, this.id);
            final int iDp = dp(62.0f);
            int i = 0;
            while (true) {
                int i2 = i + 1;
                if (i2 < fArrPoints.length) {
                    final int i3 = i / 2;
                    View viewInflate = LayoutInflater.from(this.svc).inflate(R.layout.overlay_dot, (ViewGroup) null);
                    final TextView textView = (TextView) viewInflate.findViewById(R.id.dotLabel);
                    labelMarker(textView, i3, fArrPoints[i], fArrPoints[i2]);
                    GradientDrawable gradientDrawable = new GradientDrawable();
                    gradientDrawable.setShape(1);
                    gradientDrawable.setColor((dotColor() & 16777215) | (-872415232));
                    gradientDrawable.setStroke(dp(1.0f), -1);
                    viewInflate.setBackground(gradientDrawable);
                    final WindowManager.LayoutParams layoutParamsBaseLp = baseLp(iDp, iDp);
                    int i4 = iDp / 2;
                    layoutParamsBaseLp.x = (((int) fArrPoints[i]) - i4) - this.offX;
                    layoutParamsBaseLp.y = (((int) fArrPoints[i2]) - i4) - this.offY;
                    final float[] fArr = new float[2];
                    final int[] iArr = new int[2];
                    viewInflate.setOnTouchListener(new View.OnTouchListener() { // from class: com.fx.relay.FloatWin.25
                        @Override // android.view.View.OnTouchListener
                        public final boolean onTouch(View view, MotionEvent motionEvent) {
                            return FloatWin.this.lambda$rebuildDots$18(i3, fArr, iArr, iDp, textView, view, motionEvent);
                        }
                    });
                    viewInflate.findViewById(R.id.dotCfg).setOnTouchListener(new View.OnTouchListener() { // from class: com.fx.relay.FloatWin.26
                        @Override // android.view.View.OnTouchListener
                        public final boolean onTouch(View view, MotionEvent motionEvent) {
                            return FloatWin.this.lambda$rebuildDots$19(i3, layoutParamsBaseLp, view, motionEvent);
                        }
                    });
                    try {
                        this.wm.addView(viewInflate, layoutParamsBaseLp);
                        this.dots.add(viewInflate);
                        this.dotLps.add(layoutParamsBaseLp);
                    } catch (Throwable th2) {
                        Toast.makeText(this.svc, Lang.t("添加点位失败: ", "Failed to add point: ") + th2.getMessage(), 0).show();
                    }
                    i += 2;
                } else {
                    applyDotVisibility();
                    return;
                }
            }
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public boolean lambda$rebuildDots$18(int i, float[] fArr, int[] iArr, int i2, TextView textView, View view, MotionEvent motionEvent) {
        WindowManager.LayoutParams layoutParams = this.dotLps.get(i);
        switch (motionEvent.getActionMasked()) {
            case WinCfg.ACT_SIMUL /* 0 */:
                fArr[0] = motionEvent.getRawX();
                fArr[1] = motionEvent.getRawY();
                iArr[0] = layoutParams.x;
                iArr[1] = layoutParams.y;
                view.setAlpha(0.7f);
                return true;
            case 1:
            case VisibleForTesting.PACKAGE_PRIVATE /* 3 */:
                view.setAlpha(1.0f);
                syncPoints(i2);
                refresh();
                return true;
            case 2:
                int[] iArrRealSize = Env.realSize(this.svc);
                layoutParams.x = (int) (iArr[0] + (motionEvent.getRawX() - fArr[0]));
                layoutParams.y = (int) (iArr[1] + (motionEvent.getRawY() - fArr[1]));
                layoutParams.x = Math.max(-this.offX, Math.min((iArrRealSize[0] - i2) - this.offX, layoutParams.x));
                layoutParams.y = Math.max(-this.offY, Math.min((iArrRealSize[1] - i2) - this.offY, layoutParams.y));
                try {
                    this.wm.updateViewLayout(view, layoutParams);
                } catch (Throwable th) {
                }
                float f = i2 / 2.0f;
                labelMarker(textView, i, layoutParams.x + this.offX + f, layoutParams.y + this.offY + f);
                return true;
            default:
                return true;
        }
    }

    public boolean lambda$rebuildDots$19(int i, WindowManager.LayoutParams layoutParams, View view, MotionEvent motionEvent) {
        switch (motionEvent.getActionMasked()) {
            case WinCfg.ACT_SIMUL /* 0 */:
                view.setAlpha(0.5f);
                break;
            case 1:
                view.setAlpha(1.0f);
                showPointForm(i, layoutParams);
                break;
            case VisibleForTesting.PACKAGE_PRIVATE /* 3 */:
                view.setAlpha(1.0f);
                break;
        }
        return true;
    }

    private void showPointForm(final int i, WindowManager.LayoutParams layoutParams) {
        int i2;
        boolean z;
        boolean z2;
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
        textViewChipGray.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatWin.27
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
        if (iArrPointParams[0] <= 0) {
            i2 = 1;
        } else {
            i2 = iArrPointParams[0];
        }
        final EditText editTextNumField = numField(String.valueOf(i2), 52, 7, new IntSink() { // from class: com.fx.relay.FloatWin.28
            @Override // com.fx.relay.FloatWin.IntSink
            public final void on(int i3) {
                FloatWin.this.lambda$showPointForm$21(i, i3);
            }
        });
        if (iArrPointParams[0] > 0) {
            z = true;
        } else {
            z = false;
        }
        editTextNumField.setEnabled(z);
        linearLayout3.addView(editTextNumField);
        if (iArrPointParams[0] <= 0) {
            z2 = true;
        } else {
            z2 = false;
        }
        CheckBox checkBoxSmallCheck = smallCheck(Lang.t("无限", "∞"), z2);
        checkBoxSmallCheck.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.fx.relay.FloatWin.29
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z3) {
                FloatWin.this.lambda$showPointForm$22(i, editTextNumField, compoundButton, z3);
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
        final EditText editTextNumField2 = numField(String.valueOf(iArrPointParams[1] < 0 ? 100 : iArrPointParams[1]), 52, 4, new IntSink() { // from class: com.fx.relay.FloatWin.30
            @Override // com.fx.relay.FloatWin.IntSink
            public final void on(int i3) {
                FloatWin.this.lambda$showPointForm$23(i, i3);
            }
        });
        editTextNumField2.setEnabled(iArrPointParams[1] >= 0);
        linearLayout4.addView(editTextNumField2);
        linearLayout4.addView(tv("ms", 9.0f, -7695456, false));
        CheckBox checkBoxSmallCheck2 = smallCheck(Lang.t("跟随手指", "Follow finger"), iArrPointParams[1] < 0);
        checkBoxSmallCheck2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.fx.relay.FloatWin.31
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z3) {
                FloatWin.this.lambda$showPointForm$24(i, editTextNumField2, compoundButton, z3);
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
        linearLayout5.addView(numField(String.valueOf(iArrPointParams[2]), 52, 5, new IntSink() { // from class: com.fx.relay.FloatWin.32
            @Override // com.fx.relay.FloatWin.IntSink
            public final void on(int i3) {
                FloatWin.this.lambda$showPointForm$25(i, i3);
            }
        }));
        linearLayout5.addView(tv("ms", 9.0f, -7695456, false));
        linearLayout.addView(linearLayout5);
        WindowManager.LayoutParams layoutParamsBaseLp = baseLp(dp(208.0f), -2);
        layoutParamsBaseLp.flags &= -9;
        layoutParamsBaseLp.softInputMode = 32;
        int[] iArrRealSize = Env.realSize(this.svc);
        layoutParamsBaseLp.x = Math.max(0, Math.min(iArrRealSize[0] - dp(208.0f), layoutParams.x - (dp(208.0f) / 3)));
        layoutParamsBaseLp.y = Math.max(0, Math.min(iArrRealSize[1] - dp(200.0f), layoutParams.y + dp(62.0f) + dp(6.0f)));
        try {
            this.wm.addView(linearLayout, layoutParamsBaseLp);
            this.ptForm = linearLayout;
            this.ptFormIdx = i;
        } catch (Throwable th) {
            Toast.makeText(this.svc, Lang.t("打开触点设置失败: ", "Can't open point settings: ") + th.getMessage(), 0).show();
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

    private void closePointForm() {
        if (this.ptForm == null) {
            return;
        }
        try {
            this.wm.removeView(this.ptForm);
        } catch (Throwable th) {
        }
        this.ptForm = null;
        this.ptFormIdx = -1;
    }

    private void repositionDots() {
        int i;
        int i2;
        float[] fArrPoints = WinStore.points(this.svc, this.id);
        int iDp = dp(62.0f);
        for (int i3 = 0; i3 < this.dots.size() && (i2 = (i = i3 * 2) + 1) < fArrPoints.length; i3++) {
            WindowManager.LayoutParams layoutParams = this.dotLps.get(i3);
            int i4 = iDp / 2;
            layoutParams.x = (((int) fArrPoints[i]) - i4) - this.offX;
            layoutParams.y = (((int) fArrPoints[i2]) - i4) - this.offY;
            try {
                this.wm.updateViewLayout(this.dots.get(i3), layoutParams);
            } catch (Throwable th) {
            }
            TextView textView = (TextView) this.dots.get(i3).findViewById(R.id.dotLabel);
            if (textView != null) {
                labelMarker(textView, i3, fArrPoints[i], fArrPoints[i2]);
            }
        }
    }

    public void hideDotsNow() {
        Iterator<View> it = this.dots.iterator();
        while (it.hasNext()) {
            it.next().setVisibility(8);
        }
    }

    private void applyDotVisibility() {
        int i = (!this.cfg.dots || isBusy() || this.cfg.action == 2) ? 8 : 0;
        Iterator<View> it = this.dots.iterator();
        while (it.hasNext()) {
            it.next().setVisibility(i);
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
        if (this.root == null || this.root.getWidth() <= 0 || this.root.getHeight() <= 0) {
            return null;
        }
        int[] iArr = new int[2];
        this.root.getLocationOnScreen(iArr);
        return new int[]{iArr[0], iArr[1], iArr[0] + this.root.getWidth(), iArr[1] + this.root.getHeight()};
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
        if (iRotation != this.lastRot) {
            boolean z = this.lastRot < 0;
            this.lastRot = iRotation;
            if (!z) {
                rebuildDots();
                layoutSelf();
            }
        }
        int i = this.offX;
        int i2 = this.offY;
        measureOffset();
        if (i != this.offX || i2 != this.offY) {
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
        if (!this.expanded && this.root.getAlpha() != this.cfg.opacity / 100.0f) {
            this.root.setAlpha(this.cfg.opacity / 100.0f);
        }
    }

    private int nameColor() {
        boolean zIsRunning = this.svc.isRunning(this.id);
        boolean z = this.svc.recWin() == this.id;
        if (!Relay.get().isRunning() || z) {
            return -38037;
        }
        return zIsRunning ? -12723068 : -1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setRecSwitch(boolean z) {
        this.recSwitchOn = z;
        if (z) {
            showRecFab();
        } else {
            if (this.svc.recWin() == this.id) {
                this.svc.stopWin(this.id);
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
        this.recFabLp.x = Math.max(0, Math.min(iArrRealSize[0] - iDp, (this.lp != null ? this.lp.x : dp(8.0f)) + boxW() + dp(12.0f)));
        this.recFabLp.y = Math.max(0, Math.min(iArrRealSize[1] - iDp, this.lp != null ? this.lp.y : dp(80.0f)));
        final float[] fArr = new float[2];
        final int[] iArr = new int[2];
        final boolean[] zArr = {false};
        textView.setOnTouchListener(new View.OnTouchListener() { // from class: com.fx.relay.FloatWin.33
            /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                switch (motionEvent.getActionMasked()) {
                    case WinCfg.ACT_SIMUL /* 0 */:
                        fArr[0] = motionEvent.getRawX();
                        fArr[1] = motionEvent.getRawY();
                        iArr[0] = FloatWin.this.recFabLp.x;
                        iArr[1] = FloatWin.this.recFabLp.y;
                        zArr[0] = false;
                        return true;
                    case 1:
                        if (zArr[0]) {
                            FloatWin.this.svc.pushExcl();
                        } else {
                            FloatWin.this.svc.toggleWin(FloatWin.this.id);
                            FloatWin.this.syncRecFab();
                            FloatWin.this.svc.pushExcl();
                        }
                        return true;
                    case 2:
                        if (Math.abs(motionEvent.getRawX() - fArr[0]) > FloatWin.this.dp(6.0f) || Math.abs(motionEvent.getRawY() - fArr[1]) > FloatWin.this.dp(6.0f)) {
                            zArr[0] = true;
                        }
                        if (zArr[0]) {
                            FloatWin.this.recFabLp.x = (int) (iArr[0] + (motionEvent.getRawX() - fArr[0]));
                            FloatWin.this.recFabLp.y = (int) (iArr[1] + (motionEvent.getRawY() - fArr[1]));
                            try {
                                FloatWin.this.wm.updateViewLayout(FloatWin.this.recFab, FloatWin.this.recFabLp);
                            } catch (Throwable th) {
                            }
                        }
                        return true;
                    case VisibleForTesting.PACKAGE_PRIVATE /* 3 */:
                        if (zArr[0]) {
                            FloatWin.this.svc.pushExcl();
                        }
                        return true;
                    default:
                        return true;
                }
            }
        });
        this.recFab = textView;
        try {
            this.wm.addView(textView, this.recFabLp);
            syncRecFab();
            this.svc.pushExcl();
        } catch (Throwable th) {
            this.recFab = null;
            Toast.makeText(this.svc, Lang.t("录制按钮显示失败: ", "Can't show record button: ") + th.getMessage(), 0).show();
        }
    }

    private void hideRecFab() {
        this.recHandler.removeCallbacks(this.recBlink);
        if (this.recFab != null) {
            try {
                this.wm.removeView(this.recFab);
            } catch (Throwable th) {
            }
            this.recFab = null;
            this.recFabLp = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void syncRecFab() {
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
        this.recFab.setText(z ? Lang.t("■\n停止", "■\nSTOP") : Lang.t("●\n录制", "●\nREC"));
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
        if (this.recFab == null || this.recFab.getWidth() <= 0) {
            return null;
        }
        int[] loc = new int[2];
        this.recFab.getLocationOnScreen(loc);
        float[] fArrCurrentAffine = RelayService.currentAffine(this.svc);
        if (fArrCurrentAffine == null) {
            return null;
        }
        int width = this.recFab.getWidth();
        int height = this.recFab.getHeight();
        float fApplyX = Affine.applyX(fArrCurrentAffine, loc[0], loc[1]);
        float fApplyY = Affine.applyY(fArrCurrentAffine, loc[0], loc[1]);
        float fApplyX2 = Affine.applyX(fArrCurrentAffine, loc[0] + width, loc[1] + height);
        float fApplyY2 = Affine.applyY(fArrCurrentAffine, loc[0] + width, loc[1] + height);
        return new int[]{Math.round(Math.min(fApplyX, fApplyX2)), Math.round(Math.min(fApplyY, fApplyY2)), Math.round(Math.max(fApplyX, fApplyX2)), Math.round(Math.max(fApplyY, fApplyY2))};
    }

    public int[] exclRect() {
        if (this.root == null || this.root.getWidth() <= 0 || this.root.getHeight() <= 0) {
            return null;
        }
        int[] loc = new int[2];
        this.root.getLocationOnScreen(loc);
        float[] fArrCurrentAffine = RelayService.currentAffine(this.svc);
        if (fArrCurrentAffine == null) {
            return null;
        }
        int width = this.root.getWidth();
        int height = this.root.getHeight();
        float fApplyX = Affine.applyX(fArrCurrentAffine, loc[0], loc[1]);
        float fApplyY = Affine.applyY(fArrCurrentAffine, loc[0], loc[1]);
        float fApplyX2 = Affine.applyX(fArrCurrentAffine, loc[0] + width, loc[1] + height);
        float fApplyY2 = Affine.applyY(fArrCurrentAffine, loc[0] + width, loc[1] + height);
        return new int[]{Math.round(Math.min(fApplyX, fApplyX2)), Math.round(Math.min(fApplyY, fApplyY2)), Math.round(Math.max(fApplyX, fApplyX2)), Math.round(Math.max(fApplyY, fApplyY2))};
    }
}
