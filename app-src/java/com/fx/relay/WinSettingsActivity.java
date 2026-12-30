package com.fx.relay;

import android.app.Activity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Locale;

/* Recovered from the v1.7 APK and cleaned for rebuilding. */
public class WinSettingsActivity extends Activity {
    public static final String EXTRA_WIN = "win";
    private static final int HOLD_DEF = 100;
    public static volatile WinSettingsActivity inst;
    private TextView bDots;
    private boolean binding;
    private LinearLayout boxRec;
    private LinearLayout boxSpeed;
    private WinCfg c;
    private CheckBox cFollow;
    private CheckBox cInf;
    private EditText eCount;
    private EditText eH;
    private EditText eHold;
    private EditText eInterval;
    private EditText eName;
    private EditText eSpeed;
    private EditText eW;
    private LinearLayout rowAct;
    private LinearLayout rowTap;
    private LinearLayout rowTrig;
    private SeekBar sOpacity;
    private SeekBar sRadius;
    private TextView vOpacity;
    private TextView vPoints;
    private TextView vRadius;
    private TextView vRec;
    private TextView vSpeed;
    private TextView vTitle;
    private int win;

    interface OnSeek {
        void on(int i);
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Lang.en(this);
        inst = this;
        setContentView(R.layout.activity_win_cfg2);
        Lang.apply(findViewById(android.R.id.content));
        Frost.applyPage(this);
        Ui.pressableAll(findViewById(android.R.id.content));
        int intExtra = getIntent().getIntExtra(EXTRA_WIN, 0);
        this.win = intExtra;
        this.c = WinStore.get(this, intExtra);
        this.eName = (EditText) findViewById(R.id.sName);
        this.eCount = (EditText) findViewById(R.id.sCount);
        this.eHold = (EditText) findViewById(R.id.sHold);
        this.eInterval = (EditText) findViewById(R.id.sInterval);
        this.cInf = (CheckBox) findViewById(R.id.sInf);
        this.cFollow = (CheckBox) findViewById(R.id.sFollow);
        this.bDots = (TextView) findViewById(R.id.sDotsBtn);
        this.eW = (EditText) findViewById(R.id.sW);
        this.eH = (EditText) findViewById(R.id.sH);
        this.sOpacity = (SeekBar) findViewById(R.id.sOpacity);
        this.sRadius = (SeekBar) findViewById(R.id.sRadius);
        this.eSpeed = (EditText) findViewById(R.id.sSpeed);
        this.vOpacity = (TextView) findViewById(R.id.sOpacityVal);
        this.vRadius = (TextView) findViewById(R.id.sRadiusVal);
        TextView textView = (TextView) findViewById(R.id.sSpeedVal);
        this.vSpeed = textView;
        textView.setVisibility(8);
        this.vRec = (TextView) findViewById(R.id.sRecState);
        this.vTitle = (TextView) findViewById(R.id.sTitle);
        this.vPoints = (TextView) findViewById(R.id.sPointInfo);
        this.rowTrig = (LinearLayout) findViewById(R.id.sTrigRow);
        this.rowAct = (LinearLayout) findViewById(R.id.sActRow);
        this.boxSpeed = (LinearLayout) findViewById(R.id.sSpeedBox);
        this.boxRec = (LinearLayout) findViewById(R.id.sRecBox);
        this.rowTap = (LinearLayout) findViewById(R.id.sTapRow);
        fill();
        wire();
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        if (inst == this) {
            inst = null;
        }
        super.onDestroy();
    }

    private static String trimSpeed(float f) {
        if (f == Math.round(f)) {
            return String.valueOf((int) f);
        }
        return String.format(Locale.US, "%.1f", Float.valueOf(f));
    }

    private static float parseFloat(EditText editText, float f) {
        try {
            String strTrim = editText.getText().toString().trim();
            return strTrim.isEmpty() ? f : Float.parseFloat(strTrim);
        } catch (Exception unused) {
            return f;
        }
    }

    public static void notifyChanged(int i) {
        WinSettingsActivity winSettingsActivity = inst;
        if (winSettingsActivity == null || winSettingsActivity.win != i || winSettingsActivity.isFinishing()) {
            return;
        }
        final WinSettingsActivity target = winSettingsActivity;
        target.runOnUiThread(new Runnable() {
            @Override // java.lang.Runnable
            public final void run() {
                target.refreshFromStore();
            }
        });
    }

    public void refreshFromStore() {
        String str;
        String str2;
        if (this.binding) {
            return;
        }
        this.binding = true;
        this.c = WinStore.get(this, this.win);
        if (!this.eName.hasFocus()) {
            this.eName.setText(this.c.name);
        }
        if (!this.eCount.hasFocus()) {
            showCount();
        }
        if (!this.eHold.hasFocus()) {
            this.eHold.setText(String.valueOf(this.c.holdMs < 0 ? 100 : this.c.holdMs));
        }
        if (!this.eInterval.hasFocus()) {
            this.eInterval.setText(String.valueOf(this.c.intervalMs));
        }
        if (!this.eSpeed.hasFocus()) {
            this.eSpeed.setText(trimSpeed(this.c.speed));
        }
        if (!this.eW.hasFocus()) {
            this.eW.setText(String.valueOf(this.c.wPx > 0 ? this.c.wPx : Env.dp(this, 96.0f)));
        }
        if (!this.eH.hasFocus()) {
            this.eH.setText(String.valueOf(this.c.hPx > 0 ? this.c.hPx : Env.dp(this, 96.0f)));
        }
        this.cInf.setChecked((this.c.action == 2 ? this.c.recCount : this.c.count) <= 0);
        this.cFollow.setChecked(this.c.holdMs < 0);
        TextView textView = this.bDots;
        if (this.c.dots) {
            str = "隐藏";
            str2 = "Hide";
        } else {
            str = "显示";
            str2 = "Show";
        }
        textView.setText(Lang.t(str, str2));
        this.eHold.setEnabled(this.c.holdMs >= 0);
        this.sOpacity.setProgress(Math.max(0, Math.min(90, this.c.opacity - 10)));
        this.sRadius.setProgress(this.c.radiusDp);
        buildChips();
        syncLabels();
        this.binding = false;
    }

    private void fill() {
        String str;
        String str2;
        this.binding = true;
        this.c = WinStore.get(this, this.win);
        this.vTitle.setText(Lang.t("窗口设置 · ", "Window Settings · ") + this.c.name);
        this.eName.setText(this.c.name);
        this.eW.setText(String.valueOf(this.c.wPx > 0 ? this.c.wPx : Env.dp(this, 96.0f)));
        this.eH.setText(String.valueOf(this.c.hPx > 0 ? this.c.hPx : Env.dp(this, 96.0f)));
        this.sOpacity.setProgress(Math.max(0, this.c.opacity - 10));
        this.sRadius.setProgress(this.c.radiusDp);
        this.eSpeed.setText(String.format(Locale.US, "%s", trimSpeed(this.c.speed)));
        boolean z = this.c.holdMs < 0;
        showCount();
        this.eHold.setText(String.valueOf(z ? 100 : this.c.holdMs));
        this.eHold.setEnabled(!z);
        this.cFollow.setChecked(z);
        TextView textView = this.bDots;
        if (this.c.dots) {
            str = "隐藏";
            str2 = "Hide";
        } else {
            str = "显示";
            str2 = "Show";
        }
        textView.setText(Lang.t(str, str2));
        this.eInterval.setText(String.valueOf(this.c.intervalMs));
        buildChips();
        syncLabels();
        this.binding = false;
    }

    private TextView chip(String str, boolean z, View.OnClickListener onClickListener) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(13.0f);
        textView.setGravity(17);
        textView.setBackgroundResource(z ? R.drawable.bg_opt_on : R.drawable.bg_opt);
        textView.setTextColor(z ? -1 : -15723496);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, Env.dp(this, 42.0f), 1.0f);
        layoutParams.setMarginStart(Env.dp(this, 5.0f));
        textView.setLayoutParams(layoutParams);
        textView.setOnClickListener(onClickListener);
        return textView;
    }

    private void buildChips() {
        this.rowTrig.removeAllViews();
        String[] strArr = {Lang.t("点击开/关", "Tap on/off"), Lang.t("按住/松手", "Hold/release")};
        for (int i = 0; i < 2; i++) {
            final int triggerIndex = i;
            TextView textViewChip = chip(strArr[i], this.c.trigger == i, new View.OnClickListener() {
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    WinSettingsActivity.this.lambda$buildChips$0(triggerIndex, view);
                }
            });
            if (i == 0) {
                ((LinearLayout.LayoutParams) textViewChip.getLayoutParams()).setMarginStart(0);
            }
            this.rowTrig.addView(textViewChip);
        }
        this.rowAct.removeAllViews();
        String[] strArr2 = {Lang.t("同时", "Together"), Lang.t("顺序", "In order"), Lang.t("录制", "Recording")};
        int[] iArr = {0, 1, 2};
        for (int i2 = 0; i2 < 3; i2++) {
            final int i3 = iArr[i2];
            TextView textViewChip2 = chip(strArr2[i2], this.c.action == i3, new View.OnClickListener() { // from class: com.fx.relay.WinSettingsActivity.3
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    WinSettingsActivity.this.lambda$buildChips$1(i3, view);
                }
            });
            if (i2 == 0) {
                ((LinearLayout.LayoutParams) textViewChip2.getLayoutParams()).setMarginStart(0);
            }
            this.rowAct.addView(textViewChip2);
        }
        boolean z = this.c.action == 2;
        this.boxSpeed.setVisibility(z ? 0 : 8);
        this.boxRec.setVisibility(z ? 0 : 8);
        this.rowTap.setVisibility(8);
        findViewById(R.id.sHoldRow).setVisibility(8);
        findViewById(R.id.sPointsRow).setVisibility(z ? 8 : 0);
        findViewById(R.id.sAddTapRow).setVisibility(z ? 8 : 0);
        findViewById(R.id.sAddSwipeRow).setVisibility(z ? 8 : 0);
    }

    public void lambda$buildChips$0(int i, View view) {
        this.c.trigger = i;
        apply();
        buildChips();
    }

    public void lambda$buildChips$1(int i, View view) {
        this.c.action = i;
        this.c.clamp();
        WinStore.save(this, this.c);
        showCount();
        buildChips();
        syncLabels();
        touchWindow();
    }

    private void showCount() {
        boolean z = this.binding;
        this.binding = true;
        int i = this.c.action == 2 ? this.c.recCount : this.c.count;
        this.eCount.setText(String.valueOf(i));
        this.cInf.setChecked(i <= 0);
        this.eCount.setEnabled(i > 0);
        this.binding = z;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void syncLabels() {
        String str;
        String str2;
        String str3;
        String str4;
        this.vOpacity.setText(this.c.opacity + "%");
        this.vRadius.setText(this.c.radiusDp + "dp");
        TextView textView = this.vRec;
        if (this.c.hasRec) {
            str = "已录制（点窗口回放）";
            str2 = "Recorded (tap window to replay)";
        } else {
            str = "还没录制，按窗口 ● 录制";
            str2 = "Not recorded yet — tap ● on the window to record";
        }
        textView.setText(Lang.t(str, str2));
        this.vPoints.setText((WinStore.points(this, this.win).length / 2) + Lang.t(" 个", ""));
        TextView textView2 = this.bDots;
        if (this.c.dots) {
            str3 = "隐藏";
            str4 = "Hide";
        } else {
            str3 = "显示";
            str4 = "Show";
        }
        textView2.setText(Lang.t(str3, str4));
    }

    private void wire() {
        findViewById(R.id.sBack).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.WinSettingsActivity.4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WinSettingsActivity.this.lambda$wire$2(view);
            }
        });
        findViewById(R.id.sSave).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.WinSettingsActivity.5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WinSettingsActivity.this.lambda$wire$3(view);
            }
        });
        findViewById(R.id.sRecClear).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.WinSettingsActivity.6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WinSettingsActivity.this.lambda$wire$4(view);
            }
        });
        findViewById(R.id.sAddTap).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.WinSettingsActivity.7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WinSettingsActivity.this.lambda$wire$5(view);
            }
        });
        findViewById(R.id.sAddSwipe).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.WinSettingsActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                WinSettingsActivity winSettingsActivity = WinSettingsActivity.this;
                if (WinStore.addPoint(winSettingsActivity, winSettingsActivity.win, 1)) {
                    WinSettingsActivity.this.touchWindow();
                    WinSettingsActivity.this.syncLabels();
                } else {
                    Toast.makeText(WinSettingsActivity.this, Lang.t("最多 20 个触点", "Max 20 points"), 0).show();
                }
            }
        });
        findViewById(R.id.sDel).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.WinSettingsActivity.9
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WinSettingsActivity.this.lambda$wire$6(view);
            }
        });
        this.eName.addTextChangedListener(new TextWatcher() { // from class: com.fx.relay.WinSettingsActivity.10
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                if (WinSettingsActivity.this.binding) {
                    return;
                }
                WinSettingsActivity.this.apply();
                WinSettingsActivity.this.vTitle.setText(Lang.t("窗口设置 · ", "Window Settings · ") + WinSettingsActivity.this.c.name);
            }
        });
        this.cInf.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.fx.relay.WinSettingsActivity.11
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                WinSettingsActivity.this.lambda$wire$7(compoundButton, z);
            }
        });
        this.bDots.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.WinSettingsActivity.12
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WinSettingsActivity.this.lambda$wire$8(view);
            }
        });
        this.cFollow.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.fx.relay.WinSettingsActivity.13
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                WinSettingsActivity.this.lambda$wire$9(compoundButton, z);
            }
        });
        numWatcher(this.eCount);
        numWatcher(this.eHold);
        numWatcher(this.eInterval);
        numWatcher(this.eW);
        numWatcher(this.eH);
        this.sOpacity.setOnSeekBarChangeListener(seek(new OnSeek() { // from class: com.fx.relay.WinSettingsActivity.14
            @Override // com.fx.relay.WinSettingsActivity.OnSeek
            public final void on(int i) {
                WinSettingsActivity.this.lambda$wire$10(i);
            }
        }));
        this.sRadius.setOnSeekBarChangeListener(seek(new OnSeek() { // from class: com.fx.relay.WinSettingsActivity.15
            @Override // com.fx.relay.WinSettingsActivity.OnSeek
            public final void on(int i) {
                WinSettingsActivity.this.lambda$wire$11(i);
            }
        }));
        numWatcher(this.eSpeed);
    }

    public void lambda$wire$2(View view) {
        apply();
        finish();
    }

    public void lambda$wire$3(View view) {
        apply();
        Toast.makeText(this, Lang.t("已保存", "Saved"), 0).show();
        finish();
    }

    public void lambda$wire$4(View view) {
        this.c.hasRec = false;
        WinStore.save(this, this.c);
        RelayService relayService = RelayService.inst;
        if (relayService != null) {
            relayService.clearRec(this.win);
        }
        syncLabels();
        Toast.makeText(this, Lang.t("已清除这段录制", "Recording cleared"), 0).show();
    }

    public void lambda$wire$5(View view) {
        if (!WinStore.addPoint(this, this.win)) {
            Toast.makeText(this, Lang.t("最多 20 个触点", "Max 20 points"), 0).show();
        } else {
            touchWindow();
            syncLabels();
        }
    }

    public void lambda$wire$6(View view) {
        if (!WinStore.delPoint(this, this.win)) {
            Toast.makeText(this, Lang.t("已经没有触点了", "No points left"), 0).show();
        } else {
            touchWindow();
            syncLabels();
        }
    }

    public void lambda$wire$7(CompoundButton compoundButton, boolean z) {
        this.eCount.setEnabled(!z);
        if (this.binding) {
            return;
        }
        apply();
    }

    public void lambda$wire$8(View view) {
        if (this.binding) {
            return;
        }
        WinCfg winCfg = this.c;
        winCfg.dots = !winCfg.dots;
        apply();
    }

    public void lambda$wire$9(CompoundButton compoundButton, boolean z) {
        this.eHold.setEnabled(!z);
        if (this.binding) {
            return;
        }
        this.c.holdMs = z ? -1 : 100;
        apply();
    }

    public void lambda$wire$10(int i) {
        this.c.opacity = i + 10;
        apply();
    }

    public void lambda$wire$11(int i) {
        this.c.radiusDp = i;
        apply();
    }

    private SeekBar.OnSeekBarChangeListener seek(final OnSeek onSeek) {
        return new SeekBar.OnSeekBarChangeListener() { // from class: com.fx.relay.WinSettingsActivity.16
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar, int i, boolean z) {
                onSeek.on(i);
            }
        };
    }

    private void numWatcher(EditText editText) {
        editText.addTextChangedListener(new TextWatcher() { // from class: com.fx.relay.WinSettingsActivity.17
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                if (WinSettingsActivity.this.binding) {
                    return;
                }
                WinSettingsActivity.this.apply();
            }
        });
    }

    private static int num(EditText editText, int i) {
        try {
            String strTrim = editText.getText().toString().trim();
            return strTrim.isEmpty() ? i : Integer.parseInt(strTrim);
        } catch (Exception unused) {
            return i;
        }
    }

    public void apply() {
        if (this.binding) {
            return;
        }
        this.c.name = this.eName.getText().toString().trim();
        this.c.wPx = num(this.eW, 0);
        this.c.hPx = num(this.eH, 0);
        this.c.opacity = this.sOpacity.getProgress() + 10;
        this.c.radiusDp = this.sRadius.getProgress();
        WinCfg winCfg = this.c;
        winCfg.speed = parseFloat(this.eSpeed, winCfg.speed);
        int iNum = this.cInf.isChecked() ? 0 : num(this.eCount, 0);
        if (this.c.action == 2) {
            this.c.recCount = iNum;
        } else {
            this.c.count = iNum;
        }
        this.c.holdMs = this.cFollow.isChecked() ? -1 : num(this.eHold, 100);
        this.c.intervalMs = num(this.eInterval, 100);
        this.c.clamp();
        WinStore.save(this, this.c);
        syncLabels();
        touchWindow();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void touchWindow() {
        RelayService relayService = RelayService.inst;
        if (relayService != null) {
            relayService.onWinCfgChanged(this.win);
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
    }

    @Override // android.app.Activity
    protected void onPause() {
        apply();
        super.onPause();
    }
}
